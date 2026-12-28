package by.it.group551003.molchan.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerC {

    private static final int MAX_EDITS = 9;

    private static class Source {
        final String path;
        final String text;

        Source(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Source> sources = findJavaFiles(root).parallelStream()
                .map(file -> load(root, file))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        sources.sort(Comparator.comparing((Source source) -> source.path));

        Map<String, Integer> groupIds = new HashMap<>();
        List<String> texts = new ArrayList<>();
        List<List<Integer>> files = new ArrayList<>();
        int[] groupOf = new int[sources.size()];
        for (int i = 0; i < sources.size(); i++) {
            String text = sources.get(i).text;
            Integer id = groupIds.get(text);
            if (id == null) {
                id = texts.size();
                groupIds.put(text, id);
                texts.add(text);
                files.add(new ArrayList<>());
            }
            files.get(id).add(i);
            groupOf[i] = id;
        }

        List<List<Integer>> similar = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            similar.add(new ArrayList<>());
        }
        int[][] counts = new int[texts.size()][];
        for (int i = 0; i < texts.size(); i++) {
            counts[i] = countLetters(texts.get(i));
        }
        Integer[] order = new Integer[texts.size()];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparingInt((Integer i) -> texts.get(i).length()));

        for (int a = 0; a < order.length; a++) {
            int i = order[a];
            int b = a + 1;
            while (b < order.length && texts.get(order[b]).length() - texts.get(i).length() <= MAX_EDITS) {
                int j = order[b];
                if (!isTooDifferent(counts[i], counts[j]) && distance(texts.get(i), texts.get(j)) <= MAX_EDITS) {
                    similar.get(i).add(j);
                    similar.get(j).add(i);
                }
                b++;
            }
        }

        StringBuilder output = new StringBuilder();
        for (int file = 0; file < sources.size(); file++) {
            int group = groupOf[file];
            List<Integer> copies = new ArrayList<>();
            for (int other : files.get(group)) {
                if (other != file) {
                    copies.add(other);
                }
            }
            for (int near : similar.get(group)) {
                copies.addAll(files.get(near));
            }
            if (!copies.isEmpty()) {
                Collections.sort(copies);
                output.append(sources.get(file).path).append('\n');
                for (int copy : copies) {
                    output.append('\t').append(sources.get(copy).path).append('\n');
                }
            }
        }
        System.out.print(output);
    }

    private static List<Path> findJavaFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (!attributes.isDirectory() && file.toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exception) {
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private static Source load(Path root, Path file) {
        String text = readText(file);
        if (text == null || text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }
        return new Source(root.relativize(file).toString(), normalize(text));
    }

    private static int[] countLetters(String text) {
        int[] counts = new int[129];
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            counts[c < 128 ? c : 128]++;
        }
        return counts;
    }

    private static boolean isTooDifferent(int[] first, int[] second) {
        int difference = 0;
        for (int i = 0; i < first.length; i++) {
            difference += Math.abs(first[i] - second[i]);
            if (difference > 2 * MAX_EDITS) {
                return true;
            }
        }
        return false;
    }

    private static String readText(Path file) {
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(file);
        } catch (IOException e) {
            return null;
        }
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            text = new String(bytes, Charset.forName("windows-1251"));
        }
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        return text;
    }

    private static String normalize(String text) {
        text = removePackageAndImports(text);
        text = removeComments(text);
        return collapseSpaces(text).trim();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int lineStart = 0;
        while (lineStart < length) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = (lineEnd == -1) ? length : lineEnd + 1;
            if (!isPackageOrImport(text, lineStart, next)) {
                result.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return result.toString();
    }

    private static boolean isPackageOrImport(String text, int from, int to) {
        int i = from;
        while (i < to && text.charAt(i) <= ' ') {
            i++;
        }
        return startsWithWord(text, i, to, "package") || startsWithWord(text, i, to, "import");
    }

    private static boolean startsWithWord(String text, int from, int to, String word) {
        int end = from + word.length();
        return end < to && text.startsWith(word, from) && text.charAt(end) <= ' ';
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '"') {
                int end = endOfString(text, i);
                result.append(text, i, end);
                i = end;
            } else if (c == '\'') {
                int end = endOfChar(text, i);
                result.append(text, i, end);
                i = end;
            } else if (text.startsWith("//", i)) {
                i = endOfLineComment(text, i);
            } else if (text.startsWith("/*", i)) {
                int end = text.indexOf("*/", i + 2);
                i = (end == -1) ? length : end + 2;
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    private static int endOfString(String text, int start) {
        int length = text.length();
        if (text.startsWith("\"\"\"", start)) {
            int i = start + 3;
            while (i < length && !text.startsWith("\"\"\"", i)) {
                if (text.charAt(i) == '\\') {
                    i++;
                }
                i++;
            }
            return Math.min(length, i + 3);
        }
        int i = start + 1;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
            } else if (c == '"') {
                return i + 1;
            } else if (c == '\n' || c == '\r') {
                return i;
            } else {
                i++;
            }
        }
        return length;
    }

    private static int endOfChar(String text, int start) {
        int length = text.length();
        int i = start + 1;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
            } else if (c == '\'') {
                return i + 1;
            } else if (c == '\n' || c == '\r') {
                return i;
            } else {
                i++;
            }
        }
        return length;
    }

    private static int endOfLineComment(String text, int start) {
        int length = text.length();
        int i = start + 2;
        while (i < length && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
            i++;
        }
        return i;
    }

    private static String collapseSpaces(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean isSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!isSpace) {
                    result.append(' ');
                }
                isSpace = true;
            } else {
                result.append(c);
                isSpace = false;
            }
        }
        return result.toString();
    }

    private static int distance(String a, String b) {
        int tooBig = MAX_EDITS + 1;
        int lengthA = a.length();
        int lengthB = b.length();
        if (Math.abs(lengthA - lengthB) > MAX_EDITS) {
            return tooBig;
        }

        int start = 0;
        while (start < lengthA && start < lengthB && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        int endA = lengthA;
        int endB = lengthB;
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        lengthA = endA - start;
        lengthB = endB - start;
        if (lengthA == 0 || lengthB == 0) {
            return Math.max(lengthA, lengthB);
        }

        int[] previous = new int[lengthB + 1];
        int[] current = new int[lengthB + 1];
        for (int j = 0; j <= lengthB; j++) {
            previous[j] = Math.min(j, tooBig);
        }
        for (int i = 1; i <= lengthA; i++) {
            int from = Math.max(1, i - MAX_EDITS);
            int to = Math.min(lengthB, i + MAX_EDITS);
            current[from - 1] = (from == 1) ? Math.min(i, tooBig) : tooBig;
            int rowMin = current[from - 1];
            char letter = a.charAt(start + i - 1);
            for (int j = from; j <= to; j++) {
                int cost = (letter == b.charAt(start + j - 1)) ? 0 : 1;
                int value = Math.min(previous[j - 1] + cost, Math.min(previous[j], current[j - 1]) + 1);
                if (value > tooBig) {
                    value = tooBig;
                }
                current[j] = value;
                if (value < rowMin) {
                    rowMin = value;
                }
            }
            if (to < lengthB) {
                current[to + 1] = tooBig;
            }
            if (rowMin > MAX_EDITS) {
                return tooBig;
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return Math.min(previous[lengthB], tooBig);
    }
}
