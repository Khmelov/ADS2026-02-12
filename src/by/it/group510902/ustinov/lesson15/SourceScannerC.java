package by.it.group510902.ustinov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;
import java.util.concurrent.RecursiveAction;

// Читает все *.java из src (кроме тестов), удаляет package/import,
// комментарии, заменяет последовательности символов <33 на пробел и делает trim.
// Находит копии по расстоянию Левенштейна < 10 и выводит пути файлов с копиями.
public class SourceScannerC {

    private static final int MAX_EDITS = 9; // копии: число правок < 10
    private static final byte[] TEST_ANNOTATION = ascii("@Test");
    private static final byte[] JUNIT_TEST = ascii("org.junit.Test");
    private static final byte[] PACKAGE = ascii("package");
    private static final byte[] IMPORT = ascii("import");

    static class Item {
        final String relPath;
        final String text;
        final int[] charCounts = new int[256];

        Item(String relPath, String text) {
            this.relPath = relPath;
            this.text = text;
            for (int i = 0; i < text.length(); i++) {
                charCounts[text.charAt(i) & 0xFF]++;
            }
        }
    }

    public static void main(String[] args) {
        Path root = Paths.get(System.getProperty("user.dir"), "src");
        List<Item> items = processAll(root);

        // Сортировка по длине: пары с |lenA-lenB| > MAX_EDITS заведомо не копии
        items.sort((a, b) -> Integer.compare(a.text.length(), b.text.length()));
        int n = items.size();
        Item[] arr = items.toArray(new Item[0]);

        ConcurrentMap<String, Set<String>> copies = new ConcurrentHashMap<>();

        int threads = Math.max(4, Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<?>> futures = new ArrayList<>();
        int chunk = (n + threads - 1) / threads;
        for (int t = 0; t < threads; t++) {
            int from = t * chunk;
            int to = Math.min(n, from + chunk);
            futures.add(executor.submit(() -> {
                for (int i = from; i < to; i++) {
                    Item a = arr[i];
                    int lenA = a.text.length();
                    for (int j = i + 1; j < n; j++) {
                        Item b = arr[j];
                        if (b.text.length() - lenA > MAX_EDITS) {
                            break;
                        }
                        if (!charCountsClose(a.charCounts, b.charCounts, MAX_EDITS)) {
                            continue;
                        }
                        if (isCopy(a.text, b.text, MAX_EDITS)) {
                            copies.computeIfAbsent(a.relPath, k -> new ConcurrentSkipListSet<>())
                                    .add(b.relPath);
                            copies.computeIfAbsent(b.relPath, k -> new ConcurrentSkipListSet<>())
                                    .add(a.relPath);
                        }
                    }
                }
            }));
        }
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        executor.shutdown();

        List<String> files = new ArrayList<>(copies.keySet());
        Collections.sort(files);

        StringBuilder out = new StringBuilder();
        for (String file : files) {
            out.append(file).append('\n');
            for (String copy : copies.get(file)) {
                out.append(copy).append('\n');
            }
        }
        FastOutput.print(out.toString());
    }

    private static List<Item> processAll(Path root) {
        Queue<Item> found = new ConcurrentLinkedQueue<>();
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

    private static void walkDirectory(Path root, File dir, Queue<Item> out) {
        File[] entries = dir.listFiles();
        if (entries == null) {
            return;
        }
        List<File> subdirs = new ArrayList<>();
        for (File entry : entries) {
            if (entry.isDirectory()) {
                subdirs.add(entry);
            } else if (entry.getName().endsWith(".java")) {
                Item item = process(root, entry.toPath());
                if (item != null) {
                    out.add(item);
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

    // Нижняя оценка расстояния Левенштейна по разности частот символов:
    // одна правка меняет L1-расстояние не более чем на 2
    private static boolean charCountsClose(int[] a, int[] b, int max) {
        int diff = 0;
        int limit = 2 * max;
        for (int i = 0; i < a.length; i++) {
            diff += Math.abs(a[i] - b[i]);
            if (diff > limit) {
                return false;
            }
        }
        return true;
    }

    private static Item process(Path root, Path path) {
        try {
            byte[] raw = Files.readAllBytes(path);
            if (containsAscii(raw, TEST_ANNOTATION) || containsAscii(raw, JUNIT_TEST)) {
                return null;
            }

            byte[] stripped = stripPackageAndImports(raw);
            byte[] withoutComments = new byte[stripped.length];
            int commentLen = removeComments(stripped, stripped.length, withoutComments);
            byte[] normalized = new byte[commentLen];
            int normalizedLen = normalizeToLine(withoutComments, commentLen, normalized);

            String text = new String(normalized, 0, normalizedLen, StandardCharsets.UTF_8);
            return new Item(root.relativize(path).toString(), text);
        } catch (IOException e) {
            return null;
        }
    }

    private static byte[] stripPackageAndImports(byte[] raw) {
        byte[] out = new byte[raw.length + 1];
        int len = 0;
        int n = raw.length;
        int i = 0;
        while (i < n) {
            int nl = indexOfNewline(raw, i, n);
            int lineEnd = (nl < 0) ? n : nl;
            int contentEnd = lineEnd;
            if (contentEnd > i && raw[contentEnd - 1] == '\r') {
                contentEnd--;
            }
            if (!isPackageOrImportLine(raw, i, contentEnd)) {
                int lineLength = contentEnd - i;
                System.arraycopy(raw, i, out, len, lineLength);
                len += lineLength;
                out[len++] = '\n';
            }
            i = (nl < 0) ? n : nl + 1;
        }
        return java.util.Arrays.copyOf(out, len);
    }

    private static int removeComments(byte[] in, int len, byte[] out) {
        int outLen = 0;
        int i = 0;
        boolean inBlock = false;
        boolean inLine = false;
        boolean inString = false;
        boolean inChar = false;

        while (i < len) {
            int b = in[i] & 0xFF;
            if (inLine) {
                if (b == '\n' || b == '\r') {
                    inLine = false;
                    out[outLen++] = (byte) b;
                }
            } else if (inBlock) {
                if (b == '*' && i + 1 < len && (in[i + 1] & 0xFF) == '/') {
                    inBlock = false;
                    i++;
                }
            } else if (inString) {
                out[outLen++] = (byte) b;
                if (b == '\\' && i + 1 < len) {
                    out[outLen++] = in[i + 1];
                    i++;
                } else if (b == '"') {
                    inString = false;
                }
            } else if (inChar) {
                out[outLen++] = (byte) b;
                if (b == '\\' && i + 1 < len) {
                    out[outLen++] = in[i + 1];
                    i++;
                } else if (b == '\'') {
                    inChar = false;
                }
            } else {
                if (b == '/' && i + 1 < len && (in[i + 1] & 0xFF) == '/') {
                    inLine = true;
                    i++;
                } else if (b == '/' && i + 1 < len && (in[i + 1] & 0xFF) == '*') {
                    inBlock = true;
                    i++;
                } else {
                    out[outLen++] = (byte) b;
                    if (b == '"') {
                        inString = true;
                    } else if (b == '\'') {
                        inChar = true;
                    }
                }
            }
            i++;
        }
        return outLen;
    }

    // Последовательности байтов <33 заменяются одним пробелом, затем trim
    private static int normalizeToLine(byte[] in, int len, byte[] out) {
        int outLen = 0;
        boolean inLowSequence = false;
        for (int i = 0; i < len; i++) {
            int b = in[i] & 0xFF;
            if (b < 33) {
                if (!inLowSequence) {
                    out[outLen++] = ' ';
                    inLowSequence = true;
                }
            } else {
                out[outLen++] = (byte) b;
                inLowSequence = false;
            }
        }
        int start = 0;
        int end = outLen;
        while (start < end && (out[start] & 0xFF) <= 32) {
            start++;
        }
        while (end > start && (out[end - 1] & 0xFF) <= 32) {
            end--;
        }
        if (start > 0) {
            System.arraycopy(out, start, out, 0, end - start);
        }
        return end - start;
    }

    // Расстояние Левенштейна <= max: ленточная ДП и ранний выход
    static boolean isCopy(String a, String b, int max) {
        if (a.equals(b)) {
            return true;
        }
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) > max) {
            return false;
        }
        if (n > m) {
            String tmp = a;
            a = b;
            b = tmp;
            n = a.length();
            m = b.length();
        }

        int offset = max;
        int width = 2 * max + 1;
        int inf = max + 1;
        int[] prev = new int[width];
        int[] curr = new int[width];

        for (int k = -max; k <= max; k++) {
            int j = k;
            prev[k + offset] = (j < 0 || j > m || j > max) ? inf : j;
        }

        for (int i = 1; i <= n; i++) {
            java.util.Arrays.fill(curr, inf);
            char ca = a.charAt(i - 1);
            int kMin = Math.max(-max, -i);
            int kMax = Math.min(max, m - i);
            int rowMin = inf;
            for (int k = kMin; k <= kMax; k++) {
                int j = i + k;
                int best = inf;
                int diag = prev[k + offset];
                if (j > 0 && diag < inf) {
                    int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                    best = diag + cost;
                }
                if (k + 1 <= max) {
                    int v = prev[k + 1 + offset] + 1;
                    if (v < best) {
                        best = v;
                    }
                }
                if (k - 1 >= -max) {
                    int v = curr[k - 1 + offset] + 1;
                    if (v < best) {
                        best = v;
                    }
                }
                curr[k + offset] = best;
                if (best < rowMin) {
                    rowMin = best;
                }
            }
            if (rowMin > max) {
                return false;
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        int diff = m - n;
        return diff >= -max && diff <= max && prev[diff + offset] <= max;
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
