package by.bsuir.dsa.csv2026.gr510902.Шуст;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final class DSU {
        private final int[] parent;
        private final int[] size;
        private final long[] weight;
        private long maxWeight;

        DSU(int n, long[] weights) {
            this.parent = new int[n + 1];
            this.size = new int[n + 1];
            this.weight = new long[n + 1];
            this.maxWeight = 0;

            for (int i = 1; i <= n; i++) {
                parent[i] = i;
                size[i] = 1;
                weight[i] = weights[i];
                if (weights[i] > maxWeight) {
                    maxWeight = weights[i];
                }
            }
        }

        int find(int v) {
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

        void unite(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            if (size[rootA] < size[rootB]) {
                int tmp = rootA;
                rootA = rootB;
                rootB = tmp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
            weight[rootA] += weight[rootB];
            if (weight[rootA] > maxWeight) {
                maxWeight = weight[rootA];
            }
        }

        long getMaxWeight() {
            return maxWeight;
        }
    }

    private static final class FastScanner {
        private final BufferedInputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream stream) {
            this.in = new BufferedInputStream(stream, 1 << 16);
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
            long val = 0;
            while (c > ' ') {
                val = val * 10 + (c - '0');
                c = readByte();
            }
            return val * sign;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    public static String solve(InputStream stream) throws IOException {
        FastScanner fs = new FastScanner(stream);

        int n = fs.nextInt();
        int m = fs.nextInt();
        int q = fs.nextInt();
        long k = fs.nextLong();

        long[] weights = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            weights[i] = fs.nextLong();
        }

        int[] u = new int[m + 1];
        int[] v = new int[m + 1];
        for (int i = 1; i <= m; i++) {
            u[i] = fs.nextInt();
            v[i] = fs.nextInt();
        }

        int[] events = new int[q];
        int[] firstFail = new int[m + 1];
        Arrays.fill(firstFail, -1);

        for (int j = 0; j < q; j++) {
            int edgeId = fs.nextInt();
            events[j] = edgeId;
            if (firstFail[edgeId] == -1) {
                firstFail[edgeId] = j;
            }
        }

        DSU dsu = new DSU(n, weights);

        for (int i = 1; i <= m; i++) {
            if (firstFail[i] == -1) {
                dsu.unite(u[i], v[i]);
            }
        }

        long[] answers = new long[q];

        for (int j = q - 1; j >= 0; j--) {
            long best = dsu.getMaxWeight();
            answers[j] = (best >= k) ? best : -1L;

            int edgeId = events[j];
            if (firstFail[edgeId] == j) {
                dsu.unite(u[edgeId], v[edgeId]);
            }
        }

        StringBuilder out = new StringBuilder(q * 12);
        for (int j = 0; j < q; j++) {
            out.append(answers[j]).append('\n');
        }
        return out.toString();
    }

    public static void main(String[] args) throws IOException {
        System.out.print(solve(System.in));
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
    public void testExample1() throws Exception {
        String input = """
                5 5 5 10
                4 5 3 6 2
                1 2
                2 3
                3 4
                4 5
                2 3
                2 3 2 5 1
                """;
        String expected = """
                20
                12
                12
                -1
                -1
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                2 1 1 5
                3 5
                1 2
                1
                """;

        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                2 1 1 6
                5 5
                1 2
                1
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                5 4 4 3000000000
                1000000000 1000000000 1000000000 1000000000 1000000000
                1 2
                2 3
                3 4
                4 5
                1 4 2 3
                """;
        String expected = """
                4000000000
                3000000000
                -1
                -1
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                6 3 3 50
                10 20 30 15 15 55
                1 2
                2 3
                4 5
                1 2 3
                """;
        String expected = """
                55
                55
                55
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                4 3 3 1000000000000000
                1000000000 1000000000 1000000000 1000000000
                1 2
                2 3
                3 4
                2 1 3
                """;
        String expected = """
                -1
                -1
                -1
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                4 6 6 1
                10 20 30 40
                1 2
                1 2
                2 3
                3 4
                4 1
                1 3
                1 5 6 2 3 4
                """;
        String expected = """
                100
                100
                100
                90
                70
                40
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                4 3 7 15
                10 10 10 10
                1 2
                2 3
                3 4
                2 2 1 2 1 3 3
                """;
        String expected = """
                20
                20
                20
                20
                20
                -1
                -1
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                7 6 4 25
                10 8 7 6 5 4 3
                1 2
                1 3
                1 4
                1 5
                1 6
                1 7
                1 2 3 4
                """;
        String expected = """
                35
                28
                -1
                -1
                """;

        assertEquals(expected.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                10 9 9 1500000000
                400000000 500000000 600000000 200000000 300000000 900000000 800000000 100000000 700000000 1000000000
                1 2
                2 3
                3 4
                4 5
                5 6
                6 7
                7 8
                8 9
                9 10
                5 7 3 8 6 2 9 1 4
                """;
        String expected = """
                3500000000
                2000000000
                1800000000
                1700000000
                1700000000
                1700000000
                -1
                -1
                -1
                """;

        assertEquals(expected.trim(), run(input));
    }
}