package by.it.group551002.kurzhalov.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {
    private static final String TEST_ANNOTATION = "@Test";
    private static final String JUNIT_TEST = "org.junit.Test";

    private record FileInfo(int size, String path) {
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> javaFiles;

        try (var walk = Files.walk(root)) {
            javaFiles = walk.filter(path -> path.toString().endsWith(".java")).toList();
        } catch (IOException ignored) {
            return;
        }

        List<FileInfo> files = new ArrayList<>(javaFiles.parallelStream()
                .map(path -> process(path, root))
                .filter(info -> info != null)
                .toList());

        files.sort(Comparator.comparingInt(FileInfo::size)
                .thenComparing(FileInfo::path));

        StringBuilder output = new StringBuilder();
        for (FileInfo file : files) {
            output.append(file.size())
                    .append(' ')
                    .append(file.path())
                    .append(System.lineSeparator());
        }
        System.out.print(output);
    }

    private static FileInfo process(Path file, Path root) {
        try {
            String source = Files.readString(file, StandardCharsets.UTF_8);
            if (source.contains(TEST_ANNOTATION) || source.contains(JUNIT_TEST)) {
                return null;
            }

            StringBuilder withoutDeclarations = new StringBuilder(source.length());
            int lineStart = 0;
            while (lineStart < source.length()) {
                int lineEnd = source.indexOf('\n', lineStart);
                if (lineEnd < 0) {
                    lineEnd = source.length();
                }

                int contentEnd = lineEnd;
                if (contentEnd > lineStart && source.charAt(contentEnd - 1) == '\r') {
                    contentEnd--;
                }

                if (!isPackageOrImport(source, lineStart, contentEnd)) {
                    withoutDeclarations.append(source, lineStart, contentEnd);
                    withoutDeclarations.append('\n');
                }
                lineStart = lineEnd + 1;
            }

            int from = 0;
            int to = withoutDeclarations.length();
            while (from < to && withoutDeclarations.charAt(from) < 33) {
                from++;
            }
            while (to > from && withoutDeclarations.charAt(to - 1) < 33) {
                to--;
            }

            return new FileInfo(utf8Length(withoutDeclarations, from, to),
                    root.relativize(file).toString());
        } catch (IOException | RuntimeException ignored) {
            // Malformed UTF-8 and unreadable files do not participate in the result.
            return null;
        }
    }

    private static boolean isPackageOrImport(String source, int from, int to) {
        int index = from;
        while (index < to && Character.isWhitespace(source.charAt(index))) {
            index++;
        }
        return startsWithWord(source, index, to, "package")
                || startsWithWord(source, index, to, "import");
    }

    private static boolean startsWithWord(String source, int from, int to, String word) {
        int end = from + word.length();
        return end <= to
                && source.regionMatches(from, word, 0, word.length())
                && (end == to || Character.isWhitespace(source.charAt(end)));
    }

    private static int utf8Length(CharSequence text, int from, int to) {
        int length = 0;
        for (int index = from; index < to; index++) {
            char c = text.charAt(index);
            if (c < 0x80) {
                length++;
            } else if (c < 0x800) {
                length += 2;
            } else if (Character.isHighSurrogate(c)
                    && index + 1 < to
                    && Character.isLowSurrogate(text.charAt(index + 1))) {
                length += 4;
                index++;
            } else {
                length += 3;
            }
        }
        return length;
    }
}
