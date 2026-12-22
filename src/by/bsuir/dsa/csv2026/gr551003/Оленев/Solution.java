package by.bsuir.dsa.csv2026.gr551003.Оленев;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Solution {

    static int[] parent;
    static int[] size;
    static int maxSize;
    static int components;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        size[ra] += size[rb];
        if (size[ra] > maxSize) maxSize = size[ra];
        components--;
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String[] first = br.readLine().trim().split("\\s+");
        int n = Integer.parseInt(first[0]);
        int m = Integer.parseInt(first[1]);

        parent = new int[n + 1];
        size = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        maxSize = n >= 1 ? 1 : 0;
        components = n;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < m; i++) {
            String[] parts = br.readLine().trim().split("\\s+");
            switch (parts[0]) {
                case "join":
                    union(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    break;
                case "size":
                    sb.append(size[find(Integer.parseInt(parts[1]))]).append('\n');
                    break;
                case "same":
                    sb.append(find(Integer.parseInt(parts[1])) == find(Integer.parseInt(parts[2]))
                            ? "YES" : "NO").append('\n');
                    break;
                case "max":
                    sb.append(maxSize).append('\n');
                    break;
                case "count":
                    sb.append(components).append('\n');
                    break;
            }
        }
        System.out.print(sb);
        System.out.flush();
    }
}