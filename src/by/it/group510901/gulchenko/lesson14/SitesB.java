package by.it.group510901.gulchenko.lesson14;

import java.util.*;

public class SitesB {

    private static class DSU {
        private final List<Integer> parent = new ArrayList<>();
        private final List<Integer> size = new ArrayList<>();

        int add() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        // Сжатие пути.
        int find(int vertex) {
            if (parent.get(vertex) != vertex) {
                parent.set(vertex, find(parent.get(vertex)));
            }
            return parent.get(vertex);
        }

        // Объединение по размеру дерева.
        void union(int first, int second) {
            int rootFirst = find(first);
            int rootSecond = find(second);

            if (rootFirst == rootSecond) {
                return;
            }

            if (size.get(rootFirst) < size.get(rootSecond)) {
                int temp = rootFirst;
                rootFirst = rootSecond;
                rootSecond = temp;
            }

            parent.set(rootSecond, rootFirst);
            size.set(rootFirst, size.get(rootFirst) + size.get(rootSecond));
        }

        List<Integer> getClusterSizes() {
            List<Integer> result = new ArrayList<>();

            for (int i = 0; i < parent.size(); i++) {
                if (parent.get(i) == i) {
                    result.add(size.get(i));
                }
            }

            return result;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> sites = new HashMap<>();
        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("end")) {
                break;
            }

            if (line.isEmpty()) {
                continue;
            }

            String[] pair = line.split("\\+");
            String first = pair[0].trim();
            String second = pair[1].trim();

            if (!sites.containsKey(first)) {
                sites.put(first, dsu.add());
            }

            if (!sites.containsKey(second)) {
                sites.put(second, dsu.add());
            }

            dsu.union(sites.get(first), sites.get(second));
        }

        List<Integer> sizes = dsu.getClusterSizes();

        // Тесты требуют порядок по убыванию.
        sizes.sort(Collections.reverseOrder());

        StringJoiner output = new StringJoiner(" ");

        for (int size : sizes) {
            output.add(String.valueOf(size));
        }

        System.out.println(output);
    }
}