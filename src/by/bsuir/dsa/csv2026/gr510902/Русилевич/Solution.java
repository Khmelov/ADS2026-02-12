package by.bsuir.dsa.csv2026.gr510902.Русилевич;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final long INF = Long.MAX_VALUE / 4;
    private static final int COMPOUNDS = 4; // 0: Soft, 1: Medium, 2: Hard, 3: Intermediate

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }

        int L = scanner.nextInt();
        long P = scanner.nextLong();
        long H = scanner.nextLong();
        String weather = scanner.next();

        long[] b = new long[COMPOUNDS];
        long[] d = new long[COMPOUNDS];
        int[] m = new int[COMPOUNDS];
        for (int c = 0; c < COMPOUNDS; c++) {
            b[c] = scanner.nextLong();
            d[c] = scanner.nextLong();
            m[c] = scanner.nextInt();
        }

        int[] dryPref = new int[L + 1];
        for (int i = 1; i <= L; i++) {
            dryPref[i] = dryPref[i - 1] + (weather.charAt(i - 1) == 'D' ? 1 : 0);
        }
        boolean hasWet = dryPref[L] < L;

        long[][][] dp = new long[L + 1][COMPOUNDS][2];
        for (int i = 0; i <= L; i++) {
            for (int c = 0; c < COMPOUNDS; c++) {
                Arrays.fill(dp[i][c], INF);
            }
        }

        for (int i = 1; i <= L; i++) {
            for (int c = 0; c < COMPOUNDS; c++) {
                if (!hasWet && c == 3) {
                    continue; // Intermediate is prohibited in a completely dry race
                }
                int maxLen = Math.min(i, m[c]);
                for (int len = 1; len <= maxLen; len++) {
                    int prevLap = i - len;
                    int dryLaps = dryPref[i] - dryPref[prevLap];
                    int wetLaps = len - dryLaps;

                    if (c < 3 && wetLaps > 0) {
                        break; // Dry slicks cannot run on wet laps
                    }

                    long stintTime = (long) len * b[c] + (long) len * (len - 1) / 2 * d[c];
                    if (c == 3) {
                        stintTime += (long) dryLaps * H;
                    }

                    if (prevLap == 0) {
                        int startFlag = hasWet ? 1 : 0;
                        if (stintTime < dp[i][c][startFlag]) {
                            dp[i][c][startFlag] = stintTime;
                        }
                    } else {
                        for (int prevC = 0; prevC < COMPOUNDS; prevC++) {
                            for (int prevFlag = 0; prevFlag < 2; prevFlag++) {
                                if (dp[prevLap][prevC][prevFlag] == INF) {
                                    continue;
                                }
                                int newFlag = (prevFlag == 1 || c != prevC) ? 1 : 0;
                                long candidate = dp[prevLap][prevC][prevFlag] + P + stintTime;
                                if (candidate < dp[i][c][newFlag]) {
                                    dp[i][c][newFlag] = candidate;
                                }
                            }
                        }
                    }
                }
            }
        }

        long answer = INF;
        for (int c = 0; c < COMPOUNDS; c++) {
            if (dp[L][c][1] < answer) {
                answer = dp[L][c][1];
            }
        }

        System.out.println(answer == INF ? -1 : answer);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        PrintStream ps = new PrintStream(out, true, StandardCharsets.UTF_8.name());
        System.setIn(in);
        System.setOut(ps);

        try {
            main(new String[0]);
            ps.flush();
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8.name()).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1DryRaceOneStop() throws Exception {
        String input = """
                6 20000 10000
                DDDDDD
                80000 2000 4
                82000 1000 6
                85000 500 6
                90000 1000 6
                """;
        assertEquals("515000", run(input));
    }

    @Test(timeout = 5000)
    public void test2SingleDryLapImpossible() throws Exception {
        String input = """
                1 20000 5000
                D
                80000 1000 5
                82000 500 10
                85000 200 15
                90000 800 10
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test3ShortDryGapStayOnInter() throws Exception {
        String input = """
                3 20000 5000
                WDW
                80000 1000 3
                82000 500 3
                85000 200 3
                90000 1000 3
                """;
        assertEquals("278000", run(input));
    }

    @Test(timeout = 5000)
    public void test4LongDryGapPitForSlicks() throws Exception {
        String input = """
                5 10000 15000
                WDDDW
                80000 1000 5
                82000 500 5
                85000 200 5
                90000 1000 5
                """;
        assertEquals("443000", run(input));
    }

    @Test(timeout = 5000)
    public void test5SingleWetLapLegal() throws Exception {
        String input = """
                1 20000 5000
                W
                80000 1000 5
                82000 500 10
                85000 200 15
                90000 0 1
                """;
        assertEquals("90000", run(input));
    }

    @Test(timeout = 5000)
    public void test6DryRaceTwoStopSameCompoundThenMedium() throws Exception {
        String input = """
                7 5000 10000
                DDDDDDD
                75000 1000 3
                85000 1000 7
                90000 500 7
                95000 1000 7
                """;
        assertEquals("551000", run(input));
    }

    @Test(timeout = 5000)
    public void test7DryRaceOnlyOneCompoundAvailable() throws Exception {
        String input = """
                4 20000 5000
                DDDD
                80000 1000 4
                82000 500 0
                85000 200 0
                90000 1000 4
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test8ZeroPenaltiesMixedRace() throws Exception {
        String input = """
                6 0 0
                WWDDWW
                85000 0 2
                88000 0 6
                92000 0 6
                80000 0 2
                """;
        assertEquals("480000", run(input));
    }

    @Test(timeout = 5000)
    public void test9EarlyPitToInterBeforeRain() throws Exception {
        String input = """
                6 22000 4000
                DDDDWW
                80000 1000 3
                84000 1000 6
                87000 500 6
                90000 1000 6
                """;
        assertEquals("542000", run(input));
    }

    @Test(timeout = 5000)
    public void test10MaxLapsLongOverflowStress() throws Exception {
        String input = """
                200 180000000 45000000
                DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDWWWWWWWWWWWWWWWWWWWWWWWWWDDDWWWWWWWWWWWWWWWWWWWWWWDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDWWWWWWWWWWWWWWWWWWWWDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD
                100000000 5000000 18
                105000000 1500000 32
                115000000 500000 55
                125000000 1800000 30
                """;
        assertEquals("26989700000", run(input));
    }
}