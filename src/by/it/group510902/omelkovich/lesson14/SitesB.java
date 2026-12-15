package by.it.group510902.omelkovich.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static int[] parent = new int[16];
    private static int[] size = new int[16];
    private static int count = 0;   // сколько сайтов уже заведено

    private static int makeSet() {
        if (count == parent.length) {
            parent = Arrays.copyOf(parent, count * 2);
            size = Arrays.copyOf(size, count * 2);
        }
        parent[count] = count;
        size[count] = 1;
        return count++;
    }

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

    public static void main(String[] args) {
        count = 0;
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> ids = new HashMap<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] ab = line.split("\\+");
            int[] id = new int[2];
            for (int i = 0; i < 2; i++) {
                String name = ab[i].trim();
                Integer existing = ids.get(name);
                if (existing == null) {
                    existing = makeSet();
                    ids.put(name, existing);
                }
                id[i] = existing;
            }
            union(id[0], id[1]);
        }

        int[] sizes = new int[count];
        int clusters = 0;
        for (int i = 0; i < count; i++) {
            if (find(i) == i) sizes[clusters++] = size[i];
        }
        int[] result = Arrays.copyOf(sizes, clusters);
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = result.length - 1; i >= 0; i--) {
            if (i < result.length - 1) sb.append(' ');
            sb.append(result[i]);
        }
        System.out.println(sb);
    }
}
