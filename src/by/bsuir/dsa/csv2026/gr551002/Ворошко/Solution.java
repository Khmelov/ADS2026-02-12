package by.bsuir.dsa.csv2026.gr551002.Ворошко;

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

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner(System.in);
        int n = sc.nextInt();
        int k = sc.nextInt();
        int w = sc.nextInt();
        int r = sc.nextInt();
        int s = sc.nextInt();
        int t = sc.nextInt();

        int totalVertices = n + k;
        int totalEdges = w + r;

        int[] head = new int[totalVertices + 1];
        Arrays.fill(head, -1);
        int[] edgeTo = new int[totalEdges];
        int[] edgeNext = new int[totalEdges];
        int edgeCount = 0;

        for (int i = 0; i < w; i++) {
            int service = sc.nextInt();
            int topic = sc.nextInt();
            int topicVertex = n + topic;
            edgeTo[edgeCount] = topicVertex;
            edgeNext[edgeCount] = head[service];
            head[service] = edgeCount++;
        }

        for (int i = 0; i < r; i++) {
            int service = sc.nextInt();
            int topic = sc.nextInt();
            int topicVertex = n + topic;
            edgeTo[edgeCount] = service;
            edgeNext[edgeCount] = head[topicVertex];
            head[topicVertex] = edgeCount++;
        }

        int[] dist = new int[totalVertices + 1];
        Arrays.fill(dist, -1);

        int[] queue = new int[totalVertices];
        int qHead = 0;
        int qTail = 0;

        dist[s] = 0;
        queue[qTail++] = s;
        int affectedCount = 1;

        while (qHead < qTail) {
            int cur = queue[qHead++];
            for (int e = head[cur]; e != -1; e = edgeNext[e]) {
                int nxt = edgeTo[e];
                if (dist[nxt] == -1) {
                    dist[nxt] = dist[cur] + 1;
                    if (nxt <= n) {
                        affectedCount++;
                    }
                    queue[qTail++] = nxt;
                }
            }
        }

        int distToTarget = (dist[t] == -1) ? -1 : dist[t] / 2;
        System.out.println(distToTarget + " " + affectedCount);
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
                ptr = 0;
                len = in.read(buffer);
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }

        int nextInt() throws IOException {
            int c = readByte();
            while (c != -1 && c <= ' ') {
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

    // ==================== JUnit 4 Tests ====================

    @Test(timeout = 5000)
    public void test01() throws Exception {
        String input = """
                6 3 5 5
                1 4
                1 1
                2 2
                3 3
                1 3
                4 1
                2 1
                3 2
                4 3
                5 2
                1 1
                """;
        assertEquals("1 5", run(input));
    }

    @Test(timeout = 5000)
    public void test02() throws Exception {
        String input = """
                4 2 3 3
                1 4
                1 1
                2 1
                3 2
                2 1
                4 2
                3 2
                """;
        assertEquals("-1 2", run(input));
    }

    @Test(timeout = 5000)
    public void test03() throws Exception {
        String input = """
                1 1 0 0
                1 1
                """;
        assertEquals("0 1", run(input));
    }

    @Test(timeout = 5000)
    public void test04() throws Exception {
        String input = """
                5 3 4 0
                2 2
                1 1
                2 1
                2 2
                3 3
                """;
        assertEquals("0 1", run(input));
    }

    @Test(timeout = 5000)
    public void test05() throws Exception {
        String input = """
                4 2 3 3
                2 1
                1 1
                3 1
                4 2
                2 1
                2 2
                1 2
                """;
        assertEquals("-1 1", run(input));
    }

    @Test(timeout = 5000)
    public void test06() throws Exception {
        String input = """
                4 2 6 6
                1 4
                1 1
                1 1
                1 2
                2 2
                2 2
                3 2
                1 1
                2 1
                2 1
                3 1
                4 2
                4 2
                """;
        assertEquals("1 4", run(input));
    }

    @Test(timeout = 5000)
    public void test07() throws Exception {
        String input = """
                6 5 7 6
                1 6
                1 1
                2 2
                3 3
                4 4
                4 1
                1 5
                5 4
                2 1
                3 2
                4 3
                6 4
                5 5
                1 3
                """;
        assertEquals("2 6", run(input));
    }

    @Test(timeout = 5000)
    public void test08() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("30 3 31 31\n1 30\n");
        for (int i = 1; i <= 15; i++) sb.append(i).append(" 1\n");
        for (int i = 16; i <= 30; i++) sb.append(i).append(" 2\n");
        sb.append("15 3\n");
        for (int i = 1; i <= 15; i++) sb.append(i).append(" 1\n");
        for (int i = 16; i <= 30; i++) sb.append(i).append(" 2\n");
        sb.append("16 3\n");

        assertEquals("3 30", run(sb.toString()));
    }

    @Test(timeout = 2000)
    public void test09() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("200000 200000 101 101\n1 200000\n");
        for (int i = 1; i <= 50; i++) sb.append(i).append(" 200000\n");
        sb.append("100000 199999\n");
        for (int i = 199951; i <= 200000; i++) sb.append(i).append(" 199999\n");
        for (int i = 1; i <= 50; i++) sb.append(i).append(" 200000\n");
        sb.append("100000 200000\n");
        for (int i = 199951; i <= 200000; i++) sb.append(i).append(" 199999\n");

        assertEquals("2 101", run(sb.toString()));
    }

    @Test(timeout = 2000)
    public void test10() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("200000 200000 103 102\n1 200000\n");
        for (int i = 0; i < 100; i++) {
            int u = (i == 0) ? 1 : 2000 * i;
            int topic = 2000 * i + 1;
            sb.append(u).append(' ').append(topic).append('\n');
        }
        sb.append("100000 100002\n100001 1\n199999 200000\n");
        for (int i = 0; i < 100; i++) {
            int v = 2000 * (i + 1);
            int topic = 2000 * i + 1;
            sb.append(v).append(' ').append(topic).append('\n');
        }
        sb.append("100001 100002\n199998 200000\n");

        assertEquals("100 102", run(sb.toString()));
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
}