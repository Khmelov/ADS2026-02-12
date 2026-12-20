package by.bsuir.dsa.csv2026.gr510902.Гордеев;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        System.out.print(solve(System.in));
    }

    private static final class Fenwick {
        private final long[] tree;

        Fenwick(int n) {
            tree = new long[n + 1];
        }

        void add(int index, long bytes) {
            for (int i = index; i < tree.length; i += i & -i) {
                tree[i] += bytes;
            }
        }

        long prefix(int index) {
            long sum = 0;
            for (int i = index; i > 0; i -= i & -i) {
                sum += tree[i];
            }
            return sum;
        }
    }

    private static final class Block {
        final int last;
        final int bytes;

        Block(int last, int bytes) {
            this.last = last;
            this.bytes = bytes;
        }
    }

    private static final class Query {
        final int right;
        final int id;

        Query(int right, int id) {
            this.right = right;
            this.id = id;
        }
    }

    private static <T> List<List<T>> groups(int n) {
        List<List<T>> result = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            result.add(new ArrayList<>());
        }
        return result;
    }

    // The input contains only nonnegative decimal integers.
    private static int nextInt(BufferedInputStream input) throws IOException {
        int c;
        do {
            c = input.read();
            if (c == -1) {
                throw new EOFException();
            }
        } while (c <= ' ');

        int value = 0;
        while (c >= '0' && c <= '9') {
            value = value * 10 + c - '0';
            c = input.read();
        }
        return value;
    }

    private static String solve(InputStream source) throws IOException {
        BufferedInputStream input = new BufferedInputStream(source);
        int n = nextInt(input);
        int m = nextInt(input);
        int q = nextInt(input);
        List<List<Block>> byFirst = groups(n);
        List<List<Query>> byLeft = groups(n);

        for (int i = 0; i < m; i++) {
            int bytes = nextInt(input);
            int count = nextInt(input);
            int first = n;
            int last = 1;
            for (int j = 0; j < count; j++) {
                int snapshot = nextInt(input);
                first = Math.min(first, snapshot);
                last = Math.max(last, snapshot);
            }
            byFirst.get(first).add(new Block(last, bytes));
        }

        for (int id = 0; id < q; id++) {
            int left = nextInt(input);
            int right = nextInt(input);
            byLeft.get(left).add(new Query(right, id));
        }

        Fenwick sizes = new Fenwick(n);
        long[] answers = new long[q];
        for (int left = n; left >= 1; left--) {
            for (Block block : byFirst.get(left)) {
                sizes.add(block.last, block.bytes);
            }
            // Exactly the blocks with first >= left have been added.
            for (Query query : byLeft.get(left)) {
                answers[query.id] = sizes.prefix(query.right);
            }
        }

        StringBuilder output = new StringBuilder();
        for (long bytes : answers) {
            output.append(bytes).append('\n');
        }
        return output.toString();
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PrintStream capture = new PrintStream(out, true, "UTF-8")) {
            try {
                System.setIn(in);
                System.setOut(capture);
                main(new String[0]);
            } finally {
                System.setIn(oldIn);
                System.setOut(oldOut);
            }
        }
        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = "4 3 5\n"
                + "8000 3 3 2 2\n"
                + "3000 2 4 1\n"
                + "1000 1 4\n"
                + "2 2\n"
                + "3 3\n"
                + "2 3\n"
                + "3 4\n"
                + "1 4\n";
        assertEquals("0\n0\n8000\n1000\n12000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = "1 0 1\n"
                + "1 1\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = "1 1 1\n"
                + "1 1 1\n"
                + "1 1\n";
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = "5 1 5\n"
                + "750 4 5 2 5 2\n"
                + "2 2\n"
                + "5 5\n"
                + "2 5\n"
                + "1 4\n"
                + "3 5\n";
        assertEquals("0\n0\n750\n0\n0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = "4 4 5\n"
                + "90 1 2\n"
                + "90 2 2 2\n"
                + "90 2 2 3\n"
                + "90 2 3 2\n"
                + "3 3\n"
                + "2 2\n"
                + "2 3\n"
                + "1 1\n"
                + "1 4\n";
        assertEquals("0\n180\n360\n0\n360", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = "7 5 8\n"
                + "10 3 4 1 3\n"
                + "20 2 6 3\n"
                + "40 3 4 3 4\n"
                + "80 1 4\n"
                + "160 2 4 7\n"
                + "3 4\n"
                + "4 4\n"
                + "3 6\n"
                + "2 5\n"
                + "1 4\n"
                + "4 7\n"
                + "1 7\n"
                + "3 4\n";
        assertEquals("120\n80\n140\n120\n130\n240\n310\n120", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = "3 6 4\n"
                + "1000000000 1 1\n"
                + "1000000000 2 1 2\n"
                + "1000000000 1 2\n"
                + "1000000000 1 3\n"
                + "1000000000 2 3 2\n"
                + "7 2 1 3\n"
                + "1 3\n"
                + "1 2\n"
                + "2 3\n"
                + "2 2\n";
        assertEquals("5000000007\n3000000000\n3000000000\n1000000000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = "9 6 7\n"
                + "91 5 4 1 9 2 4\n"
                + "13 3 5 5 5\n"
                + "23 4 6 3 7 3\n"
                + "47 4 8 6 4 7\n"
                + "53 3 7 6 5\n"
                + "11 1 2\n"
                + "2 8\n"
                + "5 7\n"
                + "3 7\n"
                + "1 8\n"
                + "4 8\n"
                + "2 2\n"
                + "1 9\n";
        assertEquals("147\n66\n89\n147\n113\n11\n238", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = "200000 4 7\n"
                + "17 1 200000\n"
                + "31 2 200000 1\n"
                + "43 3 199999 199998 199999\n"
                + "59 1 1\n"
                + "200000 200000\n"
                + "1 1\n"
                + "2 199997\n"
                + "199998 200000\n"
                + "1 199999\n"
                + "1 200000\n"
                + "199999 200000\n";
        assertEquals("17\n59\n0\n60\n102\n150\n17", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = "8 8 9\n"
                + "23 1 1\n"
                + "5 2 3 2\n"
                + "17 2 8 1\n"
                + "29 3 5 1 1\n"
                + "11 1 5\n"
                + "13 2 7 6\n"
                + "19 2 7 2\n"
                + "31 3 7 3 3\n"
                + "2 7\n"
                + "1 8\n"
                + "3 7\n"
                + "1 5\n"
                + "2 6\n"
                + "6 7\n"
                + "4 4\n"
                + "1 7\n"
                + "2 7\n";
        assertEquals("79\n148\n55\n68\n16\n13\n0\n131\n79", run(input));
    }
}