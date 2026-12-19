package by.bsuir.dsa.csv2026.gr551004.Сидорова;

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
        int m = input.nextInt();
        RecordGroups groups = new RecordGroups(n);
        for (int i = 1; i <= n; i++) {
            int partition = input.nextInt();
            groups.validationCount[i] = 1 - partition;
        }

        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        for (int i = 0; i < m; i++) {
            groups.link(input.nextInt(), input.nextInt());
            output.write(groups.affectedRows + " " + groups.mixedGroups);
            output.write('\n');
        }
        output.flush();
    }

    private static class RecordGroups {
        private final int[] parent;
        private final int[] size;
        private final int[] validationCount;
        private int affectedRows;
        private int mixedGroups;

        RecordGroups(int n) {
            parent = new int[n + 1];
            size = new int[n + 1];
            validationCount = new int[n + 1];
            for (int i = 1; i <= n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        private int root(int record) {
            while (parent[record] != record) {
                parent[record] = parent[parent[record]];
                record = parent[record];
            }
            return record;
        }

        void link(int first, int second) {
            int a = root(first);
            int b = root(second);
            if (a == b) {
                return;
            }
            if (size[a] < size[b]) {
                int temporary = a;
                a = b;
                b = temporary;
            }

            accountFor(a, -1);
            accountFor(b, -1);
            parent[b] = a;
            size[a] += size[b];
            validationCount[a] += validationCount[b];
            accountFor(a, 1);
        }

        private void accountFor(int root, int sign) {
            int validation = validationCount[root];
            if (validation > 0 && validation < size[root]) {
                affectedRows += sign * validation;
                mixedGroups += sign;
            }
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

    @Test(timeout = 5000)
    public void testCase0() {
        String input = """
                8 7
                1 0 0 1 0 0 1 0
                2 3
                1 2
                4 5
                3 5
                6 8
                7 8
                1 7
                """;
        String expected = """
                0 0
                2 1
                3 2
                3 1
                3 1
                5 2
                5 1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase1() {
        String input = """
                1 2
                0
                1 1
                1 1
                """;
        String expected = """
                0 0
                0 0
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() {
        String input = """
                4 4
                0 0 0 0
                1 2
                3 4
                2 3
                4 1
                """;
        String expected = """
                0 0
                0 0
                0 0
                0 0
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() {
        String input = """
                4 4
                1 1 1 1
                1 4
                2 3
                3 4
                2 2
                """;
        String expected = """
                0 0
                0 0
                0 0
                0 0
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() {
        String input = """
                4 7
                1 0 1 0
                1 2
                2 1
                1 1
                3 4
                4 2
                3 1
                4 4
                """;
        String expected = """
                1 1
                1 1
                1 1
                2 2
                2 1
                2 1
                2 1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() {
        String input = """
                8 7
                0 0 0 0 0 1 1 1
                2 3
                4 5
                1 2
                6 8
                7 8
                3 4
                5 7
                """;
        String expected = """
                0 0
                0 0
                0 0
                0 0
                0 0
                0 0
                5 1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() {
        String input = """
                9 8
                1 0 0 0 0 1 0 1 0
                1 2
                4 3
                5 4
                3 2
                6 7
                8 9
                7 9
                5 8
                """;
        String expected = """
                1 1
                1 1
                1 1
                4 1
                5 2
                6 3
                6 2
                6 1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() {
        String input = """
                8 8
                1 0 1 0 1 0 1 0
                1 3
                2 4
                1 4
                5 7
                8 6
                3 7
                8 4
                7 2
                """;
        String expected = """
                0 0
                0 0
                2 1
                2 1
                2 1
                2 1
                4 1
                4 1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() {
        String input = """
                40 95
                0 0 1 1 1 1 1 1 1 0 0 0 1 0 0 1 0 0 0 1 1 0 1 0 1 0 0 1 0 1 0 1 0 1 0 1 0 1 1 0
                2 9
                39 1
                11 39
                16 29
                5 26
                2 17
                37 32
                9 13
                34 35
                2 28
                20 36
                8 25
                5 19
                29 25
                16 1
                10 33
                30 32
                16 21
                7 31
                20 20
                38 33
                25 34
                24 3
                7 18
                5 33
                16 30
                8 9
                40 19
                19 16
                35 4
                29 39
                35 2
                18 33
                40 20
                4 15
                11 10
                29 1
                30 33
                23 10
                8 23
                40 5
                40 23
                39 4
                23 40
                13 8
                13 31
                7 7
                36 3
                31 19
                24 39
                20 2
                39 8
                29 29
                22 20
                31 20
                36 37
                40 16
                26 2
                12 21
                1 1
                36 11
                34 5
                23 21
                34 8
                38 32
                5 33
                16 4
                26 4
                27 5
                30 22
                27 31
                13 35
                22 23
                24 14
                40 9
                34 22
                37 30
                22 12
                7 21
                40 3
                1 11
                15 22
                27 11
                35 35
                10 34
                34 28
                18 35
                15 22
                38 23
                37 39
                35 17
                10 20
                23 36
                24 31
                40 4
                """;
        String expected = """
                1 1
                2 2
                3 2
                4 3
                5 4
                6 4
                7 5
                7 5
                8 6
                8 6
                8 6
                8 6
                9 6
                9 6
                9 5
                9 5
                9 5
                9 5
                10 6
                10 6
                12 7
                12 6
                13 7
                14 7
                14 6
                14 5
                14 4
                15 4
                15 3
                15 3
                15 3
                15 3
                15 2
                15 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 2
                16 1
                16 1
                16 1
                16 1
                16 1
                16 1
                17 1
                17 1
                17 1
                17 1
                17 1
                18 1
                18 1
                18 1
                18 1
                18 1
                18 1
                18 1
                18 1
                18 1
                18 1
                19 1
                19 1
                19 1
                19 1
                19 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                20 1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() {
        String input = """
                8 12
                1 0 1 0 0 1 0 0
                1 2
                3 4
                6 7
                2 4
                5 8
                4 5
                8 7
                7 8
                2 2
                1 6
                3 1
                8 8
                """;
        String expected = """
                1 1
                2 2
                3 3
                3 2
                3 2
                5 2
                5 1
                5 1
                5 1
                5 1
                5 1
                5 1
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
        return result.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
