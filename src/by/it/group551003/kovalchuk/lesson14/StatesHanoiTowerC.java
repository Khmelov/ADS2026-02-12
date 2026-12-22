package by.it.group551003.kovalchuk.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DSU {
        int[] parent;
        int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n];

            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        public int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        public void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);

            if (rootX == rootY) {
                return;
            }

            if (size[rootX] < size[rootY]) {
                parent[rootX] = rootY;
                size[rootY] += size[rootX];
            } else {
                parent[rootY] = rootX;
                size[rootX] += size[rootY];
            }
        }

        public int getSize(int x) {
            return size[find(x)];
        }
    }

    static int stepCount = 0;
    static int[] maxHeightAtStep;

    static int[] rodA;
    static int[] rodB;
    static int[] rodC;
    static int sizeA;
    static int sizeB;
    static int sizeC;

    public static void hanoi(int n, char from, char to, char aux) {
        if (n == 0) {
            return;
        }

        hanoi(n - 1, from, aux, to);

        moveDisk(from, to);

        int maxH = sizeA;
        if (sizeB > maxH) maxH = sizeB;
        if (sizeC > maxH) maxH = sizeC;
        maxHeightAtStep[stepCount] = maxH;
        stepCount++;

        hanoi(n - 1, aux, to, from);
    }

    public static void moveDisk(char from, char to) {
        int disk;
        if (from == 'A') {
            disk = rodA[sizeA - 1];
            sizeA--;
        } else if (from == 'B') {
            disk = rodB[sizeB - 1];
            sizeB--;
        } else {
            disk = rodC[sizeC - 1];
            sizeC--;
        }

        if (to == 'A') {
            rodA[sizeA] = disk;
            sizeA++;
        } else if (to == 'B') {
            rodB[sizeB] = disk;
            sizeB++;
        } else {
            rodC[sizeC] = disk;
            sizeC++;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt();

        int totalSteps = (1 << N) - 1;
        maxHeightAtStep = new int[totalSteps];
        stepCount = 0;

        rodA = new int[N + 1];
        rodB = new int[N + 1];
        rodC = new int[N + 1];
        sizeA = N;
        sizeB = 0;
        sizeC = 0;

        for (int i = 0; i < N; i++) {
            rodA[i] = N - i;
        }

        hanoi(N, 'A', 'B', 'C');

        int[] firstIndexByHeight = new int[N + 1];
        for (int i = 0; i <= N; i++) {
            firstIndexByHeight[i] = -1;
        }

        DSU dsu = new DSU(totalSteps);

        for (int i = 0; i < totalSteps; i++) {
            int height = maxHeightAtStep[i];
            if (firstIndexByHeight[height] == -1) {
                firstIndexByHeight[height] = i;
            } else {
                dsu.union(firstIndexByHeight[height], i);
            }
        }

        int[] clusterSizes = new int[totalSteps];
        int clusterCount = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (dsu.find(i) == i) {
                clusterSizes[clusterCount] = dsu.getSize(i);
                clusterCount++;
            }
        }

        for (int i = 0; i < clusterCount - 1; i++) {
            for (int j = 0; j < clusterCount - i - 1; j++) {
                if (clusterSizes[j] > clusterSizes[j + 1]) {
                    int temp = clusterSizes[j];
                    clusterSizes[j] = clusterSizes[j + 1];
                    clusterSizes[j + 1] = temp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb.toString());

        scanner.close();
    }
}
