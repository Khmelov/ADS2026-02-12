package by.it.group510901.cheshun.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] size;
    static int[] firstStepWithMaxHeight;
    static int stepIndex;

    static int countA, countB, countC;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();

        if (n <= 0) {
            return;
        }

        // Обязательный сброс счетчика шагов для повторных запусков в тестах
        stepIndex = 0;

        int totalSteps = (1 << n) - 1;

        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        firstStepWithMaxHeight = new int[n + 1];
        Arrays.fill(firstStepWithMaxHeight, -1);

        countA = n;
        countB = 0;
        countC = 0;

        solveHanoi(n, 0, 1, 2);

        int[] resultSizes = new int[n + 1];
        int componentsCount = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (parent[i] == i) {
                resultSizes[componentsCount++] = size[i];
            }
        }

        Arrays.sort(resultSizes, 0, componentsCount);

        for (int i = 0; i < componentsCount; i++) {
            System.out.print(resultSizes[i] + (i == componentsCount - 1 ? "" : " "));
        }
        System.out.println();
    }

    private static void solveHanoi(int n, int from, int to, int aux) {
        if (n == 1) {
            moveDisk(from, to);
            return;
        }
        solveHanoi(n - 1, from, aux, to);
        moveDisk(from, to);
        solveHanoi(n - 1, aux, to, from);
    }

    private static void moveDisk(int from, int to) {
        if (from == 0) countA--;
        else if (from == 1) countB--;
        else countC--;

        if (to == 0) countA++;
        else if (to == 1) countB++;
        else countC++;

        int maxHeight = Math.max(countA, Math.max(countB, countC));

        if (firstStepWithMaxHeight[maxHeight] == -1) {
            firstStepWithMaxHeight[maxHeight] = stepIndex;
        } else {
            union(firstStepWithMaxHeight[maxHeight], stepIndex);
        }

        stepIndex++;
    }

    private static int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        parent[i] = find(parent[i]);
        return parent[i];
    }

    private static void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);

        if (rootI != rootJ) {
            if (size[rootI] < size[rootJ]) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
            } else {
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }
}
