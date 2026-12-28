package by.bsuir.dsa.csv2026.gr551004.Кондратова;

import java.io.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(
                new BufferedReader(new InputStreamReader(System.in)));

        in.nextToken();
        int n = (int) in.nval;
        in.nextToken();
        int m = (int) in.nval;
        in.nextToken();
        long budget = (long) in.nval;

        int[] h = new int[m + 1];
        int[] cnt = new int[m + 1];

        for (int i = 1; i <= m; i++) {
            in.nextToken();
            h[i] = (int) in.nval;
        }

        int[] s = new int[n];
        int[] b = new int[n];
        int[] e = new int[n];

        int l = 0, errors = 0, best = 0, end = 0;
        long size = 0, cost = 0;

        for (int r = 0; r < n; r++) {
            in.nextToken();
            s[r] = (int) in.nval;
            in.nextToken();
            b[r] = (int) in.nval;
            in.nextToken();
            e[r] = (int) in.nval;

            size += b[r];
            errors += e[r];

            if (++cnt[s[r]] == 1) {
                size += h[s[r]];
            }

            while (size > budget) {
                size -= b[l];
                errors -= e[l];

                if (--cnt[s[l]] == 0) {
                    size -= h[s[l]];
                }
                l++;
            }

            int len = r - l + 1;

            if (errors > 0 && (len > best ||
                    (len == best && size <= cost))) {
                best = len;
                end = r + 1;
                cost = size;
            }
        }

        System.out.println(best == 0 ? "0 0 0" :
                (end - best + 1) + " " + end + " " + cost);
    }

    private String run(String input) throws IOException {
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

    @Test(timeout = 5000)
    public void test1() throws IOException {
        assertEquals("2 4 15",
                run("5 2 15\n4 3\n1 4 0\n2 3 1\n1 2 0\n1 3 0\n2 6 0\n"));
    }

    @Test(timeout = 5000)
    public void test2() throws IOException {
        assertEquals("1 1 1",
                run("1 1 1\n0\n1 1 1\n"));
    }

    @Test(timeout = 5000)
    public void test3() throws IOException {
        assertEquals("0 0 0",
                run("1 1 8\n4\n1 5 1\n"));
    }

    @Test(timeout = 5000)
    public void test4() throws IOException {
        assertEquals("0 0 0",
                run("2 1 20\n2\n1 3 0\n1 3 0\n"));
    }

    @Test(timeout = 5000)
    public void test5() throws IOException {
        assertEquals("2 4 10",
                run("4 1 10\n4\n1 2 1\n1 2 1\n1 2 1\n1 2 1\n"));
    }

    @Test(timeout = 5000)
    public void test6() throws IOException {
        assertEquals("1 2 7",
                run("3 1 10\n2\n1 2 0\n1 3 1\n1 4 0\n"));
    }

    @Test(timeout = 5000)
    public void test7() throws IOException {
        assertEquals("2 3 8",
                run("3 1 9\n2\n1 3 0\n1 3 1\n1 3 0\n"));
    }

    @Test(timeout = 5000)
    public void test8() throws IOException {
        assertEquals("1 1 10",
                run("4 2 10\n1 6\n2 4 1\n1 2 0\n1 2 0\n1 2 0\n"));
    }

    @Test(timeout = 5000)
    public void test9() throws IOException {
        assertEquals("1 2 4000000000",
                run("2 2 4000000000\n1000000000 1000000000\n1 1000000000 0\n2 1000000000 1\n"));
    }

    @Test(timeout = 5000)
    public void test10() throws IOException {
        assertEquals("1 4 12",
                run("4 3 400000000000000\n0 5 1\n3 1 0\n2 2 0\n3 1 1\n1 2 0\n"));
    }
}