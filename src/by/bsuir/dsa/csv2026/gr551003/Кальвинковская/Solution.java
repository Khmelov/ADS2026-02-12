package by.bsuir.dsa.csv2026.gr551003.Кальвинковская;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int budget = scanner.nextInt();
        int[] costs = new int[n];
        long[] utilities = new long[n];
        for (int i = 0; i < n; i++) {
            costs[i] = scanner.nextInt();
            utilities[i] = scanner.nextLong();
        }
        long[] dp = new long[budget + 1];
        for (int i = 0; i < n; i++) {
            for (int j = budget; j >= costs[i]; j--) {
                dp[j] = Math.max(dp[j], dp[j - costs[i]] + utilities[i]);
            }
        }
        System.out.println(dp[budget]);
    }

    @Test(timeout = 5000)
    public void testA() throws Exception {
        String input = """
                3 10
                6 30
                3 14
                4 16
                """;

        assertEquals("46", run(input));
    }

    @Test(timeout = 5000)
    public void testB() throws Exception {
        String input = """
                2 0
                1 100
                2 200
                """;

        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testC() throws Exception {
        String input = """
                1 5
                5 100
                """;

        assertEquals("100", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, "UTF-8"));
        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }
}
