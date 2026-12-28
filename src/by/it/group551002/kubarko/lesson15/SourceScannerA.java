package by.it.group551002.kubarko.lesson15;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class SourceScannerA {

    private record FileInfo(String path, int size) {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<FileInfo> results;
        // Чтение файлов блокирует потоки, поэтому используем до двух потоков на процессор.
        int workers = Math.min(32, 2 * Runtime.getRuntime().availableProcessors());
        try (ForkJoinPool pool = new ForkJoinPool(workers)) {
            results = pool.invoke(new ScanDirectory(root, root));
        } catch (UncheckedIOException error) {
            throw error.getCause();
        }
        results.sort(Comparator.comparingInt(FileInfo::size).thenComparing(FileInfo::path));

        StringBuilder output = new StringBuilder();
        String lineSeparator = System.lineSeparator();
        for (FileInfo file : results) {
            output.append(file.size()).append(' ').append(file.path()).append(lineSeparator);
        }
        System.out.print(output);
    }

    private static final class ScanDirectory extends RecursiveTask<List<FileInfo>> {
        private final Path root;
        private final Path directory;

        private ScanDirectory(Path root, Path directory) {
            this.root = root;
            this.directory = directory;
        }

        @Override
        protected List<FileInfo> compute() {
            List<ScanDirectory> children = new ArrayList<>();
            List<FileInfo> files = new ArrayList<>();
            try (var entries = Files.newDirectoryStream(directory)) {
                for (Path entry : entries) {
                    if (Files.isDirectory(entry, LinkOption.NOFOLLOW_LINKS)) {
                        ScanDirectory child = new ScanDirectory(root, entry);
                        child.fork();
                        children.add(child);
                    } else if (entry.toString().endsWith(".java") && Files.isRegularFile(entry)) {
                        FileInfo file = readSource(root, entry);
                        if (file != null) {
                            files.add(file);
                        }
                    }
                }
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
            // Последние задачи чаще остаются в очереди этого потока.
            for (int i = children.size() - 1; i >= 0; i--) {
                files.addAll(children.get(i).join());
            }
            return files;
        }
    }

    private static FileInfo readSource(Path root, Path path) {
        try {
            String text = readText(path);
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }

            String processed = trimText(removePackageAndImports(text));
            return new FileInfo(root.relativize(path).toString(),
                    processed.getBytes(StandardCharsets.UTF_8).length);
        } catch (IOException ignored) {
            return null;
        }
    }

    private static String readText(Path path) throws IOException {
        try {
            return Files.readString(path);
        } catch (CharacterCodingException ignored) {
            // Сохраняем обработку файлов, в которых встречается битый UTF-8.
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
                    .decode(ByteBuffer.wrap(Files.readAllBytes(path)))
                    .toString();
        }
    }

    // Удаляет строки package и import за O(n)
    private static String removePackageAndImports(String text) {

        int n = text.length();
        StringBuilder result = new StringBuilder(n);

        int pos = 0;

        while (pos < n) {

            int end = pos;

            // Ищем конец строки
            while (end < n
                    && text.charAt(end) != '\n'
                    && text.charAt(end) != '\r') {
                end++;
            }

            // Определяем начало следующей строки
            int next = end;

            if (next < n && text.charAt(next) == '\r') {
                next++;
            }

            if (next < n && text.charAt(next) == '\n') {
                next++;
            }

            // Пропускаем пробелы и табуляции в начале строки
            int first = pos;

            while (first < end && text.charAt(first) <= ' ') {
                first++;
            }

            // Проверяем package и import
            boolean isPackage = startsWithWord(text, first, end, "package");
            boolean isImport = startsWithWord(text, first, end, "import");

            // Сохраняем остальные строки
            if (!isPackage && !isImport) {
                result.append(text, pos, next);
            }

            pos = next;
        }

        return result.toString();
    }

    // Проверяет, начинается ли строка с заданного слова
    private static boolean startsWithWord(
            String text, int start, int end, String word) {

        int wordLength = word.length();

        if (start + wordLength > end) {
            return false;
        }

        if (!text.startsWith(word, start)) {
            return false;
        }

        return start + wordLength == end
                || Character.isWhitespace(text.charAt(start + wordLength));
    }

    // Удаляет символы с кодом < 33 по краям текста
    private static String trimText(String text) {

        int start = 0;
        int end = text.length();

        while (start < end && text.charAt(start) < 33) {
            start++;
        }

        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }

        return text.substring(start, end);
    }
}
