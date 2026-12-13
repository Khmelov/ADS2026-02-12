package by.it.group510901.blyshko.lesson15;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class SourceScannerC {
    private static final int LIMIT = 9;

    private static final class TextGroup {
        final String text;
        final List<String> paths = new ArrayList<>();
        final int[] counts = new int[128];

        TextGroup(String text) {
            this.text = text;
            for (int i = 0; i < text.length(); i++) counts[text.charAt(i) % counts.length]++;
        }
    }

    public static void main(String[] args) throws IOException {
        // Одинаковые тексты сравниваем с остальными только один раз.
        Map<String, TextGroup> unique = new HashMap<>();
        for (var source : SourceScannerSupport.readSources(true, true)) {
            unique.computeIfAbsent(source.text(), TextGroup::new).paths.add(source.path());
        }
        List<TextGroup> groups = new ArrayList<>(unique.values());
        groups.sort(Comparator.comparingInt((TextGroup group) -> group.text.length())
                .thenComparing(group -> group.text));
        Map<String, TreeSet<String>> copies = new TreeMap<>();
        for (int i = 0; i < groups.size(); i++) {
            TextGroup first = groups.get(i);
            if (first.paths.size() > 1) addCopies(copies, first, first);
            for (int j = i + 1; j < groups.size(); j++) {
                TextGroup second = groups.get(j);
                if (second.text.length() - first.text.length() > LIMIT) break;
                if (compatibleCounts(first, second) && distance(first.text, second.text) <= LIMIT) {
                    addCopies(copies, first, second);
                    addCopies(copies, second, first);
                }
            }
        }
        StringBuilder output = new StringBuilder();
        for (var entry : copies.entrySet()) {
            output.append(entry.getKey()).append('\n');
            for (String copy : entry.getValue()) output.append(copy).append('\n');
            output.append('\n');
        }
        System.out.print(output);
    }

    private static boolean compatibleCounts(TextGroup first, TextGroup second) {
        int difference = 0;
        for (int i = 0; i < first.counts.length; i++) {
            difference += Math.abs(first.counts[i] - second.counts[i]);
            if (difference > 2 * LIMIT) return false;
        }
        return true;
    }

    private static void addCopies(Map<String, TreeSet<String>> copies, TextGroup first, TextGroup second) {
        for (String path : first.paths) {
            TreeSet<String> matches = copies.computeIfAbsent(path, key -> new TreeSet<>());
            for (String other : second.paths) if (!path.equals(other)) matches.add(other);
        }
    }

    // Полоса ширины 2 * LIMIT + 1 и ранний выход вместо полной матрицы O(n*m).
    static int distance(String first, String second) {
        if (Math.abs(first.length() - second.length()) > LIMIT) return LIMIT + 1;
        int start = 0;
        int firstEnd = first.length();
        int secondEnd = second.length();
        while (start < firstEnd && start < secondEnd && first.charAt(start) == second.charAt(start)) start++;
        while (firstEnd > start && secondEnd > start
                && first.charAt(firstEnd - 1) == second.charAt(secondEnd - 1)) {
            firstEnd--;
            secondEnd--;
        }
        int n = firstEnd - start;
        int m = secondEnd - start;
        if (n == 0) return Math.min(m, LIMIT + 1);
        if (m == 0) return Math.min(n, LIMIT + 1);
        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];
        Arrays.fill(previous, LIMIT + 1);
        for (int j = 0; j <= Math.min(m, LIMIT); j++) previous[j] = j;
        for (int i = 1; i <= n; i++) {
            int left = Math.max(1, i - LIMIT);
            int right = Math.min(m, i + LIMIT);
            current[0] = i <= LIMIT ? i : LIMIT + 1;
            if (left > 1) current[left - 1] = LIMIT + 1;
            int minimum = LIMIT + 1;
            for (int j = left; j <= right; j++) {
                int substitution = previous[j - 1]
                        + (first.charAt(start + i - 1) == second.charAt(start + j - 1) ? 0 : 1);
                current[j] = Math.min(substitution, Math.min(previous[j], current[j - 1]) + 1);
                minimum = Math.min(minimum, current[j]);
            }
            if (minimum > LIMIT) return LIMIT + 1;
            if (right < m) current[right + 1] = LIMIT + 1;
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return Math.min(previous[m], LIMIT + 1);
    }
}
