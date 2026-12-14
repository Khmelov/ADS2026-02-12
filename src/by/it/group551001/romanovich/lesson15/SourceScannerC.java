package by.it.group551001.romanovich.lesson15;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

public class SourceScannerC {
    private static final Pattern DIRECTIVE = Pattern.compile(
            "(?m)^[ \\t\\f]*(?:package|import)[ \\t\\f]+[^;\\r\\n]*;(?:[ \\t\\f]*(?:\\r\\n|\\r|\\n))?");
    private static final int LIMIT = 9;
    private static final int TOO_FAR = LIMIT + 1;

    private record Candidate(String path, String text, int[] frequencies) {
        Candidate(String path, String text) {
            this(path, text, new int[64]);
            for (int i = 0; i < text.length(); i++) {
                frequencies[text.charAt(i) % frequencies.length]++;
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> files;
        try (var walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();
        }

        List<Candidate> candidates = files.parallelStream()
                .map(path -> readFile(root, path))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(file -> file.text().length()))
                .toList();

        Map<String, TreeSet<String>> copies = new TreeMap<>();
        int[] previous = new int[2 * LIMIT + 3];
        int[] current = new int[previous.length];
        for (int i = 0; i < candidates.size(); i++) {
            Candidate first = candidates.get(i);
            String a = first.text();
            for (int j = i + 1; j < candidates.size(); j++) {
                Candidate second = candidates.get(j);
                String b = second.text();
                if (b.length() - a.length() > LIMIT) {
                    break;
                }
                if (similarFrequencies(first, second) && withinLimit(a, b, previous, current)) {
                    String firstPath = first.path();
                    String secondPath = second.path();
                    copies.computeIfAbsent(firstPath, path -> new TreeSet<>()).add(secondPath);
                    copies.computeIfAbsent(secondPath, path -> new TreeSet<>()).add(firstPath);
                }
            }
        }

        StringBuilder result = new StringBuilder();
        copies.forEach((path, matches) -> {
            result.append(path).append('\n');
            matches.forEach(match -> result.append(match).append('\n'));
        });
        System.out.print(result);
    }

    private static boolean similarFrequencies(Candidate first, Candidate second) {
        int difference = 0;
        for (int i = 0; i < first.frequencies().length; i++) {
            difference += Math.abs(first.frequencies()[i] - second.frequencies()[i]);
            if (difference > 2 * LIMIT) {
                return false;
            }
        }
        return true;
    }

    private static boolean withinLimit(String a, String b, int[] previous, int[] current) {
        if (a.equals(b)) {
            return true;
        }
        int start = 0;
        int endA = a.length();
        int endB = b.length();
        while (start < endA && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        while (endA > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        int lengthA = endA - start;
        int lengthB = endB - start;
        int center = LIMIT + 1;
        for (int j = 0; j <= Math.min(lengthB, LIMIT); j++) {
            previous[center + j] = j;
        }

        for (int i = 1; i <= lengthA; i++) {
            int left = Math.max(0, i - LIMIT);
            int right = Math.min(lengthB, i + LIMIT);
            int minimum = TOO_FAR;
            for (int j = left; j <= right; j++) {
                int diagonal = center + j - i;
                if (j == 0) {
                    current[diagonal] = i;
                } else {
                    int deletion = j - i < LIMIT ? previous[diagonal + 1] + 1 : TOO_FAR;
                    int insertion = j > left ? current[diagonal - 1] + 1 : TOO_FAR;
                    int replacement = previous[diagonal] + (a.charAt(start + i - 1) == b.charAt(start + j - 1) ? 0 : 1);
                    current[diagonal] = Math.min(replacement, Math.min(deletion, insertion));
                }
                minimum = Math.min(minimum, current[diagonal]);
            }
            if (minimum > LIMIT) {
                return false;
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[center + lengthB - lengthA] <= LIMIT;
    }

    private static Candidate readFile(Path root, Path path) {
        try {
            String text = Files.readString(path);
            if (text.contains("@" + "Test") || text.contains("org.junit." + "Test")) {
                return null;
            }

            text = DIRECTIVE.matcher(text).replaceAll("");
            text = normalizeSpaces(removeComments(text));
            return new Candidate(root.relativize(path).toString(), text);
        } catch (IOException e) {
            return null;
        }
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int index = 0;
        while (index < text.length()) {
            if (text.startsWith("//", index)) {
                index += 2;
                while (index < text.length() && text.charAt(index) != '\n' && text.charAt(index) != '\r') {
                    index++;
                }
            } else if (text.startsWith("/*", index)) {
                int end = text.indexOf("*/", index + 2);
                index = end < 0 ? text.length() : end + 2;
            } else {
                char current = text.charAt(index);
                int end = index + 1;
                if (current == '"' || current == '\'') {
                    String delimiter = text.startsWith("\"\"\"", index)
                            ? "\"\"\"" : String.valueOf(current);
                    end = literalEnd(text, index + delimiter.length(), delimiter);
                }
                result.append(text, index, end);
                index = end;
            }
        }
        return result.toString();
    }

    private static int literalEnd(String text, int index, String delimiter) {
        while (index < text.length()) {
            if (text.startsWith(delimiter, index)) {
                return index + delimiter.length();
            }
            if (text.charAt(index) == '\\' && index + 1 < text.length()) {
                index++;
            }
            index++;
        }
        return index;
    }

    private static String normalizeSpaces(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean pendingSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character < 33) {
                pendingSpace = result.length() > 0;
            } else {
                if (pendingSpace) {
                    result.append(' ');
                    pendingSpace = false;
                }
                result.append(character);
            }
        }
        return result.toString();
    }
}
