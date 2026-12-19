package by.it.group510901.sinyak.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {
    private static int[] parent;
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> ids = new HashMap<>();
        List<int[]> pairs = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equals("end")) {
                break;
            }
            int sep = line.indexOf('+');
            if (sep < 0) {
                continue;
            }
            String first = line.substring(0, sep).trim();
            String second = line.substring(sep + 1).trim();
            int a = id(ids, first);
            int b = id(ids, second);
            pairs.add(new int[]{a, b});
        }

        int n = ids.size();
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int[] pair : pairs) {
            union(pair[0], pair[1]);
        }

        int[] componentSize = new int[n];
        for (int i = 0; i < n; i++) { // для элемента с индексом корня подсчитываем число элементов в кластере (в остальных 0)
            componentSize[find(i)]++;
        }

        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (componentSize[i] > 0) {
                result.add(componentSize[i]);
            }
        }
        result.sort(Collections.reverseOrder());

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(result.get(i));
        }
        System.out.println(out);
    }

    private static int id(Map<String, Integer> ids, String site) {
        Integer existing = ids.get(site);
        if (existing != null) {
            return existing;
        }
        int id = ids.size();
        ids.put(site, id);
        return id;
    }

    private static int find(int v) {
        int root = v;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[v] != root) {
            int next = parent[v];
            parent[v] = root;
            v = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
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
