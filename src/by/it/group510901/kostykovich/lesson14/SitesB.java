package by.it.group510901.kostykovich.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {
    private final Map<String, Integer> siteIds = new HashMap<>();
    private int[] parent = new int[16];
    private int[] size = new int[16];

    public int getSiteId(String site) {
        Integer existingId = siteIds.get(site);
        if (existingId != null) {
            return existingId;
        }

        int id = siteIds.size();
        if (id == parent.length) {
            parent = Arrays.copyOf(parent, parent.length * 2);
            size = Arrays.copyOf(size, size.length * 2);
        }
        siteIds.put(site, id);
        parent[id] = id;
        size[id] = 1;
        return id;
    }

    public int findRoot(int site) {
        if (parent[site] != site) {
            parent[site] = findRoot(parent[site]);
        }
        return parent[site];
    }

    public void union(int first, int second) {
        int firstRoot = findRoot(first);
        int secondRoot = findRoot(second);
        if (firstRoot == secondRoot) {
            return;
        }

        if (size[firstRoot] < size[secondRoot]) {
            int temporary = firstRoot;
            firstRoot = secondRoot;
            secondRoot = temporary;
        }
        parent[secondRoot] = firstRoot;
        size[firstRoot] += size[secondRoot];
    }

    public void printClusterSizes() {
        int siteCount = siteIds.size();
        int[] clusterSizes = new int[siteCount];
        int clusterCount = 0;
        for (int id = 0; id < siteCount; id++) {
            if (parent[id] == id) {
                clusterSizes[clusterCount++] = size[id];
            }
        }

        Arrays.sort(clusterSizes, 0, clusterCount);
        StringBuilder result = new StringBuilder();
        for (int i = clusterCount - 1; i >= 0; i--) {
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(clusterSizes[i]);
        }
        System.out.println(result);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SitesB sites = new SitesB();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }

            int separator = line.indexOf('+');
            int first = sites.getSiteId(line.substring(0, separator).trim());
            int second = sites.getSiteId(line.substring(separator + 1).trim());
            sites.union(first, second);
        }
        sites.printClusterSizes();
    }
}