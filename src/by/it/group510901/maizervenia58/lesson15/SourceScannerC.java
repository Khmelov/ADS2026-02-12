package by.it.group510901.maizervenia58.lesson15;

import java.io.File;
import java.nio.charset.MalformedInputException;
import java.nio.file.*;
import java.util.*;

public class SourceScannerC {

    static String read(Path p) throws Exception {
        try {
            return Files.readString(p);
        } catch (MalformedInputException e) {
            return new String(Files.readAllBytes(p), "windows-1251");
        }
    }

    // удаление комментариев за один проход (строки "..." и '...' не трогаем)
    static String removeComments(String s) {
        StringBuilder sb = new StringBuilder();
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                i += 2;
            } else if (c == '"' || c == '\'') {
                sb.append(c);
                i++;
                while (i < n && s.charAt(i) != c) {
                    if (s.charAt(i) == '\\') { sb.append(s.charAt(i)); i++; }
                    if (i < n) { sb.append(s.charAt(i)); i++; }
                }
                if (i < n) { sb.append(c); i++; }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // расстояние Левенштейна, но считаем только клетки около диагонали (|i - j| < 10):
    // нам важно лишь, меньше ли правок чем 10, поэтому дальние клетки не нужны.
    // Так вместо n*m клеток считаем примерно n*21.
    static final int K = 10;

    static int lev(char[] a, char[] b) {
        // одинаковое начало и конец не влияют на ответ - отрезаем их
        int s = 0;
        while (s < a.length && s < b.length && a[s] == b[s]) s++;
        int ea = a.length, eb = b.length;
        while (ea > s && eb > s && a[ea - 1] == b[eb - 1]) { ea--; eb--; }
        a = Arrays.copyOfRange(a, s, ea);
        b = Arrays.copyOfRange(b, s, eb);

        int n = a.length, m = b.length;
        if (Math.abs(n - m) >= K) return K;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        Arrays.fill(prev, K);
        Arrays.fill(cur, K);
        for (int j = 0; j <= Math.min(m, K); j++) prev[j] = j;

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - K + 1);
            int hi = Math.min(m, i + K - 1);
            cur[lo - 1] = (lo == 1) ? i : K;
            int min = cur[lo - 1];
            for (int j = lo; j <= hi; j++) {
                int cost = a[i - 1] == b[j - 1] ? 0 : 1;
                int v = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
                if (v > K) v = K;
                cur[j] = v;
                if (v < min) min = v;
            }
            if (hi < m) cur[hi + 1] = K;
            if (min >= K) return K;          // дальше будет только больше
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[m];
    }

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        List<Path> files = new ArrayList<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".java")).forEach(files::add);

        for (Path p : files) {
            String text = read(p);
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;

            // 1. удаляем package и import
            StringBuilder sb = new StringBuilder();
            for (String line : text.split("\n")) {
                String t = line.trim();
                if (t.startsWith("package") || t.startsWith("import")) continue;
                sb.append(line).append("\n");
            }

            // 2. удаляем комментарии
            String s = removeComments(sb.toString());

            // 3. все символы < 33 подряд заменяем одним пробелом
            StringBuilder one = new StringBuilder();
            boolean space = false;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c < 33) {
                    if (!space) one.append(' ');
                    space = true;
                } else {
                    one.append(c);
                    space = false;
                }
            }

            // 4. trim
            paths.add(root.relativize(p).toString());
            texts.add(one.toString().trim());
        }

        int cnt = texts.size();

        // массивы символов - к ним доступ быстрее, чем charAt
        List<char[]> arr = new ArrayList<>();
        for (String t : texts) arr.add(t.toCharArray());

        // сортируем номера файлов по длине текста:
        // сравнивать есть смысл только тексты, у которых длина отличается меньше чем на 10
        Integer[] byLen = new Integer[cnt];
        for (int i = 0; i < cnt; i++) byLen[i] = i;
        Arrays.sort(byLen, (a, b) -> texts.get(a).length() - texts.get(b).length());

        List<List<String>> copies = new ArrayList<>();
        for (int i = 0; i < cnt; i++) copies.add(new ArrayList<>());

        for (int x = 0; x < cnt; x++) {
            int i = byLen[x];
            String a = texts.get(i);
            for (int y = x + 1; y < cnt; y++) {
                int j = byLen[y];
                String b = texts.get(j);
                if (b.length() - a.length() >= K) break;
                if (a.equals(b) || lev(arr.get(i), arr.get(j)) < K) {
                    copies.get(i).add(paths.get(j));
                    copies.get(j).add(paths.get(i));
                }
            }
        }

        // вывод: файлы по пути, копии тоже по пути
        Integer[] byPath = new Integer[cnt];
        for (int i = 0; i < cnt; i++) byPath[i] = i;
        Arrays.sort(byPath, (a, b) -> paths.get(a).compareTo(paths.get(b)));

        StringBuilder out = new StringBuilder();
        for (int i : byPath) {
            if (copies.get(i).isEmpty()) continue;
            Collections.sort(copies.get(i));
            out.append(paths.get(i)).append("\n");
            for (String c : copies.get(i)) out.append(c).append("\n");
        }
        System.out.print(out);
    }
}
