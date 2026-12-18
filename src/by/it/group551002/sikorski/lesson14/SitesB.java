package by.it.group551002.sikorski.lesson14;
//кластеризация сайтов
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class SitesB {

    private static int[] parent = new int[16];
    private static int[] size = new int[16];
    private static int count;

    public static void main(String[] args) throws Exception {
        count = 0;
        parent = new int[16];
        size = new int[16];
        Map<String, Integer> ids = new HashMap<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.equals("end")) {
                break;
            }
            int plus = line.indexOf('+');
            if (plus < 0) {
                continue;
            }
            String left = line.substring(0, plus).trim();
            String right = line.substring(plus + 1).trim();
            if (left.isEmpty() || right.isEmpty()) {
                continue;
            }
            union(indexOf(left, ids), indexOf(right, ids));
        }

        int[] buckets = new int[count + 1];
        for (int i = 0; i < count; i++) {
            if (find(i) == i) {
                buckets[size[i]]++;
            }
        }

        StringBuilder out = new StringBuilder();
        for (int clusterSize = count; clusterSize >= 1; clusterSize--) {
            for (int i = 0; i < buckets[clusterSize]; i++) {
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(clusterSize);
            }
        }
        System.out.println(out);
    }

    private static int indexOf(String site, Map<String, Integer> ids) {
        Integer index = ids.get(site);
        if (index != null) {
            return index;
        }
        if (count == parent.length) {
            int[] newParent = new int[parent.length * 2];
            int[] newSize = new int[size.length * 2];
            System.arraycopy(parent, 0, newParent, 0, parent.length);
            System.arraycopy(size, 0, newSize, 0, size.length);
            parent = newParent;
            size = newSize;
        }
        index = count++;
        parent[index] = index;
        size[index] = 1;
        ids.put(site, index);
        return index;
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
