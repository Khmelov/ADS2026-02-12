package lesson15;

import java.io.IOException;
import java.util.*;

public class  SourceScannerC {
    private static final int LIMIT = 9;

    static String normalize(String text) {
        text = SourceScannerA.removeImports(text);
        text = SourceScannerB.removeComments(text);
        StringBuilder result = new StringBuilder();
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!space) result.append(' ');
                space = true;
            } else {
                result.append(c);
                space = false;
            }
        }
        return result.toString().trim();
    }

    static boolean isCopy(String a, String b) {
        if (Math.abs(a.length() - b.length()) > LIMIT) return false;
        if (a.equals(b)) return true;
        int start = 0, endA = a.length(), endB = b.length();
        while (start < endA && start < endB && a.charAt(start) == b.charAt(start)) start++;
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        int n = endA - start, m = endB - start;
        int inf = LIMIT + 1, offset = LIMIT + 1;
        int[] prev = new int[2 * LIMIT + 3];
        int[] curr = new int[prev.length];
        Arrays.fill(prev, inf);
        for (int j = 0; j <= Math.min(m, LIMIT); j++) prev[offset + j] = j;
        for (int i = 1; i <= n; i++) {
            Arrays.fill(curr, inf);
            int best = inf;
            for (int j = Math.max(0, i - LIMIT); j <= Math.min(m, i + LIMIT); j++) {
                int k = j - i + offset;
                if (j == 0) {
                    curr[k] = i;
                } else {
                    int cost = a.charAt(start + i - 1) == b.charAt(start + j - 1) ? 0 : 1;
                    curr[k] = Math.min(prev[k] + cost,
                            Math.min(prev[k + 1] + 1, curr[k - 1] + 1));
                }
                best = Math.min(best, curr[k]);
            }
            if (best > LIMIT) return false;
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m - n + offset] <= LIMIT;
    }

    private static int[] histogram(String text) {
        int[] counts = new int[64];
        for (int i = 0; i < text.length(); i++) counts[text.charAt(i) & 63]++;
        return counts;
    }

    private static boolean possible(int[] a, int[] b) {
        int difference = 0;
        for (int i = 0; i < a.length; i++) {
            difference += Math.abs(a[i] - b[i]);
            if (difference > 2 * LIMIT) return false;
        }
        return true;
    }

    public static void main(String[] args) throws IOException {
        List<SourceScannerA.Source> files = new ArrayList<>();
        for (SourceScannerA.Source file : SourceScannerA.readSources()) {
            files.add(new SourceScannerA.Source(file.path, normalize(file.text)));
        }
        files.sort(Comparator.comparingInt(f -> f.text.length()));
        List<int[]> counts = new ArrayList<>();
        for (SourceScannerA.Source file : files) counts.add(histogram(file.text));
        Map<String, Set<String>> copies = new TreeMap<>();
        for (int i = 0; i < files.size(); i++) {
            SourceScannerA.Source a = files.get(i);
            for (int j = i + 1; j < files.size(); j++) {
                SourceScannerA.Source b = files.get(j);
                if (b.text.length() - a.text.length() > LIMIT) break;
                if (possible(counts.get(i), counts.get(j)) && isCopy(a.text, b.text)) {
                    copies.computeIfAbsent(a.path, k -> new TreeSet<>()).add(b.path);
                    copies.computeIfAbsent(b.path, k -> new TreeSet<>()).add(a.path);
                }
            }
        }
        for (Map.Entry<String, Set<String>> entry : copies.entrySet()) {
            System.out.println(entry.getKey());
            for (String copy : entry.getValue()) System.out.println(copy);
        }
    }
}
// ищу похожие исходные коды алгоритмом Левенштейна. Если требуется меньше 10 правок, считаю файлы копиями.