package by.it.group510902.yaskel.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static class DSU {
        private int[] parent = new int[16];
        private int[] size = new int[16];
        private int count = 0;

        // добавляет новый элемент и возвращает его номер
        int makeSet() {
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
            while (parent[x] != root) { // сокращение пути
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) {
                return;
            }
            if (size[ra] < size[rb]) { // по размеру
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
        }

        int[] clusterSizes() {
            int[] tmp = new int[count];
            int k = 0;
            for (int i = 0; i < count; i++) {
                if (find(i) == i) {
                    tmp[k++] = size[i];
                }
            }
            return Arrays.copyOf(tmp, k);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DSU dsu = new DSU();
        Map<String, Integer> ids = new HashMap<>();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equals("end")) {
                break;
            }
            String[] parts = line.split("\\+");
            if (parts.length < 2) {
                continue;
            }
            String a = parts[0].trim();
            String b = parts[1].trim();
            int ia = ids.computeIfAbsent(a, k -> dsu.makeSet());
            int ib = ids.computeIfAbsent(b, k -> dsu.makeSet());
            dsu.union(ia, ib);
        }

        int[] result = dsu.clusterSizes();
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = result.length - 1; i >= 0; i--) {
            sb.append(result[i]);
            if (i > 0) {
                sb.append(' ');
            }
        }
        System.out.println(sb);
    }
}