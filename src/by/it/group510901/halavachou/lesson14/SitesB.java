package by.it.group510901.halavachou.lesson14;
import java.util.*;

public class SitesB {
    static Map<String, Integer> siteIds = new HashMap<>();
    static List<Integer> parent = new ArrayList<>();
    static List<Integer> size = new ArrayList<>();

    static int getId(String site) {
        if (!siteIds.containsKey(site)) {
            int id = siteIds.size();
            siteIds.put(site, id);
            parent.add(id);
            size.add(1);
        }
        return siteIds.get(site);
    }

    static int find(int v) {
        if (v == parent.get(v)) {
            return v;
        }
        int root = find(parent.get(v));
        parent.set(v, root);
        return root;
    }

    static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA != rootB) {
            if (size.get(rootA) < size.get(rootB)) {
                int tmp = rootA;
                rootA = rootB;
                rootB = tmp;
            }
            parent.set(rootB, rootA);
            size.set(rootA, size.get(rootA) + size.get(rootB));
        }
    }

    public static void main(String[] args) {
        siteIds.clear();
        parent.clear();
        size.clear();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            int delimiterIndex = line.indexOf('+');
            if (delimiterIndex != -1) {
                String site1 = line.substring(0, delimiterIndex);
                String site2 = line.substring(delimiterIndex + 1);
                union(getId(site1), getId(site2));
            }
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < parent.size(); i++) {
            if (parent.get(i) == i) {
                clusterSizes.add(size.get(i));
            }
        }

        clusterSizes.sort(Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            System.out.print(clusterSizes.get(i) + (i == clusterSizes.size() - 1 ? "" : " "));
        }
        System.out.println();
    }
}