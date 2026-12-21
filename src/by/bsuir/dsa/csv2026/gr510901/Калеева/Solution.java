package by.bsuir.dsa.csv2026.gr510901.Калеева;

import java.io.*;
import java.util.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.experimental.runners.Enclosed;

import static org.junit.Assert.assertEquals;

@RunWith(Enclosed.class)
public class Solution {

    public static void main(String[] args) throws Exception {
        FastScanner scanner = new FastScanner(System.in);

        int n = scanner.nextInt();
        int m = scanner.nextInt();
        int s = scanner.nextInt();

        List<List<Integer>> graph = new ArrayList<>();

        for (int i = 0; i <= n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt();
            int v = scanner.nextInt();

            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        int[] distance = new int[n + 1];
        Arrays.fill(distance, -1);

        Queue<Integer> queue = new ArrayDeque<>();

        distance[s] = 0;
        queue.add(s);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int next : graph.get(current)) {
                if (distance[next] == -1) {
                    distance[next] = distance[current] + 1;
                    queue.add(next);
                }
            }
        }

        StringBuilder result = new StringBuilder();

        for (int i = 1; i <= n; i++) {
            if (i > 1) {
                result.append(" ");
            }

            result.append(distance[i]);
        }

        System.out.println(result);
    }

    static class FastScanner {
        private final BufferedReader reader;
        private StringTokenizer tokenizer;

        FastScanner(InputStream input) {
            reader = new BufferedReader(
                new InputStreamReader(input)
            );
        }

        int nextInt() throws IOException {
            while (tokenizer == null || !tokenizer.hasMoreTokens()) {
                tokenizer = new StringTokenizer(reader.readLine());
            }

            return Integer.parseInt(tokenizer.nextToken());
        }
    }

    public static class Tests {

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
                Solution.main(new String[0]);
            } finally {
                System.setIn(oldIn);
                System.setOut(oldOut);
            }

            return out.toString().trim().replace("\r\n", "\n");
        }

        @Test(timeout = 5000)
        public void testExample1() throws Exception {
            String input = """
                5 4 1
                1 2
                1 3
                2 4
                3 4
                """;

            assertEquals("0 1 1 2 -1", run(input));
        }

        @Test(timeout = 5000)
        public void testExample2() throws Exception {
            String input = """
                1 0 1
                """;

            assertEquals("0", run(input));
        }

        @Test(timeout = 5000)
        public void testExample3() throws Exception {
            String input = """
                2 1 2
                1 2
                """;

            assertEquals("1 0", run(input));
        }

        @Test(timeout = 5000)
        public void testExample4() throws Exception {
            String input = """
                6 5 1
                1 2
                2 3
                3 4
                4 5
                5 6
                """;

            assertEquals("0 1 2 3 4 5", run(input));
        }

        @Test(timeout = 5000)
        public void testExample5() throws Exception {
            String input = """
                6 5 3
                3 1
                3 2
                3 4
                3 5
                3 6
                """;

            assertEquals("1 1 0 1 1 1", run(input));
        }

        @Test(timeout = 5000)
        public void testExample6() throws Exception {
            String input = """
                6 6 1
                1 2
                2 3
                3 1
                3 4
                4 5
                5 6
                """;

            assertEquals("0 1 1 2 3 4", run(input));
        }

        @Test(timeout = 5000)
        public void testExample7() throws Exception {
            String input = """
                8 4 2
                1 2
                2 3
                4 5
                6 7
                """;

            assertEquals("1 0 1 -1 -1 -1 -1 -1", run(input));
        }

        @Test(timeout = 5000)
        public void testExample8() throws Exception {
            String input = """
                8 9 1
                1 2
                2 3
                3 4
                4 5
                1 6
                6 5
                5 7
                7 8
                2 6
                """;

            assertEquals("0 1 2 3 2 1 3 4", run(input));
        }

        @Test(timeout = 5000)
        public void testExample9() throws Exception {
            String input = """
                7 0 4
                """;

            assertEquals("-1 -1 -1 0 -1 -1 -1", run(input));
        }

        @Test(timeout = 5000)
        public void testExample10() throws Exception {
            String input = """
        8 7 1
        1 2
        1 3
        2 4
        3 4
        4 5
        6 7
        7 8
        """;

            assertEquals("0 1 1 2 3 -1 -1 -1", run(input));
        }
    }
}
