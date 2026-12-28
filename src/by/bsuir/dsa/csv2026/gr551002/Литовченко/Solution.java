package by.bsuir.dsa.csv2026.gr551002.Литовченко;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.TreeSet;

public class Solution {

    private static class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        private int readByte() throws IOException {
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
            int c = readByte();
            while (c != -1 && c <= ' ') {
                c = readByte();
            }
            long sign = 1;
            if (c == '-') {
                sign = -1;
                c = readByte();
            }
            long res = 0;
            while (c > ' ') {
                res = res * 10 + (c - '0');
                c = readByte();
            }
            return res * sign;
        }
    }

    private static class LazySegTree {
        private final int n;
        private final long[] min;
        private final long[] lazy;

        LazySegTree(int n, long initialVal) {
            this.n = n;
            this.min = new long[4 * n];
            this.lazy = new long[4 * n];
            build(1, 0, n - 1, initialVal);
        }

        private void build(int node, int l, int r, long val) {
            min[node] = val;
            if (l == r) {
                return;
            }
            int mid = (l + r) >>> 1;
            build(node << 1, l, mid, val);
            build((node << 1) | 1, mid + 1, r, val);
        }

        private void push(int node) {
            long add = lazy[node];
            if (add != 0) {
                int left = node << 1;
                int right = left | 1;
                min[left] += add;
                lazy[left] += add;
                min[right] += add;
                lazy[right] += add;
                lazy[node] = 0;
            }
        }

        void rangeAdd(int ql, int qr, long val) {
            rangeAdd(1, 0, n - 1, ql, qr, val);
        }

        private void rangeAdd(int node, int l, int r, int ql, int qr, long val) {
            if (ql <= l && r <= qr) {
                min[node] += val;
                lazy[node] += val;
                return;
            }
            push(node);
            int mid = (l + r) >>> 1;
            if (ql <= mid) {
                rangeAdd(node << 1, l, mid, ql, qr, val);
            }
            if (qr > mid) {
                rangeAdd((node << 1) | 1, mid + 1, r, ql, qr, val);
            }
            min[node] = Math.min(min[node << 1], min[(node << 1) | 1]);
        }

        long rangeMin(int ql, int qr) {
            return rangeMin(1, 0, n - 1, ql, qr);
        }

        private long rangeMin(int node, int l, int r, int ql, int qr) {
            if (ql <= l && r <= qr) {
                return min[node];
            }
            push(node);
            int mid = (l + r) >>> 1;
            long res = Long.MAX_VALUE;
            if (ql <= mid) {
                res = Math.min(res, rangeMin(node << 1, l, mid, ql, qr));
            }
            if (qr > mid) {
                res = Math.min(res, rangeMin((node << 1) | 1, mid + 1, r, ql, qr));
            }
            return res;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner();
        int n = (int) fs.nextLong();
        long b = fs.nextLong();
        long r = fs.nextLong();

        long[] t = new long[n];
        long[] g = new long[n];
        for (int i = 0; i < n; i++) {
            t[i] = fs.nextLong();
            g[i] = fs.nextLong();
        }

        long[] w = new long[n];
        TreeSet<Integer> overflowIndices = new TreeSet<>();
        for (int i = 1; i < n; i++) {
            w[i] = r * (t[i] - t[i - 1]);
            if (w[i] > 0) {
                overflowIndices.add(i);
            }
        }

        long[] order = new long[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (g[i] > 0) {
                order[count++] = (g[i] << 20) | i;
            }
        }
        Arrays.sort(order, 0, count);

        LazySegTree segTree = new LazySegTree(n, b);
        long totalSaved = 0;

        for (int k = count - 1; k >= 0; k--) {
            int idx = (int) (order[k] & ((1L << 20) - 1));
            Integer kStar = overflowIndices.higher(idx);
            int right = (kStar == null) ? (n - 1) : (kStar - 1);

            if (segTree.rangeMin(idx, right) >= 1) {
                totalSaved += g[idx];
                segTree.rangeAdd(idx, right, -1);
                if (kStar != null) {
                    w[kStar]--;
                    if (w[kStar] == 0) {
                        overflowIndices.remove(kStar);
                    }
                }
            }
        }

        System.out.println(totalSaved);
    }
}
