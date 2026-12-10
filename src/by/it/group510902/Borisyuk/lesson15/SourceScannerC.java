package by.it.group510902.Borisyuk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

public class SourceScannerC {
    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        Map<String, List<String>> identicalFiles = new ConcurrentHashMap<>();

        try (var walk = Files.walk(root)) {
            walk.parallel()
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(file -> {
                        try {
                            String text = Files.readString(file);
                            if (text.contains("@Test") || text.contains("org.junit.Test")) return;

                            text = SourceScannerA.removePackageAndImports(text);
                            text = SourceScannerB.removeComments(text);
                            text = normalizeSpaces(text);

                            identicalFiles.computeIfAbsent(text, k -> Collections.synchronizedList(new ArrayList<>()))
                                    .add(root.relativize(file).toString());
                        } catch (IOException ignored) {
                        }
                    });
        }

        List<Map.Entry<String, List<String>>> groups = new ArrayList<>(identicalFiles.entrySet());
        groups.sort(Comparator.comparingInt(e -> e.getKey().length()));

        int[][] freq = new int[groups.size()][128];
        for (int i = 0; i < groups.size(); i++) {
            String s = groups.get(i).getKey();
            for (int k = 0; k < s.length(); k++) {
                char c = s.charAt(k);
                if (c < 128) freq[i][c]++;
            }
        }

        Map<String, Set<String>> copies = new ConcurrentHashMap<>();

        for (var g : groups) {
            if (g.getValue().size() > 1) {
                for (String p1 : g.getValue()) {
                    Set<String> set = copies.computeIfAbsent(p1, k -> ConcurrentHashMap.newKeySet());
                    for (String p2 : g.getValue()) {
                        if (!p1.equals(p2)) set.add(p2);
                    }
                }
            }
        }

        IntStream.range(0, groups.size()).parallel().forEach(i -> {
            String s1 = groups.get(i).getKey();
            for (int j = i + 1; j < groups.size(); j++) {
                String s2 = groups.get(j).getKey();
                if (s2.length() - s1.length() >= 10) break;

                int diff = 0;
                for (int c = 32; c < 128; c++) {
                    diff += Math.abs(freq[i][c] - freq[j][c]);
                    if (diff > 18) break;
                }
                if (diff > 18) continue;

                if (isCopy(s1, s2)) {
                    for (String p1 : groups.get(i).getValue()) {
                        copies.computeIfAbsent(p1, k -> ConcurrentHashMap.newKeySet()).addAll(groups.get(j).getValue());
                    }
                    for (String p2 : groups.get(j).getValue()) {
                        copies.computeIfAbsent(p2, k -> ConcurrentHashMap.newKeySet()).addAll(groups.get(i).getValue());
                    }
                }
            }
        });

        List<String> keys = new ArrayList<>(copies.keySet());
        Collections.sort(keys);

        StringBuilder out = new StringBuilder();
        for (String k : keys) {
            out.append(k).append('\n');
            List<String> vals = new ArrayList<>(copies.get(k));
            Collections.sort(vals);
            for (String v : vals) out.append(v).append('\n');
        }
        System.out.print(out);
    }

    static String normalizeSpaces(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean inSpace = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inSpace) { sb.append(' '); inSpace = true; }
            } else {
                sb.append(c);
                inSpace = false;
            }
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') sb.setLength(sb.length() - 1);
        return sb.toString();
    }

    static boolean isCopy(String a, String b) {
        int n = a.length(), m = b.length();
        int[] prev = new int[m + 1], curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;

        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            int minInRow = i;
            int from = Math.max(1, i - 9), to = Math.min(m, i + 9);
            if (from > 1) curr[from - 1] = 10;
            if (to < m) prev[to + 1] = 10;

            for (int j = from; j <= to; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
                if (curr[j] < minInRow) minInRow = curr[j];
            }
            if (minInRow >= 10) return false;
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[m] < 10;
    }
}
