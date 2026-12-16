package by.it.group510901.kostykovich.lesson15;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {
    private static final int COPY_LIMIT = 10;

    private record Source(String path, String text, List<String> copies) {}

    public static void main(String[] args) throws IOException {
        List<Source> sources = new ArrayList<>();
        SourceScannerA.scanSources((path, source) -> sources.add(
                new Source(path, normalize(SourceScannerA.clean(source, true)), new ArrayList<>())));

        sources.sort(Comparator.comparingInt(source -> source.text().length()));
        if (!sources.isEmpty()) {
            int maxLength = sources.get(sources.size() - 1).text().length();
            int[] previousRow = new int[maxLength + 1];
            int[] currentRow = new int[maxLength + 1];
            for (int i = 0; i < sources.size(); i++) {
                Source first = sources.get(i);
                for (int j = i + 1; j < sources.size(); j++) {
                    Source second = sources.get(j);
                    if (second.text().length() - first.text().length() >= COPY_LIMIT) {
                        break;
                    }
                    if (areCopies(first.text(), second.text(), previousRow, currentRow)) {
                        first.copies().add(second.path());
                        second.copies().add(first.path());
                    }
                }
            }
        }

        sources.sort(Comparator.comparing(Source::path));
        for (Source source : sources) {
            if (!source.copies().isEmpty()) {
                System.out.println(source.path());
                source.copies().sort(Comparator.naturalOrder());
                for (String copy : source.copies()) {
                    System.out.println(copy);
                }
            }
        }
    }

    private static String normalize(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean needsSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character < 33) {
                needsSpace = result.length() > 0;
            } else {
                if (needsSpace) {
                    result.append(' ');
                    needsSpace = false;
                }
                result.append(character);
            }
        }
        return result.toString();
    }

    private static boolean areCopies(String first, String second, int[] previous, int[] current) {
        int prefix = 0;
        int firstEnd = first.length();
        int secondEnd = second.length();
        while (prefix < firstEnd && prefix < secondEnd && first.charAt(prefix) == second.charAt(prefix)) {
            prefix++;
        }
        while (firstEnd > prefix && secondEnd > prefix
                && first.charAt(firstEnd - 1) == second.charAt(secondEnd - 1)) {
            firstEnd--;
            secondEnd--;
        }

        int rows = firstEnd - prefix;
        int columns = secondEnd - prefix;
        if (rows == 0 || columns == 0) {
            return rows + columns < COPY_LIMIT;
        }

        for (int column = 0; column <= Math.min(columns, COPY_LIMIT); column++) {
            previous[column] = column;
        }

        int maxEdits = COPY_LIMIT - 1;
        for (int row = 1; row <= rows; row++) {
            int from = Math.max(1, row - maxEdits);
            int to = Math.min(columns, row + maxEdits);
            current[from - 1] = from == 1 ? row : COPY_LIMIT;
            if (to < columns) {
                current[to + 1] = COPY_LIMIT;
            }

            int minEdits = current[from - 1];
            char character = first.charAt(prefix + row - 1);
            for (int column = from; column <= to; column++) {
                int substitution = character == second.charAt(prefix + column - 1) ? 0 : 1;
                int replace = previous[column - 1] + substitution;
                int insert = current[column - 1] + 1;
                int delete = previous[column] + 1;
                current[column] = Math.min(replace, Math.min(insert, delete));
                minEdits = Math.min(minEdits, current[column]);
            }
            if (minEdits >= COPY_LIMIT) {
                return false;
            }

            int[] temporary = previous;
            previous = current;
            current = temporary;
        }
        return previous[columns] < COPY_LIMIT;
    }
}
