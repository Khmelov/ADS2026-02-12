package by.bsuir.dsa.csv2026.gr510901.Гаврилюк;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

public class Solution {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int k = scanner.nextInt();
        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextLong();
        }

        long left = 0;
        long right = 0;
        for (long x : a) {
            if (x > left) left = x;
            right += x;
        }

        long ans = right;
        while (left <= right) {
            long mid = (left + right) / 2;
            if (canDo(a, k, mid)) {
                ans = mid;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }

        System.out.println(ans);
    }

    private static boolean canDo(long[] a, int k, long maxSum) {
        int parts = 1;
        long currentSum = 0;
        for (long x : a) {
            if (currentSum + x > maxSum) {
                parts++;
                currentSum = x;
                if (parts > k) return false;
            } else {
                currentSum += x;
            }
        }
        return true;
    }

    @org.junit.Test
    public void testExample1() throws Exception {
        String input = """
                4 2
                2 4 5 7
                """;
        org.junit.Assert.assertEquals("11", run(input));
    }

    @org.junit.Test
    public void testExample2() throws Exception {
        String input = """
                3 1
                10 20 30
                """;
        org.junit.Assert.assertEquals("60", run(input));
    }

    @org.junit.Test
    public void testExample3() throws Exception {
        String input = """
                3 5
                10 20 30
                """;
        org.junit.Assert.assertEquals("30", run(input));
    }

    @org.junit.Test
    public void testExample4() throws Exception {
        String input = """
                1 1
                1000000000
                """;
        org.junit.Assert.assertEquals("1000000000", run(input));
    }

    @org.junit.Test
    public void testExample5() throws Exception {
        String input = """
                4 2
                5 5 5 5
                """;
        org.junit.Assert.assertEquals("10", run(input));
    }

    @org.junit.Test
    public void testExample6() throws Exception {
        String input = """
                5 3
                1 1 100 1 1
                """;
        org.junit.Assert.assertEquals("100", run(input));
    }

    @org.junit.Test
    public void testExample7() throws Exception {
        String input = """
                3 2
                1000000000 1000000000 1000000000
                """;
        org.junit.Assert.assertEquals("2000000000", run(input));
    }

    @org.junit.Test
    public void testExample8() throws Exception {
        String input = """
                5 3
                3 3 3 3 3
                """;
        org.junit.Assert.assertEquals("6", run(input));
    }

    @org.junit.Test
    public void testExample9() throws Exception {
        String input = """
                4 2
                10 8 6 4
                """;
        org.junit.Assert.assertEquals("18", run(input));
    }

    @org.junit.Test
    public void testExample10() throws Exception {
        String input = """
                7 3
                4 2 4 5 1 6 3
                """;
        org.junit.Assert.assertEquals("10", run(input));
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