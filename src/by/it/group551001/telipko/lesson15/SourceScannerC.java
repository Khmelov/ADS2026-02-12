package by.it.group551001.telipko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.IntStream;
import java.util.stream.Stream;


public class SourceScannerC {

    private static final int MAX_EDITS = 9;
    private static final Charset FALLBACK = Charset.forName("windows-1251");

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();
        }

        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (Path file : files) {
            String text = read(file);
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;
            text = removePackageAndImports(text);
            text = removeComments(text);
            text = collapseLowChars(text);
            text = text.trim();
            paths.add(root.relativize(file).toString());
            texts.add(text);
        }

        int n = texts.size();
        Integer[] boxed = new Integer[n];
        for (int i = 0; i < n; i++) boxed[i] = i;
        Arrays.sort(boxed, (x, y) -> Integer.compare(texts.get(x).length(), texts.get(y).length()));
        int[] order = Arrays.stream(boxed).mapToInt(Integer::intValue).toArray();
        String[] t = new String[n];
        for (int i = 0; i < n; i++) t[i] = texts.get(order[i]);

        ConcurrentLinkedQueue<int[]> pairs = new ConcurrentLinkedQueue<>();
        IntStream.range(0, n).parallel().forEach(i -> {
            for (int j = i + 1; j < n; j++) {
                if (t[j].length() - t[i].length() > MAX_EDITS) break;
                if (t[i].equals(t[j]) || levenshtein(t[i], t[j], MAX_EDITS) <= MAX_EDITS) {
                    pairs.add(new int[]{order[i], order[j]});
                }
            }
        });

        Map<String, Set<String>> copies = new TreeMap<>();
        for (int[] p : pairs) {
            String a = paths.get(p[0]), b = paths.get(p[1]);
            copies.computeIfAbsent(a, k -> new TreeSet<>()).add(b);
            copies.computeIfAbsent(b, k -> new TreeSet<>()).add(a);
        }

        for (Map.Entry<String, Set<String>> e : copies.entrySet()) {
            System.out.println(e.getKey());
            for (String c : e.getValue()) System.out.println("    " + c);
        }
    }


    static int levenshtein(String a, String b, int max) {
        if (a.length() > b.length()) {
            String tmp = a;
            a = b;
            b = tmp;
        }
        int n = a.length(), m = b.length();
        if (m - n > max) return max + 1;
        final int BIG = max + 1;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = Math.min(j, BIG);

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - max);
            int to = Math.min(m, i + max);
            cur[from - 1] = (from == 1) ? Math.min(i, BIG) : BIG;
            int rowMin = cur[from - 1];
            char ca = a.charAt(i - 1);
            for (int j = from; j <= to; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(prev[j - 1] + cost, Math.min(prev[j], cur[j - 1]) + 1);
                if (v > BIG) v = BIG;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (to < m) cur[to + 1] = BIG;
            if (rowMin > max) return BIG;
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return Math.min(prev[m], BIG);
    }


    static String read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            try {
                return FALLBACK.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPLACE)
                        .onUnmappableCharacter(CodingErrorAction.REPLACE)
                        .decode(ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException ex) {
                return "";
            }
        }
    }

    static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int start = 0;
        while (start < n) {
            int end = text.indexOf('\n', start);
            int next = (end < 0) ? n : end + 1;
            int i = start;
            while (i < next && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) i++;
            if (!startsWithWord(text, i, next, "package")
                    && !startsWithWord(text, i, next, "import")) {
                sb.append(text, start, next);
            }
            start = next;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String s, int from, int limit, String word) {
        int after = from + word.length();
        return after < limit
                && s.regionMatches(from, word, 0, word.length())
                && Character.isWhitespace(s.charAt(after));
    }


    static String removeComments(String s) {
        final int CODE = 0, LINE = 1, BLOCK = 2, STR = 3, CHR = 4, TEXT = 5;
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length();
        int state = CODE;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';
            switch (state) {
                case CODE -> {
                    if (c == '/' && next == '/') {
                        state = LINE;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = BLOCK;
                        i++;
                    } else if (c == '"' && next == '"' && i + 2 < n && s.charAt(i + 2) == '"') {
                        sb.append("\"\"\"");
                        i += 2;
                        state = TEXT;
                    } else if (c == '"') {
                        sb.append(c);
                        state = STR;
                    } else if (c == '\'') {
                        sb.append(c);
                        state = CHR;
                    } else sb.append(c);
                }
                case LINE -> {
                    if (c == '\n') {
                        sb.append(c);
                        state = CODE;
                    }
                }
                case BLOCK -> {
                    if (c == '*' && next == '/') {
                        state = CODE;
                        i++;
                    }
                }
                case STR, CHR -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i++;
                    } else if ((state == STR && c == '"') || (state == CHR && c == '\'') || c == '\n') {
                        state = CODE;
                    }
                }
                case TEXT -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i++;
                    } else if (c == '"' && next == '"' && i + 2 < n && s.charAt(i + 2) == '"') {
                        sb.append("\"\"");
                        i += 2;
                        state = CODE;
                    }
                }
            }
        }
        return sb.toString();
    }


    static String collapseLowChars(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean inSpace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                if (!inSpace) {
                    sb.append(' ');
                    inSpace = true;
                }
            } else {
                sb.append(c);
                inSpace = false;
            }
        }
        return sb.toString();
    }
}
