package by.it.group551002.loiko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static DSU dsu;
    static int[] firstStepWithHeight;
    static int stepIndex = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();

        if (n <= 0) return;

        // Общее количество шагов = 2^n - 1.
        // Для int безопасно до n = 30, но памяти может не хватить.
        int totalSteps = (1 << n) - 1;
        if (totalSteps <= 0) {
            System.err.println("Too large N");
            return;
        }

        dsu = new DSU(totalSteps);
        firstStepWithHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithHeight[i] = -1;
        }
        stepIndex = 0;

        int[] pegs = {n, 0, 0};
        hanoi(n, 0, 1, 2, pegs);

        // Считаем размеры групп
        int[] groupSizes = new int[n];
        int groupCount = 0;
        for (int i = 0; i <= n; i++) {
            if (firstStepWithHeight[i] != -1) {
                int root = dsu.find(firstStepWithHeight[i]);
                groupSizes[groupCount++] = dsu.size[root];
            }
        }

        // Сортируем по возрастанию
        for (int i = 0; i < groupCount - 1; i++) {
            for (int j = 0; j < groupCount - i - 1; j++) {
                if (groupSizes[j] > groupSizes[j + 1]) {
                    int temp = groupSizes[j];
                    groupSizes[j] = groupSizes[j + 1];
                    groupSizes[j + 1] = temp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < groupCount; i++) {
            if (i > 0) sb.append(" ");
            sb.append(groupSizes[i]);
        }
        System.out.println(sb.toString());
    }

    static void hanoi(int n, int from, int to, int aux, int[] pegs) {
        if (n == 0) return;

        hanoi(n - 1, from, aux, to, pegs);

        pegs[from]--;
        pegs[to]++;

        int maxH = Math.max(pegs[0], Math.max(pegs[1], pegs[2]));

        if (firstStepWithHeight[maxH] == -1) {
            firstStepWithHeight[maxH] = stepIndex;
        } else {
            dsu.union(stepIndex, firstStepWithHeight[maxH]);
        }
        stepIndex++;

        hanoi(n - 1, aux, to, from, pegs);
    }

    static class DSU {
        int[] parent;
        int[] size;
        int[] rank;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);
        }

        void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                    size[rootJ] += size[rootI];
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                } else {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                    rank[rootI]++;
                }
            }
        }
    }
}