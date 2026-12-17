package by.it.group551003.meshchenko.lesson14;

import java.util.*;

public class SitesB {

    private static int[] parent;
    private static int[] size;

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
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Map<String, Integer> ids = new HashMap<>();
        List<int[]> links = new ArrayList<>();

        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\+");
            int a = ids.computeIfAbsent(parts[0], k -> ids.size());
            int b = ids.computeIfAbsent(parts[1], k -> ids.size());
            links.add(new int[]{a, b});
        }

        int n = ids.size();
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int[] l : links) union(l[0], l[1]);

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) sizes.add(size[i]);
        }
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int s : sizes) sb.append(s).append(' ');
        System.out.println(sb.toString().trim());
    }
}