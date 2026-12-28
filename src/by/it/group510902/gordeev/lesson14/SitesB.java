package by.it.group510902.gordeev.lesson14;

import java.util.*;

public class SitesB {

    private static class DSU {
        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> size = new HashMap<>();

        public void makeSet(String v) {
            if (!parent.containsKey(v)) {
                parent.put(v, v);
                size.put(v, 1);
            }
        }

        public String find(String v) {
            String p = parent.get(v);
            if (v.equals(p)) {
                return v;
            }

            String root = find(p);
            parent.put(v, root);
            return root;
        }

        public void union(String a, String b) {
            makeSet(a);
            makeSet(b);

            String rootA = find(a);
            String rootB = find(b);

            if (!rootA.equals(rootB)) {
                int sizeA = size.get(rootA);
                int sizeB = size.get(rootB);

                if (sizeA < sizeB) {
                    String temp = rootA;
                    rootA = rootB;
                    rootB = temp;
                }
                parent.put(rootB, rootA);
                size.put(rootA, sizeA + sizeB);
            }
        }

        public List<Integer> getClusterSizes() {
            List<Integer> result = new ArrayList<>();
            for (String v : parent.keySet()) {
                if (v.equals(parent.get(v))) {
                    result.add(size.get(v));
                }
            }
            return result;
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
            if (sites.length == 2) {
                String site1 = sites[0].trim();
                String site2 = sites[1].trim();
                dsu.union(site1, site2);
            }
        }

        List<Integer> sizes = dsu.getClusterSizes();
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}