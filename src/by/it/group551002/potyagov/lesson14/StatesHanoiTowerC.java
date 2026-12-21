package by.it.group551002.potyagov.lesson14;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;

public class StatesHanoiTowerC {

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        reader.close();
        int n = Integer.parseInt(line.trim());

        int total = (1 << n) - 1;

        int[] pos = new int[n + 1];
        int[] stack = new int[3];
        stack[0] = n;
        stack[1] = 0;
        stack[2] = 0;

        int[] maxH = new int[total];
        int[] parent = new int[total];
        int[] size = new int[total];
        for (int i = 0; i < total; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        boolean nOdd = (n % 2 == 1);

        for (int k = 1; k <= total; k++) {
            int disk = Integer.numberOfTrailingZeros(k) + 1;
            boolean diskOdd = (disk % 2 == 1);
            boolean forward = nOdd == diskOdd;

            int src = pos[disk];
            int dst = forward ? (src + 1) % 3 : (src + 2) % 3;

            stack[src]--;
            stack[dst]++;
            pos[disk] = dst;

            int h = Math.max(stack[0], Math.max(stack[1], stack[2]));
            maxH[k - 1] = h;
        }

        int[] leader = new int[n + 1];
        Arrays.fill(leader, -1);
        for (int i = 0; i < total; i++) {
            int h = maxH[i];
            if (leader[h] == -1) {
                leader[h] = i;
            } else {
                union(parent, size, leader[h], i);
            }
        }

        int[] sizes = new int[n + 1];
        int count = 0;
        for (int h = 1; h <= n; h++) {
            if (leader[h] != -1) {
                sizes[count++] = size[find(parent, leader[h])];
            }
        }


        Arrays.sort(sizes, 0, count);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(sizes[i]);
        }
        System.out.println(out);
    }

    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int[] parent, int[] size, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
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
