package by.it.group510902.shimul.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SourceScannerC {

    private record Item(String path, String text) {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        if (!Files.exists(root)) return;

        List<Item> items;
        try (var walk = Files.walk(root)) {
            items = walk.filter(p -> p.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .parallel()
                    .map(file -> process(root, file))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        items.sort(Comparator.comparingInt((Item a) -> a.text().length()).thenComparing(Item::path));

        int n = items.size();
        List<ConcurrentLinkedQueue<String>> copies = IntStream.range(0, n)
                .mapToObj(i -> new ConcurrentLinkedQueue<String>())
                .toList();

        IntStream.range(0, n).parallel().forEach(i -> {
            Item first = items.get(i);
            for (int j = i + 1; j < n; j++) {
                Item second = items.get(j);
                if (second.text().length() - first.text().length() >= 10) break;
                if (isCopy(first.text(), second.text(), 9)) {
                    copies.get(i).add(second.path());
                    copies.get(j).add(first.path());
                }
            }
        });

        Integer[] order = IntStream.range(0, n).boxed()
                .sorted(Comparator.comparing(i -> items.get(i).path()))
                .toArray(Integer[]::new);

        StringBuilder out = new StringBuilder();
        for (int idx : order) {
            if (!copies.get(idx).isEmpty()) {
                out.append(items.get(idx).path()).append(System.lineSeparator());
                copies.get(idx).stream().sorted().forEach(p -> out.append(p).append(System.lineSeparator()));
            }
        }
        System.out.print(out);
    }

    private static Item process(Path root, Path file) {
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
                    .decode(ByteBuffer.wrap(Files.readAllBytes(file)))
                    .toString();

            if (text.contains("@Test") || text.contains("org.junit.Test")) return null;

            text = normalize(removePackageAndImports(removeComments(text)));
            return new Item(root.relativize(file).toString(), text);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean block = false, line = false, str = false, chr = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char next = i + 1 < text.length() ? text.charAt(i + 1) : 0;
            if (line) {
                if (c == '\n' || c == '\r') { line = false; sb.append(c); }
            } else if (block) {
                if (c == '*' && next == '/') { block = false; i++; }
            } else if (str) {
                sb.append(c);
                if (c == '\\' && next != 0) { sb.append(next); i++; }
                else if (c == '"') str = false;
            } else if (chr) {
                sb.append(c);
                if (c == '\\' && next != 0) { sb.append(next); i++; }
                else if (c == '\'') chr = false;
            } else if (c == '/' && next == '/') { line = true; i++; }
            else if (c == '/' && next == '*') { block = true; i++; }
            else {
                sb.append(c);
                if (c == '"') str = true;
                else if (c == '\'') chr = true;
            }
        }
        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, len = text.length();
        while (i < len) {
            int lineStart = i;
            while (i < len && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) i++;
            if (text.startsWith("package ", i) || text.startsWith("package\t", i)
                    || text.startsWith("import ", i) || text.startsWith("import\t", i)) {
                int semi = text.indexOf(';', i);
                i = (semi == -1) ? len : semi + 1;
                if (i < len && text.charAt(i) == '\r') i++;
                if (i < len && text.charAt(i) == '\n') i++;
            } else {
                int nl = text.indexOf('\n', i);
                i = (nl == -1) ? len : nl + 1;
                sb.append(text, lineStart, i);
            }
        }
        return sb.toString();
    }

    private static String normalize(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean prevSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!prevSpace) { sb.append(' '); prevSpace = true; }
            } else {
                sb.append(c);
                prevSpace = false;
            }
        }
        return sb.toString().trim();
    }

    private static boolean isCopy(String first, String second, int limit) {
        if (first.equals(second)) return true;
        int n = first.length(), m = second.length();
        if (Math.abs(n - m) > limit) return false;
        if (n > m) {
            String tmp = first; first = second; second = tmp;
            int t = n; n = m; m = t;
        }
        int width = 2 * limit + 1, inf = limit + 1;
        int[] prev = new int[width], curr = new int[width];
        for (int k = -limit; k <= limit; k++) prev[k + limit] = k < 0 ? inf : k;

        for (int i = 1; i <= n; i++) {
            char c1 = first.charAt(i - 1);
            boolean alive = false;
            for (int k = -limit; k <= limit; k++) {
                int idx = k + limit, j = i + k;
                if (j < 0 || j > m) { curr[idx] = inf; continue; }
                if (j == 0) { curr[idx] = i; alive = true; continue; }
                int val = prev[idx] + (c1 == second.charAt(j - 1) ? 0 : 1);
                if (k + 1 <= limit) val = Math.min(val, prev[idx + 1] + 1);
                if (k - 1 >= -limit) val = Math.min(val, curr[idx - 1] + 1);
                curr[idx] = val;
                if (val <= limit) alive = true;
            }
            if (!alive) return false;
            int[] swap = prev; prev = curr; curr = swap;
        }
        return prev[(m - n) + limit] <= limit;
    }
}