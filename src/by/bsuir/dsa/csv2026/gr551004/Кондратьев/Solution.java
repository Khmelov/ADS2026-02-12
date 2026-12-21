package by.bsuir.dsa.csv2026.gr551004.Кондратьев;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {

    static class SegmentTree {
        private final int n;
        private final long[] tree;
        private final long[] lazy;

        SegmentTree(long[] values) {
            n = values.length;
            tree = new long[4 * n];
            lazy = new long[4 * n];
            build(1, 0, n - 1, values);
        }

        private void build(int v, int tl, int tr, long[] a) {
            if (tl == tr) {
                tree[v] = a[tl];
                return;
            }

            int tm = (tl + tr) / 2;

            build(v * 2, tl, tm, a);
            build(v * 2 + 1, tm + 1, tr, a);

            tree[v] = tree[v * 2] + tree[v * 2 + 1];
        }

        private void apply(int v, int tl, int tr, long delta) {
            tree[v] += delta * (tr - tl + 1L);
            lazy[v] += delta;
        }

        private void push(int v, int tl, int tr) {
            if (lazy[v] == 0 || tl == tr) {
                return;
            }

            int tm = (tl + tr) / 2;

            apply(v * 2, tl, tm, lazy[v]);
            apply(v * 2 + 1, tm + 1, tr, lazy[v]);

            lazy[v] = 0;
        }

        void add(int l, int r, long delta) {
            add(1, 0, n - 1, l, r, delta);
        }

        private void add(int v, int tl, int tr,
                         int l, int r, long delta) {

            if (l > r) {
                return;
            }

            if (l == tl && r == tr) {
                apply(v, tl, tr, delta);
                return;
            }

            push(v, tl, tr);

            int tm = (tl + tr) / 2;

            add(v * 2, tl, tm,
                l, Math.min(r, tm), delta);

            add(v * 2 + 1, tm + 1, tr,
                Math.max(l, tm + 1), r, delta);

            tree[v] = tree[v * 2] + tree[v * 2 + 1];
        }

        long sum(int l, int r) {
            return sum(1, 0, n - 1, l, r);
        }

        private long sum(int v, int tl, int tr,
                         int l, int r) {

            if (l > r) {
                return 0;
            }

            if (l == tl && r == tr) {
                return tree[v];
            }

            push(v, tl, tr);

            int tm = (tl + tr) / 2;

            long leftSum = sum(
                v * 2, tl, tm,
                l, Math.min(r, tm)
            );

            long rightSum = sum(
                v * 2 + 1, tm + 1, tr,
                Math.max(l, tm + 1), r
            );

            return leftSum + rightSum;
        }
    }

    private static StringTokenizer nextTokens(
            BufferedReader br,
            StringTokenizer st
    ) throws IOException {

        while (!st.hasMoreTokens()) {
            String line = br.readLine();

            if (line == null) {
                throw new IOException("Unexpected end of input");
            }

            st = new StringTokenizer(line);
        }

        return st;
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(
            new InputStreamReader(System.in)
        );

        StringTokenizer st =
            new StringTokenizer(br.readLine());

        int n = Integer.parseInt(st.nextToken());

        long[] a = new long[n];

        st = new StringTokenizer("");

        for (int i = 0; i < n; i++) {
            st = nextTokens(br, st);
            a[i] = Long.parseLong(st.nextToken());
        }

        SegmentTree segmentTree = new SegmentTree(a);

        st = nextTokens(br, st);
        int q = Integer.parseInt(st.nextToken());

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < q; i++) {

            st = nextTokens(br, st);

            String type = st.nextToken();

            int l = Integer.parseInt(st.nextToken()) - 1;
            int r = Integer.parseInt(st.nextToken()) - 1;

            if (type.equals("A")) {
                long x = Long.parseLong(st.nextToken());
                segmentTree.add(l, r, x);
            } else {
                output.append(segmentTree.sum(l, r))
                      .append('\n');
            }
        }

        System.out.print(output);
    }
}