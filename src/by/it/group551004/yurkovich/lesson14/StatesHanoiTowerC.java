package by.it.group551004.yurkovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] parent;
    private static int[] size;
    private static int[] heights;
    private static int[] firstStepForMax;
    private static int stepIndex;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();
        if (n <= 0) {
            return;
        }

        int totalSteps = (1 << n) - 1;
        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        heights = new int[]{n, 0, 0};
        firstStepForMax = new int[n + 1];
        Arrays.fill(firstStepForMax, -1);
        stepIndex = 0;

        solveHanoi(n, 0, 1, 2);

        int[] resultSizes = new int[n + 1];
        int count = 0;
        for (int h = 1; h <= n; h++) {
            int rep = firstStepForMax[h];
            if (rep != -1) {
                resultSizes[count++] = size[find(rep)];
            }
        }
        Arrays.sort(resultSizes, 0, count);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(resultSizes[i]);
        }
        System.out.println(sb);
    }

    private static void solveHanoi(int disks, int from, int to, int aux) {
        if (disks == 0) {
            return;
        }
        solveHanoi(disks - 1, from, aux, to);

        heights[from]--;
        heights[to]++;
        int maxH = Math.max(heights[0], Math.max(heights[1], heights[2]));
        int curStep = stepIndex++;
        if (firstStepForMax[maxH] == -1) {
            firstStepForMax[maxH] = curStep;
        } else {
            union(firstStepForMax[maxH], curStep);
        }

        solveHanoi(disks - 1, aux, to, from);
    }

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) {
            return;
        }
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }
}
