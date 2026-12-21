package by.it.group510901.semenov.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    static class DSU {
        int[] p, sz;
        DSU(int n) {
            p = new int[n];
            sz = new int[n];
            for (int i = 0; i < n; i++) { p[i] = i; sz[i] = 1; }
        }
        int find(int x) {
            if (p[x] != x) p[x] = find(p[x]);
            return p[x];
        }
        void union(int a, int b) {
            a = find(a); b = find(b);
            if (a == b) return;
            if (sz[a] < sz[b]) { int t = a; a = b; b = t; }
            p[b] = a;
            sz[a] += sz[b];
        }
    }

    static class Solver {
        int N;
        int[] pegCount;  // количество колец на каждом стержне
        int[] values;    // значения "наибольшей высоты" по шагам
        int stepCount;

        Solver(int n) {
            N = n;
            pegCount = new int[3];
            pegCount[0] = N; pegCount[1] = 0; pegCount[2] = 0;
            int maxSteps = (1 << N) - 1;
            values = new int[maxSteps];
            stepCount = 0;
        }

        void moveDisk(int d, int from, int to) {
            pegCount[from]--;
            pegCount[to]++;
            int mx = pegCount[0];
            if (pegCount[1] > mx) mx = pegCount[1];
            if (pegCount[2] > mx) mx = pegCount[2];
            values[stepCount++] = mx;
        }

        void hanoi(int n, int from, int to, int aux) {
            if (n == 0) return;
            hanoi(n - 1, from, aux, to);
            moveDisk(n, from, to);
            hanoi(n - 1, aux, to, from);
        }

        int[] solve() {
            hanoi(N, 0, 1, 2);

            DSU dsu = new DSU(stepCount);
            int[] first = new int[N + 1];
            for (int i = 0; i <= N; i++) first[i] = -1;

            for (int i = 0; i < stepCount; i++) {
                int v = values[i];
                if (first[v] == -1) first[v] = i;
                else dsu.union(first[v], i);
            }

            int[] cnt = new int[stepCount];
            for (int i = 0; i < stepCount; i++) cnt[dsu.find(i)]++;

            int[] sizes = new int[stepCount];
            int k = 0;
            for (int i = 0; i < stepCount; i++) if (cnt[i] > 0) sizes[k++] = cnt[i];

            // сортировка ПО ВОЗРАСТАНИЮ
            for (int i = 0; i < k - 1; i++)
                for (int j = 0; j < k - 1 - i; j++)
                    if (sizes[j] > sizes[j + 1]) {
                        int t = sizes[j]; sizes[j] = sizes[j + 1]; sizes[j + 1] = t;
                    }

            int[] result = new int[k];
            for (int i = 0; i < k; i++) result[i] = sizes[i];
            return result;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();

        Solver solver = new Solver(n);
        int[] res = solver.solve();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < res.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(res[i]);
        }
        System.out.println(sb.toString());
    }
}