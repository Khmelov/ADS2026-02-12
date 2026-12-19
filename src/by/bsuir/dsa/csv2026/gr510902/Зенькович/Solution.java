package by.bsuir.dsa.csv2026.gr510902.Зенькович;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Solution {
    private static class Input {
        private final InputStream stream = new BufferedInputStream(System.in);

        int nextInt() throws IOException {
            int c;
            do {
                c = stream.read();
                if (c == -1) throw new java.io.EOFException();
            } while (c <= ' ');
            int value = 0;
            while (c > ' ') {
                value = value * 10 + c - '0';
                c = stream.read();
            }
            return value;
        }
    }

    private static class Fenwick {
        private final long[] tree;

        Fenwick(int n) {
            tree = new long[n + 1];
        }

        void add(int index, long value) {
            for (int i = index; i < tree.length; i += i & -i) {
                tree[i] += value;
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

    private static List<List<Integer>> groups(int n) {
        List<List<Integer>> result = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) result.add(new ArrayList<>());
        return result;
    }

    public static void main(String[] args) throws IOException {
        Input in = new Input();
        int n = in.nextInt();
        int b = in.nextInt();
        int q = in.nextInt();
        int[] size = new int[b + 1];
        int[] first = new int[b + 1];
        int[] last = new int[b + 1];
        for (int id = 1; id <= b; id++) size[id] = in.nextInt();

        for (int copy = 1; copy <= n; copy++) {
            int count = in.nextInt();
            for (int j = 0; j < count; j++) {
                int id = in.nextInt();
                if (first[id] == 0) first[id] = copy;
                last[id] = copy;
            }
        }

        List<List<Integer>> ending = groups(n);
        for (int id = 1; id <= b; id++) ending.get(last[id]).add(id);

        int[] left = new int[q];
        List<List<Integer>> queries = groups(n);
        for (int i = 0; i < q; i++) {
            left[i] = in.nextInt();
            int right = in.nextInt();
            queries.get(right).add(i);
        }

        Fenwick weights = new Fenwick(n);
        long[] answer = new long[q];
        for (int r = 1; r <= n; r++) {
            // К моменту ответа учтены все блоки с last <= r, каждый ровно один раз.
            for (int id : ending.get(r)) {
                weights.add(first[id], size[id]);
            }
            for (int i : queries.get(r)) {
                answer[i] = weights.prefix(r) - weights.prefix(left[i] - 1);
            }
        }
        StringBuilder output = new StringBuilder();
        for (long value : answer) output.append(value).append('\n');
        System.out.print(output);
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PrintStream capture = new PrintStream(out, true, "UTF-8")) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = "3 5 5\n"
                + "100 200 300 400 500\n"
                + "3 1 2 3\n3 2 3 4\n3 3 4 5\n"
                + "1 2\n2 2\n1 1\n2 3\n1 3\n";
        assertEquals("300\n0\n100\n900\n1500", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = "1 1 1\n"
                + "1\n"
                + "1 1\n"
                + "1 1\n";
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = "4 1 4\n"
                + "80\n"
                + "1 1\n1 1\n1 1\n1 1\n"
                + "1 3\n2 4\n1 4\n3 3\n";
        assertEquals("0\n0\n80\n0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = "3 3 5\n"
                + "10 20 30\n"
                + "4 1 1 1 2\n2 2 2\n2 3 3\n"
                + "1 1\n1 2\n2 3\n3 3\n1 3\n";
        assertEquals("10\n30\n30\n30\n60", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = "5 3 5\n"
                + "7 11 13\n"
                + "1 1\n1 2\n0\n1 3\n1 1\n"
                + "3 3\n2 4\n1 4\n2 5\n1 5\n";
        assertEquals("0\n24\n24\n24\n31", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = "1 4 2\n"
                + "1000000000 1000000000 1000000000 1000000000\n"
                + "4 4 3 2 1\n"
                + "1 1\n1 1\n";
        assertEquals("4000000000\n4000000000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = "5 5 7\n"
                + "10 10 20 20 5\n"
                + "0\n2 1 2\n2 3 1\n2 4 5\n0\n"
                + "4 5\n2 3\n3 4\n2 3\n1 1\n1 5\n2 2\n";
        assertEquals("25\n40\n45\n40\n0\n65\n10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = "6 6 7\n"
                + "5 10 15 20 25 30\n"
                + "2 1 2\n2 3 4\n2 2 5\n2 3 6\n2 1 5\n1 4\n"
                + "2 5\n1 5\n2 6\n3 4\n1 6\n4 4\n1 3\n";
        assertEquals("70\n85\n90\n30\n105\n30\n10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = "5 6 7\n"
                + "1000000000 1000000000 1000000000 1000000000 1000000000 1000000000\n"
                + "2 1 6\n2 2 5\n2 3 4\n2 2 5\n2 1 6\n"
                + "3 3\n2 4\n1 4\n2 5\n1 5\n1 2\n4 5\n";
        assertEquals("2000000000\n4000000000\n4000000000\n4000000000\n6000000000\n0\n0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = "8 8 8\n"
                + "1 2 4 8 16 32 64 128\n"
                + "3 1 2 3\n1 4\n2 5 6\n1 7\n2 4 8\n2 5 7\n2 2 6\n3 1 3 8\n"
                + "5 8\n2 5\n3 6\n3 7\n2 7\n1 7\n2 8\n1 8\n";
        assertEquals("128\n8\n80\n112\n120\n122\n248\n255", run(input));
    }
}
