package by.bsuir.dsa.csv2026.gr551002.Дьячков;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.StreamTokenizer;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Arrays;
import org.junit.Test;

public class Solution {

    private static int[] parent;
    private static int[] size;

    private static int find(int x) {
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

    private static boolean union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return false;
        }
        if (size[a] < size[b]) {
            int tmp = a;
            a = b;
            b = tmp;
        }
        parent[b] = a;
        size[a] += size[b];
        return true;
    }

    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new BufferedInputStream(System.in));
        in.nextToken();
        int n = (int) in.nval;
        in.nextToken();
        int m = (int) in.nval;

        int[] us = new int[m];
        int[] vs = new int[m];
        long[] keys = new long[m];
        for (int i = 0; i < m; i++) {
            in.nextToken();
            us[i] = (int) in.nval;
            in.nextToken();
            vs[i] = (int) in.nval;
            in.nextToken();
            long w = (long) in.nval;
            keys[i] = (w << 18) | i;
        }
        Arrays.sort(keys);

        parent = new int[n + 1];
        size = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        long total = 0;
        int used = 0;
        for (int i = 0; i < m && used < n - 1; i++) {
            int idx = (int) (keys[i] & ((1L << 18) - 1));
            long w = keys[i] >> 18;
            if (union(us[idx], vs[idx])) {
                total += w;
                used++;
            }
        }

        System.out.println(used == n - 1 ? total : -1);
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                4 5
                1 2 1
                2 3 2
                3 4 3
                1 4 4
                1 3 5
                """;
        assertEquals("6", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                2 1
                1 2 1000000000
                """;
        assertEquals("1000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                4 2
                1 2 5
                3 4 7
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                3 1
                1 2 4
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                3 4
                1 2 10
                1 2 3
                2 3 8
                2 3 5
                """;
        assertEquals("8", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                5 5
                1 2 2
                2 3 2
                3 4 2
                4 5 2
                5 1 2
                """;
        assertEquals("8", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                4 6
                1 2 1000000000
                1 3 1000000000
                1 4 1000000000
                2 3 1000000000
                2 4 1000000000
                3 4 1000000000
                """;
        assertEquals("3000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                6 9
                1 2 7
                1 3 3
                1 4 9
                1 5 2
                1 6 6
                2 3 20
                4 5 15
                5 6 1
                3 6 30
                """;
        assertEquals("22", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                7 11
                1 2 7
                1 4 5
                2 3 8
                2 4 9
                2 5 7
                3 5 5
                4 5 15
                4 6 6
                5 6 8
                5 7 9
                6 7 11
                """;
        assertEquals("39", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                8 13
                1 2 4
                2 3 8
                3 4 7
                4 5 9
                5 6 10
                6 7 2
                7 8 1
                8 1 8
                2 8 11
                3 7 6
                3 5 2
                7 6 4
                4 6 14
                """;
        assertEquals("30", run(input));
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