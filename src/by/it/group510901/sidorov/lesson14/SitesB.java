package by.it.group510901.sidorov.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SitesB {

    // DSU с двумя эвристиками: объединение по размеру и сжатие путей
    static class DSU {
        private int[] parent = new int[16];
        private int[] size = new int[16];
        private int count = 0;

        // Добавляет новый элемент и возвращает его номер
        int add() {
            if (count == parent.length) {
                parent = Arrays.copyOf(parent, count * 2);
                size = Arrays.copyOf(size, count * 2);
            }
            parent[count] = count;
            size[count] = 1;
            return count++;
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            // Сжатие пути: все узлы цепочки подвешиваем к корню
            while (parent[x] != root) {
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) return;
            if (size[ra] < size[rb]) {
                int t = ra;
                ra = rb;
                rb = t;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
        }

        List<Integer> clusterSizes() {
            List<Integer> result = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                if (find(i) == i) {
                    result.add(size[i]);
                }
            }
            return result;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        DSU dsu = new DSU();
        Map<String, Integer> ids = new HashMap<>();

        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            String[] parts = line.split("\\+");
            if (parts.length < 2) continue;

            int a = ids.computeIfAbsent(parts[0].trim(), k -> dsu.add());
            int b = ids.computeIfAbsent(parts[1].trim(), k -> dsu.add());
            dsu.union(a, b); // Связь сайта с самим собой тоже допустима
        }

        List<Integer> sizes = dsu.clusterSizes();
        sizes.sort((p, q) -> q - p);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}
