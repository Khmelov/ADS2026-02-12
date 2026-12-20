package by.bsuir.dsa.csv2026.gr551003.Юркевич;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StreamTokenizer in = new StreamTokenizer(br);
        StringBuilder out = new StringBuilder();

        in.nextToken();
        int n = (int) in.nval;
        in.nextToken();
        long T = (long) in.nval;

        long[] tq = new long[n];
        long[] vq = new long[n];
        int head = 0, tail = 0;

        for (int i = 0; i < n; i++) {
            in.nextToken();
            long t = (long) in.nval;
            in.nextToken();
            long v = (long) in.nval;

            while (head < tail && tq[head] < t - T) {
                head++;
            }
            while (head < tail && vq[tail - 1] <= v) {
                tail--;
            }
            tq[tail] = t;
            vq[tail] = v;
            tail++;

            out.append(vq[head]).append('\n');
        }

        System.out.print(out);
    }
}

class MainTest {

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                3 2
                1 5
                2 3
                4 8
                """;
        assertEquals("""
                5
                5
                8""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 0
                0 0
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                5 0
                10 7
                11 2
                12 9
                13 4
                14 6
                """;
        assertEquals("""
                7
                2
                9
                4
                6""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                6 100
                1 5
                2 5
                3 5
                4 5
                5 5
                6 5
                """;
        assertEquals("""
                5
                5
                5
                5
                5
                5""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                4 5
                0 10
                5 1
                10 2
                11 3
                """;
        assertEquals("""
                10
                10
                10
                3""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                5 1000000000
                1 3
                2 8
                3 1
                4 9
                5 2
                """;
        assertEquals("""
                3
                8
                8
                9
                9""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                5 100
                1 100
                2 90
                3 80
                4 70
                5 60
                """;
        assertEquals("""
                100
                100
                100
                100
                100""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                7 3
                1 1
                2 2
                3 3
                4 100
                5 5
                6 6
                7 7
                """;
        assertEquals("""
                1
                2
                3
                100
                100
                100
                100""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                3 1000000000
                0 1000000000
                500000000 999999999
                1000000000 1000000000
                """;
        assertEquals("""
                1000000000
                1000000000
                1000000000""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                20 5
                0 12
                1 7
                2 15
                4 3
                5 9
                6 20
                8 4
                9 11
                10 6
                11 18
                13 2
                14 14
                15 8
                16 5
                17 19
                19 1
                20 10
                21 16
                22 13
                24 17
                """;
        assertEquals("""
                12
                12
                15
                15
                15
                20
                20
                20
                20
                20
                18
                18
                18
                18
                19
                19
                19
                19
                19
                17""", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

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
}