package by.bsuir.dsa.csv2026.gr551001.Акинчиц;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String headerLine = nextNonEmptyLine(reader);
        if (headerLine == null) {
            return;
        }

        StringTokenizer st = new StringTokenizer(headerLine);
        int n = Integer.parseInt(st.nextToken());
        long literalCost = Long.parseLong(st.nextToken());
        long refCost = Long.parseLong(st.nextToken());

        String s = st.hasMoreTokens() ? st.nextToken() : nextNonEmptyLine(reader);
        if (s == null) {
            return;
        }

        System.out.println(solve(n, literalCost, refCost, s));
    }

    static long solve(int n, long literalCost, long refCost, String s) {
        char[] chars = s.toCharArray();
        int len = Math.min(n, chars.length);
        int[] maxMatch = new int[len + 1];

        for (int shift = 1; shift < len; shift++) {
            int matched = 0;
            for (int p = shift; p < len; p++) {
                if (chars[p] == chars[p - shift]) {
                    matched++;
                } else {
                    matched = 0;
                }
                int candidate = Math.min(matched, shift);
                if (candidate > maxMatch[p + 1]) {
                    maxMatch[p + 1] = candidate;
                }
            }
        }

        long[] dp = new long[len + 1];
        for (int i = 1; i <= len; i++) {
            long best = dp[i - 1] + literalCost;
            if (maxMatch[i] > 0) {
                best = Math.min(best, dp[i - maxMatch[i]] + refCost);
            }
            dp[i] = best;
        }
        return dp[len];
    }

    private static String nextNonEmptyLine(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return null;
    }

    private String run(String input) throws IOException {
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

    @Test
    public void sample1() throws IOException {
        assertEquals("11", run("""
                12 1 3
                xababcdxabcd
                """));
    }

    @Test
    public void sample2() throws IOException {
        assertEquals("7", run("""
                8 1 3
                aaaaaaaa
                """));
    }
}
