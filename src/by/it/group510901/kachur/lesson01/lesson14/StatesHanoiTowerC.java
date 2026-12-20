package by.it.group510901.kachur.lesson01.lesson14;

import java.util.Scanner;
import java.util.Arrays;

public class StatesHanoiTowerC {

    //  DSU
    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);  // сжатие путей
            }
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;
            if (size[a] < size[b]) {  // эвристика по размеру
                int t = a; a = b; b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    //  генерация шагов
    // h[0]=A, h[1]=B, h[2]=C — текущие высоты
    // steps[idx] = max(hA,hB,hC) после очередного хода
    static void hanoi(int n, int from, int to, int aux,
                      int[] h, int[] steps, int[] idx) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to, h, steps, idx);

        // перемещаем диск n с from на to
        h[from]--;
        h[to]++;
        steps[idx[0]++] = Math.max(h[0], Math.max(h[1], h[2]));

        hanoi(n - 1, aux, to, from, h, steps, idx);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        sc.close();

        int totalSteps = (1 << N) - 1;   // 2^N - 1
        int[] steps = new int[totalSteps];
        int[] h = {N, 0, 0};
        int[] idx = {0};

        // from = 0 (A), to = 1 (B), aux = 2 (C)
        hanoi(N, 0, 1, 2, h, steps, idx);

        // DSU по значению max
        DSU dsu = new DSU(totalSteps);
        int[] firstWithMax = new int[N + 1];
        Arrays.fill(firstWithMax, -1);

        for (int i = 0; i < totalSteps; i++) {
            int m = steps[i];
            if (firstWithMax[m] == -1) {
                firstWithMax[m] = i;
            } else {
                dsu.union(i, firstWithMax[m]);
            }
        }

        //  сбор корней и размеров
        boolean[] isRoot = new boolean[totalSteps];
        int groupCount = 0;
        for (int i = 0; i < totalSteps; i++) {
            int r = dsu.find(i);
            if (!isRoot[r]) {
                isRoot[r] = true;
                groupCount++;
            }
        }

        int[] sizes = new int[groupCount];
        int k = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (isRoot[i]) {
                sizes[k++] = dsu.size[i];
            }
        }

        // сортировка
        for (int i = 0; i < sizes.length - 1; i++) {
            for (int j = 0; j < sizes.length - 1 - i; j++) {
                if (sizes[j] > sizes[j + 1]) {
                    int t = sizes[j];
                    sizes[j] = sizes[j + 1];
                    sizes[j + 1] = t;
                }
            }
        }

        // вывод
        StringBuilder sb = new StringBuilder();
        for (int s : sizes) sb.append(s).append(' ');
        System.out.println(sb.toString().trim());
    }
}