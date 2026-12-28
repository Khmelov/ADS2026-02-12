package by.bsuir.dsa.csv2026.gr551002.Шендер;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static final long INF = Long.MAX_VALUE / 2;

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringTokenizer st = nextTokenLine(reader);
        if (st == null) {
            return;
        }

        int n = Integer.parseInt(st.nextToken());
        long p = Long.parseLong(st.nextToken());
        long h = Long.parseLong(st.nextToken());
        long l = Long.parseLong(st.nextToken());

        long[] a = new long[n];
        int idx = 0;
        while (idx < n) {
            if (!st.hasMoreTokens()) {
                st = nextTokenLine(reader);
                if (st == null) {
                    break;
                }
            }
            a[idx++] = Long.parseLong(st.nextToken());
        }

        long[] dp = new long[n + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;

        for (int i = 1; i <= n; i++) {
            long payloadSum = 0;
            for (int j = i - 1; j >= 0; j--) {
                payloadSum += a[j];
                long rawBatchSize = h + payloadSum;
                if (rawBatchSize > l) {
                    break;
                }
                if (dp[j] != INF) {
                    long pages = (rawBatchSize + p - 1) / p;
                    if (dp[j] + pages < dp[i]) {
                        dp[i] = dp[j] + pages;
                    }
                }
            }
            if (dp[i] == INF) {
                System.out.println(-1);
                return;
            }
        }

        System.out.println(dp[n]);
    }

    private static StringTokenizer nextTokenLine(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                return new StringTokenizer(line);
            }
        }
        return null;
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                3 100 10 200
                60 35 60
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                4 100 10 200
                70 20 70 20
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                1 4096 64 4096
                4032
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 1024 32 500
                100 200 470 50
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                5 50 0 100
                25 25 50 30 20
                """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                4 100 40 100
                50 50 50 50
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                6 4096 128 8192
                500 600 700 400 800 900
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                3 1000000000 500000000 3000000000
                1000000000 1000000000 1000000000
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                8 100 20 250
                40 40 80 10 10 80 40 40
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                10 100 15 220
                66 20 66 20 66 20 66 20 66 20
                """;
        assertEquals("6", run(input));
    }
}