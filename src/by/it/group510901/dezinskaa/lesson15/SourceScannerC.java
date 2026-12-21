package by.it.group510901.dezinskaa.lesson15;
//вывод группами файлы почти одинаков после очистк
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


    //Цепочка оптимизаций (по убыванию эффекта):
    // 1. одинаковые файлы не сравниваются вообще.
    // 2. отсекает пары, где dist > K.
    // 4. |len(a)-len(b)| >= K - заведомо не копия.

public class SourceScannerC {

    private static final int K = 10; //порог расс левенштейна
    private static final int Q = 3;

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);
        if (!Files.exists(srcPath)) return;

        // Собираем все .java
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.toString().contains(File.separator + "out" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + "build" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + "target" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + ".git" + File.separator))
                    .collect(Collectors.toList());
        }

        // 1. параллельно читаем + чистим.
        List<FileData> raw = javaFiles.parallelStream()
                .map(p -> processFile(p, srcPath))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 2. дедупликация. файлы с одинаковым очищенным текстом
        Map<String, List<String>> textToPaths = new HashMap<>();
        for (FileData fd : raw) {
            textToPaths.computeIfAbsent(fd.text, k -> new ArrayList<>()).add(fd.path);
        }

        List<String> uniq = new ArrayList<>(textToPaths.keySet());
        int U = uniq.size();

        // 3. препроцессинг. считаем длины и триграммы один раз на уникальный текст,
        //    а не на каждую пару.
        int[] lens = new int[U];
        int[][] tri = new int[U][];
        for (int i = 0; i < U; i++) {
            String t = uniq.get(i);
            lens[i] = t.length();
            tri[i] = computeTrigrams(t);
        }

        // сорт индексы по длине, чтобы включить early break:
        // если len_b - len_a >= K, то dist(a,b) >= K (нижняя оценка через разницу длин).
        Integer[] order = new Integer[U];
        for (int i = 0; i < U; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> lens[i]));

        // 4. поиск копий. список смежности уникальных текстов.
        //    а HashSet под локом убивает масштабирование.
        List<Set<Integer>> adj = new ArrayList<>(U);
        for (int i = 0; i < U; i++) adj.add(new HashSet<>());

        for (int oi = 0; oi < U; oi++) {
            int i = order[oi];
            for (int oj = oi + 1; oj < U; oj++) {
                int j = order[oj];
                // разница длин >= K - заведомо не копия
                if (lens[j] - lens[i] >= K) break;

                //проверк по кусочк
                if (!passesQGram(tri[i], lens[i], tri[j], lens[j])) continue;

                // только для прошедших фильтр - Левенштейн.
                if (levenshteinBanded(uniq.get(i), uniq.get(j), K) < K) {
                    adj.get(i).add(j);
                    adj.get(j).add(i);
                }
            }
        }

        // 5. сборка резов в TreeMap, автоматич лексикограф сорт
        Map<String, TreeSet<String>> result = new TreeMap<>();

        // внутригруп копии, для кажд ф запис в итог слов спис всех точн знач
        for (int u = 0; u < U; u++) {
            List<String> paths = textToPaths.get(uniq.get(u));
            if (paths.size() > 1) {
                for (String p : paths) {
                    TreeSet<String> b = result.computeIfAbsent(p, k -> new TreeSet<>());
                    for (String other : paths) if (!other.equals(p)) b.add(other);
                }
            }
        }

        // межгрупп. добав в итог табл result связи межд похож текст, найден ранее в списке смежн
        for (int u = 0; u < U; u++) {
            if (adj.get(u).isEmpty()) continue;
            List<String> A = textToPaths.get(uniq.get(u));
            for (int v : adj.get(u)) {
                List<String> B = textToPaths.get(uniq.get(v));
                for (String a : A) result.computeIfAbsent(a, k -> new TreeSet<>()).addAll(B);
            }
        }

        // 6. вывод. каждый файл и под ним все пути его коп
        for (Map.Entry<String, TreeSet<String>> e : result.entrySet()) {
            System.out.println(e.getKey());
            for (String p : e.getValue()) System.out.println(p);
        }
    }

   // путь + очищенный текст файла
    static class FileData {
        String path, text;
        FileData(String p, String t) { path = p; text = t; }
    }


    private static FileData processFile(Path p, Path srcPath) { //чит ф и очищает
        try {
            byte[] bytes = Files.readAllBytes(p);

            String text = new String(bytes, StandardCharsets.UTF_8);
            if (text.contains("@Test") || text.contains("org.junit.Test")) return null;

            text = removePackageAndImports(text);
            text = removeComments(text);
            text = replaceWhitespace(text).trim(); // <33 - пробел, потом trim

            return new FileData(srcPath.relativize(p).toString(), text);
        } catch (Exception e) {
            return null;
        }
    }


    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            boolean atStart = (i == 0) || text.charAt(i - 1) == '\n';
            if (atStart) {
                int le = text.indexOf('\n', i);
                if (le == -1) le = n;
                if (startsWithTrimmed(text, i, le, "package ") ||
                        startsWithTrimmed(text, i, le, "import ")) {
                    i = (le < n) ? le + 1 : n;
                    continue;
                }
            }
            sb.append(text.charAt(i));
            i++;
        }
        return sb.toString();
    }

    //провер с чего начин строчка, без выде памяти
    private static boolean startsWithTrimmed(String s, int from, int to, String prefix) {
        int i = from;
        while (i < to && s.charAt(i) <= 32) i++;
        int need = prefix.length();
        if (to - i < need) return false;
        for (int k = 0; k < need; k++) {
            if (s.charAt(i + k) != prefix.charAt(k)) return false;
        }
        return true;
    }

    // вырез комменты
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        boolean inStr = false, inChr = false, esc = false;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (esc) { sb.append(c); esc = false; continue; }
            if (c == '\\' && (inStr || inChr)) { sb.append(c); esc = true; continue; }
            if (c == '"' && !inChr) { inStr = !inStr; sb.append(c); continue; }
            if (c == '\'' && !inStr) { inChr = !inChr; sb.append(c); continue; }
            if (!inStr && !inChr) {
                // /* ... */
                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                    i++; // пропускаем '/'
                    continue;
                }
                // // ...
                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                    i += 2;
                    while (i < n && text.charAt(i) != '\n') i++;
                    if (i < n) sb.append('\n'); // сохраняем перенос
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    //замент на обычн пробелы
    private static String replaceWhitespace(String text) {
        char[] a = text.toCharArray();
        for (int i = 0; i < a.length; i++) if (a[i] < 33) a[i] = ' ';
        return new String(a);
    }
    //нарез на 3 симв, превращ в числа и возрац отсорт масс
    private static int[] computeTrigrams(String s) {
        int n = s.length();
        if (n < Q) return new int[0];
        int[] h = new int[n - Q + 1];
        for (int i = 0; i + Q <= n; i++) {
            h[i] = (s.charAt(i) << 16) | (s.charAt(i + 1) << 8) | s.charAt(i + 2);
        }
        Arrays.sort(h);
        return h;
    }

    //быстр филтр по триграммам , могут ли иметь меньше К отличий
    private static boolean passesQGram(int[] a, int lenA, int[] b, int lenB) {
        int maxLen = Math.max(lenA, lenB);
        int required = maxLen - Q * (K + 1) + 1;
        if (required <= 0) return true; // слишком короткие - фильтр не применим
        if (a.length < required || b.length < required) return false;

        int common = 0, i = 0, j = 0;
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) { common++; i++; j++; }
            else if (a[i] < b[j]) i++;
            else j++;
            int remaining = Math.min(a.length - i, b.length - j);
            if (common + remaining < required) return false;
        }
        return common >= required;
    }

    // вычисляет расст левенш между строк, прерыв расчет как только >= к
    private static int levenshteinBanded(String a, String b, int k) {
        int n = a.length(), m = b.length();
        if (Math.abs(n - m) >= k) return k; // нижняя оценка через разницу длин
        // Делаем b короткой - массивы DP по min(n,m)
        if (m > n) { String t = a; a = b; b = t; int x = n; n = m; m = x; }

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        // Вне полосы - k
        for (int j = 0; j <= m; j++) prev[j] = (j <= k) ? j : k;

        for (int i = 1; i <= n; i++) {
            int jStart = Math.max(1, i - k);
            int jEnd = Math.min(m, i + k);

            curr[0] = (i <= k) ? i : k;
            for (int j = 1; j < jStart; j++) curr[j] = k;
            for (int j = jEnd + 1; j <= m; j++) curr[j] = k;

            int minRow = k;
            for (int j = jStart; j <= jEnd; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
                if (v > k) v = k; // не интересует точное значение выше порога
                curr[j] = v;
                if (v < minRow) minRow = v;
            }
            if (minRow >= k) return k; // ранний выход
            int[] t = prev; prev = curr; curr = t;
        }
        return prev[m];
    }
}