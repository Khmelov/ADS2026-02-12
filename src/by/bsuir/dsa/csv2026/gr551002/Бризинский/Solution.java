package by.bsuir.dsa.csv2026.gr551002.Бризинский;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final class Edge implements Comparable<Edge> {
        final int u;
        final int v;
        final int cost;

        Edge(int u, int v, int cost) {
            this.u = u;
            this.v = v;
            this.cost = cost;
        }

        @Override
        public int compareTo(Edge other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    private static final class DSU {
        private final int[] parent;
        private final int[] size;
        private int components;

        DSU(int n) {
            this.parent = new int[n + 1];
            this.size = new int[n + 1];
            this.components = n;
            for (int i = 1; i <= n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[x] != root) {
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        boolean union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return false;
            }
            if (size[rootA] < size[rootB]) {
                int tmp = rootA;
                rootA = rootB;
                rootB = tmp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
            components--;
            return true;
        }

        int getComponents() {
            return components;
        }
    }

    private static final class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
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
            int c = readByte();
            while (c <= ' ' && c != -1) {
                c = readByte();
            }
            if (c == -1) {
                throw new EOFException("Unexpected end of input");
            }
            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = readByte();
            }
            int res = 0;
            while (c > ' ') {
                res = res * 10 + (c - '0');
                c = readByte();
            }
            return res * sign;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(System.in);

        int n = scanner.nextInt();
        int e = scanner.nextInt();
        int m = scanner.nextInt();
        int lMax = scanner.nextInt();

        DSU dsu = new DSU(n);
        for (int i = 0; i < e; i++) {
            int a = scanner.nextInt();
            int b = scanner.nextInt();
            dsu.union(a, b);
        }

        Edge[] validOffers = new Edge[m];
        int validCount = 0;
        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt();
            int v = scanner.nextInt();
            int cost = scanner.nextInt();
            int latency = scanner.nextInt();
            if (latency <= lMax && u != v) {
                validOffers[validCount++] = new Edge(u, v, cost);
            }
        }

        Arrays.sort(validOffers, 0, validCount);

        long totalCost = 0L;
        int addedLinks = 0;
        for (int i = 0; i < validCount && dsu.getComponents() > 1; i++) {
            Edge edge = validOffers[i];
            if (dsu.union(edge.u, edge.v)) {
                totalCost += edge.cost;
                addedLinks++;
            }
        }

        if (dsu.getComponents() != 1) {
            System.out.println(-1);
        } else {
            System.out.println(totalCost + " " + addedLinks);
        }
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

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
                5 2 6 10
                1 2
                3 4
                2 3 100 15
                2 3 250 8
                1 4 200 10
                4 5 150 5
                2 5 180 9
                1 2 50 3
                """;
        assertEquals("330 2", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                1 0 0 0
                """;
        assertEquals("0 0", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                4 5 2 5
                1 2
                2 3
                3 1
                3 4
                2 2
                1 4 10 1
                2 4 5 2
                """;
        assertEquals("0 0", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 1 2 100
                1 2
                3 4 50 10
                1 2 10 5
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                3 1 2 20
                1 2
                2 3 100 21
                1 3 50 25
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                3 0 6 15
                1 2 10 16
                1 2 500 15
                1 2 300 15
                2 3 20 100
                2 3 400 14
                1 3 350 15
                """;
        assertEquals("650 2", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                6 5 5 50
                1 2
                1 2
                2 3
                3 1
                4 5
                1 4 100 50
                2 5 100 10
                3 6 100 25
                5 6 100 30
                1 6 100 51
                """;
        assertEquals("200 2", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                5 3 6 100
                1 2
                2 3
                4 5
                1 3 1 1
                1 2 2 1
                4 5 3 1
                3 4 500 50
                2 5 450 100
                1 4 400 101
                """;
        assertEquals("450 1", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                6 0 6 1000000000
                1 2 1000000000 1000000000
                2 3 1000000000 500000000
                3 4 1000000000 0
                4 5 900000000 100
                5 6 800000000 200
                1 6 950000000 300
                """;
        assertEquals("4650000000 5", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                10 7 13 100
                1 2
                2 3
                3 1
                4 4
                5 6
                6 5
                8 9
                1 4 500000000 100
                2 4 100000000 101
                4 5 700000000 80
                3 6 650000000 99
                6 7 1000000000 50
                7 8 900000000 100
                7 7 1 0
                8 10 400000000 105
                9 10 850000000 100
                1 10 950000000 90
                5 9 1000000000 100
                2 7 600000000 101
                3 8 999999999 100
                """;
        assertEquals("3850000000 5", run(input));
    }
}