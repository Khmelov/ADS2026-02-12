package by.it.group510902.ustinov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

// Читает все *.java из src (кроме тестов), удаляет строки package/import
// и обрезает символы с кодом <33 в начале и конце текста.
// Выводит размер в байтах и путь, сортируя по размеру и пути.
// Работа идёт напрямую по байтам UTF-8: это быстро и не даёт
// MalformedInputException на файлах с некорректной кодировкой.
public class SourceScannerA {

    private static final byte[] TEST_ANNOTATION = ascii("@Test");
    private static final byte[] JUNIT_TEST = ascii("org.junit.Test");
    private static final byte[] PACKAGE = ascii("package");
    private static final byte[] IMPORT = ascii("import");

    static class FileInfo {
        final String relPath;
        final int size;

        FileInfo(String relPath, int size) {
            this.relPath = relPath;
            this.size = size;
        }
    }

    public static void main(String[] args) {
        Path root = Paths.get(System.getProperty("user.dir"), "src");
        List<FileInfo> results = processAll(root);

        results.sort(Comparator.comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.relPath));

        StringBuilder out = new StringBuilder(results.size() * 64);
        for (FileInfo info : results) {
            out.append(info.size).append(' ').append(info.relPath).append('\n');
        }
        FastOutput.print(out.toString());
    }

    // Параллельный обход с обработкой файлов прямо в задачах обхода:
    // чтение файлов идёт одновременно с обходом подкаталогов.
    private static List<FileInfo> processAll(Path root) {
        Queue<FileInfo> found = new ConcurrentLinkedQueue<>();
        ForkJoinPool pool = new ForkJoinPool(Math.max(4,
                Runtime.getRuntime().availableProcessors() * 2));
        try {
            pool.invoke(new RecursiveAction() {
                @Override
                protected void compute() {
                    walkDirectory(root, root.toFile(), found);
                }
            });
        } finally {
            pool.shutdown();
        }
        return new ArrayList<>(found);
    }

    private static void walkDirectory(Path root, File dir, Queue<FileInfo> out) {
        File[] entries = dir.listFiles();
        if (entries == null) {
            return;
        }
        List<File> subdirs = new ArrayList<>();
        for (File entry : entries) {
            if (entry.isDirectory()) {
                subdirs.add(entry);
            } else if (entry.getName().endsWith(".java")) {
                FileInfo info = process(root, entry.toPath());
                if (info != null) {
                    out.add(info);
                }
            }
        }
        if (subdirs.size() == 1) {
            walkDirectory(root, subdirs.get(0), out);
            return;
        }
        List<RecursiveAction> tasks = new ArrayList<>(subdirs.size());
        for (File subdir : subdirs) {
            RecursiveAction task = new RecursiveAction() {
                @Override
                protected void compute() {
                    walkDirectory(root, subdir, out);
                }
            };
            task.fork();
            tasks.add(task);
        }
        for (RecursiveAction task : tasks) {
            task.join();
        }
    }

    private static FileInfo process(Path root, Path path) {
        try {
            byte[] raw = Files.readAllBytes(path);
            if (containsAscii(raw, TEST_ANNOTATION) || containsAscii(raw, JUNIT_TEST)) {
                return null;
            }

            int n = raw.length;
            int outPos = 0;
            int firstNonControl = -1;
            int lastNonControl = -1;

            int i = 0;
            while (i < n) {
                int nl = indexOfNewline(raw, i, n);
                int lineEnd = (nl < 0) ? n : nl;
                int contentEnd = lineEnd;
                if (contentEnd > i && raw[contentEnd - 1] == '\r') {
                    contentEnd--;
                }

                if (!isPackageOrImportLine(raw, i, contentEnd)) {
                    for (int k = i; k < contentEnd; k++) {
                        int b = raw[k] & 0xFF;
                        if (b >= 33) {
                            if (firstNonControl < 0) {
                                firstNonControl = outPos;
                            }
                            lastNonControl = outPos;
                        }
                        outPos++;
                    }
                    outPos++; // добавленный '\n'
                }

                i = (nl < 0) ? n : nl + 1;
            }

            int size = (firstNonControl < 0) ? 0 : (lastNonControl - firstNonControl + 1);
            return new FileInfo(root.relativize(path).toString(), size);
        } catch (IOException e) {
            return null;
        }
    }

    private static int indexOfNewline(byte[] data, int from, int end) {
        for (int i = from; i < end; i++) {
            if (data[i] == '\n') {
                return i;
            }
        }
        return -1;
    }

    private static boolean isPackageOrImportLine(byte[] data, int start, int end) {
        int i = start;
        while (i < end && (data[i] & 0xFF) <= 32) {
            i++;
        }
        if (matchesAscii(data, i, end, PACKAGE)) {
            int p = i + PACKAGE.length;
            return p >= end || (data[p] & 0xFF) <= 32 || data[p] == ';';
        }
        if (matchesAscii(data, i, end, IMPORT)) {
            int p = i + IMPORT.length;
            return p >= end || (data[p] & 0xFF) <= 32 || data[p] == ';';
        }
        return false;
    }

    private static boolean matchesAscii(byte[] data, int pos, int end, byte[] word) {
        if (pos + word.length > end) {
            return false;
        }
        for (int k = 0; k < word.length; k++) {
            if (data[pos + k] != word[k]) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsAscii(byte[] data, byte[] pattern) {
        int limit = data.length - pattern.length;
        byte first = pattern[0];
        outer:
        for (int i = 0; i <= limit; i++) {
            if (data[i] != first) {
                continue;
            }
            for (int k = 1; k < pattern.length; k++) {
                if (data[i + k] != pattern[k]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    private static byte[] ascii(String s) {
        byte[] bytes = new byte[s.length()];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) s.charAt(i);
        }
        return bytes;
    }
}
