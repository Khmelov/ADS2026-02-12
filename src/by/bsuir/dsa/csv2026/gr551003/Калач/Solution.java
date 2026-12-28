package by.bsuir.dsa.csv2026.gr551003.Калач;

import java.io.*;
import java.util.*;

public class Solution {
    // Дерево Фенвика: 1 в позиции i, если запрос i - последнее обращение к своему ключу
    static int[] tree;

    static void add(int i, int delta) {
        for (; i < tree.length; i += i & -i) tree[i] += delta;
    }

    static int sum(int i) {
        int s = 0;
        for (; i > 0; i -= i & -i) s += tree[i];
        return s;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());

        tree = new int[n + 1];
        long[] hits = new long[n + 1];          // сначала гистограмма глубин
        Map<String, Integer> last = new HashMap<>();

        for (int i = 1; i <= n; i++) {
            String key = in.readLine().trim();
            Integer prev = last.put(key, i);
            if (prev != null) {
                // сколько различных ключей запрашивалось начиная с prev (включая сам key)
                int active = last.size();
                int depth = active - sum(prev - 1);
                hits[depth]++;
                add(prev, -1);
            }
            add(i, 1);
        }

        // префиксные суммы: hits[c] - число попаданий при ёмкости c
        for (int c = 1; c <= n; c++) hits[c] += hits[c - 1];

        StringBuilder out = new StringBuilder();
        for (int j = 0; j < q; j++) {
            long p = Long.parseLong(in.readLine().trim());
            long need = (p * n + 999_999) / 1_000_000;
            if (hits[n] < need) {
                out.append(-1).append('\n');
                continue;
            }
            int lo = 0, hi = n;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (hits[mid] >= need) hi = mid;
                else lo = mid + 1;
            }
            out.append(lo).append('\n');
        }
        System.out.print(out);
    }
}