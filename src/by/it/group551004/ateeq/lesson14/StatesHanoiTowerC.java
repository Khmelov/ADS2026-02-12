package by.it.group551004.ateeq.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DisjointSetUnion {
        int[] parent;
        int[] size;

        DisjointSetUnion(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int i) {
            int root = i;
            while (root != parent[root]) {
                root = parent[root];
            }
            int curr = i;
            while (curr != root) {
                int next = parent[curr];
                parent[curr] = root;
                curr = next;
            }
            return root;
        }

        void union(int i, int j) {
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

    private static int[] pegs = new int[3];
    private static int[] firstStep;
    private static int stepIdx = 0;
    private static DisjointSetUnion dsu;

    private static void solve(int n, int from, int to, int aux) {
        if (n > 0) {
            solve(n - 1, from, aux, to);
            pegs[from]--;
            pegs[to]++;

            int maxH = pegs[0];
            if (pegs[1] > maxH) {
                maxH = pegs[1];
            }
            if (pegs[2] > maxH) {
                maxH = pegs[2];
            }

            int currentStep = stepIdx;
            stepIdx++;

            if (firstStep[maxH] == -1) {
                firstStep[maxH] = currentStep;
            } else {
                dsu.union(currentStep, firstStep[maxH]);
            }

            solve(n - 1, aux, to, from);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (scanner.hasNextInt()) {
            int n = scanner.nextInt();
            int totalSteps = (1 << n) - 1;

            dsu = new DisjointSetUnion(totalSteps);
            firstStep = new int[n + 1];
            for (int i = 0; i <= n; i++) {
                firstStep[i] = -1;
            }

            pegs[0] = n;
            pegs[1] = 0;
            pegs[2] = 0;
            stepIdx = 0;

            solve(n, 0, 1, 2);

            int countNonEmpty = 0;
            for (int i = 0; i <= n; i++) {
                if (firstStep[i] != -1) {
                    countNonEmpty++;
                }
            }

            int[] resultSizes = new int[countNonEmpty];
            int rIdx = 0;
            for (int i = 0; i <= n; i++) {
                if (firstStep[i] != -1) {
                    resultSizes[rIdx] = dsu.size[dsu.find(firstStep[i])];
                    rIdx++;
                }
            }

            for (int i = 1; i < resultSizes.length; i++) {
                int key = resultSizes[i];
                int j = i - 1;
                boolean isMoving = true;
                while (isMoving && j >= 0) {
                    if (resultSizes[j] > key) {
                        resultSizes[j + 1] = resultSizes[j];
                        j--;
                    } else {
                        isMoving = false;
                    }
                }
                resultSizes[j + 1] = key;
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < resultSizes.length; i++) {
                if (i > 0) {
                    sb.append(" ");
                }
                sb.append(resultSizes[i]);
            }
            System.out.println(sb.toString());
        }
    }
}
