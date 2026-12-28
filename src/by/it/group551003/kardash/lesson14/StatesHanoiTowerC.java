package by.it.group551003.kardash.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class StatesHanoiTowerC {

    static int[] parent;   // массив родителей DSU
    static int[] sz;       // массив размеров поддеревьев DSU
    static int[] heights;  // текущая высота (число дисков) каждого из трёх стержней
    static int[] firstWithKey; // индекс первого хода с данным максимумом высоты
    static int step;       // счётчик сделанных ходов

    // DSU: поиск корня с эвристикой сжатия пути
    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    // DSU: объединение с эвристикой по размеру поддерева
    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (sz[ra] < sz[rb]) {
            int t = ra; ra = rb; rb = t;
        }
        parent[rb] = ra;
        sz[ra] += sz[rb];
    }

    // Записать очередной ход: вычислить максимум высоты и объединить с ходом того же максимума
    static void recordStep() {
        int k = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (firstWithKey[k] < 0) {
            firstWithKey[k] = step;
        } else {
            union(step, firstWithKey[k]);
        }
        step++;
    }

    // Рекурсивный алгоритм Ханойских башен: перенести n дисков с from на to через aux
    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to);
        heights[from]--;
        heights[to]++;
        recordStep();
        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        int N = Integer.parseInt(in.readLine().trim());
        int M = (1 << N) - 1; // общее число ходов = 2^N - 1

        parent = new int[M];
        sz = new int[M];
        for (int i = 0; i < M; i++) {
            parent[i] = i;
            sz[i] = 1;
        }

        heights = new int[]{N, 0, 0};
        firstWithKey = new int[N + 1];
        for (int i = 0; i <= N; i++) {
            firstWithKey[i] = -1;
        }
        step = 0;

        // Стержни: A=0, B=1, C=2. Переносим пирамиду из A в B через C.
        hanoi(N, 0, 1, 2);

        // Собрать размеры компонент (только у корней)
        int[] sizes = new int[M];
        int cnt = 0;
        for (int i = 0; i < M; i++) {
            if (parent[i] == i) {
                sizes[cnt++] = sz[i];
            }
        }

        // Сортировка вставками по возрастанию (без коллекций)
        for (int i = 1; i < cnt; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }

        // Вывод размеров через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb.toString());
    }
}






