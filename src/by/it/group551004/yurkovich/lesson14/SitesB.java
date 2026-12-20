package by.it.group551004.yurkovich.lesson14;

import java.util.*;

public class SitesB {
    private static class DisjointSet {
        private final List<Integer> parent = new ArrayList<>();
        private final List<Integer> size = new ArrayList<>();

        int addNode() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        int find(int x) {
            while (parent.get(x) != x) {
                int p = parent.get(x);
                parent.set(x, parent.get(p));
                x = p;
            }
            return x;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) {
                return;
            }
            if (size.get(ra) < size.get(rb)) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent.set(rb, ra);
            size.set(ra, size.get(ra) + size.get(rb));
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> ids = new HashMap<>();
        DisjointSet dsu = new DisjointSet();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("end".equals(line)) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            int plusIdx = line.indexOf('+');
            if (plusIdx < 0) {
                continue;
            }
            String s1 = line.substring(0, plusIdx).trim();
            String s2 = line.substring(plusIdx + 1).trim();

            int id1 = ids.computeIfAbsent(s1, k -> dsu.addNode());
            int id2 = ids.computeIfAbsent(s2, k -> dsu.addNode());
            dsu.union(id1, id2);
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < dsu.parent.size(); i++) {
            if (dsu.find(i) == i) {
                sizes.add(dsu.size.get(i));
            }
        }
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}
