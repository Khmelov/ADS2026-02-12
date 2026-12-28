package by.it.group510902.kozak.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> size = new HashMap<>();

        // Добавление нового сайта
        void makeSet(String site) {
            if (!parent.containsKey(site)) {
                parent.put(site, site);
                size.put(site, 1);
            }
        }

        // Поиск корня с использованием сжатия путей
        String find(String site) {
            if (!parent.get(site).equals(site)) {
                parent.put(site, find(parent.get(site)));
            }

            return parent.get(site);
        }

        // Объединение двух множеств по размеру
        void union(String a, String b) {
            String rootA = find(a);
            String rootB = find(b);

            if (rootA.equals(rootB)) {
                return;
            }

            if (size.get(rootA) < size.get(rootB)) {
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

        // Считываем пары связанных сайтов
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("end")) {
                break;
            }

            String[] sites = line.split("\\+");

            String siteA = sites[0].trim();
            String siteB = sites[1].trim();

            dsu.makeSet(siteA);
            dsu.makeSet(siteB);

            dsu.union(siteA, siteB);
        }

        // Собираем размеры кластеров
        List<Integer> clusters = new ArrayList<>();

        for (String site : dsu.parent.keySet()) {
            if (dsu.find(site).equals(site)) {
                clusters.add(dsu.size.get(site));
            }
        }

        // Сортируем размеры по возрастанию
        clusters.sort(Collections.reverseOrder());

        // Выводим результат
        for (int clusterSize : clusters) {
            System.out.print(clusterSize + " ");
        }

        scanner.close();
    }
}
