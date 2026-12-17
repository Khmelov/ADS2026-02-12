package by.it.group551001.zlotnikov.lesson15;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SourceScannerC {

    private static final int NORMAL = 0;
    private static final int STRING = 1;
    private static final int CHAR = 2;
    private static final int LINE_COMMENT = 3;
    private static final int BLOCK_COMMENT = 4;
    private static final int MAX_DIST = 9;

    private static final class FileTask {
        final Path path;
        final int size;

        FileTask(Path path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    private static final class PathAndText {
        final String path;
        final String text;

        PathAndText(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    private static final class UniqueEntry {
        final String text;
        final List<String> paths;
        final short[] freq64;

        UniqueEntry(String text, List<String> paths) {
            this.text = text;
            this.paths = paths;
            this.freq64 = new short[64];
            int len = text.length();
            for (int i = 0; i < len; i++) {
                freq64[text.charAt(i) & 63]++;
            }
        }
    }

    private static byte[] readFileBytes(FileTask task) throws IOException {
        try (FileInputStream fis = new FileInputStream(task.path.toFile())) {
            if (task.size <= 0) {
                return fis.readAllBytes();
            }
            byte[] buf = new byte[task.size];
            int offset = 0;
            while (offset < buf.length) {
                int n = fis.read(buf, offset, buf.length - offset);
                if (n < 0) {
                    return Arrays.copyOf(buf, offset);
                }
                offset += n;
            }
            int extra = fis.read();
            if (extra == -1) {
                return buf;
            }
            byte[] rest = fis.readAllBytes();
            byte[] full = Arrays.copyOf(buf, buf.length + 1 + rest.length);
            full[buf.length] = (byte) extra;
            System.arraycopy(rest, 0, full, buf.length + 1, rest.length);
            return full;
        }
    }

    private static String stripComments(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int state = NORMAL;
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            switch (state) {
                case NORMAL -> {
                    if (c == '"') {
                        sb.append(c);
                        state = STRING;
                    } else if (c == '\'') {
                        sb.append(c);
                        state = CHAR;
                    } else if (c == '/' && i + 1 < len) {
                        char next = text.charAt(i + 1);
                        if (next == '/') {
                            state = LINE_COMMENT;
                            i++;
                        } else if (next == '*') {
                            state = BLOCK_COMMENT;
                            i++;
                        } else {
                            sb.append(c);
                        }
                    } else {
                        sb.append(c);
                    }
                }
                case STRING -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < len) {
                        sb.append(text.charAt(i + 1));
                        i++;
                    } else if (c == '"') {
                        state = NORMAL;
                    }
                }
                case CHAR -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < len) {
                        sb.append(text.charAt(i + 1));
                        i++;
                    } else if (c == '\'') {
                        state = NORMAL;
                    }
                }
                case LINE_COMMENT -> {
                    if (c == '\n') {
                        sb.append('\n');
                        state = NORMAL;
                    }
                }
                case BLOCK_COMMENT -> {
                    if (c == '*' && i + 1 < len && text.charAt(i + 1) == '/') {
                        state = NORMAL;
                        i++;
                    }
                }
            }
        }
        return sb.toString();
    }

    private static String processText(String text) {
        String noComments = stripComments(text);
        int len = noComments.length();
        StringBuilder sb = new StringBuilder(len);
        boolean needSpace = false;
        boolean hasStarted = false;

        int i = 0;
        while (i < len) {
            int lineEnd = noComments.indexOf('\n', i);
            int nextStart = (lineEnd == -1) ? len : lineEnd + 1;
            int contentEnd = (lineEnd == -1) ? len : lineEnd;

            int k = i;
            while (k < contentEnd && noComments.charAt(k) < 33) {
                k++;
            }

            boolean isPackageOrImport = k < contentEnd && (
                    noComments.startsWith("package ", k) ||
                    noComments.startsWith("package\t", k) ||
                    noComments.startsWith("import ", k) ||
                    noComments.startsWith("import\t", k));

            if (!isPackageOrImport) {
                for (int p = i; p < nextStart; p++) {
                    char ch = noComments.charAt(p);
                    if (ch < 33) {
                        if (hasStarted) {
                            needSpace = true;
                        }
                    } else {
                        if (needSpace) {
                            sb.append(' ');
                            needSpace = false;
                        }
                        sb.append(ch);
                        hasStarted = true;
                    }
                }
            }
            i = nextStart;
        }
        return sb.toString();
    }

    private static boolean histogramWithinLimit(short[] fa, short[] fb) {
        int pos = 0;
        int neg = 0;
        for (int k = 0; k < 64; k++) {
            int diff = fa[k] - fb[k];
            if (diff > 0) {
                pos += diff;
                if (pos > MAX_DIST) {
                    return false;
                }
            } else if (diff < 0) {
                neg -= diff;
                if (neg > MAX_DIST) {
                    return false;
                }
            }
        }
        return true;
    }

    private static final class BandedBuffers {
        int[] prev = new int[256];
        int[] curr = new int[256];

        void ensureCapacity(int size) {
            if (prev.length < size) {
                int newCap = Math.max(size, prev.length * 2);
                prev = new int[newCap];
                curr = new int[newCap];
            }
        }
    }

    private static int bandedLevenshtein(String a, String b, BandedBuffers bufs) {
        int lenA = a.length();
        int lenB = b.length();
        int minLen = Math.min(lenA, lenB);

        int pref = 0;
        while (pref < minLen && a.charAt(pref) == b.charAt(pref)) {
            pref++;
        }

        int suff = 0;
        int maxSuff = minLen - pref;
        while (suff < maxSuff && a.charAt(lenA - 1 - suff) == b.charAt(lenB - 1 - suff)) {
            suff++;
        }

        int n = lenA - pref - suff;
        int m = lenB - pref - suff;
        if (n == 0) {
            return m;
        }
        if (m == 0) {
            return n;
        }
        if (Math.abs(n - m) > MAX_DIST) {
            return MAX_DIST + 1;
        }

        bufs.ensureCapacity(m + 1);
        int[] prev = bufs.prev;
        int[] curr = bufs.curr;
        int limitInit = Math.min(m, MAX_DIST);
        for (int j = 0; j <= limitInit; j++) {
            prev[j] = j;
        }

        for (int r = 1; r <= n; r++) {
            int from = Math.max(1, r - MAX_DIST);
            int to = Math.min(m, r + MAX_DIST);
            if (from == 1) {
                curr[0] = r;
            } else {
                curr[from - 1] = MAX_DIST + 1;
            }
            if (r + MAX_DIST <= m) {
                prev[r + MAX_DIST] = MAX_DIST + 1;
            }

            char ac = a.charAt(pref + r - 1);
            int rowMin = MAX_DIST + 1;
            for (int c = from; c <= to; c++) {
                int cost = (ac == b.charAt(pref + c - 1)) ? 0 : 1;
                int val = prev[c - 1] + cost;
                int del = prev[c] + 1;
                int ins = curr[c - 1] + 1;
                if (del < val) {
                    val = del;
                }
                if (ins < val) {
                    val = ins;
                }
                curr[c] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }
            if (rowMin > MAX_DIST) {
                return MAX_DIST + 1;
            }

            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m];
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir")
                + File.separator + "src" + File.separator);

        List<FileTask> tasks = new ArrayList<>(8192);
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (attrs.isRegularFile() && file.getFileName().toString().endsWith(".java")) {
                        long sz = attrs.size();
                        tasks.add(new FileTask(file, sz > Integer.MAX_VALUE ? 0 : (int) sz));
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, List<String>> textToPaths = new HashMap<>(8192);
        int threads = Math.max(8, Runtime.getRuntime().availableProcessors() * 2);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Integer>[] adj;
        UniqueEntry[] entries;
        int uniqueCount;
        try {
            if (!tasks.isEmpty()) {
                int chunkSize = Math.max(1, (tasks.size() + threads - 1) / threads);
                List<Callable<List<PathAndText>>> callables = new ArrayList<>(threads);
                for (int start = 0; start < tasks.size(); start += chunkSize) {
                    int from = start;
                    int to = Math.min(tasks.size(), start + chunkSize);
                    callables.add(() -> {
                        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                                .onMalformedInput(CodingErrorAction.IGNORE)
                                .onUnmappableCharacter(CodingErrorAction.IGNORE);
                        List<PathAndText> local = new ArrayList<>(to - from);
                        for (int idx = from; idx < to; idx++) {
                            FileTask task = tasks.get(idx);
                            try {
                                byte[] bytes = readFileBytes(task);
                                decoder.reset();
                                String text = decoder.decode(ByteBuffer.wrap(bytes)).toString();
                                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                    continue;
                                }
                                String normalized = processText(text);
                                String relPath = root.relativize(task.path).toString();
                                local.add(new PathAndText(relPath, normalized));
                            } catch (IOException ignored) {
                            }
                        }
                        return local;
                    });
                }
                List<Future<List<PathAndText>>> futures = pool.invokeAll(callables);
                for (Future<List<PathAndText>> f : futures) {
                    for (PathAndText pt : f.get()) {
                        textToPaths.computeIfAbsent(pt.text, k -> new ArrayList<>(1)).add(pt.path);
                    }
                }
            }

            uniqueCount = textToPaths.size();
            entries = new UniqueEntry[uniqueCount];
            int idx = 0;
            for (Map.Entry<String, List<String>> entry : textToPaths.entrySet()) {
                List<String> paths = entry.getValue();
                if (paths.size() > 1) {
                    Collections.sort(paths);
                }
                entries[idx++] = new UniqueEntry(entry.getKey(), paths);
            }

            Arrays.sort(entries, Comparator.comparingInt(e -> e.text.length()));

            @SuppressWarnings("unchecked")
            List<Integer>[] adjArr = new List[uniqueCount];
            adj = adjArr;
            for (int i = 0; i < uniqueCount; i++) {
                adj[i] = new ArrayList<>(0);
            }

            if (uniqueCount > 1) {
                List<Callable<List<int[]>>> pairTasks = new ArrayList<>(threads);
                for (int t = 0; t < threads; t++) {
                    int workerId = t;
                    pairTasks.add(() -> {
                        BandedBuffers bufs = new BandedBuffers();
                        List<int[]> localPairs = new ArrayList<>();
                        for (int i = workerId; i < uniqueCount; i += threads) {
                            UniqueEntry ei = entries[i];
                            int lenI = ei.text.length();
                            for (int j = i + 1; j < uniqueCount; j++) {
                                UniqueEntry ej = entries[j];
                                if (ej.text.length() - lenI > MAX_DIST) {
                                    break;
                                }
                                if (!histogramWithinLimit(ei.freq64, ej.freq64)) {
                                    continue;
                                }
                                if (bandedLevenshtein(ei.text, ej.text, bufs) <= MAX_DIST) {
                                    localPairs.add(new int[]{i, j});
                                }
                            }
                        }
                        return localPairs;
                    });
                }
                List<Future<List<int[]>>> pairFutures = pool.invokeAll(pairTasks);
                for (Future<List<int[]>> f : pairFutures) {
                    for (int[] pair : f.get()) {
                        adj[pair[0]].add(pair[1]);
                        adj[pair[1]].add(pair[0]);
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e.getCause());
        } finally {
            pool.shutdown();
        }

        TreeMap<String, List<String>> fileToCopies = new TreeMap<>();
        for (int i = 0; i < uniqueCount; i++) {
            List<String> samePaths = entries[i].paths;
            List<Integer> neighbors = adj[i];
            if (samePaths.size() <= 1 && neighbors.isEmpty()) {
                continue;
            }
            for (String p : samePaths) {
                List<String> copies = new ArrayList<>(samePaths.size() - 1 + neighbors.size());
                for (String other : samePaths) {
                    if (!other.equals(p)) {
                        copies.add(other);
                    }
                }
                for (int nb : neighbors) {
                    copies.addAll(entries[nb].paths);
                }
                Collections.sort(copies);
                fileToCopies.put(p, copies);
            }
        }

        StringBuilder out = new StringBuilder(fileToCopies.size() * 96);
        for (Map.Entry<String, List<String>> entry : fileToCopies.entrySet()) {
            out.append(entry.getKey()).append('\n');
            for (String copy : entry.getValue()) {
                out.append(copy).append('\n');
            }
        }
        System.out.print(out);
    }
}
