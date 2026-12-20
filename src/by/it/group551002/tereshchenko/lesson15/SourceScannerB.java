package by.it.group551002.tereshchenko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SourceScannerB {

    static class FileInfo {
        int size;
        String path;

        FileInfo(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);
        File rootDir = new File(src);

        List<FileInfo> results = new ArrayList<>();
        scanDirectory(rootDir, root, results);

        results.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        StringBuilder out = new StringBuilder();
        for (FileInfo info : results) {
            out.append(info.size).append(' ').append(info.path).append('\n');
        }
        System.out.print(out);
    }

    private static void scanDirectory(File dir, Path root, List<FileInfo> results) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, root, results);
            } else if (file.getName().endsWith(".java")) {
                processFile(file.toPath(), root, results);
            }
        }
    }

    private static void processFile(Path filePath, Path root, List<FileInfo> results) {
        String text;
        try {
            text = readFile(filePath);
        } catch (IOException e) {
            return;
        }

        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return;
        }

        text = removeComments(text);
        text = removePackageImportsAndEmptyLines(text);
        text = trimControlChars(text);

        int byteSize = text.getBytes(StandardCharsets.UTF_8).length;
        String relativePath = root.relativize(filePath).toString();
        results.add(new FileInfo(byteSize, relativePath));
    }

    private static String readFile(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder result = new StringBuilder(n);
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else if (c == '"') {
                result.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    result.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (ch == '"') {
                        break;
                    }
                }
            } else if (c == '\'') {
                result.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    result.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (ch == '\'') {
                        break;
                    }
                }
            } else {
                result.append(c);
                i++;
            }
        }

        return result.toString();
    }

    private static String removePackageImportsAndEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int start = 0;
        int len = text.length();

        while (start < len) {
            int end = text.indexOf('\n', start);
            if (end == -1) {
                end = len;
            } else {
                end++;
            }

            String line = text.substring(start, end);
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && trimmed.charAt(0) == '\uFEFF') {
                trimmed = trimmed.substring(1).trim();
            }

            boolean isEmpty = trimmed.isEmpty();
            boolean isPackage = trimmed.startsWith("package ") || trimmed.startsWith("package\t");
            boolean isImport = trimmed.startsWith("import ") || trimmed.startsWith("import\t");

            if (!isEmpty && !isPackage && !isImport) {
                result.append(line);
            }

            start = end;
        }

        return result.toString();
    }

    private static String trimControlChars(String text) {
        int left = 0;
        int right = text.length();

        while (left < right && text.charAt(left) < 33) {
            left++;
        }
        while (right > left && text.charAt(right - 1) < 33) {
            right--;
        }

        return text.substring(left, right);
    }
}
