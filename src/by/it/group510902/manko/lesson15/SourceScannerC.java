package by.it.group510902.manko.lesson15;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Задача C.
 *
 * Что нужно:
 *  1) Очистить каждый текст (как в B), затем заменить все последовательности
 *     символов <33 на один пробел (32) и обрезать trim().
 *  2) Найти пары файлов с расстоянием Левенштейна < 10 (копии).
 *  3) Для каждого файла с копиями вывести его путь и пути копий.
 *
 * Решение — три уровня оптимизации:
 *  А) ГРУППИРОВКА по точному содержимому (Map<String, List<Integer>>).
 *     Внутри группы все файлы идентичны (d=0) — это сразу все копии,
 *     DP между ними не нужен. Для сотен FiboA/FiboB/FiboC, которые
 *     побайтово совпадают, это убирает основную массу пар.
 *  Б) Сравнение только ПРЕДСТАВИТЕЛЕЙ групп (по одному файлу от группы).
 *     Если d(repA, repB) < LIMIT, значит ВСЕ файлы группы A — копии
 *     ВСЕХ файлов группы B, и это размножается без повторного DP.
 *     Плюс отсев по длине: d >= |la - lb|, поэтому при разнице >= 10
 *     DP не запускаем.
 *  В) Banded Levenshtein — DP только в полосе шириной 2*LIMIT+1 вокруг
 *     диагонали. O(n*LIMIT) вместо O(n²). С досрочным выходом: если
 *     минимум в строке превысил LIMIT — возвращаем LIMIT+1 (точно не копия).
 *  Г) Параллелизация по представителям через IntStream.parallel().
 */
public class SourceScannerC {

    // Корень src.
    private static final String SRC = System.getProperty("user.dir")
            + java.io.File.separator + "src" + java.io.File.separator;

    // Порог: d < LIMIT => копия. Значит d <= 9 (по условию "< 10").
    private static final int LIMIT = 10;

    public static void main(String[] args) throws IOException {
        Path srcPath = Paths.get(SRC);

        // Список (путь, очищенное тело).
        List<Item> items = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            // Строгое чтение
                            String text = readStrict(p);

                            // Исключение тестов — как в A/B.
                            if (text.contains("@Test") || text.contains("org.junit.Test")) return;

                            // Очистка текста:
                            String s = removePackageAndImports(text); // 1) package + import
                            s = removeComments(s);                     // 2) все комментарии
                            s = collapseWhitespace(s);                 // 3) <33 -> ' '
                            s = s.trim();                              // 4) trim()

                            items.add(new Item(p, s));
                        } catch (MalformedInputException e) {
                            // пропускаем
                        } catch (IOException e) {
                            // пропускаем
                        }
                    });
        }

        // Сортируем по пути (toString от Path)
        items.sort(Comparator.comparing(it -> it.path.toString()));

        int n = items.size();
        String[] paths = new String[n];
        String[] bodies = new String[n];
        for (int i = 0; i < n; i++) {
            paths[i] = srcPath.relativize(items.get(i).path).toString();
            bodies[i] = items.get(i).body;
        }

        // ===== ШАГ А: группировка по точному содержимому =====
        Map<String, List<Integer>> byContent = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            byContent.computeIfAbsent(bodies[i], k -> new ArrayList<>()).add(i);
        }
        List<List<Integer>> groups = new ArrayList<>(byContent.values());
        int r = groups.size();

        // Представитель группы — первый (с минимальным индексом) файл.
        int[] rep = new int[r];
        for (int g = 0; g < r; g++) rep[g] = groups.get(g).get(0);

        // ===== ШАГ Б+В+Г: DP между представителями =====
        // crossCopy[g][h] = true <=> rep[g] и rep[h] — копии (d < LIMIT).
        // Заполняем только для g < h (верхний треугольник), остальное
        // проверяем через (g<h)? crossCopy[g][h] : crossCopy[h][g].
        boolean[][] crossCopy = new boolean[r][r];

        IntStream.range(0, r).parallel().forEach(g -> {
            String aBody = bodies[rep[g]];
            int aLen = aBody.length();
            for (int h = g + 1; h < r; h++) {
                // Отсев по длине: d >= |la - lb|, значит если разница >= LIMIT,
                // копией быть не может — DP не нужен.
                if (Math.abs(aLen - bodies[rep[h]].length()) >= LIMIT) continue;

                // Одинаковое содержимое уже отфильтровано группировкой —
                // сюда попадают только группы с РАЗНЫМ содержимым.
                int d = bandedLevenshtein(aBody, bodies[rep[h]], LIMIT);
                if (d < LIMIT) crossCopy[g][h] = true;
            }
        });

        // ===== ШАГ Д: размножение копий по всем файлам =====
        // copiesForFile[i] — все индексы j (файлов), которые являются
        // копиями файла i (i != j).
        List<List<Integer>> copiesForFile = new ArrayList<>(n);
        for (int i = 0; i < n; i++) copiesForFile.add(new ArrayList<>());

        for (int g = 0; g < r; g++) {
            List<Integer> own = groups.get(g);   // файлы группы g

            // Какие группы скрестно-копируют с g?
            List<Integer> cross = new ArrayList<>();
            for (int h = 0; h < r; h++) {
                if (h == g) continue;
                boolean cc = (g < h) ? crossCopy[g][h] : crossCopy[h][g];
                if (cc) cross.add(h);
            }

            // Если в группе ровно 1 файл и нет скрестных копий — у файла
            // нет копий, пропускаем (нечего добавлять).
            if (own.size() == 1 && cross.isEmpty()) continue;

            // Для каждого файла idxA группы g:
            for (int idxA : own) {
                // 1) все ОСТАЛЬНЫЕ файлы своей группы (d=0) — копии.
                for (int idxB : own) {
                    if (idxB != idxA) copiesForFile.get(idxA).add(idxB);
                }
                // 2) все файлы скрестно-копирующих групп.
                for (int h : cross) {
                    for (int idxB : groups.get(h)) {
                        copiesForFile.get(idxA).add(idxB);
                    }
                }
            }
        }

        // Сортировка копий по индексу
        for (List<Integer> cps : copiesForFile) {
            if (cps.size() > 1) Collections.sort(cps);
        }

        // ===== Вывод =====
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            List<Integer> cps = copiesForFile.get(i);
            if (cps.isEmpty()) continue;
            sb.append(paths[i]).append('\n');
            for (int j : cps) sb.append(paths[j]).append('\n');
        }
        System.out.print(sb);
    }

    // ---------- строгое чтение UTF-8----------

    private static String readStrict(Path p) throws IOException {
        byte[] raw = Files.readAllBytes(p);
        CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return dec.decode(ByteBuffer.wrap(raw)).toString();
        } catch (CharacterCodingException e) {
            if (e instanceof MalformedInputException mie) throw mie;
            throw new IOException(e);
        }
    }

    // ---------- очистка: package/import ----------

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd < 0) lineEnd = n;
            String line = text.substring(i, lineEnd).trim();
            if (!(line.startsWith("package ") || line.startsWith("import "))) {
                sb.append(text, i, lineEnd);
                if (lineEnd < n) sb.append('\n');
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    // ---------- очистка: комментарии ----------

    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int i = 0, n = s.length();
        boolean inLine = false, inBlock = false, inString = false, inChar = false;

        while (i < n) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';

            if (inLine) {
                if (c == '\n') { inLine = false; sb.append(c); }
                i++; continue;
            }
            if (inBlock) {
                if (c == '*' && next == '/') { inBlock = false; i += 2; }
                else i++;
                continue;
            }
            if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) { sb.append(next); i += 2; continue; }
                if (c == '"') inString = false;
                i++; continue;
            }
            if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) { sb.append(next); i += 2; continue; }
                if (c == '\'') inChar = false;
                i++; continue;
            }
            // text block """..."""
            if (c == '"' && next == '"' && i + 2 < n && s.charAt(i + 2) == '"') {
                sb.append("\"\"\""); i += 3;
                while (i < n) {
                    if (s.charAt(i) == '"' && i + 2 < n
                            && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                        sb.append("\"\"\""); i += 3; break;
                    }
                    sb.append(s.charAt(i)); i++;
                }
                continue;
            }
            if (c == '/' && next == '/') { inLine = true; i += 2; continue; }
            if (c == '/' && next == '*') { inBlock = true; i += 2; continue; }
            if (c == '"')  { inString = true; sb.append(c); i++; continue; }
            if (c == '\'') { inChar = true;   sb.append(c); i++; continue; }
            sb.append(c); i++;
        }
        return sb.toString();
    }

    /**
     * Замена ВСЕХ последовательностей символов с кодом <33 на ОДИН пробел.
     */
    private static String collapseWhitespace(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean inWs = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                if (!inWs) { sb.append(' '); inWs = true; }
                // если уже inWs — молча пропускаем
            } else {
                sb.append(c);
                inWs = false;
            }
        }
        return sb.toString();
    }

    /**
     * Расстояние Левенштейна, но только в полосе |i - j| <= limit.
     *
     * Зачем полоса: если истинное расстояние > limit, клетки вне полосы
     * заведомо имеют значение > limit (потому что на пути к ним нужно
     * сделать минимум |i-j| правок). Такие клетки не влияют на результат
     * при d <= limit — их можно не считать.
     *
     * Сложность: O(min(la, lb) * limit), память O(limit).
     *
     * Возвращает:
     *   - точное d, если d <= limit;
     *   - limit + 1, если d > limit (сигнал "не копия").
     *
     * Досрочный выход: как только минимум в текущей строке > limit,
     * дальше считать бессмысленно — возвращаем limit + 1.
     */
    private static int bandedLevenshtein(String a, String b, int limit) {
        int la = a.length(), lb = b.length();

        // Быстрый отсев по длине: d >= |la - lb|.
        if (Math.abs(la - lb) > limit) return limit + 1;
        if (la == 0) return lb <= limit ? lb : limit + 1;
        if (lb == 0) return la <= limit ? la : limit + 1;

        // Для экономии памяти делаем b более короткой строкой
        if (lb > la) { String t = a; a = b; b = t; int ti = la; la = lb; lb = ti; }

        // prev — строка i-1 матрицы, cur — строка i.
        // Вне полосы значения заведомо INF, их можно не хранить точно.
        int[] prev = new int[lb + 1];
        int[] cur  = new int[lb + 1];
        final int INF = limit + 1;

        // Инициализация первой строки: prev[j] = j, но только в полосе [0, limit].
        for (int j = 0; j <= lb; j++) prev[j] = (j <= limit) ? j : INF;

        for (int i = 1; i <= la; i++) {
            // Границы полосы в строке i.
            int from = Math.max(1, i - limit);
            int to   = Math.min(lb, i + limit);

            // Ячейка слева от полосы — INF (её нельзя использовать).
            if (from > 1) cur[from - 1] = INF;
            // Левая граничная ячейка (j=0): расстояние = i, но только в полосе.
            cur[0] = (i <= limit) ? i : INF;
            int rowMin = cur[0];

            char ca = a.charAt(i - 1);
            for (int j = from; j <= to; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(Math.min(
                                cur[j - 1] + 1,        // удаление (слева)
                                prev[j] + 1),           // вставка (сверху)
                        prev[j - 1] + cost);    // замена/совпадение (диагональ)
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }

            // Ячейка справа от полосы — INF.
            if (to + 1 <= lb) cur[to + 1] = INF;

            // Досрочный выход: если минимум в строке уже > limit,
            if (rowMin > limit) return limit + 1;

            // Меняем строки местами (prev <-> cur).
            int[] t = prev; prev = cur; cur = t;
        }

        int res = prev[lb];
        return res > limit ? limit + 1 : res;
    }

    /** Контейнер "путь + очищенное тело". */
    private static final class Item {
        final Path path;
        final String body;
        Item(Path path, String body) { this.path = path; this.body = body; }
    }
}