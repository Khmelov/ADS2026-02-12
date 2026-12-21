package by.it.group510902.Tarnogurskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    // Порог правок: копиями считаются тексты с расстоянием Левенштейна < 10
    private static final int MAX_EDITS = 10;

    public static void main(String[] args) throws IOException {
        // Формируем путь к каталогу src проекта
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        // Рекурсивно собираем все .java файлы из src и подкаталогов
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        // Параллельно читаем, очищаем тексты и строим для них ASCII-гистограммы
        List<TextInfo> texts = javaFiles.parallelStream()
                .map(file -> {
                    String content;
                    try {
                        // Читаем байты и декодируем в UTF-8 без падения на MalformedInputException
                        byte[] bytes = Files.readAllBytes(file);
                        content = new String(bytes, StandardCharsets.UTF_8);
                    } catch (IOException e) {
                        return null;
                    }

                    // Пропускаем файлы юнит-тестов
                    if (content.contains("@Test") || content.contains("org.junit.Test")) {
                        return null;
                    }

                    // Удаляем package/import, комментарии, схлопываем пробелы и обрезаем края
                    String processed = removePackageAndImports(content);
                    processed = removeComments(processed);
                    processed = normalizeWhitespace(processed);
                    processed = processed.trim();

                    String relPath = srcPath.relativize(file).toString();
                    return new TextInfo(relPath, processed, buildAsciiHistogram(processed));
                })
                .filter(Objects::nonNull)
                // Сортируем файлы лексикографически по относительному пути
                .sorted(Comparator.comparing(t -> t.path))
                .collect(Collectors.toList());

        int n = texts.size();

        // Группируем индексы файлов по длине текста для отсечения заведомо разных пар
        Map<Integer, List<Integer>> byLen = new HashMap<>();
        for (int i = 0; i < n; i++) {
            byLen.computeIfAbsent(texts.get(i).text.length(), k -> new ArrayList<>()).add(i);
        }

        // Параллельно ищем все пары файлов с расстоянием Левенштейна < 10
        List<int[]> copyPairs = IntStream.range(0, n).parallel()
                .boxed()
                .flatMap(i -> {
                    TextInfo ti = texts.get(i);
                    int lenI = ti.text.length();
                    List<int[]> localPairs = new ArrayList<>();

                    // Перебираем только кандидатов, чья длина отличается не более чем на 9
                    for (int delta = -MAX_EDITS + 1; delta <= MAX_EDITS - 1; delta++) {
                        List<Integer> candidates = byLen.get(lenI + delta);
                        if (candidates == null) continue;

                        for (int j : candidates) {
                            // Проверяем каждую уникальную пару один раз
                            if (j <= i) continue;

                            TextInfo tj = texts.get(j);

                            // Быстрый фильтр по частотной гистограмме символов (L1-норма)
                            if (histogramDiffExceeded(ti.hist, tj.hist)) continue;

                            // Точная проверка расстояния Левенштейна в узкой диагональной полосе
                            if (bandedLevenshtein(ti.text, tj.text, MAX_EDITS) < MAX_EDITS) {
                                localPairs.add(new int[]{i, j});
                            }
                        }
                    }
                    return localPairs.stream();
                })
                .collect(Collectors.toList());

        // Инициализируем DSU для объединения найденных пар копий в связные группы
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;

        for (int[] pair : copyPairs) {
            union(parent, pair[0], pair[1]);
        }

        // Собираем индексы файлов по корневому представителю их множества
        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            groups.computeIfAbsent(root, k -> new ArrayList<>()).add(i);
        }

        // Оставляем только группы из 2 и более файлов и сортируем пути внутри них
        List<List<Integer>> resultGroups = new ArrayList<>();
        for (List<Integer> group : groups.values()) {
            if (group.size() > 1) {
                Collections.sort(group, Comparator.comparing(a -> texts.get(a).path));
                resultGroups.add(group);
            }
        }

        // Сортируем сами группы лексикографически по первому файлу
        resultGroups.sort(Comparator.comparing(g -> texts.get(g.get(0)).path));

        // Буферизуем и выводим пути всех найденных копий
        StringBuilder out = new StringBuilder();
        for (List<Integer> group : resultGroups) {
            for (int idx : group) {
                out.append(texts.get(idx).path).append('\n');
            }
        }
        System.out.print(out);
    }

    // Строит частотную гистограмму из 128 счётчиков (0..126 — ASCII, 127 — остальные символы)
    private static short[] buildAsciiHistogram(String s) {
        short[] h = new short[128];
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int idx = (c < 127) ? c : 127;
            if (h[idx] < Short.MAX_VALUE) {
                h[idx]++;
            }
        }
        return h;
    }

    // Возвращает true, если сумма разниц частот символов >= 20 (тогда правок точно >= 10)
    private static boolean histogramDiffExceeded(short[] a, short[] b) {
        int diff = 0;
        int limit = MAX_EDITS * 2;
        for (int i = 0; i < 128; i++) {
            diff += Math.abs(a[i] - b[i]);
            if (diff >= limit) return true;
        }
        return false;
    }

    // Находит корень множества в DSU со сжатием путей пополам
    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    // Объединяет два множества в DSU
    private static void union(int[] parent, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
        if (ra != rb) parent[rb] = ra;
    }

    // Вычисляет расстояние Левенштейна в полосе шириной ±(maxDist - 1) с обрезкой краёв
    private static int bandedLevenshtein(String a, String b, int maxDist) {
        int la = a.length();
        int lb = b.length();

        if (Math.abs(la - lb) >= maxDist) return maxDist;

        // Отбрасываем совпадающий префикс
        int prefix = 0;
        int minLen = Math.min(la, lb);
        while (prefix < minLen && a.charAt(prefix) == b.charAt(prefix)) prefix++;

        // Отбрасываем совпадающий суффикс
        int suffix = 0;
        while (suffix < minLen - prefix
                && a.charAt(la - 1 - suffix) == b.charAt(lb - 1 - suffix)) suffix++;

        int aStart = prefix;
        int aEnd = la - suffix;
        int bStart = prefix;
        int bEnd = lb - suffix;

        int aLen = aEnd - aStart;
        int bLen = bEnd - bStart;

        if (aLen == 0) return bLen < maxDist ? bLen : maxDist;
        if (bLen == 0) return aLen < maxDist ? aLen : maxDist;
        if (Math.abs(aLen - bLen) >= maxDist) return maxDist;

        // Половина ширины диагональной полосы
        int band = maxDist - 1;
        int[] prev = new int[bLen + 1];
        int[] curr = new int[bLen + 1];

        for (int j = 0; j <= Math.min(bLen, band); j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= aLen; i++) {
            // Границы вычисляемой полосы для текущей строки
            int jStart = Math.max(1, i - band);
            int jEnd = Math.min(bLen, i + band);

            // Задаём граничные значения за пределами полосы
            if (jStart == 1) {
                curr[0] = i;
            } else {
                curr[jStart - 1] = maxDist;
            }
            if (jEnd < bLen) {
                prev[jEnd + 1] = maxDist;
            }

            int rowMin = maxDist;
            char ca = a.charAt(aStart + i - 1);

            for (int j = jStart; j <= jEnd; j++) {
                int cost = (ca == b.charAt(bStart + j - 1)) ? 0 : 1;
                int v = Math.min(
                        Math.min(prev[j] + 1, curr[j - 1] + 1),
                        prev[j - 1] + cost
                );
                curr[j] = v;
                if (v < rowMin) rowMin = v;
            }

            // Досрочно выходим, если даже минимум в строке достиг порога
            if (rowMin >= maxDist) return maxDist;

            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        return prev[bLen];
    }

    // Удаляет строки package и import за один проход O(n)
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();

            boolean skip = trimmed.startsWith("package")
                    || trimmed.startsWith("import");

            if (!skip) {
                sb.append(line);
                if (lineEnd < n) sb.append('\n');
            }

            i = lineEnd + 1;
        }

        return sb.toString();
    }

    // Удаляет // и /* */ комментарии за O(n), не трогая строковые и символьные литералы
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);

                // Пропускаем однострочный комментарий до конца строки
                if (next == '/') {
                    int end = text.indexOf('\n', i);
                    if (end == -1) end = n;
                    i = end;
                    continue;
                }

                // Пропускаем многострочный комментарий до закрывающего */
                if (next == '*') {
                    int end = text.indexOf("*/", i + 2);
                    if (end == -1) {
                        i = n;
                    } else {
                        i = end + 2;
                    }
                    continue;
                }
            }

            // Копируем строковый литерал "..." целиком с учётом экранирования
            if (c == '"') {
                sb.append(c);
                i++;
                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    i++;
                    if (sc == '"') break;
                }
                continue;
            }

            // Копируем символьный литерал '...' целиком с учётом экранирования
            if (c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    i++;
                    if (sc == '\'') break;
                }
                continue;
            }

            sb.append(c);
            i++;
        }

        return sb.toString();
    }

    // Заменяет любые последовательности символов с кодом < 33 на один пробел за O(n)
    private static String normalizeWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        boolean inSpace = false;

        while (i < n) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inSpace) {
                    sb.append(' ');
                    inSpace = true;
                }
            } else {
                sb.append(c);
                inSpace = false;
            }
            i++;
        }

        return sb.toString();
    }

    // Хранит относительный путь файла, нормализованный текст и гистограмму символов
    private static class TextInfo {
        final String path;
        final String text;
        final short[] hist;

        TextInfo(String path, String text, short[] hist) {
            this.path = path;
            this.text = text;
            this.hist = hist;
        }
    }
}