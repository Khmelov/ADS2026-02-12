package by.it.group510901.derebchinskii.lesson15;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {
    private static final int LIMIT = 9;
    private static final int BUCKETS = 32;

    private record Sample(String path, String text, int[] counts, List<String> copies) {
        Sample(SourceFiles.Source source) {
            this(source.path(), JavaSource.collapseWhitespace(source.text()), new int[BUCKETS], new ArrayList<>());
            for (int i = 0; i < text.length(); i++) counts[(text.charAt(i) * 13) & (BUCKETS - 1)]++;
        }
    }

    public static void main(String[] args) {
        List<Sample> samples = new ArrayList<>();
        for (SourceFiles.Source source : SourceFiles.read(true)) samples.add(new Sample(source));
        samples.sort(Comparator.comparingInt(sample -> sample.text().length()));

        int longest = samples.isEmpty() ? 0 : samples.getLast().text().length();
        int[] previous = new int[longest + 1];
        int[] current = new int[longest + 1];
        for (int i = 0; i < samples.size(); i++) {
            Sample first = samples.get(i);
            for (int j = i + 1; j < samples.size(); j++) {
                Sample second = samples.get(j);
                if (second.text().length() - first.text().length() > LIMIT) break;
                if (canMatch(first, second) && near(first.text(), second.text(), previous, current)) {
                    first.copies().add(second.path());
                    second.copies().add(first.path());
                }
            }
        }

        samples.sort(Comparator.comparing(Sample::path));
        StringBuilder output = new StringBuilder();
        for (Sample sample : samples) {
            if (sample.copies().isEmpty()) continue;
            sample.copies().sort(String::compareTo);
            output.append(sample.path()).append('\n');
            for (String copy : sample.copies()) output.append(copy).append('\n');
        }
        System.out.print(output);
    }

    private static boolean canMatch(Sample first, Sample second) {
        // A single edit changes the sum of character-count differences by at most two.
        int difference = 0;
        for (int i = 0; i < BUCKETS; i++) {
            difference += Math.abs(first.counts()[i] - second.counts()[i]);
            if (difference > 2 * LIMIT) return false;
        }
        return true;
    }

    private static boolean near(String first, String second, int[] previous, int[] current) {
        int endFirst = first.length();
        int endSecond = second.length();
        int start = 0;
        while (start < endFirst && first.charAt(start) == second.charAt(start)) start++;
        while (endFirst > start && endSecond > start
                && first.charAt(endFirst - 1) == second.charAt(endSecond - 1)) {
            endFirst--;
            endSecond--;
        }

        int rows = endFirst - start;
        int columns = endSecond - start;
        if (rows == 0) return columns <= LIMIT;
        int overflow = LIMIT + 1;
        int oldRight = Math.min(columns, LIMIT);
        for (int column = 0; column <= oldRight; column++) previous[column] = column;
        if (oldRight < columns) previous[oldRight + 1] = overflow;

        // Only cells within LIMIT of the diagonal can be part of a successful path.
        for (int row = 1; row <= rows; row++) {
            int left = Math.max(1, row - LIMIT);
            int right = Math.min(columns, row + LIMIT);
            current[left - 1] = left == 1 ? row : overflow;
            int minimum = current[left - 1];
            char character = first.charAt(start + row - 1);
            for (int column = left; column <= right; column++) {
                int replace = previous[column - 1] + (character == second.charAt(start + column - 1) ? 0 : 1);
                int insertOrDelete = 1 + Math.min(current[column - 1], previous[column]);
                current[column] = Math.min(replace, insertOrDelete);
                minimum = Math.min(minimum, current[column]);
            }
            if (minimum > LIMIT) return false;
            if (right < columns) current[right + 1] = overflow;
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[columns] <= LIMIT;
    }
}
