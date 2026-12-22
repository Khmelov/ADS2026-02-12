package by.bsuir.dsa.csv2026.gr551003.Делендик;

import java.io.*;
import java.util.*;

public class Solution {
    static int n;
    static int[] tin, tout, head, to, next, lazy;
    static long[] tree;
    static boolean[] marked;
    static int ec;
    static StreamTokenizer st;

    static int nextInt() throws IOException {
        st.nextToken();
        return (int) st.nval;
    }

    static void dfs() {
        tin = new int[n + 1];
        tout = new int[n + 1];
        int[] stack = new int[n], it = head.clone();
        int top = 0, t = 0;
        stack[top++] = 1;
        tin[1] = t++;
        while (top > 0) {
            int v = stack[top - 1], e = it[v];
            if (e == -1) {
                tout[v] = t - 1;
                top--;
            } else {
                it[v] = next[e];
                int u = to[e];
                tin[u] = t++;
                stack[top++] = u;
            }
        }
    }

    static void add(int u, int v) {
        to[ec] = v;
        next[ec] = head[u];
        head[u] = ec++;
    }

    static void apply(int v, int l, int r, int x) {
        tree[v] = (long) (r - l + 1) * x;
        lazy[v] = x;
        marked[v] = true;
    }

    static void push(int v, int l, int r) {
        if (!marked[v] || l == r) return;
        int m = (l + r) / 2;
        apply(v * 2, l, m, lazy[v]);
        apply(v * 2 + 1, m + 1, r, lazy[v]);
        marked[v] = false;
    }

    static void build(int v, int l, int r, int[] a) {
        if (l == r) {
            tree[v] = a[l];
            return;
        }
        int m = (l + r) / 2;
        build(v * 2, l, m, a);
        build(v * 2 + 1, m + 1, r, a);
        tree[v] = tree[v * 2] + tree[v * 2 + 1];
    }

    static void update(int v, int l, int r, int ql, int qr, int x) {
        if (ql <= l && r <= qr) {
            apply(v, l, r, x);
            return;
        }
        push(v, l, r);
        int m = (l + r) / 2;
        if (ql <= m) update(v * 2, l, m, ql, qr, x);
        if (qr > m) update(v * 2 + 1, m + 1, r, ql, qr, x);
        tree[v] = tree[v * 2] + tree[v * 2 + 1];
    }

    static long query(int v, int l, int r, int ql, int qr) {
        if (ql <= l && r <= qr) return tree[v];
        push(v, l, r);
        int m = (l + r) / 2;
        long s = 0;
        if (ql <= m) s += query(v * 2, l, m, ql, qr);
        if (qr > m) s += query(v * 2 + 1, m + 1, r, ql, qr);
        return s;
    }

    public static void main(String[] args) throws IOException {
        st = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        ec = 0;
        n = nextInt();
        int q = nextInt();
        int[] a = new int[n + 1];
        for (int i = 1; i <= n; i++) a[i] = nextInt();
        head = new int[n + 1];
        Arrays.fill(head, -1);
        to = new int[n - 1];
        next = new int[n - 1];
        for (int i = 0; i < n - 1; i++) {
            int u = nextInt(), v = nextInt();
            add(u, v);
        }
        dfs();
        int[] b = new int[n];
        for (int i = 1; i <= n; i++) b[tin[i]] = a[i];
        tree = new long[4 * n];
        lazy = new int[4 * n];
        marked = new boolean[4 * n];
        build(1, 0, n - 1, b);
        StringBuilder out = new StringBuilder();
        while (q-- > 0) {
            int type = nextInt(), v = nextInt();
            if (type == 1) update(1, 0, n - 1, tin[v], tout[v], nextInt());
            else out.append(query(1, 0, n - 1, tin[v], tout[v])).append('\n');
        }
        System.out.print(out);
    }
}
