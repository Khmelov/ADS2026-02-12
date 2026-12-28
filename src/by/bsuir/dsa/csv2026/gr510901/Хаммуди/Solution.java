package by.bsuir.dsa.csv2026.gr510901.Хаммуди;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static StreamTokenizer in;

    // StreamTokenizer loses precision above 2^53, so numbers are read as words.
    static long next() throws IOException {
        in.nextToken();
        return Long.parseLong(in.sval);
    }

    public static void main(String[] args) throws IOException {
        in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        in.resetSyntax();
        in.wordChars('0', '9');
        in.whitespaceChars(0, ' ');

        int n = (int) next();
        int q = (int) next();
        long[] a = new long[n];
        for (int i = 0; i < n; i++) a[i] = next();
        Arrays.sort(a);
        long[] p = new long[n + 1];
        for (int i = 0; i < n; i++) p[i + 1] = p[i] + a[i];

        StringBuilder out = new StringBuilder();
        while (q-- > 0) {
            long b = next();
            if (b >= p[n]) {
                out.append(-1).append('\n');
                continue;
            }
            int lo = 0, hi = n - 1;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (p[mid] + (n - mid) * a[mid] > b) hi = mid;
                else lo = mid + 1;
            }
            out.append((b - p[lo]) / (n - lo)).append('\n');
        }
        System.out.print(out);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
            4 4
            100 20 300 50
            200 70 470 3
            """;
        assertEquals("""
            65
            17
            -1
            0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
            1 3
            1
            0 1 2
            """;
        assertEquals("""
            0
            -1
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
            1 4
            1000000000
            0 999999999 1000000000 1000000000000000000
            """;
        assertEquals("""
            0
            999999999
            -1
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
            5 6
            5 5 5 5 5
            0 4 5 24 25 26
            """;
        assertEquals("""
            0
            0
            1
            4
            -1
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
            4 5
            7 1 9 3
            3 4 5 19 20
            """;
        assertEquals("""
            0
            1
            1
            8
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
            4 5
            10 10 10 1000000
            39 40 41 1000029 1000030
            """;
        assertEquals("""
            9
            10
            11
            999999
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
            10 6
            1 2 3 4 5 6 7 8 9 10
            9 10 19 40 54 55
            """;
        assertEquals("""
            0
            1
            2
            5
            9
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
            5 3
            1000000000 1000000000 1000000000 1000000000 1000000000
            1000000000 4999999999 5000000000
            """;
        assertEquals("""
            200000000
            999999999
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
            20 10
            138 583 868 822 783 65 262 121 508 780 461 484 668 389 808 215 97 500 30 915
            6386 7090 9952 34 11400 7297 4363 11821 3748 9685
            """;
        assertEquals("""
            422
            482
            -1
            1
            -1
            503
            264
            -1
            220
            -1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
            30 10
            999999331 999999970 999999154 999999404 999999666 999999049 999999074 999999840 999999548 999999096 999999374 999999596 999999059 999999931 999999519 999999219 999999038 999999088 999999444 999999428 999999071 999999246 999999092 999999564 999999434 999999060 999999846 999999579 999999126 999999970
            0 29 30 14999990908 29999981815 29999981816 1000000000000000000 22433640537 19874674357 4070378921
            """;
        assertEquals("""
            0
            0
            1
            499999696
            999999969
            -1
            -1
            747788017
            662489145
            135679297""", run(input));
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
