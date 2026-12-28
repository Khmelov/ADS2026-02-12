package by.bsuir.dsa.csv2026.gr551004.Романов;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StreamTokenizer;

public class Solution {

    /** Дерево отрезков: прибавление на отрезке, максимум и сумма на отрезке. */
    static class SegmentTree {
        private final int size;
        private final long[] max; // максимум на отрезке узла
        private final long[] sum; // сумма на отрезке узла
        private final long[] add; // прибавка ко всему отрезку, о которой дети не знают

        SegmentTree(int size) {
            this.size = size;
            max = new long[4 * size];
            sum = new long[4 * size];
            add = new long[4 * size];
        }

        void add(int l, int r, long k) {
            add(1, 1, size, l, r, k);
        }

        long max(int l, int r) {
            return max(1, 1, size, l, r);
        }

        long sum(int l, int r) {
            return sum(1, 1, size, l, r);
        }

        private void add(int v, int a, int b, int l, int r, long k) {
            if (r < a || b < l) {
                return;
            }
            if (l <= a && b <= r) {
                max[v] += k;
                sum[v] += k * (b - a + 1);
                add[v] += k;
                return;
            }
            int m = (a + b) / 2;
            add(2 * v, a, m, l, r, k);
            add(2 * v + 1, m + 1, b, l, r, k);
            max[v] = add[v] + Math.max(max[2 * v], max[2 * v + 1]);
            sum[v] = add[v] * (b - a + 1) + sum[2 * v] + sum[2 * v + 1];
        }

        private long max(int v, int a, int b, int l, int r) {
            if (r < a || b < l) {
                return 0; // загрузка неотрицательна, поэтому 0 не влияет на максимум
            }
            if (l <= a && b <= r) {
                return max[v];
            }
            int m = (a + b) / 2;
            return add[v] + Math.max(max(2 * v, a, m, l, r), max(2 * v + 1, m + 1, b, l, r));
        }

        private long sum(int v, int a, int b, int l, int r) {
            if (r < a || b < l) {
                return 0;
            }
            if (l <= a && b <= r) {
                return sum[v];
            }
            int m = (a + b) / 2;
            long common = Math.min(b, r) - Math.max(a, l) + 1; // длина пересечения с запросом
            return add[v] * common + sum(2 * v, a, m, l, r) + sum(2 * v + 1, m + 1, b, l, r);
        }
    }

    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        int t = nextInt(in);
        long c = nextInt(in);
        int q = nextInt(in);

        SegmentTree busy = new SegmentTree(t);
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < q; i++) {
            in.nextToken();
            String command = in.sval;
            int l = nextInt(in);
            int r = nextInt(in);

            if (command.equals("RESERVE")) {
                long k = nextInt(in);
                if (busy.max(l, r) + k <= c) {
                    busy.add(l, r, k);
                    out.append("YES\n");
                } else {
                    out.append("NO\n");
                }
            } else {
                out.append(c * (r - l + 1) - busy.sum(l, r)).append('\n');
            }
        }
        System.out.print(out);
    }

    private static int nextInt(StreamTokenizer in) throws IOException {
        in.nextToken();
        return (int) in.nval;
    }
}