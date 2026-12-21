package by.it.group510902.ustinov.lesson14;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// Кластеризация сайтов, связанных взаимными гиперссылками, с помощью DSU.
// Используются обе эвристики: объединение по рангу/размеру и сжатие путей.
public class SitesB {
    public static void main(String[] args) {
        DSU<String> dsu = new DSU<>();

        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.equals("end")) {
                    break;
                }
                if (line.isEmpty()) {
                    continue;
                }

                String[] sites = line.split("\\+");
                if (sites.length != 2) {
                    continue;
                }
                String first = sites[0].trim();
                String second = sites[1].trim();

                if (!dsu.contains(first)) {
                    dsu.makeSet(first);
                }
                if (!dsu.contains(second)) {
                    dsu.makeSet(second);
                }
                dsu.union(first, second);
            }
        }

        // Размеры кластеров: по одному значению на каждую компоненту связности
        List<Integer> clusterSizes = new ArrayList<>();
        Set<String> roots = new HashSet<>();
        for (String site : dsu) {
            String root = dsu.findSet(site);
            if (roots.add(root)) {
                clusterSizes.add(dsu.getClusterSize(root));
            }
        }

        // По условию примера и теста — по убыванию
        clusterSizes.sort((a, b) -> b - a);

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(clusterSizes.get(i));
        }
        System.out.println(result);
    }
}
