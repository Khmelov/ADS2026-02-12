package by.it.group551002.rybik.lesson15;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

    public class SourceScannerA {

        private static final class Item {
            final String path;
            final int size;

            Item(String path, int size) {
                this.path = path;
                this.size = size;
            }
        }

        private static Item process(Path root, Path file) {
            String content;
            try {
                CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.IGNORE)
                        .onUnmappableCharacter(CodingErrorAction.IGNORE);
                CharBuffer cb = decoder.decode(ByteBuffer.wrap(Files.readAllBytes(file)));
                content = cb.toString();
            }
            catch (Exception e) {
                return null;
            }
            if (content.contains("@Test") || content.contains("org.junit.Test"))
                return null;
            int len = content.length();
            StringBuilder sb = new StringBuilder(len);
            int lineStart = 0;
            for (int i = 0; i <= len; i++) {
                if (i == len || content.charAt(i) == '\n') {
                    int idx = lineStart;
                    while (idx < i && content.charAt(idx) <= ' ') idx++;
                    boolean skip = false;
                    if (i - idx >= 8 && content.startsWith("package", idx) && content.charAt(idx + 7) <= ' ')
                        skip = true;
                    if (i - idx >= 7 && content.startsWith("import", idx) && content.charAt(idx + 6) <= ' ')
                        skip = true;
                    if (!skip) {
                        sb.append(content, lineStart, i);
                        if (i < len) sb.append('\n');
                    }
                    lineStart = i + 1;
                }
            }
            int left = 0;
            int right = sb.length() - 1;
            while (left <= right && sb.charAt(left) < 33)
                left++;
            while (right >= left && sb.charAt(right) < 33)
                right--;
            int size = 0;
            for (int i = left; i <= right; i++) {
                char c = sb.charAt(i);
                if (c < 0x80)
                    size += 1;
                else if (c < 0x800)
                    size += 2;
                else if (Character.isHighSurrogate(c) && i < right
                        && Character.isLowSurrogate(sb.charAt(i + 1))) {
                    size += 4;
                    i++;
                }
                else size += 3;
            }
            String rel = root.relativize(file).toString();
            return new Item(rel, size);
        }

        public static void main(String[] args) throws Exception {
            Path root = Paths.get(System.getProperty("user.dir"), "src");
            if (!Files.isDirectory(root))
                return;
            List<Path> files = new ArrayList<>();
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (file.getFileName().toString().endsWith(".java"))
                        files.add(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
            List<Item> items = files.parallelStream()
                    .map(p -> process(root, p))
                    .filter(i -> i != null)
                    .collect(Collectors.toList());
            items.sort(Comparator.<Item>comparingInt(i -> i.size).thenComparing(i -> i.path));
            StringBuilder out = new StringBuilder();
            for (Item it : items) {
                out.append(it.size).append(' ').append(it.path).append('\n');
            }
            System.out.print(out);
        }
}
