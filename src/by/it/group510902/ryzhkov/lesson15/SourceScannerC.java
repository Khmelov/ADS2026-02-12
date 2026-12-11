package by.it.group510902.ryzhkov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerC {
    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .sorted()
                    .forEach(p -> {
                        String text = readSafe(p);
                        if (text == null)
                            return;
                        if (text.contains("@Test") || text.contains("org.junit.Test"))
                            return;
                        paths.add(root.relativize(p).toString());
                        texts.add(process(text));
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, Set<String>> copies = new TreeMap<>();

        Integer[] order = new Integer[texts.size()];
        for (int k = 0; k < order.length; k++)
            order[k] = k;
        Arrays.sort(order, Comparator.comparingInt(k -> texts.get(k).length()));

        for (int ii = 0; ii < order.length; ii++) {
            int i = order[ii];
            String si = texts.get(i);
            for (int jj = ii + 1; jj < order.length; jj++) {
                int j = order[jj];
                String sj = texts.get(j);
                if (sj.length() - si.length() >= 10)
                    break;

                if (levenshtein(si, sj, 10) < 10) {
                    copies.computeIfAbsent(paths.get(i), k -> new TreeSet<>()).add(paths.get(j));
                    copies.computeIfAbsent(paths.get(j), k -> new TreeSet<>()).add(paths.get(i));
                }
            }
        }

        for (Map.Entry<String, Set<String>> e : copies.entrySet()) {
            System.out.println(e.getKey());
            for (String c : e.getValue()) {
                System.out.println(c);
            }
        }
    }

    static String readSafe(Path p) {
        try {
            return Files.readString(p, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            return null;
        } catch (IOException e) {
            return null;
        }
    }

    static String process(String text) {
        String s = removePackageAndImports(text);
        s = removeComments(s);
        s = replaceWhitespaceWithSingleSpace(s);
        return s.trim();
    }

    static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
                i++;
            String line = text.substring(lineStart, i);
            int termStart = i;
            while (i < n && (text.charAt(i) == '\n' || text.charAt(i) == '\r'))
                i++;
            String t = line.trim();
            if (!t.startsWith("package ") && !t.startsWith("import ")) {
                sb.append(line);
                sb.append(text, termStart, i);
            }
        }
        return sb.toString();
    }

    static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
                    i++;
                continue;
            }
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/'))
                    i++;
                i = Math.min(i + 2, n);
                continue;
            }
            if (c == '"' || c == '\'') {
                char q = c;
                sb.append(c);
                i++;
                while (i < n) {
                    char d = text.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (d == q)
                        break;
                }
                continue;
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    static String replaceWhitespaceWithSingleSpace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            if (text.charAt(i) < 33) {
                while (i < n && text.charAt(i) < 33)
                    i++;
                sb.append(' ');
            } else {
                sb.append(text.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    static int levenshtein(String a, String b, int k) {
        int m = a.length(), n = b.length();
        if (Math.abs(m - n) >= k)
            return k;
        if (m > n) {
            String t = a;
            a = b;
            b = t;
            int tmp = m;
            m = n;
            n = tmp;
        }

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        for (int j = 0; j <= n; j++)
            prev[j] = j;

        for (int i = 1; i <= m; i++) {
            curr[0] = i;
            int rowMin = i;
            for (int j = 1; j <= n; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                int v = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost);
                curr[j] = v;
                if (v < rowMin)
                    rowMin = v;
            }
            if (rowMin >= k)
                return k;
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[n];
    }
}