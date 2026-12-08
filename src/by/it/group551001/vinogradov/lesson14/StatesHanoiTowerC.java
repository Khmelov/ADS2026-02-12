package by.it.group551001.vinogradov.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] parent;
    private static int[] size;
    private static int[] firstStep;
    private static int[] heights;
    private static int step;

    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    private static void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX == rootY) {
            return;
        }
        if (size[rootX] < size[rootY]) {
            int temp = rootX;
            rootX = rootY;
            rootY = temp;
        }
        parent[rootY] = rootX;
        size[rootX] += size[rootY];
    }

    private static void moveDisks(int n, int from, int to, int auxiliary) {
        if (n == 0) {
            return;
        }
        moveDisks(n - 1, from, auxiliary, to);

        heights[from]--;
        heights[to]++;
        parent[step] = step;
        size[step] = 1;
        int maxHeight = Math.max(heights[0], Math.max(heights[1], heights[2]));
        // Join this step to the first step with the same maximum tower height.
        if (firstStep[maxHeight] == -1) {
            firstStep[maxHeight] = step;
        } else {
            union(firstStep[maxHeight], step);
        }
        step++;

        moveDisks(n - 1, auxiliary, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int moveCount = (1 << n) - 1;
        parent = new int[moveCount];
        size = new int[moveCount];
        firstStep = new int[n + 1];
        Arrays.fill(firstStep, -1);
        heights = new int[]{n, 0, 0};
        step = 0;

        moveDisks(n, 0, 1, 2);

        int[] groupSizes = new int[n + 1];
        int groupCount = 0;
        for (int first : firstStep) {
            if (first != -1) {
                groupSizes[groupCount++] = size[find(first)];
            }
        }
        Arrays.sort(groupSizes, 0, groupCount);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < groupCount; i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(groupSizes[i]);
        }
        System.out.println(result);
    }
}
