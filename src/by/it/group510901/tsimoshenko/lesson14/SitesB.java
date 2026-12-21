package by.it.group510901.tsimoshenko.lesson14;

import java.util.*;

public class SitesB {

    static Map<String, Integer> ids = new HashMap<>();
    static int count = 0;
    static int[] size = new int[16];
    static int[] parent = new int[16];

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        ids = new HashMap<>();
        count = 0;
        size = new int[16];
        parent = new int[16];

        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] e = line.split("\\+");
            String a = e[0].trim();
            String b = e[1].trim();
            union(id(a), id(b));
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (find(i) == i) sizes.add(size[i]);
        }
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }

    static int id(String name) {
        Integer v = ids.get(name);
        if (v != null) return v;
        if (count == parent.length) {
            parent = Arrays.copyOf(parent, count * 2);
            size = Arrays.copyOf(size, count * 2);
        }
        parent[count] = count;
        size[count] = 1;
        ids.put(name, count);
        return count++;
    }

    static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }
}
