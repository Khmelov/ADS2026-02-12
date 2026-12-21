package by.it.group551002.sikorski.lesson15;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Задание A: размер исходников после удаления package/import и крайних
 * символов с кодом < 33. Вывод: размер в байтах UTF-8 и путь от src,
 * сортировка по размеру, затем по пути.
 */
public class SourceScannerA {

    private record Entry(int size, String path) {
    }

    public static void main(String[] args) {
        Path root = SourceScan.root();

        List<Entry> entries = SourceScan.readAll(root, text ->
                        SourceScan.removeDirectives(text).trim())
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
