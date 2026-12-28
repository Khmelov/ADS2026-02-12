package by.bsuir.dsa.csv2026.gr551001.Коцуба;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final long INF = Long.MAX_VALUE / 4;

    private static class Edge {
        final int to;
        final int normalDelay;
        final int fastDelay;

        Edge(int to, int normalDelay, int fastDelay) {
            this.to = to;
            this.normalDelay = normalDelay;
            this.fastDelay = fastDelay;
        }
    }

    private static class State {
        final long dist;
        final int id;

        State(long dist, int id) {
            this.dist = dist;
            this.id = id;
        }
    }

    private static class FastScanner {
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
            while (c != -1 && c <= 32) {
                c = readByte();
            }
            if (c == -1) {
                return -1;
            }
            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = readByte();
            }
            int res = 0;
            while (c > 32) {
                res = res * 10 + (c - '0');
                c = readByte();
            }
            return res * sign;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(System.in);
        int n = scanner.nextInt();
        if (n == -1) {
            return;
        }
        int m = scanner.nextInt();
        int k = scanner.nextInt();

        @SuppressWarnings("unchecked")
        List<Edge>[] graph = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }

        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt() - 1;
            int v = scanner.nextInt() - 1;
            int t = scanner.nextInt();
            int f = scanner.nextInt();
            graph[u].add(new Edge(v, t, f));
            if (u != v) {
                graph[v].add(new Edge(u, t, f));
            }
        }

        int layers = k + 1;
        long[] dist = new long[n * layers];
        Arrays.fill(dist, INF);

        PriorityQueue<State> pq = new PriorityQueue<>(Comparator.comparingLong(s -> s.dist));
        dist[0] = 0;
        pq.add(new State(0, 0));

        long answer = -1;
        int targetNode = n - 1;

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            long d = cur.dist;
            int state = cur.id;

            if (d != dist[state]) {
                continue;
            }

            int u = state / layers;
            int used = state % layers;

            if (u == targetNode) {
                answer = d;
                break;
            }

            for (Edge edge : graph[u]) {
                int v = edge.to;

                int nextNormal = v * layers + used;
                long distNormal = d + edge.normalDelay;
                if (distNormal < dist[nextNormal]) {
                    dist[nextNormal] = distNormal;
                    pq.add(new State(distNormal, nextNormal));
                }

                if (used < k && edge.fastDelay < edge.normalDelay) {
                    int nextFast = v * layers + (used + 1);
                    long distFast = d + edge.fastDelay;
                    if (distFast < dist[nextFast]) {
                        dist[nextFast] = distFast;
                        pq.add(new State(distFast, nextFast));
                    }
                }
            }
        }

        System.out.println(answer);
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
    public void test0() throws Exception {
        String input = """
                4 4 1
                1 2 10 10
                2 4 10 10
                1 3 15 1
                3 4 12 12
                """;
        assertEquals("13", run(input));
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                4 2 2
                1 2 5 2
                3 4 8 3
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                2 1 0
                1 2 42 7
                """;
        assertEquals("42", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                5 6 0
                1 2 5 1
                2 3 5 1
                3 5 5 1
                1 4 10 1
                4 5 6 1
                2 4 4 2
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 4 10
                1 2 100 5
                2 3 100 10
                3 4 100 100
                1 4 250 150
                """;
        assertEquals("115", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                6 6 2
                1 2 1000000000 500000000
                2 3 1000000000 500000000
                3 4 1000000000 900000000
                4 5 1000000000 900000000
                5 6 1000000000 900000000
                2 4 1000000000 1000000000
                """;
        assertEquals("3400000000", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                4 8 1
                1 1 5 1
                2 2 10 1
                1 2 12 10
                1 2 20 2
                2 3 8 8
                2 3 15 1
                3 4 5 4
                1 4 30 16
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                7 9 2
                1 2 20 10
                2 3 20 10
                3 4 100 2
                4 7 100 2
                1 5 25 25
                5 6 25 25
                6 7 25 25
                2 5 5 5
                5 3 10 10
                """;
        assertEquals("39", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                20 32 4
                1 2 2334 861
                2 3 2914 1439
                3 4 2353 2112
                4 5 4310 296
                5 6 3859 1114
                6 7 4862 557
                7 8 3803 537
                8 9 4871 93
                9 10 990 567
                10 11 178 150
                11 12 2830 1706
                12 13 1725 145
                13 14 2606 1395
                14 15 4864 924
                15 16 951 235
                16 17 421 62
                17 18 82 2
                18 19 474 369
                19 20 851 196
                14 7 8822 1882
                17 1 1027 801
                10 11 4255 1296
                1 4 160 127
                3 11 1424 818
                3 14 3239 559
                18 14 722 258
                15 14 9644 3912
                14 13 8562 5963
                20 9 7797 6049
                12 16 5805 614
                3 4 8803 7426
                6 15 3798 2741
                """;
        assertEquals("1368", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                30 42 10
                1 2 641630163 244346721
                2 3 441254348 378230246
                3 4 662506833 291230184
                4 5 150195316 92593248
                5 6 317127795 75472036
                6 7 694468049 410169005
                7 8 472936120 217581268
                8 9 684300079 487986084
                9 10 316598280 84596913
                10 11 613291862 331723731
                11 12 557793941 5428557
                12 13 297680783 107528917
                13 14 746937225 734463522
                14 15 127758413 60643233
                15 16 703071452 587258573
                16 17 549191832 108285196
                17 18 814519109 459727043
                18 19 716711685 154979547
                19 20 953980629 406883993
                20 21 278196614 268601194
                21 22 976537765 478939038
                22 23 353127842 206531163
                23 24 811610004 778599219
                24 25 111191306 70884451
                25 26 888832759 219265534
                26 27 972049630 755082032
                27 28 776473248 731597972
                28 29 247056557 152824840
                29 30 753179917 243630854
                15 12 101067119 5827420
                12 17 81555657 33782539
                26 11 126167038 125819241
                14 8 553863923 528363303
                4 5 25116957 12014401
                25 1 406962921 348496406
                9 29 220743839 30651432
                1 23 83345824 44569162
                25 19 200168753 42926664
                24 10 382246287 86757937
                26 24 822589385 491678747
                26 23 153088428 6884129
                8 4 133861757 109670829
                """;
        assertEquals("787240412", run(input));
    }
}