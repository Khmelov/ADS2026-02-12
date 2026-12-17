package by.it.group551004.fedoruk.lesson14;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;

public class SitesB {

    private static class Dsu {
        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> rootSize = new HashMap<>();

        void add(String site) {
            if (parent.putIfAbsent(site, site) == null) {
                rootSize.put(site, 1);
            }
        }

        String find(String site) {
            String next = parent.get(site);
            if (next.equals(site)) {
                return site;
            }
            String root = find(next);
            parent.put(site, root);
            return root;
        }

        void union(String a, String b) {
            String rootA = find(a);
            String rootB = find(b);
            if (rootA.equals(rootB)) {
                return;
            }
            if (rootSize.get(rootA) < rootSize.get(rootB)) {
                String temp = rootA;
                rootA = rootB;
                rootB = temp;
            }
            parent.put(rootB, rootA);
            rootSize.put(rootA, rootSize.get(rootA) + rootSize.remove(rootB));
        }

        List<Integer> clusterSizes() {
            return new ArrayList<>(rootSize.values());
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Dsu dsu = new Dsu();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            String[] sites = line.split("\\+");
            dsu.add(sites[0]);
            dsu.add(sites[1]);
            dsu.union(sites[0], sites[1]);
        }

        List<Integer> sizes = dsu.clusterSizes();
        sizes.sort(Comparator.reverseOrder());

        StringJoiner out = new StringJoiner(" ");
        for (int size : sizes) {
            out.add(String.valueOf(size));
        }
        System.out.println(out);
    }
}
