package by.it.group551002.sikorski.lesson14;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] firstStepOfHeight;
    private static final int[] HEIGHT = new int[3];
    private static int stepCount;

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        while (line != null && line.trim().isEmpty()) {
            line = reader.readLine();
        }
        if (line == null) {
            return;
        }
        int disks = Integer.parseInt(line.trim());
        if (disks <= 0) {
            return;
        }

        stepCount = 0;
        int total = (int) ((1L << disks) - 1);
        parent = new int[total + 1];
        size = new int[total + 1];
        firstStepOfHeight = new int[disks + 2];

        HEIGHT[0] = disks;
        HEIGHT[1] = 0;
        HEIGHT[2] = 0;
        move(disks, 0, 1, 2);

        int[] groups = new int[disks + 2];
        int groupCount = 0;
        for (int i = 1; i <= stepCount; i++) {
            if (find(i) == i) {
                groups[groupCount++] = size[i];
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

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < groupCount; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(groups[i]);
        }
        System.out.println(out);
    }

    private static void move(int disks, int from, int to, int auxiliary) {
        if (disks == 0) {
            return;
        }
        move(disks - 1, from, auxiliary, to);
        HEIGHT[from]--;
        HEIGHT[to]++;
        int height = Math.max(HEIGHT[0], Math.max(HEIGHT[1], HEIGHT[2]));
        register(++stepCount, height);
        move(disks - 1, auxiliary, to, from);
    }

    private static void register(int step, int height) {
        parent[step] = step;
        size[step] = 1;
        if (firstStepOfHeight[height] == 0) {
            firstStepOfHeight[height] = step;
        } else {
            union(step, firstStepOfHeight[height]);
        }
    }

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[x] != x) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int temp = a;
            a = b;
            b = temp;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}
