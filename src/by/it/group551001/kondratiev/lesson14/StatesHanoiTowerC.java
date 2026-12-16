package by.it.group551001.kondratiev.lesson14;

import java.util.Arrays;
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

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            // Эвристика 2: сокращение (сжатие) пути поддерева
            int current = x;
            while (current != root) {
                int next = parent[current];
                parent[current] = root;
                current = next;
            }
            return root;
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            // Эвристика 1: объединение по размеру поддерева
            if (size[rootA] < size[rootB]) {
                int tmp = rootA;
                rootA = rootB;
                rootB = tmp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }

        int getSize(int root) {
            return size[root];
        }
    }

    private static int moveIndex;
    private static int[] heights;
    private static int[] stepMaxHeight;

    private static void solveHanoi(int disk, int from, int to, int aux) {
        if (disk <= 0) {
            return;
        }
        solveHanoi(disk - 1, from, aux, to);

        heights[from]--;
        heights[to]++;
        int maxH = Math.max(heights[0], Math.max(heights[1], heights[2]));
        stepMaxHeight[moveIndex++] = maxH;

        solveHanoi(disk - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();
        if (n <= 0) {
            return;
        }

        int totalMoves = (1 << n) - 1;
        heights = new int[]{n, 0, 0};
        stepMaxHeight = new int[totalMoves];
        moveIndex = 0;

        // Переносим пирамиду с A (0) на B (1) через C (2)
        solveHanoi(n, 0, 1, 2);

        DSU dsu = new DSU(totalMoves);
        // Для каждого значения максимальной высоты (от 1 до n) храним индекс первого шага с таким максимумом
        int[] firstStepForMaxH = new int[n + 1];
        Arrays.fill(firstStepForMaxH, -1);

        for (int i = 0; i < totalMoves; i++) {
            int mh = stepMaxHeight[i];
            if (firstStepForMaxH[mh] == -1) {
                firstStepForMaxH[mh] = i;
            } else {
                dsu.union(firstStepForMaxH[mh], i);
            }
        }

        int groupCount = 0;
        for (int mh = 1; mh <= n; mh++) {
            if (firstStepForMaxH[mh] != -1) {
                groupCount++;
            }
        }

        int[] resultSizes = new int[groupCount];
        int idx = 0;
        for (int mh = 1; mh <= n; mh++) {
            if (firstStepForMaxH[mh] != -1) {
                int root = dsu.find(firstStepForMaxH[mh]);
                resultSizes[idx++] = dsu.getSize(root);
            }
        }

        Arrays.sort(resultSizes);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < resultSizes.length; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(resultSizes[i]);
        }
        System.out.println(out);
    }
}

