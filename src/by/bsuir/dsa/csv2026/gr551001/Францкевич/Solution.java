package by.bsuir.dsa.csv2026.gr551001.Францкевич;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    private static final class ReportGroups {
        private final int[] parent;
        private final int[] size;
        private final long[] first;

        ReportGroups(long[] timestamps) {
            first = timestamps;
            parent = new int[first.length];
            size = new int[first.length];
            for (int i = 1; i < first.length; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        private int find(int v) {
            if (parent[v] != v) {
                parent[v] = find(parent[v]);
            }
            return parent[v];
        }

        void merge(int a, int b) {
            int x = find(a);
            int y = find(b);
            if (x == y) {
                return;
            }
            if (size[x] < size[y]) {
                int temp = x;
                x = y;
                y = temp;
            }
            parent[y] = x;
            size[x] += size[y];
            first[x] = Math.min(first[x], first[y]);
        }

        int count(int a) {
            return size[find(a)];
        }

        long earliest(int a) {
            return first[find(a)];
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer header = new StringTokenizer(reader.readLine());
        int n = Integer.parseInt(header.nextToken());
        int q = Integer.parseInt(header.nextToken());
        StringTokenizer times = new StringTokenizer(reader.readLine());
        long[] timestamps = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            timestamps[i] = Long.parseLong(times.nextToken());
        }

        ReportGroups groups = new ReportGroups(timestamps);
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < q; i++) {
            StringTokenizer row = new StringTokenizer(reader.readLine());
            String command = row.nextToken();
            int a = Integer.parseInt(row.nextToken());
            switch (command) {
                case "MERGE" -> groups.merge(a, Integer.parseInt(row.nextToken()));
                case "COUNT" -> output.append(groups.count(a)).append('\n');
                case "FIRST" -> output.append(groups.earliest(a)).append('\n');
                default -> throw new IllegalArgumentException(command);
            }
        }
        System.out.print(output);
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream stream = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(stream);
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
    }

    @Test(timeout = 5000)
    public void test01Example() throws IOException {
        String input = """
                6 12
                1700000000400 1700000000100 1700000000300 1700000000200 1700000000100 1700000000900
                COUNT 3
                MERGE 1 3
                FIRST 1
                MERGE 4 2
                MERGE 3 4
                COUNT 2
                FIRST 3
                MERGE 2 1
                COUNT 1
                MERGE 5 2
                FIRST 5
                COUNT 6
                """;
        assertEquals("1\n1700000000300\n4\n1700000000100\n4\n1700000000100\n1", run(input));
    }

    @Test(timeout = 5000)
    public void test02Epoch() throws IOException {
        String input = """
                1 1
                0
                FIRST 1
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test03Pair() throws IOException {
        String input = """
                2 3
                10 20
                MERGE 2 1
                FIRST 2
                COUNT 1
                """;
        assertEquals("10\n2", run(input));
    }

    @Test(timeout = 5000)
    public void test04SelfMerge() throws IOException {
        String input = """
                1 5
                10000000000000
                MERGE 1 1
                COUNT 1
                FIRST 1
                MERGE 1 1
                COUNT 1
                """;
        assertEquals("1\n10000000000000\n1", run(input));
    }

    @Test(timeout = 5000)
    public void test05NoMerges() throws IOException {
        String input = """
                4 6
                99 0 99 5
                FIRST 1
                COUNT 4
                FIRST 2
                COUNT 3
                FIRST 3
                COUNT 2
                """;
        assertEquals("99\n1\n0\n1\n99\n1", run(input));
    }

    @Test(timeout = 5000)
    public void test06RepeatedMerges() throws IOException {
        String input = """
                3 9
                70 20 10
                MERGE 1 2
                MERGE 2 1
                MERGE 1 2
                COUNT 2
                FIRST 1
                MERGE 2 3
                MERGE 3 1
                COUNT 1
                FIRST 2
                """;
        assertEquals("2\n20\n3\n10", run(input));
    }

    @Test(timeout = 5000)
    public void test07EqualTimes() throws IOException {
        String input = """
                5 9
                7 7 7 7 7
                MERGE 2 4
                MERGE 5 1
                FIRST 2
                COUNT 3
                COUNT 5
                MERGE 1 4
                COUNT 2
                FIRST 5
                COUNT 3
                """;
        assertEquals("7\n1\n2\n4\n7\n1", run(input));
    }

    @Test(timeout = 5000)
    public void test08LongTimestamps() throws IOException {
        String input = """
                6 11
                10000000000000 9999999999999 4294967296 2147483648 1 0
                FIRST 1
                MERGE 1 2
                FIRST 1
                MERGE 2 3
                FIRST 2
                MERGE 3 4
                FIRST 1
                MERGE 4 5
                MERGE 6 5
                FIRST 4
                COUNT 6
                """;
        assertEquals("10000000000000\n9999999999999\n4294967296\n2147483648\n0\n6", run(input));
    }

    @Test(timeout = 5000)
    public void test09BalancedTree() throws IOException {
        String input = """
                8 13
                80 70 60 50 40 30 20 10
                MERGE 1 2
                MERGE 3 4
                MERGE 5 6
                MERGE 7 8
                MERGE 2 4
                MERGE 6 8
                COUNT 3
                FIRST 1
                MERGE 4 8
                FIRST 2
                COUNT 5
                MERGE 7 1
                COUNT 8
                """;
        assertEquals("4\n50\n10\n8\n8", run(input));
    }

    @Test(timeout = 5000)
    public void test10UnequalGroups() throws IOException {
        String input = """
                10 17
                15 90 50 30 7 6 44 21 12 3
                MERGE 10 9
                MERGE 8 9
                MERGE 7 8
                COUNT 10
                FIRST 7
                MERGE 1 2
                MERGE 3 2
                MERGE 4 3
                MERGE 5 4
                FIRST 1
                COUNT 3
                MERGE 9 2
                FIRST 5
                COUNT 8
                FIRST 6
                MERGE 6 10
                COUNT 1
                """;
        assertEquals("4\n3\n7\n5\n3\n9\n6\n10", run(input));
    }
}