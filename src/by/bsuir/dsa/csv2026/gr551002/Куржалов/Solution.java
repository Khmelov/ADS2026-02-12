package by.bsuir.dsa.csv2026.gr551002.Куржалов;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import java.util.Scanner;

public class Solution {
    private static boolean fits(long[] blocks, int k, long capacity) {
        int volumes = 1;
        long used = 0;
        for (long block : blocks) {
            if (block > capacity) return false;
            if (used > capacity - block) {
                if (++volumes > k) return false;
                used = 0;
            }
            used += block;
        }
        return true;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int k = in.nextInt();
        long[] blocks = new long[n];
        long left = 0, right = 0;

        for (int i = 0; i < n; i++) {
            blocks[i] = in.nextLong();
            left = Math.max(left, blocks[i]);
            right += blocks[i];
        }
        while (left < right) {
            long mid = left + (right - left) / 2;
            if (fits(blocks, k, mid)) right = mid;
            else left = mid + 1;
        }
        System.out.println(left);
    }

    private String run(String input) throws Exception {
        java.io.InputStream oldIn = System.in;
        java.io.PrintStream oldOut = System.out;
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        try {
            System.setIn(new java.io.ByteArrayInputStream(
                    input.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            System.setOut(new java.io.PrintStream(output, true, "UTF-8"));
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return output.toString("UTF-8").trim();
    }

    @Test public void test01() throws Exception {
        assertEquals("60", run("5 3\n10 20 30 40 50\n"));
    }

    @Test public void test02() throws Exception {
        assertEquals("9", run("4 2\n8 1 1 8\n"));
    }

    @Test public void test03() throws Exception {
        assertEquals("1", run("1 1\n1\n"));
    }

    @Test public void test04() throws Exception {
        assertEquals("1000000000000", run("1 1\n1000000000000\n"));
    }

    @Test public void test05() throws Exception {
        assertEquals("26", run("5 1\n7 3 9 2 5\n"));
    }

    @Test public void test06() throws Exception {
        assertEquals("9", run("5 5\n9 2 9 1 3\n"));
    }

    @Test public void test07() throws Exception {
        assertEquals("15", run("7 3\n5 5 5 5 5 5 5\n"));
    }

    @Test public void test08() throws Exception {
        assertEquals("12", run("4 2\n8 8 2 2\n"));
    }

    @Test public void test09() throws Exception {
        String input = "2000 1\n" + "1000000000000 ".repeat(50)
                + "1 ".repeat(1949) + "1\n";
        assertEquals("50000000001950", run(input));
    }

    @Test public void test10() throws Exception {
        String input = "2000 2000\n1000000000000 "
                + "1 ".repeat(1998) + "1\n";
        assertEquals("1000000000000", run(input));
    }
}
