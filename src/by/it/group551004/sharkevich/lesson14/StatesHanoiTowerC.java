package by.it.group551004.sharkevich.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    // DSU: объединение по размеру + сжатие пути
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
            // сжатие пути через path halving
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;

            // эвристика по размеру поддерева
            if (size[a] < size[b]) {
                int t = a;
                a = b;
                b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    static DSU dsu;
    static int[] heights = new int[3]; // высоты стержней A, B, C
    static int[] firstRep;
    static int step = 0;

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;

        hanoi(n - 1, from, aux, to);

        // Переносим диск n
        heights[from]--;
        heights[to]++;

        int maxHeight = Math.max(heights[0], Math.max(heights[1], heights[2]));

        step++;

        // Все шаги с одинаковой максимальной высотой объединяем в один кластер
        if (firstRep[maxHeight] == -1) {
            firstRep[maxHeight] = step;
        } else {
            dsu.union(step, firstRep[maxHeight]);
        }

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();

        int totalMoves = (1 << N) - 1;

        dsu = new DSU(totalMoves + 1);

        heights[0] = N;
        heights[1] = 0;
        heights[2] = 0;

        firstRep = new int[N + 1];
        for (int i = 0; i <= N; i++) {
            firstRep[i] = -1;
        }

        step = 0;
        hanoi(N, 0, 1, 2); // A -> B, C — вспомогательный

        int[] sizes = new int[N + 1];
        int count = 0;

        for (int i = 1; i <= totalMoves; i++) {
            if (dsu.find(i) == i) {
                sizes[count++] = dsu.size[i];
            }
        }

        // Сортировка вставками по возрастанию, без коллекций
        for (int i = 1; i < count; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }

        System.out.println(sb);
    }
}