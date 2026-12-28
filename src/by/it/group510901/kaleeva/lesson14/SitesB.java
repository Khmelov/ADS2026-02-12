package by.it.group510901.kaleeva.lesson14;

import java.util.*;

public class SitesB {

    // DSU с двумя эвристиками: сжатие пути в find и объединение по размеру в union.
    private static class DSU {
        List<Integer> parent = new ArrayList<>();
        List<Integer> size = new ArrayList<>();

        // Добавляет новый сайт как отдельный кластер размером 1.
        int addSite() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        // Ищет корень и заодно переподвешивает все пройденные узлы напрямую к корню (сокращение пути).
        int find(int x) {
            if (parent.get(x) != x) {
                parent.set(x, find(parent.get(x)));
            }
            return parent.get(x);
        }

        // Объединяет два кластера сайтов, присоединяя меньший к большему.
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                if (size.get(rootA) < size.get(rootB)) {
                    parent.set(rootA, rootB);
                    size.set(rootB, size.get(rootB) + size.get(rootA));
                } else {
                    parent.set(rootB, rootA);
                    size.set(rootA, size.get(rootA) + size.get(rootB));
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteToId = new HashMap<>();
        DSU dsu = new DSU();

        // Считываем пары сайтов до слова "end", выдаём новым сайтам ID и объединяем пары.
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\+");
            String site1 = parts[0].trim();
            String site2 = parts[1].trim();

            if (!siteToId.containsKey(site1)) {
                siteToId.put(site1, dsu.addSite());
            }
            if (!siteToId.containsKey(site2)) {
                siteToId.put(site2, dsu.addSite());
            }

            dsu.union(siteToId.get(site1), siteToId.get(site2));
        }

        // Собираем размеры всех корневых кластеров и сортируем по возрастанию.
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < dsu.parent.size(); i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.size.get(i));
            }
        }
        clusterSizes.sort(Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            System.out.print(clusterSizes.get(i) + (i == clusterSizes.size() - 1 ? "" : " "));
        }
        System.out.println();
    }
}