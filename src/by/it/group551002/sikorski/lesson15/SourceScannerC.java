package by.it.group551002.sikorski.lesson15;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Задание C: поиск похожих исходников.
 * Текст очищается от package/import и комментариев, все символы с кодом < 33
 * заменяются одним пробелом, результат обрезается trim().
 * Копиями считаются тексты с расстоянием Левенштейна меньше 10 (то есть <= 9).
 * Для каждого файла с копиями печатается его путь, затем пути копий.
 */
public class SourceScannerC {

    private static final int LIMIT = 9; // "число правок < 10"

    private record Group(String text, List<String> paths, int[] frequencies) {
        Group(String text, List<String> paths) {
            this(text, paths, frequencies(text));
        }

        private static int[] frequencies(String text) {
            int[] freq = new int[64];
            for (int i = 0; i < text.length(); i++) {
                freq[text.charAt(i) & 63]++;
            }
            return freq;
        }
    }

    public static void main(String[] args) {
        Path root = SourceScan.root();

        // Одинаковые после очистки тексты объединяем в группы:
        // они заведомо копии друг друга (расстояние 0).
        Map<String, List<String>> byText = new TreeMap<>();
        for (SourceScan.Source source : SourceScan.readAll(root, text -> {
            String cleaned = SourceScan.removeDirectives(text);
            cleaned = SourceScan.removeComments(cleaned);
            return SourceScan.normalizeSpaces(cleaned).trim();
        })) {
            byText.computeIfAbsent(source.text(), key -> new ArrayList<>()).add(source.path());
        }

        List<Group> groups = new ArrayList<>(byText.size());
        for (Map.Entry<String, List<String>> entry : byText.entrySet()) {
            List<String> paths = entry.getValue();
            paths.sort(Comparator.naturalOrder());
            groups.add(new Group(entry.getKey(), paths));
        }
        groups.sort(Comparator.comparingInt(group -> group.text().length()));

        Map<String, TreeSet<String>> copies = new TreeMap<>();

        for (int i = 0; i < groups.size(); i++) {
            Group left = groups.get(i);

            // Все файлы одной группы - копии друг друга.
            if (left.paths().size() > 1) {
                for (String path : left.paths()) {
                    TreeSet<String> matches = copies.computeIfAbsent(path, key -> new TreeSet<>());
                    for (String other : left.paths()) {
                        if (!path.equals(other)) {
                            matches.add(other);
                        }
                    }
                }
            }

            for (int j = i + 1; j < groups.size(); j++) {
                Group right = groups.get(j);
                if (right.text().length() - left.text().length() > LIMIT) {
                    break;
                }
                if (!similarFrequencies(left.frequencies(), right.frequencies())) {
                    continue;
                }
                if (!withinLimit(left.text(), right.text(), LIMIT)) {
                    continue;
                }
                for (String a : left.paths()) {
                    TreeSet<String> matchesA = copies.computeIfAbsent(a, key -> new TreeSet<>());
                    matchesA.addAll(right.paths());
                }
                for (String b : right.paths()) {
                    TreeSet<String> matchesB = copies.computeIfAbsent(b, key -> new TreeSet<>());
                    matchesB.addAll(left.paths());
                }
            }
        }

        StringBuilder output = new StringBuilder();
        for (Map.Entry<String, TreeSet<String>> entry : copies.entrySet()) {
            output.append(entry.getKey()).append('\n');
            for (String copy : entry.getValue()) {
                output.append(copy).append('\n');
            }
        }
        System.out.print(output);
    }

    /**
     * Быстрая отсечка: при расстоянии <= limit сумма по модулю разностей
     * частот символов не может превышать 2*limit.
     */
    private static boolean similarFrequencies(int[] first, int[] second) {
        int difference = 0;
        for (int i = 0; i < first.length; i++) {
            difference += Math.abs(first[i] - second[i]);
            if (difference > 2 * LIMIT) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет, что расстояние Левенштейна между a и b не больше limit.
     * Динамическое программирование считается только в полосе шириной 2*limit+1.
     */
    private static boolean withinLimit(String a, String b, int limit) {
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) > limit) {
            return false;
        }

        int start = 0;
        while (start < n && start < m && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        int endA = n;
        int endB = m;
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        n = endA - start;
        m = endB - start;
        if (n == 0) {
            return m <= limit;
        }
        if (m == 0) {
            return n <= limit;
        }

        int inf = limit + 1;
        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];
        java.util.Arrays.fill(previous, inf);
        java.util.Arrays.fill(current, inf);
        for (int j = 0; j <= Math.min(m, limit); j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(0, i - limit);
            int hi = Math.min(m, i + limit);
            if (lo > 0) {
                current[lo - 1] = inf;
            }
            int rowMinimum = inf;
            for (int j = lo; j <= hi; j++) {
                int cost;
                if (j == 0) {
                    cost = i;
                } else {
                    int deletion = previous[j - 1] + 1;
                    int insertion = (j > lo) ? current[j - 1] + 1 : inf;
                    int replacement = previous[j]
                            + ((a.charAt(start + i - 1) == b.charAt(start + j - 1)) ? 0 : 1);
                    cost = Math.min(replacement, Math.min(deletion, insertion));
                }
                if (cost > inf) {
                    cost = inf;
                }
                current[j] = cost;
                if (cost < rowMinimum) {
                    rowMinimum = cost;
                }
            }
            if (rowMinimum > limit) {
                return false;
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[m] <= limit;
    }
}
