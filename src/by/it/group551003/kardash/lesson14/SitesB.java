package by.it.group551003.kardash.lesson14;

import java.util.*;

public class SitesB {

    // DSU (Система непересекающихся множеств) для строковых ключей
    static class DSU {
        // Хранит родителя для каждого элемента
        Map<String, String> parent = new HashMap<>();
        // Хранит размер поддерева для корня каждого множества
        Map<String, Integer> size = new HashMap<>();

        // Создает новое множество из одного элемента
        void makeSet(String x) {
            if (!parent.containsKey(x)) {
                parent.put(x, x);
                size.put(x, 1);
            }
        }

        // Находит корень множества с эвристикой сжатия пути (path compression)
        String find(String x) {
            if (!parent.get(x).equals(x)) {
                parent.put(x, find(parent.get(x)));
            }
            return parent.get(x);
        }

        // Объединяет два множества с эвристикой по размеру (union by size)
        void union(String x, String y) {
            String rootX = find(x);
            String rootY = find(y);

            if (!rootX.equals(rootY)) {
                // Прикрепляем меньшее дерево к большему
                if (size.get(rootX) < size.get(rootY)) {
                    String temp = rootX;
                    rootX = rootY;
                    rootY = temp;
                }
                parent.put(rootY, rootX);
                size.put(rootX, size.get(rootX) + size.get(rootY));
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DSU dsu = new DSU();

        // Читаем пары сайтов до строки "end"
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            // Разделяем строку по символу "+"
            String[] parts = line.split("\\+");
            String site1 = parts[0].trim();
            String site2 = parts[1].trim();

            // Инициализируем множества для новых сайтов и объединяем их
            dsu.makeSet(site1);
            dsu.makeSet(site2);
            dsu.union(site1, site2);
        }

        // Собираем размеры кластеров (берем размер только у корней множеств)
        List<Integer> clusterSizes = new ArrayList<>();
        for (String site : dsu.parent.keySet()) {
            if (dsu.parent.get(site).equals(site)) { // Если элемент является корнем
                clusterSizes.add(dsu.size.get(site));
            }
        }

        // Сортируем размеры кластеров в порядке убывания
        Collections.sort(clusterSizes, Collections.reverseOrder());

        // Формируем и выводим результат через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes.get(i));
        }
        System.out.println(sb.toString());

        sc.close();
    }
}









