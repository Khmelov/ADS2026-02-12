package by.it.group551001.vinogradov.lesson14;

import java.util.*;

public class SitesB {
    private static int[] parent;
    private static int[] rank;

    static double dist(PointsA.Point a, PointsA.Point b) {
        return Math.hypot(Math.hypot(a.x - b.x, a.y - b.y), a.z - b.z);
    }

    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    static void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX == rootY) {
            return;
        }
        if (rank[rootX] < rank[rootY]) {
            parent[rootX] = rootY;
        } else if (rank[rootX] > rank[rootY]) {
            parent[rootY] = rootX;
        } else {
            parent[rootY] = rootX;
            rank[rootX]++;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String line = scanner.nextLine();
        ArrayList<String> values = new ArrayList<>();

        while(!Objects.equals(line, "end")) {
            values.addAll(List.of(line.split("\\+")));
            line = scanner.nextLine();
        }
        HashSet<String> sites = new HashSet<String>(values);
        ArrayList<String> l = new ArrayList<>(sites);
        int n = l.size();

        parent = new int[n];
        rank = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            rank[i] = 0;
        }
        for (int i = 0; i < values.size(); i+=2) {
            union(l.indexOf(values.get(i)), l.indexOf(values.get(i+1)));
        }
        int[] count = new int[n];
        for (int i = 0; i < n; i++) {
            count[find(i)]++;
        }
        Arrays.sort(count);
        for (int i = n-1; i >= 0; i--) {
            if (count[i] > 0) {
                System.out.print(count[i] + " ");
            }

        }
    }
}
