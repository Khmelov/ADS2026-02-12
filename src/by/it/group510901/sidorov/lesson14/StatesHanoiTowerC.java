package by.it.group510901.sidorov.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] firstStepOfHeight; // Первый шаг для каждой наибольшей высоты
    private static final int[] height = new int[3]; // Текущие высоты стержней A, B, C
    private static int step = 0;

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) {
            root = parent[root];
        }
        // Сокращение пути
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        // По размеру поддерева
        if (size[ra] < size[rb]) {
            int t = ra;
            ra = rb;
            rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    // Перенос одного кольца и учёт шага в DSU
    private static void move(int from, int to) {
        height[from]--;
        height[to]++;
        int max = Math.max(height[0], Math.max(height[1], height[2]));

        int current = step++;
        parent[current] = current;
        size[current] = 1;

        if (firstStepOfHeight[max] == -1) {
            firstStepOfHeight[max] = current;
        } else {
            union(current, firstStepOfHeight[max]);
        }
    }

    private static void hanoi(int n, int from, int to, int via) {
        if (n == 0) return;
        hanoi(n - 1, from, via, to);
        move(from, to);
        hanoi(n - 1, via, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        step = 0;
        height[0] = n; // Стержень A
        height[1] = 0; // Стержень B
        height[2] = 0; // Стержень C

        int total = (1 << n) - 1; // Минимальное число ходов
        parent = new int[total];
        size = new int[total];
        firstStepOfHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepOfHeight[i] = -1;
        }

        hanoi(n, 0, 1, 2); // A -> B, вспомогательный C

        int[] sizes = new int[n + 1];
        int count = 0;
        for (int i = 0; i < total; i++) {
            if (find(i) == i) {
                sizes[count++] = size[i];
            }
        }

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
