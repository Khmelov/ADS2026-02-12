package by.it.group510902.vinnichuk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

//вырезать еще все комментарии и все пустые строки
public class SourceScannerB {

    private static class FileData {
        final long size;
        final String relativePath;

        FileData(long size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<FileData> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> processFile(path, srcPath, results));
        } catch (IOException e) {
            System.err.println("Ошибка обхода каталога: " + e.getMessage());
        }

        results.sort(Comparator.comparingLong((FileData f) -> f.size)
                .thenComparing(f -> f.relativePath));

        for (FileData data : results) {
            System.out.println(data.size + " " + data.relativePath);
        }
    }

    //сначала убираем комментарии, затем package and import
    //потом пустые строки, обрезаем пробелы и переносы
    private static void processFile(Path file, Path root, List<FileData> results) {
        String content = readFileIgnoringErrors(file);
        if (content == null) {
            return;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String withoutComments = removeComments(content);
        String withoutHeaders = removePackageAndImports(withoutComments);
        String withoutEmptyLines = removeEmptyLines(withoutHeaders);
        String trimmed = trimControlChars(withoutEmptyLines);

        long byteSize = trimmed.getBytes(StandardCharsets.UTF_8).length;
        String relativePath = root.relativize(file).toString();

        results.add(new FileData(byteSize, relativePath));
    }

    private static String readFileIgnoringErrors(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    // удалить // или /*, которые не написаны внутри обычных кавычек
    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        boolean inString = false;
        boolean inChar = false;

        while (i < n) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i += 2;
                    continue;
                }
                if (c == '"') {
                    inString = false;
                }
                i++;
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i += 2;
                    continue;
                }
                if (c == '\'') {
                    inChar = false;
                }
                i++;
            } else {
                if (c == '"') {
                    inString = true;
                    sb.append(c);
                    i++;
                } else if (c == '\'') {
                    inChar = true;
                    sb.append(c);
                    i++;
                } else if (c == '/' && next == '/') {
                    i += 2;
                    while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                        i++;
                    }
                } else if (c == '/' && next == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                        i++;
                    }
                    i += 2;
                } else {
                    sb.append(c);
                    i++;
                }
            }
        }
        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            } else {
                lineEnd++;
            }

            int j = i;
            while (j < lineEnd && text.charAt(j) <= ' ' && text.charAt(j) != '\n' && text.charAt(j) != '\r') {
                j++;
            }

            boolean isPackage = text.startsWith("package ", j) || text.startsWith("package\t", j);
            boolean isImport = text.startsWith("import ", j) || text.startsWith("import\t", j);

            if (!isPackage && !isImport) {
                sb.append(text, i, lineEnd);
            }

            i = lineEnd;
        }

        return sb.toString();
    }

    //если строка совсем пустая( только пробелы, переносы и тд)-не идет в итог
    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            } else {
                lineEnd++;
            }

            boolean isEmpty = true;
            for (int j = i; j < lineEnd; j++) {
                if (text.charAt(j) > ' ') {
                    isEmpty = false;
                    break;
                }
            }

            if (!isEmpty) {
                sb.append(text, i, lineEnd);
            }

            i = lineEnd;
        }

        return sb.toString();
    }

    private static String trimControlChars(String text) {
        int start = 0;
        int end = text.length();

        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }

        return text.substring(start, end);
    }
}

