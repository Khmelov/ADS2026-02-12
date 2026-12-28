package by.bsuir.dsa.csv2026.gr510902.Шимуль;

import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {
    static final class DSU {
        int[] p;
        long[] sz;

        DSU(int n) {
            p = new int[n + 1];
            sz = new long[n + 1];
            for (int i = 1; i <= n; i++) {
                p[i] = i;
                sz[i] = 1L;
            }
        }

        int find(int x) {
            while (p[x] != x) {
                p[x] = p[p[x]];
                x = p[x];
            }
            return x;
        }

        int link(int u, int v) {
            int a = find(u), b = find(v);
            if (a == b) return 0;
            if (sz[a] < sz[b]) {
                int t = a;
                a = b;
                b = t;
            }
            p[b] = a;
            sz[a] += sz[b];
            return 1;
        }

        int check(int u, int v) {
            return find(u) == find(v) ? 1 : 0;
        }

        long size(int u) {
            return sz[find(u)];
        }
    }

    public static String solve(InputStream in) {
        Scanner sc = new Scanner(new InputStreamReader(in, StandardCharsets.UTF_8));
        if (!sc.hasNextInt()) return "";
        int n = sc.nextInt(), q = sc.nextInt();
        DSU dsu = new DSU(n);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < q && sc.hasNext(); i++) {
            String cmd = sc.next();
            if ("LINK".equals(cmd)) out.append(dsu.link(sc.nextInt(), sc.nextInt())).append('\n');
            else if ("CHECK".equals(cmd)) out.append(dsu.check(sc.nextInt(), sc.nextInt())).append('\n');
            else if ("SIZE".equals(cmd)) out.append(dsu.size(sc.nextInt())).append('\n');
        }
        return out.toString().trim();
    }

    public static void main(String[] args) {
        String ans = solve(System.in);
        if (!ans.isEmpty()) System.out.println(ans);
    }

    private String run(String input) throws Exception {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(buf, true, StandardCharsets.UTF_8);
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        System.setOut(ps);
        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
            ps.flush();
        }
        return buf.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
    }

    private void assertCase(String expected, String input) throws Exception {
        assertEquals(expected.trim(), run(input).replace('\n', ' '));
    }

    @Test public void t01() throws Exception { assertCase("1", "1 1 SIZE 1"); }

    @Test public void t02() throws Exception { assertCase("1 0 1 1", "1 4 CHECK 1 1 LINK 1 1 SIZE 1 CHECK 1 1"); }

    @Test public void t03() throws Exception { assertCase("0 1 1 1 0 1", "5 6 CHECK 1 2 CHECK 3 3 SIZE 1 SIZE 4 CHECK 2 5 SIZE 5"); }

    @Test public void t04() throws Exception {
        assertCase("1 1 1 1 1 1 1 6 6 0",
                "6 10 LINK 1 2 LINK 2 3 LINK 3 4 LINK 4 5 LINK 5 6 CHECK 1 6 CHECK 2 5 SIZE 1 SIZE 6 LINK 1 6");
    }

    @Test public void t05() throws Exception {
        assertCase("1 1 1 1 1 1 7 7 1 0",
                "7 10 LINK 1 2 LINK 1 3 LINK 1 4 LINK 1 5 LINK 1 6 LINK 1 7 SIZE 1 SIZE 7 CHECK 3 6 LINK 7 2");
    }

    @Test public void t06() throws Exception {
        assertCase("1 1 1 1 1 1 4 4 0 1 8 8 1",
                "8 13 LINK 1 2 LINK 2 3 LINK 3 4 LINK 5 6 LINK 6 7 LINK 7 8 SIZE 2 SIZE 7 CHECK 4 5 LINK 4 5 SIZE 1 SIZE 8 CHECK 1 8");
    }

    @Test public void t07() throws Exception {
        assertCase("1 0 0 1 0 1 0 4 4 1",
                "5 10 LINK 1 2 LINK 2 1 LINK 1 2 LINK 3 4 LINK 4 3 LINK 2 3 LINK 4 1 SIZE 1 SIZE 3 CHECK 4 2");
    }

    @Test public void t08() throws Exception {
        assertCase("1 1 1 1 1 1 1 1 1 2 1 1 6 0",
                "10 14 SIZE 1 SIZE 10 LINK 1 10 CHECK 1 10 CHECK 10 1 LINK 2 9 LINK 3 8 LINK 4 7 LINK 5 6 SIZE 5 LINK 1 5 LINK 9 6 SIZE 10 CHECK 2 8");
    }

    @Test public void t09() throws Exception {
        assertCase("0 1 0 1 1 0 1 1 3 1 0 1 1 1 1 2 1 0",
                "15 18 CHECK 2 8 CHECK 9 9 CHECK 9 11 LINK 13 4 LINK 9 5 LINK 9 5 LINK 4 12 LINK 11 9 SIZE 13 LINK 8 6 CHECK 2 9 LINK 12 10 LINK 5 12 SIZE 7 LINK 10 15 SIZE 6 LINK 13 7 LINK 9 4");
    }

    @Test public void t10() throws Exception {
        assertCase("1 1 0 0 1 1 1 0 1 1 1 1 0 1 1 0 1 1 1 1 1 1 1 0 0",
                "25 25 LINK 6 11 LINK 14 16 CHECK 4 22 CHECK 22 23 LINK 5 22 LINK 9 23 LINK 9 3 CHECK 10 15 LINK 25 14 LINK 2 14 SIZE 21 LINK 9 6 CHECK 10 12 LINK 10 3 SIZE 15 LINK 5 22 SIZE 15 LINK 24 18 LINK 6 13 SIZE 1 LINK 22 7 LINK 23 22 LINK 16 19 LINK 13 11 CHECK 23 4");
    }
}