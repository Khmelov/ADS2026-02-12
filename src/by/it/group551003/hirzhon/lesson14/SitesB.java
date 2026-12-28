package by.it.group551003.hirzhon.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static int[] parent = new int[64];
    private static int[] groupSize = new int[64];
    private static int totalNodes = 0;

    private static int addNode() {
        if (totalNodes == parent.length) {
            int nextCap = parent.length << 1;
            parent = Arrays.copyOf(parent, nextCap);
            groupSize = Arrays.copyOf(groupSize, nextCap);
        }
        int id = totalNodes++;
        parent[id] = id;
        groupSize[id] = 1;
        return id;
    }

    private static int findRoot(int x) {
        if (parent[x] != x) parent[x] = findRoot(parent[x]);
        return parent[x];
    }

    private static void unite(int a, int b) {
        int ra = findRoot(a);
        int rb = findRoot(b);
        if (ra == rb) return;
        if (groupSize[ra] < groupSize[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        groupSize[ra] += groupSize[rb];
    }

    public static void main(String[] args) {
        parent = new int[64];
        groupSize = new int[64];
        totalNodes = 0;

        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteIds = new HashMap<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            int sep = line.indexOf('+');
            if (sep < 0) continue;
            String first = line.substring(0, sep);
            String second = line.substring(sep + 1);

            Integer idA = siteIds.get(first);
            if (idA == null) {
                idA = addNode();
                siteIds.put(first, idA);
            }
            Integer idB = siteIds.get(second);
            if (idB == null) {
                idB = addNode();
                siteIds.put(second, idB);
            }
            unite(idA, idB);
        }

        int[] counts = new int[totalNodes];
        int clusterNum = 0;
        for (int i = 0; i < totalNodes; i++) {
            if (parent[i] == i) counts[clusterNum++] = groupSize[i];
        }

        Arrays.sort(counts, 0, clusterNum);
        StringBuilder out = new StringBuilder();
        for (int i = clusterNum - 1; i >= 0; i--) {
            if (out.length() > 0) out.append(' ');
            out.append(counts[i]);
        }
        System.out.println(out);
    }
}
