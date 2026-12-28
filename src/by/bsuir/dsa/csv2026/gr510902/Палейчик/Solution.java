package by.bsuir.dsa.csv2026.gr510902.Палейчик;

import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {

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
                if (len <= 0) return -1;
            }
            return buffer[ptr++];
        }

        long nextLong() throws IOException {
            int c;
            do {
                c = readByte();
            } while (c <= ' ' && c != -1);
            if (c == -1) return Long.MIN_VALUE;

            boolean neg = false;
            if (c == '-') {
                neg = true;
                c = readByte();
            }

            long res = 0;
            while (c > ' ') {
                res = res * 10 + (c - '0');
                c = readByte();
            }
            return neg ? -res : res;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    private static final class ChunkNode implements Comparable<ChunkNode> {
        final long priority;
        final int id;

        ChunkNode(long priority, int id) {
            this.priority = priority;
            this.id = id;
        }

        @Override
        public int compareTo(ChunkNode other) {
            int cmp = Long.compare(this.priority, other.priority);
            return cmp != 0 ? cmp : Integer.compare(this.id, other.id);
        }
    }

    public static String solve(InputStream in) throws IOException {
        FastScanner scanner = new FastScanner(in);
        long first = scanner.nextLong();
        if (first == Long.MIN_VALUE) return "";
        int n = (int) first;
        int m = scanner.nextInt();

        long[] priority = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            priority[i] = scanner.nextLong();
        }

        List<List<Integer>> adj = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        int[] inDegree = new int[n + 1];
        for (int j = 0; j < m; j++) {
            int u = scanner.nextInt();
            int v = scanner.nextInt();
            adj.get(u).add(v);
            inDegree[v]++;
        }

        PriorityQueue<ChunkNode> pq = new PriorityQueue<>();
        for (int i = 1; i <= n; i++) {
            if (inDegree[i] == 0) {
                pq.add(new ChunkNode(priority[i], i));
            }
        }

        int[] loadOrder = new int[n];
        int loadedCount = 0;
        boolean[] loaded = new boolean[n + 1];

        while (!pq.isEmpty()) {
            ChunkNode current = pq.poll();
            int u = current.id;

            loaded[u] = true;
            loadOrder[loadedCount++] = u;

            for (int v : adj.get(u)) {
                inDegree[v]--;
                if (inDegree[v] == 0) {
                    pq.add(new ChunkNode(priority[v], v));
                }
            }
        }

        StringBuilder out = new StringBuilder();
        if (loadedCount == n) {
            out.append("OK\n");
            for (int i = 0; i < n; i++) {
                if (i > 0) out.append(' ');
                out.append(loadOrder[i]);
            }
        } else {
            long blockedSum = 0;
            for (int i = 1; i <= n; i++) {
                if (!loaded[i]) {
                    blockedSum += priority[i];
                }
            }
            out.append("CYCLE\n");
            out.append(loadedCount).append(' ').append(blockedSum);
        }

        return out.toString();
    }

    public static void main(String[] args) throws IOException {
        String ans = solve(System.in);
        if (!ans.isEmpty()) {
            System.out.println(ans);
        }
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8.name()));
        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString(StandardCharsets.UTF_8.name()).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test01_example1() throws Exception {
        assertEquals("OK\n2 4 1 3 5", run("""
5 5
30 10 20 10 5
1 3
2 3
2 4
3 5
4 5
"""));
    }

    @Test(timeout = 5000)
    public void test02_example2() throws Exception {
        assertEquals("CYCLE\n1 550", run("""
4 4
100 50 200 300
1 2
2 3
3 4
4 2
"""));
    }

    @Test(timeout = 5000)
    public void test03_minSingle() throws Exception {
        assertEquals("OK\n1", run("""
1 0
42
"""));
    }

    @Test(timeout = 5000)
    public void test04_selfLoop() throws Exception {
        assertEquals("CYCLE\n0 999", run("""
1 1
999
1 1
"""));
    }

    @Test(timeout = 5000)
    public void test05_noDependenciesTieBreak() throws Exception {
        assertEquals("OK\n4 2 5 1 3", run("""
5 0
50 10 50 5 10
"""));
    }

    @Test(timeout = 5000)
    public void test06_parallelEdges() throws Exception {
        assertEquals("OK\n1 2 3", run("""
3 4
10 20 30
1 2
1 2
2 3
1 3
"""));
    }

    @Test(timeout = 5000)
    public void test07_partialComponentCycle() throws Exception {
        assertEquals("CYCLE\n3 150", run("""
6 6
10 20 30 40 50 60
1 2
2 3
4 5
5 6
6 4
3 4
"""));
    }

    @Test(timeout = 5000)
    public void test08_chainInversePriority() throws Exception {
        assertEquals("OK\n1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28", run("""
28 27
28 27 26 25 24 23 22 21 20 19 18 17 16 15 14 13 12 11 10 9 8 7 6 5 4 3 2 1
1 2
2 3
3 4
4 5
5 6
6 7
7 8
8 9
9 10
10 11
11 12
12 13
13 14
14 15
15 16
16 17
17 18
18 19
19 20
20 21
21 22
22 23
23 24
24 25
25 26
26 27
27 28
"""));
    }

    @Test(timeout = 5000)
    public void test09_fullCycleOverflow64() throws Exception {
        assertEquals("CYCLE\n0 27000000000", run("""
27 27
1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000
1 2
2 3
3 4
4 5
5 6
6 7
7 8
8 9
9 10
10 11
11 12
12 13
13 14
14 15
15 16
16 17
17 18
18 19
19 20
20 21
21 22
22 23
23 24
24 25
25 26
26 27
27 1
"""));
    }

    @Test(timeout = 5000)
    public void test10_smallOverflow64() throws Exception {
        assertEquals("CYCLE\n1 4000000000", run("""
5 5
1 1000000000 1000000000 1000000000 1000000000
1 2
2 3
3 4
4 2
4 5
"""));
    }
}