package by.it.group510901.semenov.lesson14;

import java.util.Scanner;

public class SitesB {
    static class DSU {
        int[] p, r;
        DSU(int n) {
            p = new int[n];
            r = new int[n];
            for (int i = 0; i < n; i++) p[i] = i;
        }
        int find(int x) {
            if (p[x] != x) p[x] = find(p[x]);
            return p[x];
        }
        void union(int a, int b) {
            a = find(a); b = find(b);
            if (a == b) return;
            if (r[a] < r[b]) { int t = a; a = b; b = t; }
            p[b] = a;
            if (r[a] == r[b]) r[a]++;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[] names = new String[100000];
        int n = 0;

        int[] ea = new int[100000];
        int[] eb = new int[100000];
        int m = 0;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            int plus = line.indexOf('+');
            if (plus < 0) continue;

            String a = line.substring(0, plus).trim();
            String b = line.substring(plus + 1).trim();
            if (a.isEmpty() || b.isEmpty()) continue;

            int ia = -1;
            for (int i = 0; i < n; i++) if (names[i].equals(a)) { ia = i; break; }
            if (ia == -1) { names[n] = a; ia = n; n++; }

            int ib = -1;
            for (int i = 0; i < n; i++) if (names[i].equals(b)) { ib = i; break; }
            if (ib == -1) { names[n] = b; ib = n; n++; }

            ea[m] = ia; eb[m] = ib; m++;
        }

        DSU dsu = new DSU(n);
        for (int i = 0; i < m; i++) dsu.union(ea[i], eb[i]);

        int[] cnt = new int[n];
        for (int i = 0; i < n; i++) cnt[dsu.find(i)]++;

        int[] sizes = new int[n];
        int k = 0;
        for (int i = 0; i < n; i++) if (cnt[i] > 0) sizes[k++] = cnt[i];

        // сортировка ПО УБЫВАНИЮ
        for (int i = 0; i < k - 1; i++)
            for (int j = 0; j < k - 1 - i; j++)
                if (sizes[j] < sizes[j + 1]) {
                    int t = sizes[j]; sizes[j] = sizes[j + 1]; sizes[j + 1] = t;
                }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < k; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb.toString());
    }
}