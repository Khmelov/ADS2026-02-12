package by.it.group551001.bochilo.lesson15;

import java.io.IOException;
import java.util.Comparator;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

public class SourceScannerC {
    private static final int LIMIT = 9;

    public static void main(String[] args) throws IOException {
        var sources = SourceFiles.read(true).stream()
                .map(source -> new SourceFiles.Source(source.path(), SourceFiles.normalize(source.text())))
                .sorted(Comparator.comparingInt(source -> source.text().length()))
                .toList();
        if (sources.isEmpty()) {
            return;
        }

        int maxLength = sources.get(sources.size() - 1).text().length();
        int[] previous = new int[maxLength + 1];
        int[] current = new int[maxLength + 1];
        var copies = new TreeMap<String, SortedSet<String>>();

        for (int i = 0; i < sources.size(); i++) {
            var first = sources.get(i);
            for (int j = i + 1; j < sources.size(); j++) {
                var second = sources.get(j);
                if (second.text().length() - first.text().length() > LIMIT) {
                    break;
                }
                if (areCopies(first.text(), second.text(), previous, current)) {
                    copies.computeIfAbsent(first.path(), path -> new TreeSet<>()).add(second.path());
                    copies.computeIfAbsent(second.path(), path -> new TreeSet<>()).add(first.path());
                }
            }
        }

        copies.forEach((path, matches) -> {
            System.out.println(path);
            matches.forEach(System.out::println);
        });
    }

    private static boolean areCopies(String first, String second, int[] previous, int[] current) {
        int start = 0;
        int firstEnd = first.length();
        int secondEnd = second.length();
        while (start < firstEnd && first.charAt(start) == second.charAt(start)) {
            start++;
        }
        while (firstEnd > start && first.charAt(firstEnd - 1) == second.charAt(secondEnd - 1)) {
            firstEnd--;
            secondEnd--;
        }
        int rows = firstEnd - start;
        int columns = secondEnd - start;
        if (columns <= LIMIT) {
            return true;
        }

        for (int j = 0; j <= LIMIT; j++) {
            previous[j] = j;
        }
        // Values outside the active diagonal band cannot produce a match.
        int outside = LIMIT + 1;
        previous[outside] = outside;
        for (int i = 1; i <= rows; i++) {
            int from = Math.max(1, i - LIMIT);
            int to = Math.min(columns, i + LIMIT);
            current[from - 1] = from == 1 ? i : outside;
            if (to < columns) {
                current[to + 1] = outside;
            }

            int rowMinimum = current[from - 1];
            char left = first.charAt(start + i - 1);
            for (int j = from; j <= to; j++) {
                int substitution = previous[j - 1] + (left == second.charAt(start + j - 1) ? 0 : 1);
                int edit = Math.min(previous[j], current[j - 1]) + 1;
                current[j] = Math.min(substitution, edit);
                rowMinimum = Math.min(rowMinimum, current[j]);
            }
            if (rowMinimum > LIMIT) {
                return false;
            }

            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[columns] <= LIMIT;
    }
}
