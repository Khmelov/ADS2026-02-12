package by.it.group510901.chibisov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class SourceScannerC {

    static final String SRC = System.getProperty("user.dir") + File.separator + "src" + File.separator;
    static final int DIST_THRESHOLD  = 10;

    private record FileInfo(String text, String path) { }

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

        infos.sort(Comparator.comparingInt(fi -> fi.text().length()));

        Map<String, Set<String>> duplicatesGraph = new TreeMap<>();

        int n = infos.size();
        for (int i = 0; i < n; i++) {
            FileInfo first = infos.get(i);
            for (int j = i + 1; j < n; j++) {
                FileInfo second = infos.get(j);
                if (second.text().length() - first.text().length() >= DIST_THRESHOLD) {
                    break;
                }
                if (areDuplicates(first.text(), second.text())) {
                    if (!duplicatesGraph.containsKey(first.path())) {
                        duplicatesGraph.put(first.path(), new TreeSet<>());
                    }
                    if (!duplicatesGraph.containsKey(second.path())) {
                        duplicatesGraph.put(second.path(), new TreeSet<>());
                    }
                    duplicatesGraph.get(first.path()).add(second.path());
                    duplicatesGraph.get(second.path()).add(first.path());
                }
            }
        }

        for (var entry : duplicatesGraph.entrySet()) {
            System.out.println(entry.getKey());
            for (String copyPath : entry.getValue()) {
                System.out.println("\t" + copyPath);
            }
            System.out.println();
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

        return new FileInfo(processed, file.getPath().substring(SRC.length()));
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
        if (c < 33) {
            if (!sb.isEmpty() && sb.charAt(sb.length() - 1) != ' ') {
                sb.append(' ');
            }
        } else {
            sb.append(c);
        }
    }

    private static boolean areDuplicates(String s1, String s2) {
        if (Math.abs(s1.length() - s2.length()) >= DIST_THRESHOLD) {
            return false;
        }

        if (s1.length() > s2.length()) {
            String temp = s1; s1 = s2; s2 = temp;
        }

        int n = s1.length();
        int m = s2.length();
        int maxDist = DIST_THRESHOLD - 1;

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int j = 0; j <= Math.min(n, maxDist); j++) {
            prev[j] = j;
        }
        if (maxDist + 1 <= n) {
            prev[maxDist + 1] = DIST_THRESHOLD;
        }

        for (int i = 1; i <= m; i++) {
            int from = Math.max(1, i - maxDist);
            int to = Math.min(n, i + maxDist);

            int minInRow;
            if (i <= maxDist) {
                curr[0] = i;
                minInRow = i;
            } else {
                curr[from - 1] = DIST_THRESHOLD;
                minInRow = DIST_THRESHOLD;
            }
            for (int j = from; j <= to; j++) {
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + (s1.charAt(j - 1) == s2.charAt(i - 1) ? 0 : 1);

                int val = Math.min(del, Math.min(ins, sub));
                curr[j] = val;

                if (val < minInRow) { minInRow = val; }
            }

            if (minInRow >= DIST_THRESHOLD) {
                return false;
            }

            if (to + 1 <= n) {
                curr[to + 1] = DIST_THRESHOLD;
            }

            int[] temp = prev; prev = curr; curr = temp;
        }

        return prev[n] < DIST_THRESHOLD;
    }

}
