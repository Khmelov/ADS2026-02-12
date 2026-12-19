package by.it.group510901.blyshko.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class SourceScannerSupport {
    record Source(String path, String text) { }
    private record SizedSource(String path, int size) { }

    private SourceScannerSupport() { }

    static List<Source> readSources(boolean removeComments, boolean singleLine) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Source> sources = new ArrayList<>();
        try (var paths = Files.walk(root)) {
            var iterator = paths.filter(p -> Files.isRegularFile(p)
                    && p.toString().endsWith(".java")).iterator();
            while (iterator.hasNext()) {
                Path path = iterator.next();
                try {
                    String text = Files.readString(path, StandardCharsets.UTF_8);
                    if (text.contains("@Test") || text.contains("org.junit.Test")) continue;
                    text = clean(text, removeComments);
                    text = singleLine ? normalize(text) : trim(text);
                    if (removeComments && !singleLine) text = removeEmptyLines(text);
                    sources.add(new Source(root.relativize(path).toString(), text));
                } catch (IOException ignored) {
                    // В том числе MalformedInputException: пропускаем нечитаемый файл.
                }
            }
        }
        return sources;
    }

    static void printSizes(boolean removeComments) throws IOException {
        List<SizedSource> sizes = new ArrayList<>();
        for (Source source : readSources(removeComments, false)) {
            sizes.add(new SizedSource(source.path(),
                    source.text().getBytes(StandardCharsets.UTF_8).length));
        }
        sizes.sort(Comparator.comparingInt(SizedSource::size).thenComparing(SizedSource::path));
        StringBuilder output = new StringBuilder();
        for (SizedSource source : sizes) {
            output.append(source.size()).append(' ').append(source.path()).append('\n');
        }
        System.out.print(output);
    }

    // Один проход: комментарии и литералы разбираются отдельно от ключевых слов.
    static String clean(String text, boolean removeComments) {
        StringBuilder result = new StringBuilder(text.length());
        boolean declaration = false;
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < text.length()
                    && (text.charAt(i + 1) == '/' || text.charAt(i + 1) == '*')) {
                int start = i;
                boolean line = text.charAt(i + 1) == '/';
                i += 2;
                if (line) {
                    while (i < text.length() && text.charAt(i) != '\n' && text.charAt(i) != '\r') i++;
                } else {
                    while (i + 1 < text.length()
                            && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                    i = Math.min(text.length(), i + 2);
                }
                if (!declaration) {
                    if (!removeComments) result.append(text, start, i);
                }
            } else if (c == '"' || c == '\'') {
                int start = i++;
                boolean block = c == '"' && text.startsWith("\"\"", i);
                if (block) i += 2;
                while (i < text.length()) {
                    if (text.charAt(i) == '\\') {
                        i = Math.min(text.length(), i + 2);
                    } else if (block && text.startsWith("\"\"\"", i)) {
                        i += 3;
                        break;
                    } else if (!block && text.charAt(i) == c) {
                        i++;
                        break;
                    } else i++;
                }
                if (!declaration) result.append(text, start, i);
            } else if (Character.isJavaIdentifierStart(c)) {
                int start = i++;
                while (i < text.length() && Character.isJavaIdentifierPart(text.charAt(i))) i++;
                String token = text.substring(start, i);
                if (token.equals("package") || token.equals("import")) {
                    declaration = true;
                    // Убираем отступ перед удаляемой строкой, но не предыдущий код.
                    while (!result.isEmpty()) {
                        char last = result.charAt(result.length() - 1);
                        if (last == '\n' || last == '\r' || last > 32) break;
                        result.setLength(result.length() - 1);
                    }
                } else if (!declaration) result.append(text, start, i);
            } else if (declaration && c == ';') {
                declaration = false;
                i++;
                while (i < text.length() && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) i++;
                if (i < text.length() && text.charAt(i) == '\r') i++;
                if (i < text.length() && text.charAt(i) == '\n') i++;
            } else {
                if (!declaration) result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    static String trim(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }

    private static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            int end = start;
            boolean empty = true;
            while (end < text.length() && text.charAt(end) != '\n' && text.charAt(end) != '\r') {
                if (text.charAt(end) > 32) empty = false;
                end++;
            }
            int next = end;
            if (next < text.length() && text.charAt(next) == '\r') next++;
            if (next < text.length() && text.charAt(next) == '\n') next++;
            if (!empty) result.append(text, start, next);
            start = next;
        }
        return trim(result.toString());
    }

    private static String normalize(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) space = !result.isEmpty();
            else {
                if (space) result.append(' ');
                result.append(c);
                space = false;
            }
        }
        return result.toString();
    }
}
