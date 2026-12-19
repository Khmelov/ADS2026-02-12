package by.it.group510902.omelkovich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int LIMIT = 10;   // копия, если правок меньше 10

    private static String readIgnoringErrors(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (c == '"' || c == '\'') {
                char quote = c;
                sb.append(c);
                i++;
                while (i < n) {
                    char d = text.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (d == quote) {
                        break;
                    }
                }
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                i = Math.min(n, i + 2);
                sb.append(' ');   // комментарий разделяет
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int end = text.indexOf('\n', i);
            end = (end == -1) ? n : end + 1;
            int p = i;
            while (p < end && text.charAt(p) < 33) p++;
            if (!(text.startsWith("package ", p) || text.startsWith("import ", p))) {
                sb.append(text, i, end);
            }
            i = end;
        }
        return sb.toString();
    }

    private static String collapse(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space) sb.append(' ');
                space = false;
                sb.append(c);
            }
        }
        return sb.toString();   // ведущие и хвостовые пробелы не добавляются, trim уже выполнен
    }


    private static boolean isCopy(String a, String b) {
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) >= LIMIT) return false;
        if (n > m) {                       // a - более короткая строка
            String t = a; a = b; b = t;
            int tn = n; n = m; m = tn;
        }
        final int INF = LIMIT + 1;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j <= LIMIT ? j : INF;
        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - LIMIT + 1);
            int to = Math.min(m, i + LIMIT - 1);
            if (from > to) return false;
            // границы полосы заполняем значением INF
            cur[from - 1] = (from == 1) ? i : INF;
            if (from == 1 && i >= INF) cur[0] = INF;
            int rowMin = cur[from - 1];
            char ca = a.charAt(i - 1);
            for (int j = from; j <= to; j++) {
                int cost = ca == b.charAt(j - 1) ? 0 : 1;
                int v = prev[j - 1] + cost;
                int up = (j <= i + LIMIT - 2) ? prev[j] + 1 : INF;   // prev[j] вне полосы прошлой строки
                int left = cur[j - 1] + 1;
                if (up < v) v = up;
                if (left < v) v = left;
                if (v > INF) v = INF;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (to < m) cur[to + 1] = INF;
            if (rowMin >= LIMIT) return false;   // дальше расстояние только растёт
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m] < LIMIT;
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(files::add);
        }

        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (Path file : files) {
            String text;
            try {
                text = readIgnoringErrors(file);
            } catch (IOException e) {
                continue;
            }
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;
            text = collapse(removePackageAndImports(removeComments(text)));
            paths.add(root.relativize(file).toString());
            texts.add(text);
        }

        int count = paths.size();
        List<List<String>> copies = new ArrayList<>();
        for (int i = 0; i < count; i++) copies.add(new ArrayList<>());

        for (int i = 0; i < count; i++) {
            String a = texts.get(i);
            for (int j = i + 1; j < count; j++) {
                String b = texts.get(j);
                if (Math.abs(a.length() - b.length()) >= LIMIT) continue;   // быстрая отсечка
                if (a.equals(b) || isCopy(a, b)) {
                    copies.get(i).add(paths.get(j));
                    copies.get(j).add(paths.get(i));
                }
            }
        }

        // сортировка файлов по пути
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < count; i++) order.add(i);
        order.sort((x, y) -> paths.get(x).compareTo(paths.get(y)));

        StringBuilder out = new StringBuilder();
        for (int idx : order) {
            List<String> c = copies.get(idx);
            if (c.isEmpty()) continue;
            Collections.sort(c);
            out.append(paths.get(idx)).append('\n');
            for (String s : c) out.append(s).append('\n');
        }
        System.out.print(out);
    }
}
