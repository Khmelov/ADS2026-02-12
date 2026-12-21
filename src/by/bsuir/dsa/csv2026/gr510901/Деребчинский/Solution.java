package by.bsuir.dsa.csv2026.gr510901.Деребчинский;

import java.io.*;
import java.util.StringTokenizer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    private static class Fenwick {
        private final long[] tree;

        Fenwick(int n) {
            tree = new long[n + 1];
        }

        void add(int i, long delta) {
            for (; i < tree.length; i += i & -i) {
                tree[i] += delta;
            }
        }

        long prefix(int i) {
            long sum = 0;
            for (; i > 0; i -= i & -i) {
                sum += tree[i];
            }
            return sum;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in));

        int n = Integer.parseInt(in.readLine().trim());

        Fenwick weights = new Fenwick(n);
        int[] last = new int[n + 1];

        long total = 0;
        long capacity = 0;

        for (int i = 1; i <= n; i++) {
            StringTokenizer row =
                    new StringTokenizer(in.readLine());

            int id = Integer.parseInt(row.nextToken());
            long size = Long.parseLong(row.nextToken());

            int p = last[id];

            if (p == 0) {
                total += size;
                capacity = Math.max(capacity, size);
            } else {
                capacity = Math.max(
                        capacity,
                        total - weights.prefix(p - 1)
                );

                weights.add(p, -size);
            }

            weights.add(i, size);
            last[id] = i;
        }

        System.out.println(capacity);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                7
                1 4
                2 3
                1 4
                3 5
                3 5
                1 4
                2 3
                """;

        assertEquals("12", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                0
                """;

        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                1
                1 1
                """;

        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                4
                4 9
                4 9
                4 9
                4 9
                """;

        assertEquals("9", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                4
                2 7
                1 13
                3 7
                4 9
                """;

        assertEquals("13", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                5
                1 2
                2 5
                2 5
                2 5
                1 2
                """;

        assertEquals("7", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                6
                1 6
                2 4
                1 6
                3 7
                4 5
                3 7
                """;

        assertEquals("12", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                5
                1 100
                2 8
                3 9
                2 8
                3 9
                """;

        assertEquals("100", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                4
                1 1000000000
                2 1000000000
                3 1000000000
                1 1000000000
                """;

        assertEquals("3000000000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                10
                1 1000000000
                2 1000000000
                3 1000000000
                4 1000000000
                5 1000000000
                6 1000000000
                7 1000000000
                8 1000000000
                9 1000000000
                1 1000000000
                """;

        assertEquals("9000000000", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in =
                new ByteArrayInputStream(input.getBytes());

        ByteArrayOutputStream out =
                new ByteArrayOutputStream();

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