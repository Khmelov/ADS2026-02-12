package by.bsuir.dsa.csv2026.gr551004.Крук;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.PriorityQueue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class Solution {

    static class FastScanner {
        private final BufferedInputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream stream) {
            this.in = new BufferedInputStream(stream);
        }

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

    static class State implements Comparable<State> {
        final long dist;
        final int node;

        State(long dist, int node) {
            this.dist = dist;
            this.node = node;
        }

        @Override
        public int compareTo(State other) {
            return Long.compare(this.dist, other.dist);
        }
    }

    private static final long INF = 4_000_000_000_000_000_000L;

    private static int n;
    private static long tMax;
    private static int[] head;
    private static int[] to;
    private static int[] nextEdge;
    private static int[] cap;
    private static long[] lat;
    private static int edgeCount;
    private static long[] dist;

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("test")) {
            runTests();
            return;
        }

        runMainProgram();
    }

    public static void runMainProgram() throws IOException {
        System.out.print(solve(System.in));
    }

    public static String solve(InputStream inputStream) throws IOException {
        FastScanner scanner = new FastScanner(inputStream);
        StringBuilder output = new StringBuilder();
        if (scanner.hasNext()) {
            n = scanner.nextInt();
            int m = scanner.nextInt();
            tMax = scanner.nextLong();

            if (m == 0) {
                output.append("-1\n");
                return output.toString();
            }

            head = new int[n + 1];
            Arrays.fill(head, -1);

            to = new int[m];
            nextEdge = new int[m];
            cap = new int[m];
            lat = new long[m];
            dist = new long[n + 1];
            edgeCount = 0;

            int[] rawCaps = new int[m];

            for (int i = 0; i < m; i++) {
                int u = scanner.nextInt();
                int v = scanner.nextInt();
                int c = scanner.nextInt();
                long l = scanner.nextLong();

                addDirectedEdge(u, v, c, l);
                rawCaps[i] = c;
            }

            Arrays.sort(rawCaps);
            int uniqueCount = 0;
            for (int i = 0; i < m; i++) {
                if (i == 0 || rawCaps[i] != rawCaps[i - 1]) {
                    rawCaps[uniqueCount++] = rawCaps[i];
                }
            }

            int lo = 0;
            int hi = uniqueCount - 1;
            long ans = -1L;

            while (lo <= hi) {
                int mid = lo + (hi - lo) / 2;
                if (canDeliver(rawCaps[mid])) {
                    ans = rawCaps[mid];
                    lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            }

            output.append(ans).append('\n');
        }
        return output.toString();
    }

    private static void addDirectedEdge(int u, int v, int c, long l) {
        to[edgeCount] = v;
        cap[edgeCount] = c;
        lat[edgeCount] = l;
        nextEdge[edgeCount] = head[u];
        head[u] = edgeCount++;
    }

    private static boolean canDeliver(int minCap) {
        Arrays.fill(dist, INF);
        dist[1] = 0L;

        PriorityQueue<State> pq = new PriorityQueue<>();
        pq.add(new State(0L, 1));

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            long d = cur.dist;
            int u = cur.node;

            if (d > dist[u]) continue;
            if (d > tMax) return false;
            if (u == n) return true;

            for (int e = head[u]; e != -1; e = nextEdge[e]) {
                if (cap[e] < minCap) continue;
                long nd = d + lat[e];
                int v = to[e];
                if (nd <= tMax && nd < dist[v]) {
                    dist[v] = nd;
                    pq.add(new State(nd, v));
                }
            }
        }
        return dist[n] <= tMax;
    }

    public static String runProgram(String input) {
        String result = "";
        try {
            byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
            result = solve(new ByteArrayInputStream(bytes));
        } catch (IOException e) {
            result = "";
        }
        return result;
    }

    public static void runTests() {
        System.out.println("Запуск тестов...");

        int passed = 0;
        int failed = 0;

        try {
            String result = runProgram("4 5 15\n"
                    + "1 2 100 5\n"
                    + "2 4 80 12\n"
                    + "1 3 60 6\n"
                    + "3 4 70 8\n"
                    + "2 3 90 2\n");
            assertEquals("Тест 1: неверный вывод", "70\n", result);
            System.out.println("Тест 1 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 1 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("3 2 10\n"
                    + "1 2 500 7\n"
                    + "2 3 400 5\n");
            assertEquals("Тест 2: неверный вывод", "-1\n", result);
            System.out.println("Тест 2 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 2 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("2 0 100\n");
            assertEquals("Тест 3: неверный вывод", "-1\n", result);
            System.out.println("Тест 3 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 3 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("2 1 0\n"
                    + "1 2 1000000000 0\n");
            assertEquals("Тест 4: неверный вывод", "1000000000\n", result);
            System.out.println("Тест 4 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 4 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("4 3 100\n"
                    + "1 2 500 10\n"
                    + "4 2 900 5\n"
                    + "3 4 900 5\n");
            assertEquals("Тест 5: неверный вывод", "-1\n", result);
            System.out.println("Тест 5 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 5 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("3 6 20\n"
                    + "1 1 1000 0\n"
                    + "1 2 100 2\n"
                    + "1 2 300 10\n"
                    + "1 2 900 18\n"
                    + "2 3 250 10\n"
                    + "2 3 500 15\n");
            assertEquals("Тест 6: неверный вывод", "250\n", result);
            System.out.println("Тест 6 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 6 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("6 5 5000000000\n"
                    + "1 2 450 1000000000\n"
                    + "2 3 450 1000000000\n"
                    + "3 4 450 1000000000\n"
                    + "4 5 450 1000000000\n"
                    + "5 6 450 1000000000\n");
            assertEquals("Тест 7: неверный вывод", "450\n", result);
            System.out.println("Тест 7 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 7 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("6 5 5000000000\n"
                    + "1 2 450 1000000000\n"
                    + "2 3 450 1000000000\n"
                    + "3 4 450 1000000000\n"
                    + "4 5 450 1000000000\n"
                    + "5 6 450 1000000001\n");
            assertEquals("Тест 8: неверный вывод", "-1\n", result);
            System.out.println("Тест 8 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 8 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("7 9 30\n"
                    + "1 2 1000 15\n"
                    + "2 7 1000 16\n"
                    + "1 3 500 5\n"
                    + "3 4 500 5\n"
                    + "4 5 500 5\n"
                    + "5 6 500 5\n"
                    + "6 7 500 10\n"
                    + "1 4 400 10\n"
                    + "4 7 400 15\n");
            assertEquals("Тест 9: неверный вывод", "500\n", result);
            System.out.println("Тест 9 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 9 провален: " + e.getMessage());
            failed++;
        }

        try {
            String result = runProgram("5 7 14\n"
                    + "1 2 1 4\n"
                    + "2 5 1 11\n"
                    + "1 3 1 5\n"
                    + "3 4 1 4\n"
                    + "4 5 1 5\n"
                    + "2 4 1 6\n"
                    + "1 4 1 10\n");
            assertEquals("Тест 10: неверный вывод", "1\n", result);
            System.out.println("Тест 10 пройден OK");
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("Тест 10 провален: " + e.getMessage());
            failed++;
        }

        System.out.println("\nИтог: " + passed + " пройдено, " + failed + " провалено");
        if (failed == 0) {
            System.out.println("Все тесты успешно пройдены!");
        } else {
            System.out.println("Некоторые тесты провалены.");
        }
    }
    @SuppressWarnings("all")
    public static class MainTest {
        private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        private final PrintStream originalOut = System.out;

        @Before
        public void setUpStreams() {
            System.setOut(new PrintStream(outContent));
        }

        @After
        public void restoreStreams() {
            System.setOut(originalOut);
        }

        @Test(timeout = 5000)
        public void testCase1() {
            String result = runProgram("4 5 15\n"
                    + "1 2 100 5\n"
                    + "2 4 80 12\n"
                    + "1 3 60 6\n"
                    + "3 4 70 8\n"
                    + "2 3 90 2\n");
            assertEquals("70\n", result);
        }

        @Test(timeout = 5000)
        public void testCase2() {
            String result = runProgram("3 2 10\n"
                    + "1 2 500 7\n"
                    + "2 3 400 5\n");
            assertEquals("-1\n", result);
        }

        @Test(timeout = 5000)
        public void testCase3() {
            String result = runProgram("2 0 100\n");
            assertEquals("-1\n", result);
        }

        @Test(timeout = 5000)
        public void testCase4() {
            String result = runProgram("2 1 0\n"
                    + "1 2 1000000000 0\n");
            assertEquals("1000000000\n", result);
        }

        @Test(timeout = 5000)
        public void testCase5() {
            String result = runProgram("4 3 100\n"
                    + "1 2 500 10\n"
                    + "4 2 900 5\n"
                    + "3 4 900 5\n");
            assertEquals("-1\n", result);
        }

        @Test(timeout = 5000)
        public void testCase6() {
            String result = runProgram("3 6 20\n"
                    + "1 1 1000 0\n"
                    + "1 2 100 2\n"
                    + "1 2 300 10\n"
                    + "1 2 900 18\n"
                    + "2 3 250 10\n"
                    + "2 3 500 15\n");
            assertEquals("250\n", result);
        }

        @Test(timeout = 5000)
        public void testCase7() {
            String result = runProgram("6 5 5000000000\n"
                    + "1 2 450 1000000000\n"
                    + "2 3 450 1000000000\n"
                    + "3 4 450 1000000000\n"
                    + "4 5 450 1000000000\n"
                    + "5 6 450 1000000000\n");
            assertEquals("450\n", result);
        }

        @Test(timeout = 5000)
        public void testCase8() {
            String result = runProgram("6 5 5000000000\n"
                    + "1 2 450 1000000000\n"
                    + "2 3 450 1000000000\n"
                    + "3 4 450 1000000000\n"
                    + "4 5 450 1000000000\n"
                    + "5 6 450 1000000001\n");
            assertEquals("-1\n", result);
        }

        @Test(timeout = 5000)
        public void testCase9() {
            String result = runProgram("7 9 30\n"
                    + "1 2 1000 15\n"
                    + "2 7 1000 16\n"
                    + "1 3 500 5\n"
                    + "3 4 500 5\n"
                    + "4 5 500 5\n"
                    + "5 6 500 5\n"
                    + "6 7 500 10\n"
                    + "1 4 400 10\n"
                    + "4 7 400 15\n");
            assertEquals("500\n", result);
        }

        @Test(timeout = 5000)
        public void testCase10() {
            String result = runProgram("5 7 14\n"
                    + "1 2 1 4\n"
                    + "2 5 1 11\n"
                    + "1 3 1 5\n"
                    + "3 4 1 4\n"
                    + "4 5 1 5\n"
                    + "2 4 1 6\n"
                    + "1 4 1 10\n");
            assertEquals("1\n", result);
        }
    }
}