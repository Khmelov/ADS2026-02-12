package by.it.group551001.biarezina.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        if (!Files.exists(root)) {
            return;
        }

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String content = Files.readString(p, StandardCharsets.UTF_8);

                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String processed = processContent(content);

                            int size = processed.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = root.relativize(p).toString();
                            results.add(new FileInfo(size, relPath));

                        } catch (MalformedInputException ignored) {
                            // Игнорируем файлы с некорректной кодировкой
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        results.sort((a, b) -> {
            int cmp = Integer.compare(a.size, b.size);
            return cmp != 0 ? cmp : a.path.compareTo(b.path);
        });

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.path);
        }
    }

    private static String processContent(String content) {
        String withoutComments = removeComments(content);

        StringBuilder sb = new StringBuilder(withoutComments.length());
        int n = withoutComments.length();
        int i = 0;

        while (i < n) {
            int lineStart = i;
            while (i < n && withoutComments.charAt(i) != '\n' && withoutComments.charAt(i) != '\r') {
                i++;
            }
            int lineEnd = i;

            if (i < n && withoutComments.charAt(i) == '\r') {
                i++;
                if (i < n && withoutComments.charAt(i) == '\n') {
                    i++;
                }
            } else if (i < n && withoutComments.charAt(i) == '\n') {
                i++;
            }

            // Проверяем, не пустая ли строка и не начинается ли с package / import
            int firstNonSpace = lineStart;
            while (firstNonSpace < lineEnd && withoutComments.charAt(firstNonSpace) <= ' ') {
                firstNonSpace++;
            }

            // Пустая строка (или состоящая только из пробельных символов)
            if (firstNonSpace == lineEnd) {
                continue;
            }

            if (startsWithKeyword(withoutComments, firstNonSpace, lineEnd, "package") ||
                    startsWithKeyword(withoutComments, firstNonSpace, lineEnd, "import")) {
                continue;
            }

            sb.append(withoutComments, lineStart, i);
        }

        return trimLowChars(sb.toString());
    }

    private static boolean startsWithKeyword(String text, int start, int end, String keyword) {
        int kwLen = keyword.length();
        if (end - start < kwLen) {
            return false;
        }
        if (!text.regionMatches(start, keyword, 0, kwLen)) {
            return false;
        }
        return end - start == kwLen || text.charAt(start + kwLen) <= ' ' || text.charAt(start + kwLen) == ';';
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n' || c == '\r') {
                    inLineComment = false;
                    sb.append(c);
                }
                i++;
            } else if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else if (c == '"') {
                    inString = false;
                    i++;
                } else {
                    i++;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else if (c == '\'') {
                    inChar = false;
                    i++;
                } else {
                    i++;
                }
            } else {
                if (c == '/' && i + 1 < n) {
                    char next = text.charAt(i + 1);
                    if (next == '/') {
                        inLineComment = true;
                        i += 2;
                    } else if (next == '*') {
                        inBlockComment = true;
                        i += 2;
                    } else {
                        sb.append(c);
                        i++;
                    }
                } else if (c == '"') {
                    inString = true;
                    sb.append(c);
                    i++;
                } else if (c == '\'') {
                    inChar = true;
                    sb.append(c);
                    i++;
                } else {
                    sb.append(c);
                    i++;
                }
            }
        }
        return sb.toString();
    }

    private static String trimLowChars(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) {
            start++;
        }
        while (end > start && s.charAt(end - 1) < 33) {
            end--;
        }
        return s.substring(start, end);
    }

    private static class FileInfo {
        final int size;
        final String path;

        FileInfo(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }
}