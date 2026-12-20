package by.bsuir.dsa.csv2026.gr551003.Яхнин;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Random;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        long x = sc.nextLong();
        long y = sc.nextLong();
        long p = 0, q = 0;
        for (int bit = 30; bit >= 0; bit--) {
            long bx = (x >> bit) & 1L;
            long by = (y >> bit) & 1L;
            if (bx == 1 && by == 1) {
                // Common bit: assign to q (heuristic; distance is optimal
                // because p is always a submask of x and q of y)
                q |= (1L << bit);
            } else {
                if (bx == 1) p |= (1L << bit);
                if (by == 1) q |= (1L << bit);
            }
        }
        System.out.println(p + " " + q);
    }

    @Test(timeout = 5000)
    public void testSameBits() throws Exception {
        // x = y = 7 (111b), need p & q = 0
        String input = """
                7 7
                """;
        String result = run(input);
        String[] parts = result.split(" ");
        long p = Long.parseLong(parts[0]);
        long q = Long.parseLong(parts[1]);
        assertEquals(0, p & q);
        long dist = Math.abs(7 - p) + Math.abs(7 - q);
        // Optimal: p=7, q=0 or p=0, q=7 -> dist 7
        assertEquals(7, dist);
    }

    @Test(timeout = 5000)
    public void testOptimalDistance() throws Exception {
        long[][] cases = {
                {3, 5}, {0, 0}, {7, 7}, {1, 1}, {6, 5}, {9, 10},
                {5, 6}, {15, 15}, {1L << 29, 1L << 29},
                {123456, 654321}, {1, 0}, {0, 1},
                {(1L << 30) - 1, (1L << 30) - 1}
        };
        for (long[] c : cases) {
            String input = c[0] + " " + c[1] + "\n";
            String result = run(input);
            String[] parts = result.split(" ");
            long p = Long.parseLong(parts[0]);
            long q = Long.parseLong(parts[1]);
            assertEquals("p & q must be 0 for " + c[0] + "," + c[1], 0, p & q);
            long dist = Math.abs(c[0] - p) + Math.abs(c[1] - q);
            assertEquals("distance for " + c[0] + "," + c[1], c[0] & c[1], dist);
        }
    }

    @Test(timeout = 5000)
    public void testRandomCases() throws Exception {
        Random rnd = new Random(42);
        for (int i = 0; i < 200; i++) {
            long x = rnd.nextInt(1 << 30);
            long y = rnd.nextInt(1 << 30);
            String input = x + " " + y + "\n";
            String result = run(input);
            String[] parts = result.split(" ");
            long p = Long.parseLong(parts[0]);
            long q = Long.parseLong(parts[1]);
            assertEquals("p & q must be 0 for " + x + "," + y, 0, p & q);
            long dist = Math.abs(x - p) + Math.abs(y - q);
            assertEquals("distance for " + x + "," + y, x & y, dist);
        }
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