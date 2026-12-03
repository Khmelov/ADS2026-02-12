package by.it.group510902.tereshkin.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];

            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Поиск корня со сжатием путей
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединение по размеру дерева
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if (rootA == rootB) {
                return;
            }

            // Меньшее дерево присоединяем к большему
            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Название сайта -> его числовой идентификатор
        Map<String, Integer> sites = new HashMap<>();

        // Сохраняем пары связанных сайтов
        List<int[]> connections = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("end")) {
                break;
            }

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\+");

            String siteA = parts[0].trim();
            String siteB = parts[1].trim();

            // Получаем или создаём идентификаторы сайтов
            int idA = sites.computeIfAbsent(
                    siteA, key -> sites.size()
            );

            int idB = sites.computeIfAbsent(
                    siteB, key -> sites.size()
            );

            connections.add(new int[]{idA, idB});
        }

        // Создаём DSU после получения всех сайтов
        DSU dsu = new DSU(sites.size());

        // Объединяем связанные сайты
        for (int[] connection : connections) {
            dsu.union(connection[0], connection[1]);
        }

        // Подсчитываем размеры кластеров
        int[] clusterSizes = new int[sites.size()];
        int count = 0;

        for (int i = 0; i < sites.size(); i++) {
            int root = dsu.find(i);

            if (clusterSizes[root] == 0) {
                count++;
            }

            clusterSizes[root]++;
        }

        // Оставляем только размеры существующих кластеров
        int[] result = new int[count];
        int index = 0;

        for (int i = 0; i < clusterSizes.length; i++) {
            if (clusterSizes[i] > 0) {
                result[index++] = clusterSizes[i];
            }
        }

        // Сортировка размеров кластеров
        Arrays.sort(result);

// Переворачиваем массив, чтобы получить убывающий порядок
        for (int left = 0, right = result.length - 1;
             left < right; left++, right--) {

            int temp = result[left];
            result[left] = result[right];
            result[right] = temp;
        }

        // Вывод
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < result.length; i++) {
            if (i > 0) {
                output.append(" ");
            }
            output.append(result[i]);
        }

        System.out.println(output);
    }
}