package by.it.group551002.zolotenkov.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class SitesB {

    private static int[] parent = new int[16];
    private static int[] size = new int[16];
    private static int count = 0;
    private static final Map<String, Integer> ids = new HashMap<>();

    public static void main(String[] args) throws IOException {
        parent = new int[16];
        size = new int[16];
        count = 0;
        ids.clear();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.equals("end")) break;
            int plus = line.indexOf('+');
            if (plus < 0) continue;
            String a = line.substring(0, plus).trim();
            String b = line.substring(plus + 1).trim();
            union(getId(a), getId(b));
        }

        int[] sizes = new int[count];
        int groups = 0;
        for (int i = 0; i < count; i++) {
            if (find(i) == i) sizes[groups++] = size[i];
        }
        sizes = Arrays.copyOf(sizes, groups);
        Arrays.sort(sizes);

        StringBuilder sb = new StringBuilder();
        for (int i = groups - 1; i >= 0; i--) {
            sb.append(sizes[i]);
            if (i > 0) sb.append(' ');
        }
        System.out.println(sb);
    }

    private static int getId(String site) {
        Integer id = ids.get(site);
        if (id != null) return id;
        if (count == parent.length) {                  // массивы растут вдвое
            parent = Arrays.copyOf(parent, count * 2);
            size = Arrays.copyOf(size, count * 2);
        }
        parent[count] = count;
        size[count] = 1;
        ids.put(site, count);
        return count++;
    }

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {                    // сжатие пути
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
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}