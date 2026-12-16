package by.it.group551003.kovalchuk.lesson15;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class FileInfo {
        private final String path;
        private final int size;

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }

        public String getPath() {
            return path;
        }

        public int getSize() {
            return size;
        }
    }

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<Path> files;
        try (Stream<Path> stream = Files.walk(srcPath)) {
            files = stream.filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        ForkJoinPool pool = new ForkJoinPool(32);
        List<FileInfo> fileInfos;
        try {
            fileInfos = pool.submit(() -> files.parallelStream()
                    .map(path -> {
                        try {
                            String content = readFiltered(Files.readAllBytes(path));
                            if (content == null) {
                                return null;
                            }
                            String processed = trimControlChars(content);
                            int size = processed.getBytes(StandardCharsets.UTF_8).length;
                            return new FileInfo(srcPath.relativize(path).toString(), size);
                        } catch (IOException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ArrayList::new))
            ).get();
        } finally {
            pool.shutdown();
        }

        fileInfos.sort(Comparator.comparingInt(FileInfo::getSize).thenComparing(FileInfo::getPath));

        StringBuilder out = new StringBuilder(fileInfos.size() * 80);
        for (FileInfo info : fileInfos) {
            out.append(info.getSize()).append(' ').append(info.getPath()).append('\n');
        }
        byte[] bytes = out.toString().getBytes(StandardCharsets.UTF_8);
        System.out.write(bytes, 0, bytes.length);
        System.out.flush();
    }

    private static String readFiltered(byte[] data) throws IOException {
        StringBuilder sb = new StringBuilder(data.length);
        var decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new ByteArrayInputStream(data), decoder))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains("@Test") || line.contains("org.junit.Test")) {
                    return null;
                }
                String t = line.trim();
                if (!t.startsWith("package") && !t.startsWith("import")) {
                    sb.append(line).append('\n');
                }
            }
        }
        return sb.toString();
    }

    private static String trimControlChars(String text) {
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