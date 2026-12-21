package by.it.group510902.nebyshynets.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.*;
import java.util.*;

public class SourceScannerC {

    private static final int LIMIT = 9;

    private record Source(String path, String text) {}

    public static void main(String[] args) throws IOException {
        List<Source> files = new ArrayList<>();

        for (var file : readFiles(true).entrySet()) {
            String text = file.getValue()
                    .replaceAll("[\\x00-\\x20]+", " ")
                    .trim();

            files.add(new Source(file.getKey(), text));
        }

        files.sort(Comparator.comparingInt(file -> file.text().length()));

        Map<String, List<String>> copies = new TreeMap<>();

        for (int i = 0; i < files.size(); i++) {
            Source a = files.get(i);

            for (int j = i + 1; j < files.size(); j++) {
                Source b = files.get(j);

                if (b.text().length() - a.text().length() > LIMIT) {
                    break;
                }

                if (areCopies(a.text(), b.text())) {
                    copies.computeIfAbsent(a.path(), k -> new ArrayList<>())
                            .add(b.path());
                    copies.computeIfAbsent(b.path(), k -> new ArrayList<>())
                            .add(a.path());
                }
            }
        }

        for (var entry : copies.entrySet()) {
            System.out.println(entry.getKey());

            List<String> matches = entry.getValue();
            Collections.sort(matches);

            for (String path : matches) {
                System.out.println("  " + path);
            }
        }
    }

    private static boolean areCopies(String a, String b) {
        // Одинаковые начало и конец не требуют правок.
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

        int n = endA - start;
        int m = endB - start;

        if (n == 0) {
            return m <= LIMIT;
        }

        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];

        for (int j = 0; j <= Math.min(m, LIMIT + 1); j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= n; i++) {
            int left = Math.max(1, i - LIMIT);
            int right = Math.min(m, i + LIMIT);

            current[left - 1] = left == 1 ? i : LIMIT + 1;
            int best = current[left - 1];

            for (int j = left; j <= right; j++) {
                char x = a.charAt(start + i - 1);
                char y = b.charAt(start + j - 1);

                int delete = previous[j] + 1;   // сверху
                int insert = current[j - 1] + 1;   // слева
                int replace = previous[j - 1] + (x == y ? 0 : 1);  // по диагонали

                current[j] = Math.min(replace, Math.min(delete, insert));
                best = Math.min(best, current[j]);
            }

            if (best > LIMIT) {
                return false;
            }

            if (right < m) {
                current[right + 1] = LIMIT + 1;
            }

            int[] temp = previous;
            previous = current;
            current = temp;
        }

        return previous[m] <= LIMIT;
    }


    private static Map<String, String> readFiles(boolean removeComments)
            throws IOException {

        Path root = Path.of(System.getProperty("user.dir"), "src");
        Map<String, String> files = new HashMap<>();

        try (var paths = Files.walk(root)) {
            var javaFiles = paths
                    .filter(path -> path.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .iterator();

            while (javaFiles.hasNext()) {
                Path path = javaFiles.next();
                String text;

                try {
                    text = Files.readString(path);
                } catch (MalformedInputException e) {
                    continue;
                }

                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    continue;
                }

                String name = root.relativize(path).toString();
                files.put(name, clean(text, removeComments));
            }
        }

        return files;
    }

    private static String clean(String text, boolean removeComments) {
        StringBuilder result = new StringBuilder();
        boolean inDeclaration = false;
        int i = 0;

        while (i < text.length()) {
            int start = i;
            char c = text.charAt(i++);

            if (text.startsWith("//", start)) {
                while (i < text.length()
                        && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;
                }
                if (removeComments) {
                    continue;
                }

            } else if (text.startsWith("/*", start)) {
                int end = text.indexOf("*/", start + 2);
                i = end == -1 ? text.length() : end + 2;

                if (removeComments) {
                    continue;
                }

            } else if (c == '"' || c == '\'') {
                // Пропускаем литерал целиком. Внутри него // и /* являются текстом.
                String quote = text.startsWith("\"\"\"", start)
                        ? "\"\"\"" : String.valueOf(c);

                i = start + quote.length();
                while (i < text.length()) {
                    if (text.charAt(i) == '\\') {
                        i = Math.min(i + 2, text.length());
                    } else if (text.startsWith(quote, i)) {
                        i += quote.length();
                        break;
                    } else {
                        i++;
                    }
                }

            } else if (Character.isJavaIdentifierStart(c)) {
                while (i < text.length()
                        && Character.isJavaIdentifierPart(text.charAt(i))) {
                    i++;
                }

                String word = text.substring(start, i);
                if (word.equals("package") || word.equals("import")) {
                    inDeclaration = true;
                }

            } else if (inDeclaration && c == ';') {
                inDeclaration = false;

                // Если объявление занимало целую строку, убираем и её перевод.
                int end = i;
                while (end < text.length()
                        && (text.charAt(end) == ' ' || text.charAt(end) == '\t')) {
                    end++;
                }

                if (end < text.length()
                        && (text.charAt(end) == '\r' || text.charAt(end) == '\n')) {
                    int lineStart = result.length();
                    while (lineStart > 0
                            && (result.charAt(lineStart - 1) == ' '
                            || result.charAt(lineStart - 1) == '\t')) {
                        lineStart--;
                    }

                    if (lineStart == 0 || result.charAt(lineStart - 1) == '\n'
                            || result.charAt(lineStart - 1) == '\r') {
                        result.setLength(lineStart);
                        i = end + (text.startsWith("\r\n", end) ? 2 : 1);
                    }
                }
                continue;
            }

            if (!inDeclaration) {
                result.append(text, start, i);
            }
        }

        return result.toString();
    }

}
