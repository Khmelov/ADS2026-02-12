package by.bsuir.dsa.csv2026.gr510902.Омелькович;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    static final class FenwickTree {
        private final int[] tree;

        FenwickTree(int n) {
            tree = new int[n + 1];
        }

        void add(int index, int delta) {
            for (int i = index; i < tree.length; i += i & -i) {
                tree[i] += delta;
            }
        }

        int prefixSum(int index) {
            int total = 0;
            for (int i = index; i > 0; i -= i & -i) {
                total += tree[i];
            }
            return total;
        }

        int sum(int left, int right) {
            if (left > right) {
                return 0;
            }
            return prefixSum(right) - prefixSum(left - 1);
        }
    }

    public static int[] analyze(int[] photos) {
        int n = photos.length;
        int[] lastPosition = new int[n + 1];
        int[] result = new int[n];
        FenwickTree marks = new FenwickTree(n);

        for (int position = 1; position <= n; position++) {
            int photo = photos[position - 1];
            int previous = lastPosition[photo];

            if (previous != 0) {
                result[position - 1] = marks.sum(previous + 1, position - 1) + 1;
                marks.add(previous, -1);
            }
            marks.add(position, 1);
            lastPosition[photo] = position;
        }
        return result;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);

        int n = Integer.parseInt(in.readLine().trim());
        StringTokenizer tokens = new StringTokenizer(in.readLine());
        int[] photos = new int[n];
        for (int i = 0; i < n; i++) {
            photos[i] = Integer.parseInt(tokens.nextToken());
        }

        int[] result = analyze(photos);
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < result.length; i++) {
            if (i > 0) {
                line.append(' ');
            }
            line.append(result[i]);
        }
        out.println(line);
        out.flush();
    }


    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                7
                1 2 3 2 2 4 1
                """;

        assertEquals("""
                0 0 0 2 1 0 4""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1
                1
                """;

        assertEquals("""
                0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                6
                4 4 4 4 4 4
                """;

        assertEquals("""
                0 1 1 1 1 1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                5
                5 3 1 2 4
                """;

        assertEquals("""
                0 0 0 0 0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                7
                1 2 1 2 1 2 1
                """;

        assertEquals("""
                0 0 2 2 2 2 2""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                9
                1 2 2 3 2 3 3 2 1
                """;

        assertEquals("""
                0 0 1 0 2 2 1 2 3""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                8
                1 2 3 4 4 3 2 1
                """;

        assertEquals("""
                0 0 0 0 1 2 3 4""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                8
                8 1 8 2 8 1 1 8
                """;

        assertEquals("""
                0 0 2 0 2 3 1 2""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                10
                1 2 3 4 5 1 2 3 4 5
                """;

        assertEquals("""
                0 0 0 0 0 5 5 5 5 5""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                14
                7 3 7 9 2 3 9 7 7 2 3 9 4 7
                """;

        assertEquals("""
                0 0 2 0 0 4 3 4 1 4 4 4 0 5""", run(input));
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
}