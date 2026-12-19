package by.bsuir.dsa.csv2026.gr551003.Ковальчук;

import java.io.*;
import java.util.*;

public class Solution {
    private static DataInputStream in;

    private static long nextLong() throws IOException {
        int c = in.read();
        while (c <= ' ') c = in.read();
        long x = 0;
        while (c > ' ') {
            x = x * 10 + (c - '0');
            c = in.read();
        }
        return x;
    }

    public static void main(String[] args) throws IOException {
        in = new DataInputStream(new BufferedInputStream(System.in, 1 << 16));
        int n = (int) nextLong();
        int q = (int) nextLong();

        long[] latest = new long[n + 1];
        long[] size = new long[n + 1];
        int[] parent = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            latest[i] = nextLong();
            size[i] = nextLong();
            parent[i] = (int) nextLong();
        }

        for (int i = n; i >= 1; i--) {
            int p = parent[i];
            if (p > 0) latest[p] = Math.max(latest[p], latest[i]);
        }

        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i + 1;
        Arrays.sort(order, Comparator.comparingLong(i -> latest[i]));

        long[] keys = new long[n];
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) {
            keys[i] = latest[order[i]];
            prefix[i + 1] = prefix[i] + size[order[i]];
        }

        StringBuilder out = new StringBuilder();
        for (int j = 0; j < q; j++) {
            long t = nextLong();
            
            int lo = 0, hi = n;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (keys[mid] < t) lo = mid + 1;
                else hi = mid;
            }
            out.append(prefix[lo]).append('\n');
        }
        System.out.print(out);
    }
}