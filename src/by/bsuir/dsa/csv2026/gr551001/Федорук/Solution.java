package by.bsuir.dsa.csv2026.gr551001.Федорук;

import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    private record Edge(int to, long bytes) {}
    private record State(int build, long distance) {}

    private static long[] minimumBytes(List<List<Edge>> reversed, int target) {
        long[] dist = new long[reversed.size()];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[target] = 0;

        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingLong(State::distance));
        queue.add(new State(target, 0));

        while (!queue.isEmpty()) {
            State current = queue.poll();
            int v = current.build();
            if (current.distance() != dist[v]) {
                continue;
            }
            for (Edge edge : reversed.get(v)) {
                long candidate = dist[v] + edge.bytes();
                if (candidate < dist[edge.to()]) {
                    dist[edge.to()] = candidate;
                    queue.add(new State(edge.to(), candidate));
                }
            }
        }
        return dist;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer header = new StringTokenizer(input.readLine());
        int n = Integer.parseInt(header.nextToken());
        int m = Integer.parseInt(header.nextToken());
        int q = Integer.parseInt(header.nextToken());
        int target = Integer.parseInt(header.nextToken());

        List<List<Edge>> reversed = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            reversed.add(new ArrayList<>());
        }
        for (int i = 0; i < m; i++) {
            StringTokenizer row = new StringTokenizer(input.readLine());
            int from = Integer.parseInt(row.nextToken());
            int to = Integer.parseInt(row.nextToken());
            long bytes = Long.parseLong(row.nextToken());
            // A package from u to v lets us extend a known route to the target from v back to u.
            reversed.get(to).add(new Edge(from, bytes));
        }

        long[] dist = minimumBytes(reversed, target);
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < q; i++) {
            int start = Integer.parseInt(input.readLine().trim());
            output.append(dist[start] == Long.MAX_VALUE ? -1 : dist[start]).append('\n');
        }
        System.out.print(output);
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream stream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(stream);
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").stripTrailing();
    }

    @Test(timeout = 5000)
    public void test01Example() throws IOException {
        String input = """
                6 8 6 5
                1 5 9000
                1 3 2000
                3 2 1000
                2 5 3000
                3 5 6000
                2 3 1500
                4 2 700
                5 6 500
                1
                4
                5
                6
                3
                1
                """;
        assertEquals("6000\n3700\n0\n-1\n4000\n6000", run(input));
    }

    @Test(timeout = 5000)
    public void test02AlreadyUpdated() throws IOException {
        String input = """
                1 0 1 1
                1
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test03EmptyCatalog() throws IOException {
        String input = """
                3 0 3 2
                1
                2
                3
                """;
        assertEquals("-1\n0\n-1", run(input));
    }

    @Test(timeout = 5000)
    public void test04ParallelPackages() throws IOException {
        String input = """
                4 6 4 4
                1 2 100
                1 2 10
                1 2 10
                2 4 20
                2 4 80
                3 3 1
                1
                2
                3
                4
                """;
        assertEquals("30\n20\n-1\n0", run(input));
    }

    @Test(timeout = 5000)
    public void test05EqualCosts() throws IOException {
        String input = """
                4 5 4 1
                4 3 20
                4 2 30
                3 1 40
                2 1 30
                4 1 60
                4
                3
                2
                1
                """;
        assertEquals("60\n40\n30\n0", run(input));
    }

    @Test(timeout = 5000)
    public void test06OneWayCycle() throws IOException {
        String input = """
                5 5 5 3
                3 1 100
                1 2 200
                2 1 300
                4 5 400
                5 3 500
                2
                4
                1
                5
                3
                """;
        assertEquals("-1\n900\n-1\n500\n0", run(input));
    }

    @Test(timeout = 5000)
    public void test07GreedyTrap() throws IOException {
        String input = """
                5 5 4 5
                1 2 1
                2 5 900
                1 3 20
                3 4 20
                4 5 20
                1
                2
                3
                4
                """;
        assertEquals("60\n900\n40\n20", run(input));
    }

    @Test(timeout = 5000)
    public void test08LargeSizes() throws IOException {
        String input = """
                4 3 4 4
                1 2 10000000000
                2 3 10000000000
                3 4 10000000000
                4
                3
                2
                1
                """;
        assertEquals("0\n10000000000\n20000000000\n30000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test09StaleEntries() throws IOException {
        String input = """
                6 9 6 6
                1 6 1000
                1 2 10
                2 6 500
                2 3 10
                3 6 300
                3 4 10
                4 6 100
                5 1 1
                4 1 10
                5
                1
                2
                3
                4
                6
                """;
        assertEquals("131\n130\n120\n110\n100\n0", run(input));
    }

    @Test(timeout = 5000)
    public void test10SparseCatalog() throws IOException {
        String input = """
                100000 5 6 100000
                1 99999 10000000000
                99999 100000 10000000000
                2 1 1
                3 2 7
                100000 4 1
                3
                2
                1
                99999
                100000
                4
                """;
        assertEquals("20000000008\n20000000001\n20000000000\n10000000000\n0\n-1", run(input));
    }
}