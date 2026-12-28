package by.it.group510901.oblavatskaya.lesson14;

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

        // find со сжатием пути
        int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);
        }

        // union по размеру
        void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI == rootJ) return;            // уже вместе
            if (size[rootI] < size[rootJ]) {       // меньшее подвешиваем к большему
                int temp = rootI; rootI = rootJ; rootJ = temp;
            }
            parent[rootJ] = rootI;
            size[rootI] += size[rootJ];            // обновляем размер
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> id = new HashMap<>();  // имя сайта - индекс
        List<int[]> edges = new ArrayList<>();      // рёбра как пары индексов
        int nameCount = 0;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;
            String a = parts[0].trim();
            String b = parts[1].trim();

            // получаем/создаём индекс для каждого сайта
            if (!id.containsKey(a)) id.put(a, nameCount++);
            if (!id.containsKey(b)) id.put(b, nameCount++);

            edges.add(new int[]{id.get(a), id.get(b)}); // сохраняем ребро
        }

        DSU dsu = new DSU(nameCount);              // DSU на все сайты
        for (int[] e : edges) {
            dsu.union(e[0], e[1]);                 // объединяем по рёбрам
        }

        // собираем размеры кластеров
        List<Integer> rootSizes = new ArrayList<>();
        for (int i = 0; i < nameCount; i++) {
            if (dsu.find(i) == i) {                // i — корень
                rootSizes.add(dsu.size[i]);
            }
        }

        // по убыванию
        rootSizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rootSizes.size(); i++) {
            sb.append(rootSizes.get(i));
            if (i < rootSizes.size() - 1) sb.append(" ");
        }
        System.out.println(sb.toString());
    }
}