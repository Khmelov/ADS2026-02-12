package by.it.group510901.parkhomenko.lesson15;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SourceScannerC {
    private static final int MAX_EDITS = 9;
    private static final int TOO_FAR = MAX_EDITS + 1;

    private static final class TextGroup {
        final String text;
        final List<String> paths = new ArrayList<>();
        final List<TextGroup> similar = new ArrayList<>();

        TextGroup(String text) {
            this.text = text;
        }
    }

    public static void main(String[] args) throws IOException {
        Map<String, TextGroup> byText = new HashMap<>();
        for (JavaSources.Source source : JavaSources.read(true)) {
            String text = JavaSources.normalizeSpaces(source.text());
            byText.computeIfAbsent(text, TextGroup::new).paths.add(source.path());
        }
        List<TextGroup> groups = new ArrayList<>(byText.values());
        groups.sort(Comparator.comparingInt(group -> group.text.length()));
        markSimilar(groups);
        printMatches(groups);
    }

    private static void markSimilar(List<TextGroup> groups) {
        int width = 2 * MAX_EDITS + 3;
        int[] previous = new int[width];
        int[] current = new int[width];
        for (int i = 0; i < groups.size(); i++) {
            TextGroup first = groups.get(i);
            for (int j = i + 1; j < groups.size(); j++) {
                TextGroup second = groups.get(j);
                if (second.text.length() - first.text.length() > MAX_EDITS) {
                    break;
                }
                if (isSimilar(first.text, second.text, previous, current)) {
                    first.similar.add(second);
                    second.similar.add(first);
                }
            }
        }
    }

    private static boolean isSimilar(String first, String second, int[] previous, int[] current) {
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
        if (rows == 0) {
            return columns <= MAX_EDITS;
        }

        int center = MAX_EDITS + 1;
        Arrays.fill(previous, TOO_FAR);
        for (int column = 0; column <= Math.min(columns, MAX_EDITS); column++) {
            previous[center + column] = column;
        }
        for (int row = 1; row <= rows; row++) {
            Arrays.fill(current, TOO_FAR);
            int best = TOO_FAR;
            if (row <= MAX_EDITS) {
                current[center - row] = row;
                best = row;
            }
            char character = first.charAt(start + row - 1);
            for (int column = Math.max(1, row - MAX_EDITS); column <= Math.min(columns, row + MAX_EDITS); column++) {
                int cell = center + column - row;
                int replace = previous[cell] + (character == second.charAt(start + column - 1) ? 0 : 1);
                int insert = current[cell - 1] + 1;
                int delete = previous[cell + 1] + 1;
                current[cell] = Math.min(replace, Math.min(insert, delete));
                best = Math.min(best, current[cell]);
            }
            if (best > MAX_EDITS) {
                return false;
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[center + columns - rows] <= MAX_EDITS;
    }

    private static void printMatches(List<TextGroup> groups) {
        Map<String, List<String>> byPath = new TreeMap<>();
        for (TextGroup group : groups) {
            if (group.paths.size() == 1 && group.similar.isEmpty()) {
                continue;
            }
            List<String> matches = new ArrayList<>(group.paths);
            for (TextGroup similar : group.similar) {
                matches.addAll(similar.paths);
            }
            matches.sort(String::compareTo);
            for (String path : group.paths) {
                byPath.put(path, matches);
            }
        }
        StringBuilder output = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : byPath.entrySet()) {
            output.append(entry.getKey()).append('\n');
            for (String match : entry.getValue()) {
                if (!match.equals(entry.getKey())) {
                    output.append(match).append('\n');
                }
            }
        }
        System.out.print(output);
    }
}
