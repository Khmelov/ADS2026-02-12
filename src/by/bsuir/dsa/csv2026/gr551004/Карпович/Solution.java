package by.bsuir.dsa.csv2026.gr551004.Карпович;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) {
        try {
            solve();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void solve() throws IOException {
        FastInput input = new FastInput();
        int n = input.nextInt();
        int q = input.nextInt();
        long[] deficits = new long[n];
        for (int i = 0; i < n; i++) {
            deficits[i] = -(long) input.nextInt();
        }
        SegmentTree tree = new SegmentTree(deficits);

        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        for (int i = 0; i < q; i++) {
            int type = input.nextInt();
            int first = input.nextInt();
            int second = input.nextInt();
            if (type == 1) {
                tree.replace(first - 1, -(long) second);
            } else {
                output.write(Long.toString(tree.minimumCapacity(first - 1, second - 1)));
                output.write('\n');
            }
        }
        output.flush();
    }

    private record Segment(long sum, long prefix, long suffix, long best) {
        static Segment single(long value) {
            long nonnegative = Math.max(0, value);
            return new Segment(value, nonnegative, nonnegative, nonnegative);
        }

        static Segment join(Segment left, Segment right) {
            return new Segment(
                    left.sum + right.sum,
                    Math.max(left.prefix, left.sum + right.prefix),
                    Math.max(right.suffix, right.sum + left.suffix),
                    Math.max(Math.max(left.best, right.best), left.suffix + right.prefix));
        }
    }

    private static class SegmentTree {
        private final int size;
        private final Segment[] nodes;

        SegmentTree(long[] deficits) {
            size = deficits.length;
            nodes = new Segment[4 * size];
            build(1, 0, size - 1, deficits);
        }

        private void build(int node, int left, int right, long[] deficits) {
            if (left == right) {
                nodes[node] = Segment.single(deficits[left]);
                return;
            }
            int mid = (left + right) / 2;
            build(2 * node, left, mid, deficits);
            build(2 * node + 1, mid + 1, right, deficits);
            nodes[node] = Segment.join(nodes[2 * node], nodes[2 * node + 1]);
        }

        void replace(int index, long deficit) {
            replace(1, 0, size - 1, index, deficit);
        }

        private void replace(int node, int left, int right, int index, long deficit) {
            if (left == right) {
                nodes[node] = Segment.single(deficit);
                return;
            }
            int mid = (left + right) / 2;
            if (index <= mid) {
                replace(2 * node, left, mid, index, deficit);
            } else {
                replace(2 * node + 1, mid + 1, right, index, deficit);
            }
            nodes[node] = Segment.join(nodes[2 * node], nodes[2 * node + 1]);
        }

        long minimumCapacity(int from, int to) {
            return query(1, 0, size - 1, from, to).best;
        }

        private Segment query(int node, int left, int right, int from, int to) {
            if (from == left && to == right) {
                return nodes[node];
            }
            int mid = (left + right) / 2;
            if (to <= mid) {
                return query(2 * node, left, mid, from, to);
            }
            if (from > mid) {
                return query(2 * node + 1, mid + 1, right, from, to);
            }
            Segment leftPart = query(2 * node, left, mid, from, mid);
            Segment rightPart = query(2 * node + 1, mid + 1, right, mid + 1, to);
            return Segment.join(leftPart, rightPart);
        }
    }

    private static class FastInput {
        private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer tokens = new StringTokenizer("");

        int nextInt() throws IOException {
            while (!tokens.hasMoreTokens()) {
                tokens = new StringTokenizer(reader.readLine());
            }
            return Integer.parseInt(tokens.nextToken());
        }
    }

    // Each test matches the inN.txt and outN.txt files with the same number.
    @Test(timeout = 5000)
    public void testCase0() {
        String input = """
                7 5
                3 -4 -2 5 -7 1 -3
                2 1 7
                2 2 4
                1 4 8
                2 1 7
                2 5 6
                """;
        String expected = """
                10
                6
                9
                7
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase1() {
        String input = """
                4 4
                2 0 5 1
                2 1 4
                1 2 -4
                2 2 2
                2 3 4
                """;
        String expected = """
                0
                4
                0
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() {
        String input = """
                1 7
                -6
                2 1 1
                1 1 0
                2 1 1
                1 1 9
                2 1 1
                1 1 -2
                2 1 1
                """;
        String expected = """
                6
                0
                0
                2
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() {
        String input = """
                6 7
                -2 -3 -4 -5 -6 -7
                2 1 6
                2 2 5
                1 6 -1
                2 4 6
                1 1 -8
                2 1 2
                2 1 6
                """;
        String expected = """
                27
                18
                12
                11
                27
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() {
        String input = """
                6 6
                12 -8 9 -7 -3 20
                2 1 6
                2 1 3
                2 3 6
                1 3 1
                2 2 5
                2 4 6
                """;
        String expected = """
                10
                8
                10
                17
                10
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() {
        String input = """
                5 9
                0 0 0 0 0
                2 1 5
                1 2 -4
                1 5 -6
                2 1 5
                2 3 4
                1 3 10
                2 1 5
                2 2 4
                2 4 5
                """;
        String expected = """
                0
                10
                0
                6
                4
                6
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() {
        String input = """
                5 6
                -1000000000 -1000000000 -1000000000 -1000000000 -1000000000
                2 1 5
                1 3 1000000000
                2 1 5
                2 1 3
                1 1 1000000000
                2 1 5
                """;
        String expected = """
                5000000000
                3000000000
                2000000000
                2000000000
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() {
        String input = """
                9 7
                -5 5 -5 2 -5 8 -4 1 -4
                2 1 9
                2 3 5
                2 4 7
                2 6 9
                1 6 0
                2 3 9
                2 7 9
                """;
        String expected = """
                8
                8
                5
                7
                15
                7
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() {
        String input = """
                13 10
                4 -7 -2 3 6 -8 0 -4 2 -9 11 -6 -1
                2 2 12
                2 4 11
                2 8 13
                2 10 10
                2 11 11
                1 7 9
                2 2 12
                1 11 -5
                2 7 13
                2 8 13
                """;
        String expected = """
                19
                19
                11
                9
                0
                11
                23
                23
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() {
        String input = """
                6 13
                -9 3 -6 -2 7 -5
                2 1 4
                1 2 -3
                2 1 4
                1 2 -3
                2 1 4
                1 2 12
                2 1 4
                2 1 4
                2 2 6
                1 4 2
                2 2 6
                1 4 -2
                2 2 6
                """;
        String expected = """
                14
                20
                20
                9
                9
                8
                6
                8
                """;
        assertEquals(expected, run(input));
    }

    private static String run(String input) {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        InputStream previousIn = System.in;
        PrintStream previousOut = System.out;
        try (PrintStream capturedOut = new PrintStream(result, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capturedOut);
            main(new String[0]);
        } finally {
            System.setIn(previousIn);
            System.setOut(previousOut);
        }
        return result.toString(StandardCharsets.UTF_8);
    }
}
