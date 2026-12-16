package by.it.group510901.gulchenko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];

            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int vertex) {
            if (parent[vertex] != vertex) {
                parent[vertex] = find(parent[vertex]);
            }
            return parent[vertex];
        }

        void union(int first, int second) {
            int rootFirst = find(first);
            int rootSecond = find(second);

            if (rootFirst == rootSecond) {
                return;
            }

            if (size[rootFirst] < size[rootSecond]) {
                int temp = rootFirst;
                rootFirst = rootSecond;
                rootSecond = temp;
            }

            parent[rootSecond] = rootFirst;
            size[rootFirst] += size[rootSecond];
        }

        int getSize(int vertex) {
            return size[find(vertex)];
        }
    }

    private static DSU dsu;
    private static int[] heights;
    private static int[] firstByHeight;
    private static int step;

    private static void move(int from, int to) {
        heights[from]--;
        heights[to]++;

        int maxHeight = Math.max(
                heights[0],
                Math.max(heights[1], heights[2])
        );

        if (firstByHeight[maxHeight] == -1) {
            firstByHeight[maxHeight] = step;
        } else {
            dsu.union(step, firstByHeight[maxHeight]);
        }

        step++;
    }

    private static void hanoi(int n, int from, int to, int auxiliary) {
        if (n == 0) {
            return;
        }

        hanoi(n - 1, from, auxiliary, to);
        move(from, to);
        hanoi(n - 1, auxiliary, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        int movesCount = (1 << n) - 1;
        dsu = new DSU(movesCount);

        heights = new int[]{n, 0, 0};
        firstByHeight = new int[n + 1];
        step = 0;

        for (int i = 0; i <= n; i++) {
            firstByHeight[i] = -1;
        }

        // Переносим кольца с A на B, используя C.
        hanoi(n, 0, 1, 2);

        int[] sizes = new int[n + 1];
        int count = 0;

        for (int height = 0; height <= n; height++) {
            if (firstByHeight[height] != -1) {
                sizes[count++] = dsu.getSize(firstByHeight[height]);
            }
        }

        // Сортировка по возрастанию без коллекций.
        for (int i = 1; i < count; i++) {
            int value = sizes[i];
            int j = i - 1;

            while (j >= 0 && sizes[j] > value) {
                sizes[j + 1] = sizes[j];
                j--;
            }

            sizes[j + 1] = value;
        }

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                output.append(' ');
            }
            output.append(sizes[i]);
        }

        System.out.println(output);
    }
}