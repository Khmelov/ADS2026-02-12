package by.it.group551004.ateeq.lesson14;

import java.util.*;

public class SitesB {

    static class DisjointSetUnion {
        int[] parent;
        int[] size;
        int capacity;

        DisjointSetUnion(int initialCapacity) {
            capacity = initialCapacity;
            parent = new int[capacity];
            size = new int[capacity];
            for (int i = 0; i < capacity; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        void ensureCapacity(int minCapacity) {
            if (minCapacity > capacity) {
                int newCap = Math.max(capacity * 2, minCapacity);
                int[] newParent = new int[newCap];
                int[] newSize = new int[newCap];
                for (int i = 0; i < capacity; i++) {
                    newParent[i] = parent[i];
                    newSize[i] = size[i];
                }
                for (int i = capacity; i < newCap; i++) {
                    newParent[i] = i;
                    newSize[i] = 1;
                }
                parent = newParent;
                size = newSize;
                capacity = newCap;
            }
        }

        int find(int i) {
            int root = i;
            while (root != parent[root]) {
                root = parent[root];
            }
            int curr = i;
            while (curr != root) {
                int next = parent[curr];
                parent[curr] = root;
                curr = next;
            }
            return root;
        }

        void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (size[rootI] < size[rootJ]) {
                    parent[rootI] = rootJ;
                    size[rootJ] += size[rootI];
                } else {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteToId = new HashMap<>();
        DisjointSetUnion dsu = new DisjointSetUnion(32);

        boolean isReading = true;
        while (isReading && scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                isReading = false;
            } else if (!line.isEmpty()) {
                int plusIdx = line.indexOf('+');
                if (plusIdx != -1) {
                    String s1 = line.substring(0, plusIdx).trim();
                    String s2 = line.substring(plusIdx + 1).trim();

                    if (!siteToId.containsKey(s1)) {
                        int id1 = siteToId.size();
                        siteToId.put(s1, id1);
                        dsu.ensureCapacity(id1 + 1);
                    }
                    if (!siteToId.containsKey(s2)) {
                        int id2 = siteToId.size();
                        siteToId.put(s2, id2);
                        dsu.ensureCapacity(id2 + 1);
                    }

                    int u = siteToId.get(s1);
                    int v = siteToId.get(s2);
                    dsu.union(u, v);
                }
            }
        }

        int totalSites = siteToId.size();
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < totalSites; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        clusterSizes.sort(new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return o2.compareTo(o1);
            }
        });

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes.get(i));
        }
        System.out.println(sb.toString());
    }
}
