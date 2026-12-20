package by.it.group510902.petrenko.lesson14;
import java.util.*;
public class SitesB {
    // DSU структура
    static Map<String, String> parent = new HashMap<>();
    static Map<String, Integer> size = new HashMap<>();
    // Эвристика 2: Сокращение пути
    static String find(String i) {
        if (parent.get(i).equals(i)) {
            return i;
        }
        // Рекурсивно находим корень и сразу привязываем текущий узел к корню
        String root = find(parent.get(i));
        parent.put(i, root);
        return root;
    }
    // Эвристика 1: Объединение по размеру
    static void union(String i, String j) {
        String rootI = find(i);
        String rootJ = find(j);
        if (!rootI.equals(rootJ)) {
            // Присоединяем меньшее дерево к большему
            if (size.get(rootI) < size.get(rootJ)) {
                parent.put(rootI, rootJ);
                size.put(rootJ, size.get(rootJ) + size.get(rootI));
            } else {
                parent.put(rootJ, rootI);
                size.put(rootI, size.get(rootI) + size.get(rootJ));
            }
        }
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        parent.clear();
        size.clear();
        // Чтение ввода до строки "end"
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\+");
            if (parts.length == 2) {
                String site1 = parts[0].trim();
                String site2 = parts[1].trim();
                // Инициализация, если сайт встретился впервые
                if (!parent.containsKey(site1)) {
                    parent.put(site1, site1);
                    size.put(site1, 1);
                }
                if (!parent.containsKey(site2)) {
                    parent.put(site2, site2);
                    size.put(site2, 1);
                }
                union(site1, site2);
            }
        }
        // Подсчет размеров кластеров
        Map<String, Integer> clusterSizes = new HashMap<>();
        for (String site : parent.keySet()) {
            String root = find(site);
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1);
        }
        List<Integer> result = new ArrayList<>(clusterSizes.values());
        // Сортировка по убыванию
        for (int i = 0; i < result.size() - 1; i++) {
            for (int j = 0; j < result.size() - i - 1; j++) {
                if (result.get(j) < result.get(j + 1)) {
                    int temp = result.get(j);
                    result.set(j, result.get(j + 1));
                    result.set(j + 1, temp);
                }
            }
        }
        // Вывод результата
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result.get(i));
        }
        System.out.println();
        scanner.close();
    }
}