package by.bsuir.dsa.csv2026.gr551003.Кахно;

import org.junit.Test;
import java.io.*;
import static org.junit.Assert.assertEquals;
import java.util.*;

public class Solution {
    static Scanner in;
    static int n, d, L, F;
    static int[] c, r, w;
    static int[][] a, u;
    static boolean[] s;

    static int[] read(int k) {
        int[] x = new int[k];
        for (int i = 0; i < k; i++) x[i] = in.nextInt();
        return x;
    }

    static boolean f(int j) {
        for (int i = 0; i < n; i++)
            if (a[i][j] > u[i][j] && !s[i]) {
                s[i] = true;
                if (w[i] < Math.min(c[i], L)) {
                    w[i]++;
                    u[i][j] = 1;
                    return true;
                }
                for (int k = 0; k < d; k++)
                    if (u[i][k] > 0 && f(k)) {
                        u[i][k] = 0;
                        u[i][j] = 1;
                        return true;
                    }
            }
        return false;
    }

    static int flow(int m) {
        L = m;
        F = 0;
        w = new int[n];
        u = new int[n][d];
        for (int j = 0; j < d; j++)
            for (int t = 0; t < r[j]; t++) {
                s = new boolean[n];
                if (f(j)) F++;
            }
        return F;
    }

    public static void main(String[] x) {
        in = new Scanner(System.in);
        n = in.nextInt();
        d = in.nextInt();
        c = read(n);
        r = read(d);
        a = new int[n][d];
        for (int j = 0; j < d; j++) for (int i : read(in.nextInt())) a[i - 1][j] = 1;
        int R = Arrays.stream(r).sum(), l = 0, h = d;
        if (flow(d) < R) {
            System.out.println("-1 " + F);
            return;
        }
        while (l < h) {
            int m = (l + h) / 2;
            if (flow(m) == R) h = m;
            else l = m + 1;
        }
        System.out.println(l);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                3 4
                3 3 1
                2 1 1 1
                2 1 2
                2 1 3
                2 1 2
                2 2 3
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 4
                1 1 1
                2 1 1 1
                2 1 2
                2 1 3
                2 1 2
                2 2 3
                """;
        assertEquals("-1 3", run(input));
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