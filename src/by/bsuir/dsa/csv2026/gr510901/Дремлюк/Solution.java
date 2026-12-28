package by.bsuir.dsa.csv2026.gr510901.Дремлюк;

import java.io.*;
import java.util.Scanner;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static int[] parent, size;
    static long[] w; // w[v] = x[v] - x[parent[v]]

    static int find(int v) {
        if (parent[v] == v) return v;
        int p = parent[v];
        parent[v] = find(p);
        w[v] += w[p];
        return parent[v];
    }

    static boolean sync(int a, int b, long d) {
        int x = find(a), y = find(b);
        if (x == y) return w[b] - w[a] == d;

        long shift = d + w[a] - w[b];
        if (size[x] >= size[y]) {
            parent[y] = x;
            w[y] = shift;
            size[x] += size[y];
        } else {
            parent[x] = y;
            w[x] = -shift;
            size[y] += size[x];
        }
        return true;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt(), q = in.nextInt();
        parent = new int[n + 1];
        size = new int[n + 1];
        w = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        while (q-- > 0) {
            String op = in.next();
            int a = in.nextInt(), b = in.nextInt();
            if (op.equals("SYNC")) {
                System.out.println(sync(a, b, in.nextLong()) ? "OK" : "CONFLICT");
            } else if (find(a) == find(b)) {
                System.out.println(w[b] - w[a]);
            } else {
                System.out.println("UNKNOWN");
            }
        }
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes("UTF-8")));
            System.setOut(new PrintStream(out, true, "UTF-8"));
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString("UTF-8").replace("\r\n", "\n").trim();
    }

    @Test public void test1() throws Exception {
        String input = "4 5\nSYNC 1 2 5\nSYNC 2 3 3\nDIFF 1 3\nSYNC 1 3 15\nDIFF 1 4";
        assertEquals("OK\nOK\n8\nCONFLICT\nUNKNOWN", run(input));
    }

    @Test public void test2() throws Exception {
        String input = "4 9\nSYNC 1 2 5\nSYNC 3 4 -2\nDIFF 1 4\nSYNC 2 3 3\nDIFF 1 4\nSYNC 4 1 -7\nDIFF 4 1\nSYNC 4 1 -6\nDIFF 3 1";
        assertEquals("OK\nOK\nUNKNOWN\nOK\n6\nCONFLICT\n-6\nOK\n-8", run(input));
    }

    @Test public void test3() throws Exception {
        String input = "1 1\nDIFF 1 1";
        assertEquals("0", run(input));
    }

    @Test public void test4() throws Exception {
        String input = "2 5\nSYNC 1 1 0\nSYNC 2 2 -1\nDIFF 2 2\nDIFF 1 2\nDIFF 2 1";
        assertEquals("OK\nCONFLICT\n0\nUNKNOWN\nUNKNOWN", run(input));
    }

    @Test public void test5() throws Exception {
        String input = "3 7\nSYNC 1 2 0\nSYNC 1 2 0\nSYNC 2 1 0\nSYNC 2 1 1\nDIFF 2 1\nSYNC 3 2 -9\nDIFF 1 3";
        assertEquals("OK\nOK\nOK\nCONFLICT\n0\nOK\n9", run(input));
    }

    @Test public void test6() throws Exception {
        String input = "5 8\nSYNC 1 2 4\nSYNC 3 4 -3\nSYNC 4 5 7\nSYNC 2 4 2\nDIFF 1 5\nDIFF 3 1\nSYNC 1 5 13\nSYNC 1 3 8";
        assertEquals("OK\nOK\nOK\nOK\n13\n-9\nOK\nCONFLICT", run(input));
    }

    @Test public void test7() throws Exception {
        String input = "5 7\nSYNC 1 2 1000000000\nSYNC 2 3 1000000000\nSYNC 3 4 1000000000\nSYNC 4 5 -1000000000\nDIFF 1 4\nDIFF 4 1\nDIFF 1 5";
        assertEquals("OK\nOK\nOK\nOK\n3000000000\n-3000000000\n2000000000", run(input));
    }

    @Test public void test8() throws Exception {
        String input = "8 12\nSYNC 1 2 1\nSYNC 3 4 1\nSYNC 5 6 1\nSYNC 7 8 1\nSYNC 1 3 2\nSYNC 5 7 2\nSYNC 1 5 4\nDIFF 8 1\nDIFF 2 8\nSYNC 4 7 2\nDIFF 7 4\nSYNC 8 3 -5";
        assertEquals("OK\nOK\nOK\nOK\nOK\nOK\nOK\n-7\n6\nCONFLICT\n-3\nOK", run(input));
    }

    @Test public void test9() throws Exception {
        String input = "3 14\nSYNC 1 2 -4\nSYNC 2 3 7\nSYNC 1 3 2\nDIFF 3 1\nSYNC 1 3 3\nSYNC 1 3 2\nDIFF 3 1\nSYNC 1 3 3\nSYNC 1 3 2\nDIFF 3 1\nSYNC 1 3 3\nSYNC 1 3 2\nDIFF 3 1\nSYNC 1 3 3";
        assertEquals("OK\nOK\nCONFLICT\n-3\nOK\nCONFLICT\n-3\nOK\nCONFLICT\n-3\nOK\nCONFLICT\n-3\nOK", run(input));
    }

    @Test public void test10() throws Exception {
        String input = "1024 12\nSYNC 1 2 1000000000\nSYNC 2 3 1000000000\nSYNC 3 4 1000000000\nSYNC 4 1024 1000000000\nDIFF 1 1024\nDIFF 1024 1\nDIFF 500 1024\nSYNC 1 1024 5\nDIFF 1 1024\nSYNC 500 1024 0\nDIFF 1 500\nDIFF 1024 500";
        assertEquals("OK\nOK\nOK\nOK\n4000000000\n-4000000000\nUNKNOWN\nCONFLICT\n4000000000\nOK\n4000000000\n0", run(input));
    }
}