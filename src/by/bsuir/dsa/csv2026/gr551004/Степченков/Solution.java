package by.bsuir.dsa.csv2026.gr551004.Степченков;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Arrays;

public class Solution {

    static class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        private int readByte() throws IOException {
            int result = -1;
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
            }
            if (ptr < len) {
                result = buffer[ptr++];
            }
            return result;
        }

        boolean hasNext() throws IOException {
            int c = readByte();
            while (c != -1 && c <= ' ') {
                c = readByte();
            }
            boolean found = false;
            if (c != -1) {
                ptr--;
                found = true;
            }
            return found;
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
            long value = 0;
            while (c > ' ') {
                value = value * 10 + (c - '0');
                c = readByte();
            }
            return value * sign;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    static class FenwickTree {
        private final int size;
        private final long[] tree;

        FenwickTree(int n) {
            this.size = n;
            this.tree = new long[n + 1];
        }

        void add(int index, long delta) {
            for (int i = index; i <= size; i += i & -i) {
                tree[i] += delta;
            }
        }

        long prefixSum(int index) {
            long result = 0;
            for (int i = index; i > 0; i -= i & -i) {
                result += tree[i];
            }
            return result;
        }

        long rangeSum(int left, int right) {
            return prefixSum(right) - prefixSum(left - 1);
        }
    }

    static void buildEulerTour(int root, int n, int[] head, int[] to, int[] next,
                               int[] tin, int[] tout) {
        int[] stackNode = new int[n + 1];
        int[] stackEdge = new int[n + 1];
        int top = 0;
        int timer = 0;

        tin[root] = ++timer;
        stackNode[top] = root;
        stackEdge[top] = head[root];
        top++;

        while (top > 0) {
            int edge = stackEdge[top - 1];
            if (edge != -1) {
                stackEdge[top - 1] = next[edge];
                int child = to[edge];
                tin[child] = ++timer;
                stackNode[top] = child;
                stackEdge[top] = head[child];
                top++;
            } else {
                tout[stackNode[top - 1]] = timer;
                top--;
            }
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner();
        if (!scanner.hasNext()) {
            return;
        }

        int n = scanner.nextInt();
        int q = scanner.nextInt();

        long[] initialSize = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            initialSize[i] = scanner.nextLong();
        }

        int[] head = new int[n + 1];
        Arrays.fill(head, -1);
        int[] to = new int[Math.max(1, n - 1)];
        int[] next = new int[Math.max(1, n - 1)];

        for (int i = 0; i < n - 1; i++) {
            int parent = scanner.nextInt();
            int child = scanner.nextInt();
            to[i] = child;
            next[i] = head[parent];
            head[parent] = i;
        }

        int[] tin = new int[n + 1];
        int[] tout = new int[n + 1];
        buildEulerTour(1, n, head, to, next, tin, tout);

        FenwickTree fenwick = new FenwickTree(n);
        for (int i = 1; i <= n; i++) {
            fenwick.add(tin[i], initialSize[i]);
        }

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < q; i++) {
            int type = scanner.nextInt();
            if (type == 1) {
                int u = scanner.nextInt();
                long delta = scanner.nextLong();
                fenwick.add(tin[u], delta);
            } else if (type == 2) {
                int u = scanner.nextInt();
                output.append(fenwick.rangeSum(tin[u], tout[u])).append('\n');
            }
        }

        System.out.print(output);
    }
}
