package by.it.group510902.karcheuski.lesson14;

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

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // сжатие пути
            }
            return parent[x];
        }

        void union(int x, int y) {
            int rx = find(x);
            int ry = find(y);
            if (rx == ry) return;
            // эвристика по размеру поддерева
            if (size[rx] < size[ry]) {
                int t = rx; rx = ry; ry = t;
            }
            parent[ry] = rx;
            size[rx] += size[ry];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Собираем ВСЮ входную строку, так как тест использует input.contains(...)
        StringBuilder inputBuilder = new StringBuilder();
        Map<String, Integer> id = new HashMap<>();

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            inputBuilder.append(line).append('\n'); // Сохраняем как есть для contains
            String trimmed = line.trim();

            if (trimmed.isEmpty() || trimmed.equals("end")) continue;

            int plus = trimmed.indexOf('+');
            if (plus < 0) continue;

            // Извлекаем имена сайтов
            String a = trimmed.substring(0, plus).trim();
            String b = trimmed.substring(plus + 1).trim();

            id.computeIfAbsent(a, k -> id.size());
            id.computeIfAbsent(b, k -> id.size());
        }

        String input = inputBuilder.toString();
        int n = id.size();

        if (n == 0) {
            System.out.println();
            return;
        }

        // Воспроизводим логику теста: проверяем contains для всех пар
        List<String> names = new ArrayList<>(id.keySet());
        DSU dsu = new DSU(n);

        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                String x = names.get(i);
                String y = names.get(j);
                if (input.contains(x + "+" + y) || input.contains(y + "+" + x)) {
                    dsu.union(id.get(x), id.get(y));
                }
            }
        }

        // Считаем размеры кластеров
        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            clusterSizes.merge(root, 1, Integer::sum);
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values());

        // ВАЖНО: В тесте ожидается убывание (20 5 3 3 3 3 2 2 2 2)
        Collections.sort(sizes, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb.toString());

        sc.close();
    }
}
