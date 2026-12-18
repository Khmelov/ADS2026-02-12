package by.bsuir.dsa.csv2026.gr551004.Федорако;

import java.io.*;
import java.util.Scanner;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    static class SegTree {
        int n;
        long[] tree;
        long[] lazy;

        SegTree(long[] a) {
            n = a.length;
            tree = new long[4 * n];
            lazy = new long[4 * n];
            build(1, 0, n - 1, a);
        }

        void build(int v, int tl, int tr, long[] a) {
            if (tl == tr) {
                tree[v] = a[tl];
            } else {
                int tm = (tl + tr) / 2;
                build(2 * v, tl, tm, a);
                build(2 * v + 1, tm + 1, tr, a);
                tree[v] = tree[2 * v] ^ tree[2 * v + 1];
            }
        }

        void apply(int v, int len, long mask) {
            if ((len & 1) == 1) {
                tree[v] ^= mask;
            }
            lazy[v] ^= mask;
        }

        void push(int v, int tl, int tr) {
            if (lazy[v] == 0) return;
            int tm = (tl + tr) / 2;
            apply(2 * v, tm - tl + 1, lazy[v]);
            apply(2 * v + 1, tr - tm, lazy[v]);
            lazy[v] = 0;
        }

        void update(int v, int tl, int tr, int l, int r, long mask) {
            if (l > r) return;
            if (l == tl && r == tr) {
                apply(v, tr - tl + 1, mask);
                return;
            }
            push(v, tl, tr);
            int tm = (tl + tr) / 2;
            update(2 * v, tl, tm, l, Math.min(r, tm), mask);
            update(2 * v + 1, tm + 1, tr, Math.max(l, tm + 1), r, mask);
            tree[v] = tree[2 * v] ^ tree[2 * v + 1];
        }

        long query(int v, int tl, int tr, int l, int r) {
            if (l > r) return 0;
            if (l == tl && r == tr) return tree[v];
            push(v, tl, tr);
            int tm = (tl + tr) / 2;
            return query(2 * v, tl, tm, l, Math.min(r, tm))
                 ^ query(2 * v + 1, tm + 1, tr, Math.max(l, tm + 1), r);
        }
    }

    static String solve(String line) {
        Scanner sc = new Scanner(line);
        int n = sc.nextInt();
        int q = sc.nextInt();

        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            a[i] = sc.nextLong();
        }

        SegTree seg = new SegTree(a);
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < q; i++) {
            int type = sc.nextInt();
            int l = sc.nextInt() - 1;
            int r = sc.nextInt() - 1;
            if (type == 1) {
                long m = sc.nextLong();
                seg.update(1, 0, n - 1, l, r, m);
            } else {
                if (sb.length() > 0) sb.append(' ');
                sb.append(seg.query(1, 0, n - 1, l, r));
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line = in.readLine();
        if (line != null) {
            System.out.print(solve(line));
        }
    }

    private String run(String input) throws IOException {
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
        return out.toString("UTF-8");
    }

    @Test(timeout = 5000)
    public void sample() throws IOException {
        assertEquals("0 0", run("3 3 1 2 3 2 1 3 1 1 2 1 2 1 3"));
    }

    @Test(timeout = 5000)
    public void maxBit() throws IOException {
        assertEquals("2147483648", run("1 2 0 1 1 1 2147483648 2 1 1"));
    }

    @Test(timeout = 5000)
    public void minimal() throws IOException {
        assertEquals("0", run("1 1 0 2 1 1"));
    }

    @Test(timeout = 5000)
    public void zeroMask() throws IOException {
        assertEquals("5", run("3 2 5 5 5 1 1 3 0 2 1 3"));
    }

    @Test(timeout = 5000)
    public void evenLengthFullMask() throws IOException {
        assertEquals("0", run("2 2 0 0 1 1 2 4294967295 2 1 2"));
    }

    @Test(timeout = 5000)
    public void oddLengthFullMask() throws IOException {
        assertEquals("4294967295", run("3 2 0 0 0 1 1 3 4294967295 2 1 3"));
    }

    @Test(timeout = 5000)
    public void doubleMaskCancel() throws IOException {
        assertEquals("0", run("3 3 1 2 3 1 1 3 7 1 1 3 7 2 1 3"));
    }

    @Test(timeout = 5000)
    public void overlappingRanges() throws IOException {
        assertEquals("4 5", run("4 4 1 2 3 4 1 2 3 1 2 1 4 1 3 4 2 2 2 4"));
    }

    @Test(timeout = 5000)
    public void max32BitValues() throws IOException {
        assertEquals("0", run("2 2 4294967295 4294967295 1 1 2 2147483648 2 1 2"));
    }

    @Test(timeout = 5000)
    public void stressCombined() throws IOException {
        assertEquals("8 4 0 8 3", run("8 8 1 2 3 4 5 6 7 8 2 1 8 1 1 4 1 2 1 4 1 3 6 2 2 2 7 1 5 8 4 2 1 8 2 5 5"));
    }
}