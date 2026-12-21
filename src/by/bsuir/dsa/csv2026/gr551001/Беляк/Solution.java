package by.bsuir.dsa.csv2026.gr551001.Беляк;

import java.io.*;
import java.util.*;

public class Solution {
    static long[] a, t;

    static class FastScanner {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        String next() throws IOException {
            while (st == null || !st.hasMoreTokens())
                st = new StringTokenizer(br.readLine());
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

    static void build(int v, int l, int r) {
        if (l == r) {
            t[v] = a[l];
            return;
        }

        int m = (l + r) / 2;
        build(v * 2, l, m);
        build(v * 2 + 1, m + 1, r);
        t[v] = Math.max(t[v * 2], t[v * 2 + 1]);
    }

    static void update(int v, int l, int r, int p, long x) {
        if (l == r) {
            a[p] = t[v] = x;
            return;
        }

        int m = (l + r) / 2;

        if (p <= m)
            update(v * 2, l, m, p, x);
        else
            update(v * 2 + 1, m + 1, r, p, x);

        t[v] = Math.max(t[v * 2], t[v * 2 + 1]);
    }

    static long query(int v, int l, int r, int ql, int qr) {
        if (qr < l || r < ql)
            return -1;

        if (ql <= l && r <= qr)
            return t[v];

        int m = (l + r) / 2;

        return Math.max(
                query(v * 2, l, m, ql, qr),
                query(v * 2 + 1, m + 1, r, ql, qr)
        );
    }

    public static void main(String[] args) throws Exception {
        FastScanner fs = new FastScanner();

        int n = fs.nextInt();
        int q = fs.nextInt();

        a = new long[n + 1];
        t = new long[4 * n + 5];

        for (int i = 1; i <= n; i++)
            a[i] = fs.nextLong();

        build(1, 1, n);

        StringBuilder out = new StringBuilder();

        while (q-- > 0) {
            int type = fs.nextInt();

            if (type == 1) {
                int p = fs.nextInt();
                long x = fs.nextLong();
                update(1, 1, n, p, x);
            } else {
                int l = fs.nextInt();
                int r = fs.nextInt();
                out.append(query(1, 1, n, l, r)).append('\n');
            }
        }

        System.out.print(out);
    }
}