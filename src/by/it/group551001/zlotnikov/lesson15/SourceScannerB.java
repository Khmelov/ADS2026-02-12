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
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SourceScannerB {

    private static final int NORMAL = 0;
    private static final int STRING = 1;
    private static final int CHAR = 2;
    private static final int LINE_COMMENT = 3;
    private static final int BLOCK_COMMENT = 4;

    private static final class FileTask {
        final Path path;
        final int size;

        FileTask(Path path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    private static final class FileEntry {
        final int size;
        final String path;

        FileEntry(int size, String path) {
            this.size = size;
            this.path = path;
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

    private static int utf8ByteLength(CharSequence s, int start, int end) {
        int bytes = 0;
        for (int i = start; i < end; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                bytes++;
            } else if (c < 0x800) {
                bytes += 2;
            } else if (Character.isHighSurrogate(c) && i + 1 < end && Character.isLowSurrogate(s.charAt(i + 1))) {
                bytes += 4;
                i++;
            } else if (Character.isSurrogate(c)) {
                bytes++;
            } else {
                bytes += 3;
            }
        }
        return bytes;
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

    private static int processByteSize(String text) {
        String noComments = stripComments(text);
        int len = noComments.length();
        StringBuilder sb = new StringBuilder(len);

        int i = 0;
        while (i < len) {
            int lineEnd = noComments.indexOf('\n', i);
            int nextStart = (lineEnd == -1) ? len : lineEnd + 1;
            int contentEnd = (lineEnd == -1) ? len : lineEnd;

            int k = i;
            boolean hasVisible = false;
            while (k < contentEnd) {
                char ch = noComments.charAt(k);
                if (ch >= 33) {
                    hasVisible = true;
                    break;
                }
                k++;
            }

            if (hasVisible) {
                boolean isPackageOrImport =
                        noComments.startsWith("package ", k) ||
                        noComments.startsWith("package\t", k) ||
                        noComments.startsWith("import ", k) ||
                        noComments.startsWith("import\t", k);
                if (!isPackageOrImport) {
                    sb.append(noComments, i, nextStart);
                }
            }
            i = nextStart;
        }

        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }
        return utf8ByteLength(sb, start, end);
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

        List<FileEntry> entries = new ArrayList<>(tasks.size());
        if (!tasks.isEmpty()) {
            int threads = Math.max(8, Runtime.getRuntime().availableProcessors() * 2);
            int chunkSize = Math.max(1, (tasks.size() + threads - 1) / threads);
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            try {
                List<Callable<List<FileEntry>>> callables = new ArrayList<>(threads);
                for (int start = 0; start < tasks.size(); start += chunkSize) {
                    int from = start;
                    int to = Math.min(tasks.size(), start + chunkSize);
                    callables.add(() -> {
                        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                                .onMalformedInput(CodingErrorAction.IGNORE)
                                .onUnmappableCharacter(CodingErrorAction.IGNORE);
                        List<FileEntry> local = new ArrayList<>(to - from);
                        for (int idx = from; idx < to; idx++) {
                            FileTask task = tasks.get(idx);
                            try {
                                byte[] bytes = readFileBytes(task);
                                decoder.reset();
                                String text = decoder.decode(ByteBuffer.wrap(bytes)).toString();
                                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                    continue;
                                }
                                int byteSize = processByteSize(text);
                                String relPath = root.relativize(task.path).toString();
                                local.add(new FileEntry(byteSize, relPath));
                            } catch (IOException ignored) {
                            }
                        }
                        return local;
                    });
                }
                List<Future<List<FileEntry>>> futures = pool.invokeAll(callables);
                for (Future<List<FileEntry>> f : futures) {
                    entries.addAll(f.get());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                throw new RuntimeException(e.getCause());
            } finally {
                pool.shutdown();
            }
        }

        entries.sort(Comparator.comparingInt((FileEntry e) -> e.size)
                .thenComparing(e -> e.path));

        StringBuilder out = new StringBuilder(entries.size() * 48);
        for (FileEntry entry : entries) {
            out.append(entry.size).append(' ').append(entry.path).append('\n');
        }
        System.out.print(out);
    }
}
