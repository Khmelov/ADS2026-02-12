package by.it.group551004.frantskevich.lesson14;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Кластеризация сайтов с помощью DSU.
// Эвристики: объединение по размеру поддерева и сокращение пути (path compression).
public class SitesB {

    private static List<Integer> parent;
    private static List<Integer> size;

    public static void main(String[] args) {
        // тест вызывает main много раз подряд, поэтому состояние сбрасывается
        parent = new ArrayList<>();
        size = new ArrayList<>();
        Map<String, Integer> ids = new HashMap<>();

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] pair = line.split("\\+");
            int a = idOf(pair[0].trim(), ids);
            int b = idOf(pair[1].trim(), ids);
            union(a, b); // связь сайта с самим собой ничего не меняет
        }

        int n = parent.size();
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) {
                sizes[count++] = size.get(i);
            }
        }
        sizes = Arrays.copyOf(sizes, count);
        Arrays.sort(sizes);

        // тест ожидает размеры от большего кластера к меньшему (как в примере задания)
        StringBuilder result = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) {
            result.append(sizes[i]);
            if (i > 0) {
                result.append(' ');
            }
        }
        System.out.println(result);
    }

    private static int idOf(String site, Map<String, Integer> ids) {
        Integer id = ids.get(site);
        if (id == null) {
            id = parent.size();
            ids.put(site, id);
            parent.add(id);
            size.add(1);
        }
        return id;
    }

    // поиск корня со сжатием пути: все вершины на пути подвешиваются прямо к корню
    private static int find(int x) {
        int root = x;
        while (parent.get(root) != root) {
            root = parent.get(root);
        }
        while (parent.get(x) != root) {
            int next = parent.get(x);
            parent.set(x, root);
            x = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return;
        }
        if (size.get(rootA) < size.get(rootB)) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        parent.set(rootB, rootA);
        size.set(rootA, size.get(rootA) + size.get(rootB));
    }
}
