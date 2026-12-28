package by.it.group551002.sikorski.lesson15;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Задание B: как A, но дополнительно удаляются комментарии и пустые строки.
 * Вывод: размер в байтах UTF-8 и путь от src, сортировка по размеру, затем по пути.
 */
public class SourceScannerB {

    private record Entry(int size, String path) {
    }

    public static void main(String[] args) {
        Path root = SourceScan.root();

        List<Entry> entries = SourceScan.readAll(root, text -> {
                    String cleaned = SourceScan.removeDirectives(text);
                    cleaned = SourceScan.removeComments(cleaned);
                    cleaned = cleaned.trim();
                    return SourceScan.removeEmptyLines(cleaned);
                })
                .stream()
                .map(source -> new Entry(SourceScan.utf8Length(source.text()), source.path()))
                .sorted(Comparator.comparingInt(Entry::size).thenComparing(Entry::path))
                .toList();

        StringBuilder output = new StringBuilder();
        for (Entry entry : entries) {
            output.append(entry.size()).append(' ').append(entry.path()).append('\n');
        }
        System.out.print(output);
    }
}
