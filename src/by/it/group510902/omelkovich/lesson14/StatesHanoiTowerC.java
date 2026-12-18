package by.it.group510902.omelkovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;

    private static int[] h = new int[3];
    private static int[] last;
    private static int step = 0;

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) {
            int t = ra;
            ra = rb;
            rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    private static void solve(int n, int from, int to, int via) {
        if (n == 0) return;
        solve(n - 1, from, via, to);

        h[from]--;
        h[to]++;
        int max = Math.max(h[0], Math.max(h[1], h[2]));
        int current = step++;
        parent[current] = current;
        size[current] = 1;
        if (last[max] != -1) union(current, last[max]);
        last[max] = current;

        solve(n - 1, via, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        step = 0;
        h[0] = 0;
        h[1] = 0;
        h[2] = 0;
        int moves = (1 << n) - 1;
        parent = new int[moves];
        size = new int[moves];
        last = new int[n + 1];
        Arrays.fill(last, -1);

        h[0] = n;
        solve(n, 0, 1, 2);

        int count = 0;
        int[] sizes = new int[moves];
        for (int i = 0; i < moves; i++) {
            if (find(i) == i) sizes[count++] = size[i];
        }
        int[] result = Arrays.copyOf(sizes, count);
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(' ');
            sb.append(result[i]);
        }
        System.out.println(sb);
    }
}
