package by.it.group510902.Borisyuk.lesson14;
import java.util.*;

public class SitesB {
    static class DSU {
        List<Integer> parent = new ArrayList<>();
        List<Integer> size = new ArrayList<>();

        public int makeSet() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        // сжатие пути поддерева
        public int find(int i) {
            if (parent.get(i) == i) {
                return i;
            }
            int root = find(parent.get(i));
            parent.set(i, root);
            return root;
        }

        // объединение по размеру поддерева
        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);

            if (rootI != rootJ) {
                int sizeI = size.get(rootI);
                int sizeJ = size.get(rootJ);

                if (sizeI < sizeJ) {
                    parent.set(rootI, rootJ);
                    size.set(rootJ, sizeJ + sizeI);
                } else {
                    parent.set(rootJ, rootI);
                    size.set(rootI, sizeI + sizeJ);
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DSU dsu = new DSU();
        // словарь для связи "имя сайта -> его числовой ID в DSU"
        Map<String, Integer> siteToId = new HashMap<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            String[] sites = line.split("\\+");
            String site1 = sites[0];
            String site2 = sites[1];

            // если сайт встретился впервые, создаем для него новое множество в DSU
            int id1 = siteToId.computeIfAbsent(site1, k -> dsu.makeSet());
            int id2 = siteToId.computeIfAbsent(site2, k -> dsu.makeSet());

            // объединяем сайты в один кластер
            dsu.union(id1, id2);
        }

        // собираем размеры всех корневых кластеров
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < dsu.parent.size(); i++) {
            if (dsu.parent.get(i) == i) {
                clusterSizes.add(dsu.size.get(i));
            }
        }

        // сортируем по убыванию
        clusterSizes.sort(Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            System.out.print(clusterSizes.get(i));
            if (i < clusterSizes.size() - 1) {
                System.out.print(" ");
            }
        }
        System.out.println();
    }
}
