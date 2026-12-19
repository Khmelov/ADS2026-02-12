package by.bsuir.dsa.csv2026.gr551003.Кардаш;

import java.io.*;
import java.util.*;

public class Solution {
    static long[] sum, mn; // сумма сегмента и минимальная непустая префиксная сумма

    static void pull(int v) {
        sum[v] = sum[2 * v] + sum[2 * v + 1];
        mn[v] = Math.min(mn[2 * v], sum[2 * v] + mn[2 * v + 1]);
    }

    static void build(int v, int l, int r, long[] a) {
        if (l == r) { sum[v] = mn[v] = a[l]; return; }
        int m = (l + r) / 2;
        build(2 * v, l, m, a);
        build(2 * v + 1, m + 1, r, a);
        pull(v);
    }

    static void update(int v, int l, int r, int pos, long x) {
        if (l == r) { sum[v] = mn[v] = x; return; }
        int m = (l + r) / 2;
        if (pos <= m) update(2 * v, l, m, pos, x);
        else update(2 * v + 1, m + 1, r, pos, x);
        pull(v);
    }

    static long acc; // сумма уже пройденной части окна

    // Первый k из [ql, qr], для которого acc + sum(a[ql..k]) < -b, иначе -1
    static int findFirst(int v, int l, int r, int ql, int qr, long b) {
        if (qr < l || r < ql) return -1;
        if (ql <= l && r <= qr) {
            if (acc + mn[v] >= -b) { acc += sum[v]; return -1; }
            if (l == r) return l;
        }
        int m = (l + r) / 2;
        int res = findFirst(2 * v, l, m, ql, qr, b);
        if (res != -1) return res;
        return findFirst(2 * v + 1, m + 1, r, ql, qr, b);
    }

    public static void main(String[] args) throws IOException {
        // читаем по токенам: не зависит от того, как разбит текст на строки
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder all = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) all.append(line).append(' ');
        StringTokenizer st = new StringTokenizer(all.toString());
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());
        long[] a = new long[n + 1];
        for (int i = 1; i <= n; i++) a[i] = Long.parseLong(st.nextToken());
        sum = new long[4 * n + 4];
        mn = new long[4 * n + 4];
        build(1, 1, n, a);
        StringBuilder sb = new StringBuilder();
        while (q-- > 0) {
            int t = Integer.parseInt(st.nextToken());
            if (t == 1) {
                int i = Integer.parseInt(st.nextToken());
                long x = Long.parseLong(st.nextToken());
                update(1, 1, n, i, x);
            } else {
                int l = Integer.parseInt(st.nextToken());
                int r = Integer.parseInt(st.nextToken());
                long b = Long.parseLong(st.nextToken());
                acc = 0;
                sb.append(findFirst(1, 1, n, l, r, b)).append('\n');
            }
        }
        System.out.print(sb);
    }
}