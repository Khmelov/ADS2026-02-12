package by.bsuir.dsa.csv2026.gr551001.Аненко;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(System.in);
        String firstToken = scanner.next();
        if (firstToken == null) {
            return;
        }

        int n = Integer.parseInt(firstToken);
        long d = Long.parseLong(scanner.next());
        long bMax = Long.parseLong(scanner.next());

        long[] t = new long[n];
        long[] s = new long[n];

        for (int i = 0; i < n; i++) {
            t[i] = Long.parseLong(scanner.next());
            s[i] = Long.parseLong(scanner.next());
        }

        if (!canReplicate(t, s, d, bMax)) {
            System.out.println(-1);
            return;
        }

        long left = 1;
        long right = bMax;
        while (left < right) {
            long mid = left + (right - left) / 2;
            if (canReplicate(t, s, d, mid)) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }

        System.out.println(left);
    }

    private static boolean canReplicate(long[] t, long[] s, long d, long b) {
        long scaledTime = 0;
        for (int i = 0; i < t.length; i++) {
            long arrival = b * t[i];
            if (arrival > scaledTime) {
                scaledTime = arrival;
            }
            scaledTime += s[i];
            if (scaledTime > b * (t[i] + d)) {
                return false;
            }
        }
        return true;
    }

    private static class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;
        private StringTokenizer st;

        FastScanner(InputStream in) {
            this.in = new BufferedInputStream(in);
        }

        String next() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = readLine();
                if (line == null) {
                    return null;
                }
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }

        private String readLine() throws IOException {
            StringBuilder sb = new StringBuilder();
            int c;
            while ((c = readByte()) != -1) {
                if (c == '\r') {
                    continue;
                }
                if (c == '\n') {
                    break;
                }
                sb.append((char) c);
            }
            if (c == -1 && sb.length() == 0) {
                return null;
            }
            return sb.toString();
        }

        private int readByte() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8.name()));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8.name()).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                5 2 200
                0 100
                1 100
                2 100
                3 100
                4 100
                """;
        assertEquals("84", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                4 3 100
                0 60
                1 60
                20 90
                21 60
                """;
        assertEquals("38", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                1 3 100
                10 10
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 5 1000
                7 120
                7 80
                7 150
                7 51
                """;
        assertEquals("81", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                3 2 75
                10 100
                11 100
                12 101
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                2 2 1000000000
                0 500000000
                1 500000000
                """;
        assertEquals("333333334", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                3 3 1000000000
                999999998 1000000000
                999999999 1000000000
                1000000000 1000000000
                """;
        assertEquals("600000000", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                5 10 1000
                0 5
                15 10
                30 1
                45 8
                60 10
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                2 1 1000000000
                0 1000000000
                1 1000000000
                """;
        assertEquals("1000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                20 4 5000
                0 300
                0 400
                2 200
                5 500
                20 800
                21 900
                21 700
                22 1000
                23 600
                24 800
                50 100
                51 200
                52 150
                100 1200
                100 1200
                100 1200
                101 900
                105 300
                110 500
                111 400
                """;
        assertEquals("900", run(input));
    }
}