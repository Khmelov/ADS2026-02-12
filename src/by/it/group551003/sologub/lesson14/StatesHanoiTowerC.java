package by.it.group551003.sologub.lesson14;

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
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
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

        int getSize(int x) {
            return size[find(x)];
        }
    }

    private static int stepCount;
    private static int[] maxHeights;
    private static int hA;
    private static int hB;
    private static int hC;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }
        int n = scanner.nextInt();
        scanner.close();

        if (n <= 0) {
            System.out.println();
            return;
        }

        int totalSteps = (1 << n) - 1;
        maxHeights = new int[totalSteps];
        stepCount = 0;

        hA = n;
        hB = 0;
        hC = 0;

        solveHanoi(n, 'A', 'B', 'C');

        DSU dsu = new DSU(totalSteps);
        int[] firstStepForMaxHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepForMaxHeight[i] = -1;
        }

        for (int i = 0; i < totalSteps; i++) {
            int mh = maxHeights[i];
            if (firstStepForMaxHeight[mh] == -1) {
                firstStepForMaxHeight[mh] = i;
            } else {
                dsu.union(firstStepForMaxHeight[mh], i);
            }
        }

        int[] clusterSizes = new int[n + 1];
        int clusterCount = 0;
        for (int mh = 1; mh <= n; mh++) {
            int rep = firstStepForMaxHeight[mh];
            if (rep != -1 && dsu.find(rep) == rep) {
                clusterSizes[clusterCount++] = dsu.getSize(rep);
            }
        }

        for (int i = 0; i < clusterCount - 1; i++) {
            for (int j = i + 1; j < clusterCount; j++) {
                if (clusterSizes[i] > clusterSizes[j]) {
                    int tmp = clusterSizes[i];
                    clusterSizes[i] = clusterSizes[j];
                    clusterSizes[j] = tmp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb);
    }

    private static void solveHanoi(int disk, char from, char to, char aux) {
        if (disk == 0) {
            return;
        }
        solveHanoi(disk - 1, from, aux, to);
        moveDisk(from, to);
        solveHanoi(disk - 1, aux, to, from);
    }

    private static void moveDisk(char from, char to) {
        if (from == 'A') {
            hA--;
        } else if (from == 'B') {
            hB--;
        } else {
            hC--;
        }

        if (to == 'A') {
            hA++;
        } else if (to == 'B') {
            hB++;
        } else {
            hC++;
        }

        int currentMax = hA;
        if (hB > currentMax) {
            currentMax = hB;
        }
        if (hC > currentMax) {
            currentMax = hC;
        }

        maxHeights[stepCount++] = currentMax;
    }
}