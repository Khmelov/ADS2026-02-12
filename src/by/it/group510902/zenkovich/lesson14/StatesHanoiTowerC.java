package by.it.group510902.zenkovich.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] parent;
    private static int[] size;
    private static int moveCounter;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();

        int totalMoves = (1 << n) - 1;
        int[] maxHeight = new int[totalMoves];
        int[] heights = new int[3];

        int[][] pegs = new int[3][n];
        int[] top = new int[3];
        for (int i = 0; i < n; i++) {
            pegs[0][i] = n - i;
        }
        top[0] = n;
        moveCounter = 0;

        generateMoves(n, 0, 1, 2, pegs, top, heights, maxHeight);

        int[] firstIndex = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstIndex[i] = -1;
        }

        for (int i = 0; i < totalMoves; i++) {
            int h = maxHeight[i];
            if (firstIndex[h] == -1) {
                firstIndex[h] = i;
            }
        }

        parent = new int[totalMoves];
        size = new int[totalMoves];
        for (int i = 0; i < totalMoves; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int h = 1; h <= n; h++) {
            if (firstIndex[h] != -1) {
                for (int i = 0; i < totalMoves; i++) {
                    if (maxHeight[i] == h) {
                        union(firstIndex[h], i);
                    }
                }
            }
        }

        int[] clusterSizes = new int[n + 1];
        int count = 0;
        for (int i = 0; i < totalMoves; i++) {
            if (find(i) == i) {
                clusterSizes[count++] = size[i];
            }
        }

        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (clusterSizes[j] > clusterSizes[j + 1]) {
                    int temp = clusterSizes[j];
                    clusterSizes[j] = clusterSizes[j + 1];
                    clusterSizes[j + 1] = temp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb.toString());
    }

    private static void generateMoves(int n, int from, int to, int aux, int[][] pegs, int[] top, int[] heights, int[] maxHeight) {
        if (n == 0) {
            return;
        }
        generateMoves(n - 1, from, aux, to, pegs, top, heights, maxHeight);
        moveDisk(from, to, pegs, top, heights, maxHeight);
        generateMoves(n - 1, aux, to, from, pegs, top, heights, maxHeight);
    }

    private static void moveDisk(int from, int to, int[][] pegs, int[] top, int[] heights, int[] maxHeight) {
        int disk = pegs[from][top[from] - 1];
        top[from]--;
        pegs[to][top[to]] = disk;
        top[to]++;

        heights[from] = top[from];
        heights[to] = top[to];

        int max = Math.max(heights[0], Math.max(heights[1], heights[2]));
        maxHeight[moveCounter++] = max;
    }

    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    private static void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX != rootY) {
            if (size[rootX] < size[rootY]) {
                parent[rootX] = rootY;
                size[rootY] += size[rootX];
            } else {
                parent[rootY] = rootX;
                size[rootX] += size[rootY];
            }
        }
    }
}
