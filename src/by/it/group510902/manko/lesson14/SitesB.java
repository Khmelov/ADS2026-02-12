package by.it.group510902.manko.lesson14;

import java.util.*;

public class SitesB {
    static int[] parent, size;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Map<String, Integer> id = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            int plus = line.indexOf('+');
            if (plus < 0) continue;
            String a = line.substring(0, plus).trim();
            String b = line.substring(plus + 1).trim();

            int ia = id.computeIfAbsent(a, k -> id.size());
            int ib = id.computeIfAbsent(b, k -> id.size());

            if (ia != ib) edges.add(new int[]{ia, ib});
        }

        int n = id.size();
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }

        for (int[] e : edges) union(e[0], e[1]);

        int[] ans = new int[n];
        int cnt = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) ans[cnt++] = size[i];
        }
        Arrays.sort(ans, 0, cnt);
        for (int i = 0; i < cnt / 2; i++) {
            int t = ans[i];
            ans[i] = ans[cnt - 1 - i];
            ans[cnt - 1 - i] = t;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}