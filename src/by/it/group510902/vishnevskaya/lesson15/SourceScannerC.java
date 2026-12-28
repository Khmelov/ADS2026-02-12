package by.it.group510902.vishnevskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerC {

    // Верхняя граница допустимого расстояния между текстами
    private static final int MAX_EDITS = 10;

    public static void main(String[] args) throws IOException {

        // Формируем путь к папке src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);

        // Список обработанных текстов файлов
        List<TextInfo> texts = new ArrayList<>();

        List<Path> javaFiles;

        // Рекурсивно ищем все Java-файлы
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        // Обрабатываем каждый найденный файл
        for (Path file : javaFiles) {
            String content;

            try {
                // Читаем содержимое файла в кодировке UTF-8
                byte[] bytes = Files.readAllBytes(file);
                content = new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                // Пропускаем файл при ошибке чтения
                continue;
            }

            // Исключаем файлы с тестами
            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                continue;
            }

            // Удаляем package и import
            String processed = removePackageAndImports(content);

            // Удаляем комментарии
            processed = removeComments(processed);

            // Заменяем последовательности пробельных символов
            // одним пробелом
            processed = normalizeWhitespace(processed);

            // Удаляем пробелы по краям текста
            processed = processed.trim();

            // Получаем относительный путь файла
            String relPath = srcPath.relativize(file).toString();

            // Сохраняем путь, текст и частоты его символов
            texts.add(new TextInfo(relPath, processed, buildHistogram(processed)));
        }

        // Сортируем файлы по пути
        texts.sort((a, b) -> a.path.compareTo(b.path));

        int n = texts.size();

        // Инициализируем DSU
        int[] parent = new int[n];

        // Изначально каждый файл является отдельной группой
        for (int i = 0; i < n; i++) parent[i] = i;

        // Группируем индексы файлов по длине текста
        Map<Integer, List<Integer>> byLen = new HashMap<>();

        for (int i = 0; i < n; i++) {
            byLen.computeIfAbsent(
                    texts.get(i).text.length(),
                    k -> new ArrayList<>()
            ).add(i);
        }

        // Сравниваем файлы между собой
        for (int i = 0; i < n; i++) {
            TextInfo ti = texts.get(i);
            int lenI = ti.text.length();

            // Рассматриваем только файлы,
            // длина которых отличается не более чем на 9
            for (int delta = -MAX_EDITS + 1;
                 delta <= MAX_EDITS - 1; delta++) {

                List<Integer> candidates = byLen.get(lenI + delta);

                // Если файлов такой длины нет, пропускаем
                if (candidates == null) continue;

                for (int j : candidates) {

                    // Не сравниваем файл с собой
                    // и не проверяем одну пару дважды
                    if (j <= i) continue;

                    // Пропускаем файлы, уже находящиеся в одной группе
                    if (find(parent, i) == find(parent, j)) continue;

                    TextInfo tj = texts.get(j);

                    // Предварительно сравниваем частоты символов
                    if (histogramDistance(ti.hist, tj.hist) >= MAX_EDITS)
                        continue;

                    // Вычисляем расстояние Левенштейна
                    int d = boundedLevenshteinFast(
                            ti.text, tj.text, MAX_EDITS
                    );

                    // Объединяем похожие файлы в одну группу
                    if (d < MAX_EDITS) {
                        union(parent, i, j);
                    }
                }
            }
        }

        // Формируем группы файлов по их корневым элементам DSU
        Map<Integer, List<Integer>> groups = new HashMap<>();

        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            groups.computeIfAbsent(
                    root, k -> new ArrayList<>()
            ).add(i);
        }

        // Список итоговых групп похожих файлов
        List<List<Integer>> resultGroups = new ArrayList<>();

        for (List<Integer> group : groups.values()) {

            // Оставляем только группы из двух и более файлов
            if (group.size() > 1) {

                // Сортируем файлы внутри группы по пути
                Collections.sort(group, (a, b) ->
                        texts.get(a).path.compareTo(texts.get(b).path));

                resultGroups.add(group);
            }
        }

        // Сортируем группы по пути первого файла
        resultGroups.sort((g1, g2) ->
                texts.get(g1.get(0)).path.compareTo(
                        texts.get(g2.get(0)).path));

        // Выводим пути похожих файлов
        for (List<Integer> group : resultGroups) {
            for (int idx : group) {
                System.out.println(texts.get(idx).path);
            }
        }
    }

    // Построение гистограммы частот символов
    private static int[] buildHistogram(String s) {

        // Массив для всех возможных значений типа char
        int[] h = new int[65536];

        // Подсчитываем количество каждого символа
        for (int i = 0; i < s.length(); i++) {
            h[s.charAt(i)]++;
        }

        return h;
    }

    // Вычисление разницы между частотами символов
    private static int histogramDistance(int[] a, int[] b) {
        int diff = 0;

        for (int i = 0; i < a.length; i++) {

            // Суммируем абсолютные разницы частот
            diff += Math.abs(a[i] - b[i]);

            // Досрочно завершаем сравнение
            // при достижении установленной границы
            if (diff >= MAX_EDITS * 2) return diff;
        }

        return diff;
    }

    // Поиск корневого элемента DSU
    private static int find(int[] parent, int x) {

        while (parent[x] != x) {

            // Сжатие пути для ускорения последующих поисков
            parent[x] = parent[parent[x]];
            x = parent[x];
        }

        return x;
    }

    // Объединение двух групп DSU
    private static void union(int[] parent, int a, int b) {

        // Находим корни обеих групп
        int ra = find(parent, a);
        int rb = find(parent, b);

        // Объединяем группы, если их корни различаются
        if (ra != rb) parent[rb] = ra;
    }

    // Вычисление расстояния Левенштейна
    // с возможностью досрочного завершения
    private static int boundedLevenshteinFast(
            String a, String b, int maxDist) {

        int la = a.length();
        int lb = b.length();

        // Если разница длин слишком большая,
        // дальнейшее сравнение не требуется
        if (Math.abs(la - lb) >= maxDist) return maxDist;

        // Находим одинаковое начало двух строк
        int prefix = 0;
        int minLen = Math.min(la, lb);

        while (prefix < minLen &&
                a.charAt(prefix) == b.charAt(prefix)) prefix++;

        // Находим одинаковый конец двух строк
        int suffix = 0;

        while (suffix < minLen - prefix
                && a.charAt(la - 1 - suffix)
                == b.charAt(lb - 1 - suffix)) suffix++;

        // Определяем границы оставшихся частей строк
        int aStart = prefix;
        int aEnd = la - suffix;
        int bStart = prefix;
        int bEnd = lb - suffix;

        int aLen = aEnd - aStart;
        int bLen = bEnd - bStart;

        // Если одна часть пустая, расстояние равно длине другой
        // с учётом установленной границы
        if (aLen == 0) return bLen < maxDist ? bLen : maxDist;
        if (bLen == 0) return aLen < maxDist ? aLen : maxDist;

        // Повторно проверяем разницу длин
        if (Math.abs(aLen - bLen) >= maxDist) return maxDist;

        // Используем две строки динамического программирования
        // вместо хранения всей матрицы
        int[] prev = new int[bLen + 1];
        int[] curr = new int[bLen + 1];

        // Инициализируем первую строку
        for (int j = 0; j <= bLen; j++) prev[j] = j;

        // Последовательно сравниваем символы строк
        for (int i = 1; i <= aLen; i++) {
            curr[0] = i;

            // Минимальное расстояние в текущей строке
            int rowMin = curr[0];

            char ca = a.charAt(aStart + i - 1);

            for (int j = 1; j <= bLen; j++) {

                // Если символы одинаковые, замена не требуется
                int cost = (ca == b.charAt(bStart + j - 1)) ? 0 : 1;

                // Выбираем минимальную стоимость операции:
                // удаления, вставки или замены символа
                int v = Math.min(
                        Math.min(prev[j] + 1, curr[j - 1] + 1),
                        prev[j - 1] + cost
                );

                curr[j] = v;

                // Обновляем минимальное расстояние
                if (v < rowMin) rowMin = v;
            }

            // Если расстояние уже слишком большое,
            // прекращаем вычисления
            if (rowMin >= maxDist) return maxDist;

            // Меняем местами текущую и предыдущую строки
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        // Возвращаем итоговое расстояние Левенштейна
        return prev[bLen];
    }

    // Удаление строк package и import
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        // Обрабатываем текст построчно
        while (i < n) {

            // Находим конец строки
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();

            // Проверяем необходимость удаления строки
            boolean skip = trimmed.startsWith("package")
                    || trimmed.startsWith("import");

            // Сохраняем остальные строки
            if (!skip) {
                sb.append(line);
                if (lineEnd < n) sb.append('\n');
            }

            i = lineEnd + 1;
        }

        return sb.toString();
    }

    // Удаление комментариев из исходного кода
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        // Посимвольно обходим текст
        while (i < n) {
            char c = text.charAt(i);

            // Проверяем возможное начало комментария
            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);

                // Пропускаем однострочный комментарий
                if (next == '/') {
                    int end = text.indexOf('\n', i);
                    if (end == -1) end = n;
                    i = end;
                    continue;
                }

                // Пропускаем многострочный комментарий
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

            // Сохраняем содержимое строковых литералов
            if (c == '"') {
                sb.append(c);
                i++;

                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);

                    // Обрабатываем экранированные символы
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }

                    i++;

                    // Конец строкового литерала
                    if (sc == '"') break;
                }

                continue;
            }

            // Сохраняем содержимое символьных литералов
            if (c == '\'') {
                sb.append(c);
                i++;

                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);

                    // Обрабатываем экранированные символы
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }

                    i++;

                    // Конец символьного литерала
                    if (sc == '\'') break;
                }

                continue;
            }

            // Сохраняем обычный символ
            sb.append(c);
            i++;
        }

        return sb.toString();
    }

    // Нормализация пробельных и управляющих символов
    private static String normalizeWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        // Показывает, находимся ли мы внутри
        // последовательности пробельных символов
        boolean inSpace = false;

        while (i < n) {
            char c = text.charAt(i);

            // Проверяем код текущего символа
            if (c < 33) {

                // Добавляем только один пробел
                // вместо последовательности пробельных символов
                if (!inSpace) {
                    sb.append(' ');
                    inSpace = true;
                }

            } else {

                // Сохраняем обычный символ
                sb.append(c);
                inSpace = false;
            }

            i++;
        }

        return sb.toString();
    }

    // Вспомогательный класс для хранения информации о файле
    private static class TextInfo {

        final String path; // Относительный путь
        final String text; // Обработанный текст
        final int[] hist;  // Частоты символов

        TextInfo(String path, String text, int[] hist) {
            this.path = path;
            this.text = text;
            this.hist = hist;
        }
    }
}