package by.bsuir.dsa.csv2026.gr510902.Тарногурская;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static int[] parent;
    private static int[] size;
    private static long[] weight;
    private static long connectedPairs;

    private static int find(int v) {
        int root = v;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[v] != root) {
            int next = parent[v];
            parent[v] = root;
            v = next;
        }
        return root;
    }

    private static void union(int u, int v) {
        int ru = find(u);
        int rv = find(v);
        if (ru == rv) {
            return;
        }
        if (size[ru] < size[rv]) {
            int tmp = ru;
            ru = rv;
            rv = tmp;
        }
        connectedPairs += weight[ru] * weight[rv];
        parent[rv] = ru;
        size[ru] += size[rv];
        weight[ru] += weight[rv];
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner();
        int n = fs.nextInt();
        int m = fs.nextInt();
        int q = fs.nextInt();

        parent = new int[n + 1];
        size = new int[n + 1];
        weight = new long[n + 1];
        connectedPairs = 0;

        for (int i = 1; i <= n; i++) {
            weight[i] = fs.nextLong();
            parent[i] = i;
            size[i] = 1;
        }

        int[] u = new int[m + 1];
        int[] v = new int[m + 1];
        for (int j = 1; j <= m; j++) {
            u[j] = fs.nextInt();
            v[j] = fs.nextInt();
        }

        int[] failed = new int[q + 1];
        boolean[] isFailed = new boolean[m + 1];
        for (int k = 1; k <= q; k++) {
            failed[k] = fs.nextInt();
            isFailed[failed[k]] = true;
        }

        for (int j = 1; j <= m; j++) {
            if (!isFailed[j]) {
                union(u[j], v[j]);
            }
        }

        long[] ans = new long[q + 1];
        ans[q] = connectedPairs;

        for (int k = q; k >= 2; k--) {
            int edgeIdx = failed[k];
            union(u[edgeIdx], v[edgeIdx]);
            ans[k - 1] = connectedPairs;
        }

        StringBuilder sb = new StringBuilder(q * 12);
        for (int k = 1; k <= q; k++) {
            sb.append(ans[k]).append('\n');
        }
        System.out.print(sb);
        System.out.flush();
    }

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
            while (c <= ' ' && c != -1) {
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

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString().trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testCase1() throws Exception {
        String input = """
                5 5 4
                10 20 30 40 50
                1 2
                2 3
                1 3
                3 4
                4 5
                3 4 1 2
                """;
        assertEquals("""
                8500
                3100
                2600
                2000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() throws Exception {
        String input = """
                2 1 1
                7 13
                1 2
                1
                """;
        assertEquals("""
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() throws Exception {
        String input = """
                3 5 5
                100 200 300
                1 2
                1 2
                1 2
                2 3
                2 3
                1 4 2 3 5
                """;
        assertEquals("""
                110000
                110000
                110000
                60000
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() throws Exception {
        String input = """
                6 5 4
                50 0 0 80 30 100
                1 2
                2 3
                3 4
                3 5
                2 6
                2 5 3 1
                """;
        assertEquals("""
                7400
                2400
                0
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() throws Exception {
        String input = """
                7 6 3
                10 20 30 40 50 60 70
                1 2
                2 3
                4 5
                6 7
                5 6
                4 7
                3 1 5
                """;
        assertEquals("""
                19000
                18500
                10000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() throws Exception {
        String input = """
                5 4 4
                0 0 0 0 0
                1 2
                2 3
                3 4
                4 5
                2 4 1 3
                """;
        assertEquals("""
                0
                0
                0
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() throws Exception {
        String input = """
                6 7 6
                5 10 15 20 25 30
                1 2
                2 3
                3 4
                4 5
                5 6
                6 1
                1 4
                7 1 4 2 5 3
                """;
        assertEquals("""
                4375
                4375
                1675
                1325
                450
                150
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() throws Exception {
        String input = """
                6 5 5
                100 10 20 30 40 50
                1 2
                1 3
                1 4
                1 5
                1 6
                5 4 3 2 1
                """;
        assertEquals("""
                13500
                7100
                3200
                1000
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() throws Exception {
        String input = """
                10 10 5
                10000 10000 10000 10000 10000 10000 10000 10000 10000 10000
                1 2
                2 3
                3 4
                4 5
                5 6
                6 7
                7 8
                8 9
                9 10
                10 1
                10 5 2 8 1
                """;
        assertEquals("""
                4500000000
                2000000000
                1400000000
                800000000
                700000000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase10() throws Exception {
        String input = """
                8 10 7
                1000 0 2000 3000 0 4000 5000 6000
                1 2
                2 3
                2 3
                3 4
                4 5
                5 6
                1 5
                6 7
                7 8
                6 8
                2 7 5 8 10 3 6
                """;
        assertEquals("""
                175000000
                175000000
                85000000
                85000000
                41000000
                36000000
                36000000
                """.trim(), run(input));
    }
}