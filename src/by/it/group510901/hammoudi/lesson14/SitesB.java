package by.it.group510901.hammoudi.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> size = new HashMap<>();

        public void add(String x) {
            if (!parent.containsKey(x)) {
                parent.put(x, x);
                size.put(x, 1);
            }
        }

        public String find(String x) {
            if (!parent.get(x).equals(x)) {
                parent.put(x, find(parent.get(x))); // path compression
            }
            return parent.get(x);
        }

        public void union(String a, String b) {
            String rootA = find(a);
            String rootB = find(b);

            if (rootA.equals(rootB))
                return;

            int sizeA = size.get(rootA);
            int sizeB = size.get(rootB);

            // union by size
            if (sizeA < sizeB) {
                String temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            parent.put(rootB, rootA);
            size.put(rootA, size.get(rootA) + size.get(rootB));
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if ("end".equals(line)) {
                break;
            }

            if (line.isEmpty()) {
                continue;
            }

            String[] sites = line.split("\\+");

            if (sites.length != 2) {
                continue;
            }

            String a = sites[0].trim();
            String b = sites[1].trim();

            dsu.add(a);
            dsu.add(b);

            dsu.union(a, b);
        }

        scanner.close();

        Map<String, Integer> clusters = new HashMap<>();

        for (String site : dsu.parent.keySet()) {
            String root = dsu.find(site);
            clusters.put(root, dsu.size.get(root));
        }

        List<Integer> result = new ArrayList<>(clusters.values());

        result.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < result.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(result.get(i));
        }

        System.out.println(sb);
    }
}