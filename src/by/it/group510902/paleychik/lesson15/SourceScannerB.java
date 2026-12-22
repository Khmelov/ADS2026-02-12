package by.it.group510902.paleychik.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    private static class FileData {
        final int byteSize;
        final String relativePath;

        FileData(int byteSize, String relativePath) {
            this.byteSize = byteSize;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        List<FileData> results = new ArrayList<>();

        try {
            Files.walkFileTree(srcPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path p, BasicFileAttributes attrs) {
                    if (p.toString().endsWith(".java")) {
                        try {
                            String content = Files.readString(p);
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return FileVisitResult.CONTINUE;
                            }

                            String processed = processContent(content);
                            int size = processed.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(p).toString();
                            results.add(new FileData(size, relPath));
                        } catch (MalformedInputException ignored) {
                        } catch (IOException ignored) {
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingInt((FileData f) -> f.byteSize)
                .thenComparing(f -> f.relativePath));

        StringBuilder out = new StringBuilder(results.size() * 48);
        for (FileData data : results) {
            out.append(data.byteSize).append(' ').append(data.relativePath).append('\n');
        }
        System.out.print(out);
    }

    private static String processContent(String text) {
        String noComments = removeComments(text);

        int len = noComments.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && noComments.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < len && noComments.charAt(i) == '\n') {
                i++;
            }

            int firstNonSpace = lineStart;
            while (firstNonSpace < lineEnd && noComments.charAt(firstNonSpace) <= ' ') {
                firstNonSpace++;
            }

            if (firstNonSpace == lineEnd) {
                continue;
            }

            boolean isPackage = noComments.startsWith("package ", firstNonSpace)
                    || noComments.startsWith("package\t", firstNonSpace);
            boolean isImport = noComments.startsWith("import ", firstNonSpace)
                    || noComments.startsWith("import\t", firstNonSpace);

            if (!isPackage && !isImport) {
                sb.append(noComments, lineStart, i);
            }
        }

        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }

    private static String removeComments(String text) {
        int len = text.length();
        StringBuilder out = new StringBuilder(len);

        final int NORMAL = 0;
        final int LINE_COMMENT = 1;
        final int BLOCK_COMMENT = 2;
        final int STRING_LITERAL = 3;
        final int CHAR_LITERAL = 4;

        int state = NORMAL;
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case NORMAL:
                    if (c == '/' && next == '/') {
                        state = LINE_COMMENT;
                        i += 2;
                    } else if (c == '/' && next == '*') {
                        state = BLOCK_COMMENT;
                        i += 2;
                    } else if (c == '"') {
                        state = STRING_LITERAL;
                        out.append(c);
                        i++;
                    } else if (c == '\'') {
                        state = CHAR_LITERAL;
                        out.append(c);
                        i++;
                    } else {
                        out.append(c);
                        i++;
                    }
                    break;

                case LINE_COMMENT:
                    if (c == '\n') {
                        state = NORMAL;
                        out.append(c);
                    }
                    i++;
                    break;

                case BLOCK_COMMENT:
                    if (c == '*' && next == '/') {
                        state = NORMAL;
                        i += 2;
                    } else {
                        i++;
                    }
                    break;

                case STRING_LITERAL:
                    out.append(c);
                    if (c == '\\' && i + 1 < len) {
                        out.append(next);
                        i += 2;
                    } else if (c == '"') {
                        state = NORMAL;
                        i++;
                    } else {
                        i++;
                    }
                    break;

                case CHAR_LITERAL:
                    out.append(c);
                    if (c == '\\' && i + 1 < len) {
                        out.append(next);
                        i += 2;
                    } else if (c == '\'') {
                        state = NORMAL;
                        i++;
                    } else {
                        i++;
                    }
                    break;
            }
        }
        return out.toString();
    }
}