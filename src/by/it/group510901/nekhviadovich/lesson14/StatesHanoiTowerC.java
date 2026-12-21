package by.it.group510901.nekhviadovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]);
        }

        void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (size[rootI] < size[rootJ]) {
                    int temp = rootI;
                    rootI = rootJ;
                    rootJ = temp;
                }
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }

    static int heightA, heightB, heightC;
    static int stepIndex;
    static int[] firstStepWithMaxHeight;
    static DSU dsu;

    static void solveHanoi(int n, char from, char to, char aux) {
        if (n == 0) {
            return;
        }
        solveHanoi(n - 1, from, aux, to);

        if (from == 'A') heightA--;
        else if (from == 'B') heightB--;
        else heightC--;

        if (to == 'A') heightA++;
        else if (to == 'B') heightB++;
        else heightC++;

        int maxHeight = Math.max(heightA, Math.max(heightB, heightC));

        if (firstStepWithMaxHeight[maxHeight] == -1) {
            firstStepWithMaxHeight[maxHeight] = stepIndex;
        } else {
            dsu.union(firstStepWithMaxHeight[maxHeight], stepIndex);
        }

        stepIndex++;

        solveHanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();

        if (n <= 0) return;

        int totalSteps = (1 << n) - 1;
        dsu = new DSU(totalSteps);

        firstStepWithMaxHeight = new int[n + 1];
        Arrays.fill(firstStepWithMaxHeight, -1);

        //  сбрасываем счётчик и высоты при каждом вызове main
        stepIndex = 0;
        heightA = n;
        heightB = 0;
        heightC = 0;

        solveHanoi(n, 'A', 'B', 'C');

        int clusterCount = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.parent[i] == i) {
                clusterCount++;
            }
        }

        int[] clusterSizes = new int[clusterCount];
        int idx = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes[idx++] = dsu.size[i];
            }
        }

        // здесь тест ждёт порядок по возрастанию
        Arrays.sort(clusterSizes);

        for (int i = 0; i < clusterSizes.length; i++) {
            System.out.print(clusterSizes[i] + (i == clusterSizes.length - 1 ? "" : " "));
        }
        System.out.println();
    }
}
