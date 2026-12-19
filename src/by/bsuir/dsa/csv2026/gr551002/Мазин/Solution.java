package by.bsuir.dsa.csv2026.gr551002.Мазин;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static int[] tree;

    private static void build(int[] initialHealthy, int v, int tl, int tr) {
        if (tl == tr) {
            tree[v] = initialHealthy[tl];
            return;
        }
        int tm = (tl + tr) >>> 1;
        build(initialHealthy, v << 1, tl, tm);
        build(initialHealthy, (v << 1) | 1, tm + 1, tr);
        tree[v] = tree[v << 1] + tree[(v << 1) | 1];
    }

    private static void update(int v, int tl, int tr, int pos, int newVal) {
        if (tl == tr) {
            tree[v] = newVal;
            return;
        }
        int tm = (tl + tr) >>> 1;
        if (pos <= tm) {
            update(v << 1, tl, tm, pos, newVal);
        } else {
            update((v << 1) | 1, tm + 1, tr, pos, newVal);
        }
        tree[v] = tree[v << 1] + tree[(v << 1) | 1];
    }

    private static int query(int v, int tl, int tr, int l, int r) {
        if (l > r) {
            return 0;
        }
        if (l == tl && r == tr) {
            return tree[v];
        }
        int tm = (tl + tr) >>> 1;
        int leftSum = query(v << 1, tl, tm, l, Math.min(r, tm));
        int rightSum = query((v << 1) | 1, tm + 1, tr, Math.max(l, tm + 1), r);
        return leftSum + rightSum;
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(System.in);
        int n = scanner.nextInt();
        int q = scanner.nextInt();
        int k = scanner.nextInt();

        int[] initialHealthy = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int connections = scanner.nextInt();
            initialHealthy[i] = (connections <= k) ? 1 : 0;
        }

        tree = new int[4 * n + 4];
        build(initialHealthy, 1, 1, n);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < q; i++) {
            int type = scanner.nextInt();
            if (type == 1) {
                int idx = scanner.nextInt();
                int val = scanner.nextInt();
                update(1, 1, n, idx, (val <= k) ? 1 : 0);
            } else {
                int l = scanner.nextInt();
                int r = scanner.nextInt();
                out.append(query(1, 1, n, l, r)).append('\n');
            }
        }
        System.out.print(out);
    }

    private static class FastScanner {
        private final BufferedInputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream source) {
            this.in = new BufferedInputStream(source);
        }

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

        int nextInt() throws IOException {
            int c;
            while ((c = readByte()) <= ' ') {
                if (c == -1) {
                    return -1;
                }
            }
            int res = 0;
            while (c > ' ') {
                res = res * 10 + (c - '0');
                c = readByte();
            }
            return res;
        }
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, false, StandardCharsets.UTF_8));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                6 5 100
                80 120 100 50 200 95
                2 1 6
                1 2 90
                2 1 4
                1 4 150
                2 3 6
                """;

        assertEquals("""
                4
                4
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                1 4 50
                50
                2 1 1
                1 1 51
                2 1 1
                1 1 0
                """;

        assertEquals("""
                1
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                5 4 10
                11 20 100 15 12
                2 1 5
                2 2 4
                1 3 11
                2 1 5
                """;

        assertEquals("""
                0
                0
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 5 0
                0 1 0 2
                2 1 4
                1 2 0
                2 1 4
                1 1 1
                2 1 3
                """;

        assertEquals("""
                2
                3
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                5 4 1000000000
                1000000000 999999999 1000000000 0 1000000000
                2 1 5
                1 3 1000000000
                2 2 4
                2 1 1
                """;

        assertEquals("""
                5
                3
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                4 6 25
                10 30 25 40
                2 2 2
                1 2 25
                2 2 2
                1 2 26
                2 2 2
                2 3 3
                """;

        assertEquals("""
                0
                1
                0
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                7 6 500
                499 500 501 500 499 501 500
                2 1 7
                1 3 500
                1 6 500
                2 1 7
                1 1 501
                2 1 3
                """;

        assertEquals("""
                5
                7
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                7 6 10
                5 15 5 15 5 15 5
                2 1 7
                2 2 6
                2 3 5
                1 4 10
                2 2 6
                2 1 7
                """;

        assertEquals("""
                4
                2
                2
                3
                5
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                5 8 100
                10 20 30 40 50
                2 1 5
                1 1 101
                1 2 101
                1 3 101
                2 1 5
                1 4 101
                1 5 101
                2 1 5
                """;

        assertEquals("""
                5
                2
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                10 7 42
                42 43 42 43 42 43 42 43 42 43
                2 1 10
                2 1 5
                2 6 10
                1 10 42
                2 6 10
                1 1 100
                2 1 10
                """;

        assertEquals("""
                5
                3
                2
                3
                5
                """.trim(), run(input));
    }
}