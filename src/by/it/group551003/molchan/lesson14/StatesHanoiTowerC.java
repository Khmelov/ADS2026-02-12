package by.it.group551003.molchan.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private int[] parent;
    private int[] size;
    private int[] firstStepOfHeight;
    private final int[] height = new int[3];
    private int step = 0;

    public static void main(String[] args) {
        new StatesHanoiTowerC().solve();
    }

    private void solve() {
        Scanner scanner = new Scanner(System.in);
        int rings = scanner.nextInt();
        int stepCount = (1 << rings) - 1;

        parent = new int[stepCount];
        size = new int[stepCount];
        for (int i = 0; i < stepCount; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        firstStepOfHeight = new int[rings + 1];
        for (int i = 0; i <= rings; i++) {
            firstStepOfHeight[i] = -1;
        }

        height[0] = rings;
        move(rings, 0, 1, 2);

        int[] groups = new int[rings + 1];
        int groupCount = 0;
        for (int i = 0; i < stepCount; i++) {
            if (find(i) == i) {
                groups[groupCount] = size[i];
                groupCount++;
            }
        }

        for (int i = 1; i < groupCount; i++) {
            int value = groups[i];
            int j = i - 1;
            while (j >= 0 && groups[j] > value) {
                groups[j + 1] = groups[j];
                j--;
            }
            groups[j + 1] = value;
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < groupCount; i++) {
            if (i > 0) {
                result.append(" ");
            }
            result.append(groups[i]);
        }
        System.out.println(result);
    }

    private void move(int rings, int from, int to, int via) {
        if (rings > 0) {
            move(rings - 1, from, via, to);
            makeStep(from, to);
            move(rings - 1, via, to, from);
        }
    }

    private void makeStep(int from, int to) {
        height[from]--;
        height[to]++;
        int tallest = Math.max(height[0], Math.max(height[1], height[2]));
        if (firstStepOfHeight[tallest] == -1) {
            firstStepOfHeight[tallest] = step;
        } else {
            union(step, firstStepOfHeight[tallest]);
        }
        step++;
    }

    private int find(int stepIndex) {
        int root = stepIndex;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[stepIndex] != root) {
            int next = parent[stepIndex];
            parent[stepIndex] = root;
            stepIndex = next;
        }
        return root;
    }

    private void union(int first, int second) {
        int firstRoot = find(first);
        int secondRoot = find(second);
        if (firstRoot != secondRoot) {
            if (size[firstRoot] < size[secondRoot]) {
                int temp = firstRoot;
                firstRoot = secondRoot;
                secondRoot = temp;
            }
            parent[secondRoot] = firstRoot;
            size[firstRoot] += size[secondRoot];
        }
    }
}
