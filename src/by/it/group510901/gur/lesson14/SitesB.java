package by.it.group510901.gur.lesson14;

import java.util.*;

public class SitesB {
    static int[] parent;
    static int[] size;
    static Map<String, Integer> idMap;
    static int idCount;

    static int find(int i) {
        if (parent[i] == i) return i;
        return parent[i] = find(parent[i]);
    }

    static void union(int i, int j) {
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

    static int getId(String site) {
        if (!idMap.containsKey(site)) {
            idMap.put(site, idCount);
            parent[idCount] = idCount;
            size[idCount] = 1;
            idCount++;
        }
        return idMap.get(site);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        idMap = new HashMap<>();
        parent = new int[100000];
        size = new int[100000];
        idCount = 0;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            if (parts.length == 2) {
                int id1 = getId(parts[0]);
                int id2 = getId(parts[1]);
                union(id1, id2);
            }
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < idCount; i++) {
            if (find(i) == i) {
                clusterSizes.add(size[i]);
            }
        }

        Collections.sort(clusterSizes, Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(clusterSizes.get(i));
        }
        System.out.println();
    }
}