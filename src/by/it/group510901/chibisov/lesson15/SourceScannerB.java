package by.it.group510901.chibisov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class SourceScannerB {

    static final String SRC = System.getProperty("user.dir") + File.separator + "src" + File.separator;

    private record FileInfo(int size, String path) {
        @Override
        public String toString() {
            return size + " " + path;
        }
    }

    public static void main(String[] args) {
        File dir = new File(SRC);
        List<File> files = findFiles(dir);
        List<FileInfo> infos = new ArrayList<>();
        for (File f : files) {
            var processed = processFile(f);
            if (processed != null) {
                infos.add(processed);
            }
        }

        infos.sort(Comparator.comparingInt((FileInfo fi) -> fi.size).thenComparing(fi -> fi.path));

        for (FileInfo fi : infos) {
            System.out.println(fi);
        }
    }

    private static List<File> findFiles(File dir) {
        List<File> result = new ArrayList<>();
        if (dir.exists() && dir.isDirectory()) {
            findFiles(dir, result);
        }
        return result;
    }

    private static void findFiles(File dir, List<File> result) {
        var items = dir.listFiles();
        if (items == null) return;
        for (File item : items) {
            if (item.isDirectory()) {
                findFiles(item, result);
            } else if (item.isFile() && item.getName().endsWith(".java")) {
                result.add(item);
            }
        }
    }

    private static FileInfo processFile(File file) {
        String text;
        try {
            text = Files.readString(file.toPath());
        } catch (IOException e) {
            return null;
        }

        String processed = processText(text);
        if (processed == null) {
            return null;
        }
        int size = processed.getBytes(StandardCharsets.UTF_8).length;

        return new FileInfo(size, file.getPath().substring(SRC.length()));
    }

    private static String processText(String text) {
        int n = text.length();

        StringBuilder sb = new StringBuilder(n);
        StringBuilder wordBuffer = new StringBuilder();

        enum State { COMMON, TEXT_BLOCK, STRING, CHAR, BLOCK_COMMENT, LINE_COMMENT }
        State state = State.COMMON;
        boolean isSkipping = false;

        for (int i = 0; i <= n; i++) {
            if (i == n && state != State.COMMON) break;
            char c = (i == n) ? ' ' : text.charAt(i);
            switch (state) {
                case TEXT_BLOCK -> {
                    if (c == '\\' && i + 1 < n) {
                        appendNormalized(sb, c);
                        appendNormalized(sb, text.charAt(i + 1));
                        i++;
                    } else if (c == '"' && i + 2 < n && text.charAt(i + 1) == '"' && text.charAt(i + 2) == '"') {
                        sb.append("\"\"\"");
                        i += 2;
                        state = State.COMMON;
                    } else {
                        appendNormalized(sb, c);
                    }
                }
                case STRING -> {
                    appendNormalized(sb, c);
                    if (c == '\\' && i + 1 < n) {
                        appendNormalized(sb, text.charAt(i + 1));
                        i++;
                    } else if (c == '"') {
                        state = State.COMMON;
                    }
                }
                case CHAR -> {
                    appendNormalized(sb, c);
                    if (c == '\\' && i + 1 < n) {
                        appendNormalized(sb, text.charAt(i + 1));
                        i++;
                    } else if (c == '\'') {
                        state = State.COMMON;
                    }
                }
                case BLOCK_COMMENT -> {
                    if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                        state = State.COMMON;
                        i++;
                    }
                }
                case LINE_COMMENT -> {
                    if (c == '\n' || c == '\r') {
                        state = State.COMMON;
                        if (!isSkipping) appendNormalized(sb, c);
                    }
                }
                case COMMON -> {
                    if (Character.isLetterOrDigit(c) || c == '.' || c == '@' || c == '_') {
                        wordBuffer.append(c);
                        break;
                    }

                    if (!wordBuffer.isEmpty()) {
                        String word = wordBuffer.toString();
                        wordBuffer.setLength(0);

                        if (word.equals("@Test") || word.equals("org.junit.Test")) {
                            return null;
                        }
                        if (word.equals("import") || word.equals("package")) {
                            isSkipping = true;
                        } else if (!isSkipping) {
                            sb.append(word);
                        }
                    }

                    if (i == n) {
                        break;
                    }

                    switch (c) {
                        case '"' -> {
                            if (i + 2 < n && text.charAt(i + 1) == '"' && text.charAt(i + 2) == '"') {
                                sb.append("\"\"\"");
                                i += 2;
                                state = State.TEXT_BLOCK;
                            } else {
                                sb.append('"');
                                state = State.STRING;
                            }
                        }
                        case '\'' -> {
                            sb.append('\'');
                            state = State.CHAR;
                        }
                        case '/' -> {
                            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';
                            switch (next) {
                                case '/' -> {
                                    state = State.LINE_COMMENT;
                                    i++;
                                }
                                case '*' -> {
                                    state = State.BLOCK_COMMENT;
                                    i++;
                                }
                                default -> appendNormalized(sb, c);
                            }
                        }
                        default -> {
                            if (isSkipping) {
                                if (c == ';') {
                                    isSkipping = false;
                                }
                                break;
                            }
                            appendNormalized(sb, c);
                        }
                    }
                }
            }
        }
        return sb.toString().trim();
    }

    private static void appendNormalized(StringBuilder sb, char c) {
        if (c == '\n') {
            int k = sb.length() - 1;

            if (k >= 0 && sb.charAt(k) == '\r') {
                k--;
            }

            while (k >= 0 && sb.charAt(k) < 33 && sb.charAt(k) != '\n' && sb.charAt(k) != '\r') {
                k--;
            }

            if (k < 0 || sb.charAt(k) == '\n' || sb.charAt(k) == '\r') {
                sb.setLength(k + 1);
                return;
            }
        }
        sb.append(c);
    }

}
