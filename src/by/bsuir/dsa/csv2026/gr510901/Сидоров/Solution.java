package by.bsuir.dsa.csv2026.gr510901.Сидоров;

import java.io.*;
import java.util.*;

public class Solution {
    static long[] sum, minPref; // minPref: минимум префиксной суммы (непустого префикса) на отрезке

    static void pull(int v) {
        sum[v] = sum[2 * v] + sum[2 * v + 1];
        minPref[v] = Math.min(minPref[2 * v], sum[2 * v] + minPref[2 * v + 1]);
    }

    static void build(int v, int l, int r, long[] a) {
        if (l == r) {
            sum[v] = a[l];
            minPref[v] = a[l];
            return;
        }
        int m = (l + r) >>> 1;
        build(2 * v, l, m, a);
        build(2 * v + 1, m + 1, r, a);
        pull(v);
    }

    static void update(int v, int l, int r, int pos, long x) {
        if (l == r) {
            sum[v] = x;
            minPref[v] = x;
            return;
        }
        int m = (l + r) >>> 1;
        if (pos <= m) update(2 * v, l, m, pos, x);
        else update(2 * v + 1, m + 1, r, pos, x);
        pull(v);
    }

    // накопленные значения запроса: acc[0] = сумма, acc[1] = минимальный префикс
    static void query(int v, int l, int r, int ql, int qr, long[] acc) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) {
            acc[1] = Math.min(acc[1], acc[0] + minPref[v]);
            acc[0] += sum[v];
            return;
        }
        int m = (l + r) >>> 1;
        query(2 * v, l, m, ql, qr, acc);
        query(2 * v + 1, m + 1, r, ql, qr, acc);
    }

    public static void main(String[] args) throws IOException {
        StreamTokenizer st = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        st.resetSyntax();
        st.wordChars('-', '9');
        st.whitespaceChars(0, ' ');
        st.nextToken();
        int n = Integer.parseInt(st.sval);
        st.nextToken();
        int q = Integer.parseInt(st.sval);
        long[] a = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            st.nextToken();
            a[i] = Long.parseLong(st.sval);
        }
        sum = new long[4 * n + 4];
        minPref = new long[4 * n + 4];
        build(1, 1, n, a);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < q; i++) {
            st.nextToken();
            int type = Integer.parseInt(st.sval);
            if (type == 1) {
                st.nextToken();
                int pos = Integer.parseInt(st.sval);
                st.nextToken();
                long x = Long.parseLong(st.sval);
                update(1, 1, n, pos, x);
            } else {
                st.nextToken();
                int l = Integer.parseInt(st.sval);
                st.nextToken();
                int r = Integer.parseInt(st.sval);
                st.nextToken();
                long b = Long.parseLong(st.sval);
                long[] acc = {0, Long.MAX_VALUE};
                query(1, 1, n, l, r, acc);
                out.append(b + acc[1]).append('\n');
            }
        }
        System.out.print(out);
    }
}