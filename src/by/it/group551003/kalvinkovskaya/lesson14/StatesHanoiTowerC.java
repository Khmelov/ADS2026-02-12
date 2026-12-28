package by.it.group551003.kalvinkovskaya.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static int countA, countB, countC;
    static int step;

    static int[] stateMax;
    static int[] parent;
    static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;

        int n = scanner.nextInt();
        int m = (1 << n) - 1;

        if (m <= 0) {
            return;
        }

        step = 1;

        stateMax = new int[m + 1];
        parent = new int[m + 1];
        size = new int[m + 1];

        for (int i = 1; i <= m; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        countA = n;
        countB = 0;
        countC = 0;

        hanoi(n, 1, 2, 3);
        int[] firstOccurrence = new int[n + 1];
        Arrays.fill(firstOccurrence, -1);

        for (int i = 1; i <= m; i++) {
            int maxState = stateMax[i];

            if (firstOccurrence[maxState] != -1) {
                union(firstOccurrence[maxState], i);
            } else {
                firstOccurrence[maxState] = i;
            }
        }

        int[] results = new int[m + 1];
        int resCount = 0;

        for (int i = 1; i <= m; i++) {
            if (parent[i] == i) {
                results[resCount++] = size[i];
            }
        }

        Arrays.sort(results, 0, resCount);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < resCount; i++) {
            sb.append(results[i]);
            if (i < resCount - 1) {
                sb.append(" ");
            }
        }

        System.out.println(sb.toString());
        scanner.close();
    }

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;

        hanoi(n - 1, from, aux, to);

        if (from == 1) countA--;
        else if (from == 2) countB--;
        else countC--;

        if (to == 1) countA++;
        else if (to == 2) countB++;
        else countC++;

        // Сохраняем максимальную высоту как состояние
        stateMax[step] = Math.max(countA, Math.max(countB, countC));
        step++;

        hanoi(n - 1, aux, to, from);
    }

    static int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent[i]);
    }

    static void union(int i, int j) {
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