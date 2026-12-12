package by.it.group510901.tsimoshenko.lesson15;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int LIMIT = 9;

    private static int distance(String a, String b) {
        int n = a.length();
        int m = b.length();
        int inf = LIMIT + 1;
        if (Math.abs(n - m) > LIMIT) {
            return inf;
        }

        int[] prev = new int[m + 2];
        int[] cur = new int[m + 2];
        Arrays.fill(prev, inf);
        Arrays.fill(cur, inf);
        for (int j = 0; j <= Math.min(m, LIMIT); j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - LIMIT);
            int to = Math.min(m, i + LIMIT);
            cur[from - 1] = (from == 1) ? i : inf;
            int min = cur[from - 1];

            for (int j = from; j <= to; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                int v = prev[j - 1] + cost;
                v = Math.min(v, prev[j] + 1);
                v = Math.min(v, cur[j - 1] + 1);
                cur[j] = Math.min(v, inf);
                min = Math.min(min, cur[j]);
            }
            if (min > LIMIT) {
                return inf;
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return Math.min(prev[m], inf);
    }

    private static String collapseSpaces(String text) {
        StringBuilder sb = new StringBuilder();
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space) {
                    sb.append(' ');
                    space = false;
                }
                sb.append(c);
            }
        }
        if (space) {
            sb.append(' ');
        }
        return sb.toString().trim();
    }

    private static String readText(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, Charset.forName("windows-1251"));
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files;
        try (Stream<Path> stream = Files.walk(root)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<Item> items = new ArrayList<>();
        for (Path file : files) {
            String text = readText(file);

            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            text = removeComments(text);
            text = removePackageAndImports(text);
            text = collapseSpaces(text);

            items.add(new Item(root.relativize(file).toString(), text));
        }

        items.sort((a, b) -> Integer.compare(a.text.length(), b.text.length()));

        Map<String, TreeSet<String>> copies = new TreeMap<>();

        for (int i = 0; i < items.size(); i++) {
            Item a = items.get(i);
            for (int j = i + 1; j < items.size(); j++) {
                Item b = items.get(j);
                if (b.text.length() - a.text.length() > LIMIT) {
                    break;
                }
                if (distance(a.text, b.text) <= LIMIT) {
                    copies.computeIfAbsent(a.path, k -> new TreeSet<>()).add(b.path);
                    copies.computeIfAbsent(b.path, k -> new TreeSet<>()).add(a.path);
                }
            }
        }

        for (Map.Entry<String, TreeSet<String>> e : copies.entrySet()) {
            System.out.println(e.getKey());
            for (String copy : e.getValue()) {
                System.out.println(copy);
            }
            System.out.println();
        }
    }

    private static String removePackageAndImports(String text) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String t = line.trim();
                if (t.startsWith("package ") || t.startsWith("import ")) {
                    continue;
                }
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder();
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (s.startsWith("\"\"\"", i)) {
                int j = i + 3;
                while (j < n && !s.startsWith("\"\"\"", j)) {
                    if (s.charAt(j) == '\\') {
                        j++;
                    }
                    j++;
                }
                j = Math.min(n, j + 3);
                sb.append(s, i, j);
                i = j;
            } else if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < n && s.charAt(j) != c) {
                    if (s.charAt(j) == '\\') {
                        j++;
                    }
                    j++;
                }
                j = Math.min(n, j + 1);
                sb.append(s, i, j);
                i = j;
            } else if (s.startsWith("//", i)) {
                while (i < n && s.charAt(i) != '\n') {
                    i++;
                }
            } else if (s.startsWith("/*", i)) {
                int end = s.indexOf("*/", i + 2);
                i = (end < 0) ? n : end + 2;
                sb.append(' ');
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static class Item {
        final String path;
        final String text;

        Item(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }
}
