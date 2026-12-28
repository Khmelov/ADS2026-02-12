package by.bsuir.dsa.csv2026.gr551001.Березина;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static long minCostToMakeNonDecreasing(int[] load, int incCost, int decCost) {
        int n = load.length;
        if (n <= 1) {
            return 0L;
        }

        long[] candidates = new long[n];
        for (int i = 0; i < n; i++) {
            candidates[i] = load[i];
        }
        Arrays.sort(candidates);

        int m = 0;
        for (int i = 0; i < n; i++) {
            if (i == 0 || candidates[i] != candidates[i - 1]) {
                candidates[m++] = candidates[i];
            }
        }

        long inc = incCost;
        long dec = decCost;

        long[] dp = new long[m];
        for (int j = 0; j < m; j++) {
            dp[j] = unitChangeCost(load[0], candidates[j], inc, dec);
        }

        for (int i = 1; i < n; i++) {
            long[] prefixMin = new long[m];
            prefixMin[0] = dp[0];
            for (int j = 1; j < m; j++) {
                prefixMin[j] = Math.min(prefixMin[j - 1], dp[j]);
            }

            long[] nextDp = new long[m];
            for (int j = 0; j < m; j++) {
                nextDp[j] = prefixMin[j] + unitChangeCost(load[i], candidates[j], inc, dec);
            }
            dp = nextDp;
        }

        long answer = dp[0];
        for (int j = 1; j < m; j++) {
            if (dp[j] < answer) {
                answer = dp[j];
            }
        }
        return answer;
    }

    private static long unitChangeCost(long current, long target, long incCost, long decCost) {
        if (target > current) {
            return (target - current) * incCost;
        }
        if (target < current) {
            return (current - target) * decCost;
        }
        return 0L;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();
        int[] load = new int[n];
        for (int i = 0; i < n; i++) {
            load[i] = scanner.nextInt();
        }
        int incCost = scanner.nextInt();
        int decCost = scanner.nextInt();

        System.out.println(minCostToMakeNonDecreasing(load, incCost, decCost));
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                1
                42
                7 3
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                1
                -100
                10 20
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                5
                -10 -5 -5 0 12
                4 9
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                5
                5 4 3 2 1
                3 3
                """;
        assertEquals("18", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                3
                10 5 0
                1 100
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                3
                10 5 0
                100 1
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                5
                4 1 1 7 2
                2 3
                """;
        assertEquals("19", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                4
                -3 -8 -1 -6
                3 2
                """;
        assertEquals("20", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                2
                100 -100
                5 5
                """;
        assertEquals("1000", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                3
                1000000 -1000000 1000000
                1000000 1000000
                """;
        assertEquals("2000000000000", run(input));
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