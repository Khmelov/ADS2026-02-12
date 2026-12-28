
package by.bsuir.dsa.csv2026.gr551004.Шеев;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class Solution {

    public static void main(String[] args) throws Exception {
        FastScanner fs = new FastScanner(System.in);

        int n;

        try {
            n = fs.nextInt();
        } catch (EOFException e) {
            return;
        }

        int q = fs.nextInt();
        long[] a = new long[n];

        for (int i = 0; i < n; i++) {
            a[i] = fs.nextLong();
        }

        SegmentTree st = new SegmentTree(a);
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < q; i++) {
            int type = fs.nextInt();
            int l = fs.nextInt() - 1;
            int r = fs.nextInt() - 1;

            if (type == 1) {
                long x = fs.nextLong();
                st.add(l, r, x);
            } else if (type == 2) {
                out.append(st.queryMax(l, r)).append('\n');
            }
        }

        System.out.print(out);
    }

    private static class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[65536];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;

                if (len <= 0) {
                    return -1;
                }
            }

            return buffer[ptr++];
        }

        long nextLong() throws IOException {
            int c;

            do {
                c = read();
            } while (c <= 32 && c != -1);

            if (c == -1) {
                throw new EOFException();
            }

            boolean neg = false;

            if (c == 45) {
                neg = true;
                c = read();
            }

            long value = 0;

            while (c > 32) {
                value = value * 10 + c - 48;
                c = read();
            }

            return neg ? -value : value;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    private static class SegmentTree {
        private final int n;
        private final long[] max;
        private final long[] lazy;

        SegmentTree(long[] values) {
            n = values.length;
            max = new long[4 * n];
            lazy = new long[4 * n];

            build(1, 0, n - 1, values);
        }

        private void build(int v, int tl, int tr, long[] a) {
            if (tl == tr) {
                max[v] = a[tl];
            } else {
                int tm = (tl + tr) / 2;

                build(v * 2, tl, tm, a);
                build(v * 2 + 1, tm + 1, tr, a);

                max[v] = Math.max(max[v * 2], max[v * 2 + 1]);
            }
        }

        private void apply(int v, long delta) {
            max[v] += delta;
            lazy[v] += delta;
        }

        private void push(int v) {
            if (lazy[v] != 0) {
                apply(v * 2, lazy[v]);
                apply(v * 2 + 1, lazy[v]);
                lazy[v] = 0;
            }
        }

        void add(int l, int r, long delta) {
            add(1, 0, n - 1, l, r, delta);
        }

        private void add(int v, int tl, int tr, int l, int r, long delta) {
            if (l > r) {
                return;
            }

            if (l == tl && r == tr) {
                apply(v, delta);
            } else {
                push(v);

                int tm = (tl + tr) / 2;

                add(v * 2, tl, tm, l, Math.min(r, tm), delta);
                add(v * 2 + 1, tm + 1, tr, Math.max(l, tm + 1), r, delta);

                max[v] = Math.max(max[v * 2], max[v * 2 + 1]);
            }
        }

        long queryMax(int l, int r) {
            return queryMax(1, 0, n - 1, l, r);
        }

        private long queryMax(int v, int tl, int tr, int l, int r) {
            if (l == tl && r == tr) {
                return max[v];
            }

            push(v);

            int tm = (tl + tr) / 2;

            if (r <= tm) {
                return queryMax(v * 2, tl, tm, l, r);
            }

            if (l > tm) {
                return queryMax(v * 2 + 1, tm + 1, tr, l, r);
            }

            return Math.max(
                queryMax(v * 2, tl, tm, l, tm),
                queryMax(v * 2 + 1, tm + 1, tr, tm + 1, r)
            );
        }
    }
}
