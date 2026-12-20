package by.bsuir.dsa.csv2026.gr510902.Стреха;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static long solve(BufferedReader in) throws IOException {
        StringTokenizer s = new StringTokenizer(in.readLine());
        long n = Long.parseLong(s.nextToken());
        int m = Integer.parseInt(s.nextToken());
        long k = Long.parseLong(s.nextToken());

        long[][] cache = new long[m + 1][2];
        for (int i = 0; i < m; i++) {
            s = new StringTokenizer(in.readLine());
            cache[i][0] = Long.parseLong(s.nextToken());
            cache[i][1] = Long.parseLong(s.nextToken());
        }
        // This extra interval handles the final gap.
        cache[m][0] = cache[m][1] = n + 1;
        Arrays.sort(cache, Comparator.comparingLong(a -> a[0]));

        long next = 1, requests = 0;
        for (long[] range : cache) {
            if (next < range[0]) {
                long gap = range[0] - next;
                long count = (gap + k - 1) / k;
                requests += count;
                next += count * k;
            }
            next = Math.max(next, range[1] + 1);
        }
        return requests;
    }

    public static void main(String[] args) throws IOException {
        System.out.println(solve(new BufferedReader(new InputStreamReader(System.in))));
    }

    private String run(String input) throws IOException {
        return Long.toString(solve(new BufferedReader(new StringReader(input))));
    }

    @Test public void test01() throws IOException {
        assertEquals("2", run("12 4 4\n8 10\n1 2\n5 5\n7 9"));
    }

    @Test public void test02() throws IOException {
        assertEquals("1", run("1 0 1"));
    }

    @Test public void test03() throws IOException {
        assertEquals("0", run("1 1 1\n1 1"));
    }

    @Test public void test04() throws IOException {
        assertEquals("4", run("17 0 5"));
    }

    @Test public void test05() throws IOException {
        assertEquals("0", run("10 5 3\n6 10\n2 4\n1 5\n1 5\n3 3"));
    }

    @Test public void test06() throws IOException {
        assertEquals("2", run("10 1 4\n2 9"));
    }

    @Test public void test07() throws IOException {
        assertEquals("7", run("15 3 1\n9 11\n3 6\n5 7"));
    }

    @Test public void test08() throws IOException {
        assertEquals("1", run("8 2 10\n2 3\n6 7"));
    }

    @Test public void test09() throws IOException {
        assertEquals("1000000000000", run("1000000000000 0 1"));
    }

    @Test public void test10() throws IOException {
        assertEquals("6", run("1000000000000 6 1000000\n999999999999 1000000000000\n1000002 799999999999\n1 1\n800000000003 999996999997\n15 25\n15 25"));
    }
}