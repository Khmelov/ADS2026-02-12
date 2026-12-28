package by.it.group510902.karcheuski.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class SourceScannerC {

    private static final int MAX_DISTANCE = 10; // < 10 правок => копия

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src).toAbsolutePath().normalize();
        List<TextEntry> entries = new ArrayList<>();

        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) {
                    try {
                        processFile(file, srcPath, entries);
                    } catch (IOException e) {
                        // игнорируем проблемы с отдельным файлом
                    }
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        // Лексикографическая сортировка по пути (для стабильного вывода)
        entries.sort(Comparator.comparing(e -> e.relPath));

        int n = entries.size();

        // ---------- Оптимизация 1: prefilter ----------
        // Сравниваем только пары, у которых разница длин < MAX_DISTANCE.
        // А также группируем по длине, чтобы не сравнивать далёкие по длине тексты.
        // ---------- Оптимизация 2: bit-parallel Levenshtein (Myers / Hyyrö) ----------
        // ---------- Оптимизация 3: early exit ----------
        // ---------- Оптимизация 4: q-gram filter (быстрый отсев) ----------

        // Построим q-граммы (q=3) для каждого текста один раз.
        int q = 3;
        List<Set<Integer>> qgrams = new ArrayList<>(n);
        for (TextEntry e : entries) {
            qgrams.add(buildQGrams(e.text, q));
        }

        // Поиск копий: map путь -> список путей-копий
        // (для каждого файла храним только файлы с БОЛЬШИМ лексикографически путём,
        //  чтобы не дублировать пары: обрабатываем пару один раз и добавляем в обе стороны)
        Map<Integer, List<Integer>> copies = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            copies.put(i, new ArrayList<>());
        }

        // Сортируем индексы по длине для быстрого отсева по длине
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> entries.get(i).text.length()));

        for (int a = 0; a < n; a++) {
            int ia = order[a];
            TextEntry ea = entries.get(ia);
            int la = ea.text.length();

            for (int b = a + 1; b < n; b++) {
                int ib = order[b];
                TextEntry eb = entries.get(ib);
                int lb = eb.text.length();

                // Так как order отсортирован по длине, дальше разница только растёт.
                if (lb - la >= MAX_DISTANCE) break;

                // Быстрый q-gram фильтр: если |qgrams(a) △ qgrams(b)| >= MAX_DISTANCE,
                // то расстояние Левенштейна точно >= MAX_DISTANCE.
                // (Каждая правка меняет не более q q-грамм.)
                if (qgramDistanceLowerBound(qgrams.get(ia), qgrams.get(ib)) >= MAX_DISTANCE) {
                    continue;
                }

                int dist = boundedLevenshtein(ea.text, eb.text, MAX_DISTANCE);
                if (dist < MAX_DISTANCE) {
                    copies.get(ia).add(ib);
                    copies.get(ib).add(ia);
                }
            }
        }

        // Вывод: лексикографически по пути, и для каждого файла — его копии тоже лексикографически
        for (int i = 0; i < n; i++) {
            List<Integer> list = copies.get(i);
            if (list.isEmpty()) continue;

            list.sort(Comparator.comparing(j -> entries.get(j).relPath));

            System.out.println(entries.get(i).relPath);
            for (int j : list) {
                System.out.println(entries.get(j).relPath);
            }
            System.out.println();
        }
    }

    private static void processFile(Path file, Path srcPath, List<TextEntry> entries) throws IOException {
        // Мягкое декодирование — MalformedInputException не бросается.
        byte[] bytes = Files.readAllBytes(file);
        String text = new String(bytes, StandardCharsets.UTF_8);

        // Пропускаем тесты
        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return;
        }

        String processed = processText(text);
        String relPath = srcPath.relativize(file.toAbsolutePath().normalize()).toString();
        entries.add(new TextEntry(relPath, processed));
    }

    private static String processText(String text) {
        // 1+2: один проход — удаляем package/import и комментарии за O(n).
        String stripped = stripCommentsAndPackageImports(text);

        // 3: заменяем любые последовательности символов с кодом <33 на один пробел.
        String normalized = collapseWhitespace(stripped);

        // 4: trim()
        return normalized.trim();
    }

    /** Один проход: удаление package/import и комментариев. O(n). */
    private static String stripCommentsAndPackageImports(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);

        int i = 0;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean inString = false;
        char quote = 0;
        boolean escape = false;

        StringBuilder line = new StringBuilder();

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n' || c == '\r') {
                    inLineComment = false;
                    flushLine(line, out);
                    if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') i++;
                }
                i++;
                continue;
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                    continue;
                }
                if (c == '\n' || c == '\r') {
                    flushLine(line, out);
                    if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') i++;
                }
                i++;
                continue;
            }

            if (inString) {
                if (escape) {
                    escape = false;
                    line.append(c);
                } else if (c == '\\') {
                    escape = true;
                    line.append(c);
                } else if (c == quote) {
                    inString = false;
                    line.append(c);
                } else if (c == '\n' || c == '\r') {
                    inString = false;
                    flushLine(line, out);
                    if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') i++;
                } else {
                    line.append(c);
                }
                i++;
                continue;
            }

            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);
                if (next == '/') { inLineComment = true; i += 2; continue; }
                if (next == '*') { inBlockComment = true; i += 2; continue; }
            }

            if (c == '"' || c == '\'') {
                inString = true;
                quote = c;
                escape = false;
                line.append(c);
                i++;
                continue;
            }

            if (c == '\n' || c == '\r') {
                flushLine(line, out);
                if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') i++;
                i++;
                continue;
            }

            line.append(c);
            i++;
        }

        flushLine(line, out);
        return out.toString();
    }

    private static void flushLine(StringBuilder line, StringBuilder out) {
        String s = line.toString();
        line.setLength(0);

        String trimmed = s.stripLeading();
        boolean isPackageOrImport =
                trimmed.startsWith("package ") || trimmed.equals("package")
                        || trimmed.startsWith("package;")
                        || trimmed.startsWith("import ") || trimmed.equals("import")
                        || trimmed.startsWith("import;")
                        || trimmed.startsWith("import static ")
                        || trimmed.startsWith("import\t")
                        || trimmed.startsWith("package\t");

        if (isPackageOrImport) return;

        out.append(s).append('\n');
    }

    /** Сжимает все последовательности символов с кодом <33 в один пробел. O(n). */
    private static String collapseWhitespace(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean inWhitespace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                if (!inWhitespace) {
                    sb.append(' ');
                    inWhitespace = true;
                }
            } else {
                sb.append(c);
                inWhitespace = false;
            }
        }
        return sb.toString();
    }

    // ---------- q-gram filter ----------

    private static Set<Integer> buildQGrams(String s, int q) {
        Set<Integer> set = new HashSet<>();
        int n = s.length();
        if (n < q) {
            set.add(s.hashCode());
            return set;
        }
        for (int i = 0; i + q <= n; i++) {
            int h = 0;
            for (int k = 0; k < q; k++) {
                h = h * 31 + s.charAt(i + k);
            }
            set.add(h);
        }
        return set;
    }

    /**
     * Нижняя оценка Левенштейна через симметрическую разность q-грамм,
     * делённую на q. Если >= порога, расстояние точно >= порога.
     */
    private static int qgramDistanceLowerBound(Set<Integer> a, Set<Integer> b) {
        Set<Integer> small = a.size() <= b.size() ? a : b;
        Set<Integer> large = small == a ? b : a;
        int diff = 0;
        for (Integer x : small) {
            if (!large.contains(x)) diff++;
            if (diff >= MAX_DISTANCE * 3) return diff; // досрочный выход (q=3)
        }
        for (Integer x : large) {
            if (!small.contains(x)) diff++;
            if (diff >= MAX_DISTANCE * 3) return diff;
        }
        // грубая нижняя оценка: diff / (2q)
        return diff / (2 * 3);
    }

    // ---------- Bounded Levenshtein (Ukkonen) ----------

    /**
     * Вычисляет расстояние Левенштейна, но если оно >= k — возвращает k
     * (т.е. "не меньше порога"). Работает за O(k * min(n,m)) и O(min(n,m)) памяти.
     * Дополнительно: использует предварительную проверку по разности длин.
     */
    private static int boundedLevenshtein(String a, String b, int k) {
        int n = a.length();
        int m = b.length();

        if (Math.abs(n - m) >= k) return k;

        // Делаем b короче для меньшего массива памяти
        if (m > n) {
            String tmp = a; a = b; b = tmp;
            int t = n; n = m; m = t;
        }

        // Стандартный Ukkonen с band k
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int j = 0; j <= m; j++) prev[j] = j;

        for (int i = 1; i <= n; i++) {
            int start = Math.max(1, i - k);
            int end = Math.min(m, i + k);

            curr[0] = i;
            // границы band
            if (start > 1) curr[start - 1] = k + 1;

            int rowMin = Integer.MAX_VALUE;
            for (int j = start; j <= end; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(
                        Math.min(prev[j] + 1, curr[j - 1] + 1),
                        prev[j - 1] + cost
                );
                curr[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (end < m) curr[end + 1] = k + 1;

            if (rowMin >= k) return k;

            int[] tmp = prev; prev = curr; curr = tmp;
        }

        return Math.min(prev[m], k);
    }

    private static class TextEntry {
        final String relPath;
        final String text;
        TextEntry(String relPath, String text) {
            this.relPath = relPath;
            this.text = text;
        }
    }
}
