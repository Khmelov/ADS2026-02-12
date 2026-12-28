package by.it.group551004.frantskevich.lesson14;

import java.util.Scanner;

// Ханойские башни: каждый ход решения - вершина DSU.
// В одно множество объединяются ходы, после которых наибольшая из высот
// трех стержней одинакова. Коллекции не используются, только массивы.
public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;

    // firstStep[h] - номер первого хода, после которого максимальная высота равна h
    private static int[] firstStep;

    // текущие высоты стержней A, B, C
    private static int[] height = new int[3];
    private static int step;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        int moves = (1 << n) - 1; // для N колец нужно 2^N - 1 ходов
        parent = new int[moves];
        size = new int[moves];
        firstStep = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStep[i] = -1;
        }
        height = new int[]{n, 0, 0};
        step = 0;

        // стартовое состояние не учитывается, поэтому сначала решаем, потом считаем
        solve(n, 0, 1, 2);

        // собираем размеры деревьев и сортируем по возрастанию (простая сортировка вставками)
        int[] sizes = new int[n + 1];
        int count = 0;
        for (int i = 0; i < moves; i++) {
            if (find(i) == i) {
                int s = size[i];
                int j = count++;
                while (j > 0 && sizes[j - 1] > s) {
                    sizes[j] = sizes[j - 1];
                    j--;
                }
                sizes[j] = s;
            }
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(sizes[i]);
        }
        System.out.println(result);
    }

    // классическое рекурсивное решение: перенести n колец со стержня from на to через via
    private static void solve(int n, int from, int to, int via) {
        if (n == 0) {
            return;
        }
        solve(n - 1, from, via, to);
        move(from, to);
        solve(n - 1, via, to, from);
    }

    // один ход: меняем высоты и регистрируем состояние в DSU
    private static void move(int from, int to) {
        height[from]--;
        height[to]++;

        int current = step++;
        parent[current] = current;
        size[current] = 1;

        int max = Math.max(height[0], Math.max(height[1], height[2]));
        if (firstStep[max] == -1) {
            firstStep[max] = current;
        } else {
            union(current, firstStep[max]);
        }
    }

    // поиск корня со сжатием пути
    private static int find(int x) {
        int root = x;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    // объединение по размеру: меньшее дерево подвешивается к большему
    private static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return;
        }
        if (size[rootA] < size[rootB]) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        parent[rootB] = rootA;
        size[rootA] += size[rootB];
    }
}
