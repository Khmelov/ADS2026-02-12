package by.bsuir.dsa.csv2026.gr551002.Гаранин;

import java.io.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import java.util.Arrays;
import java.util.Scanner;

public class Solution {
    static boolean fits(long[] x, int k, long d) {
        int n = x.length / 2;
        int[] next = new int[2 * n];
        int j = 0;
        for (int i = 0; i < x.length; i++) {
            while (j < x.length && x[j] <= x[i] + d) j++;
            next[i] = j;
        }

        for (int s = 0; s < n; s++) {
            int p = s;
            for (int used = 0; used < k; used++) {
                p = next[p];
                if (p >= s + n) return true;
            }
        }
        return false;
    }

    static long solve(long[] a, int k, long length) {
        int n = a.length;
        long[] x = Arrays.copyOf(a, 2 * n);
        Arrays.sort(x, 0, n);
        for (int i = 0; i < n; i++) x[i + n] = x[i] + length;

        long lo = 0, hi = length;
        while (lo < hi) {
            long mid = (lo + hi) / 2;
            if (fits(x, k, mid)) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int k = in.nextInt();
        long length = in.nextLong();
        long[] a = new long[n];
        for (int i = 0; i < n; i++) a[i] = in.nextLong();
        System.out.println(solve(a, k, length));
    }

    private String run(String input) {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(out));
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString().trim();
    }

    @Test public void test1() {
        assertEquals("4", run("5 2 20 1 3 9 12 19"));
    }

    @Test public void test2() {
        assertEquals("0", run("1 1 1 0"));
    }

    @Test public void test3() {
        assertEquals("0", run("4 4 25 21 9 2 15"));
    }

    @Test public void test4() {
        assertEquals("1", run("2 1 100 99 0"));
    }

    @Test public void test5() {
        assertEquals("18", run("4 1 24 0 6 12 18"));
    }

    @Test public void test6() {
        assertEquals("4", run("6 2 30 18 2 16 6 14 4"));
    }

    @Test public void test7() {
        assertEquals("2", run("7 3 7 6 5 4 3 2 1 0"));
    }

    @Test public void test8() {
        assertEquals("3", run("5 2 100 0 1 2 3 50"));
    }

    @Test public void test9() {
        assertEquals("666666666", run("3 1 1000000000 999999999 333333333 666666666"));
    }

    @Test public void test10() {
        assertEquals("9", run("8 3 40 14 9 39 5 18 1 26 29"));
    }
}