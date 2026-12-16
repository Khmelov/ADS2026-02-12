package by.it.group510901.kachur.lesson01.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        private int[] parent;
        private int[] size;
        private int capacity;
        private int count;

        DSU(int initialCapacity) {
            capacity = initialCapacity;
            parent = new int[capacity];
            size = new int[capacity];
            count = 0;
        }

        int add() {
            if (count == capacity) {
                capacity *= 2;
                parent = Arrays.copyOf(parent, capacity);
                size = Arrays.copyOf(size, capacity);
            }
            parent[count] = count;
            size[count] = 1;
            return count++;
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);   // сжатие путей
            }
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;
            if (size[a] < size[b]) {           // эвристика по размеру
                int t = a; a = b; b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    private static int getId(String name, Map<String, Integer> id, DSU dsu) {
        Integer existing = id.get(name);
        if (existing != null) return existing;
        int newId = dsu.add();
        id.put(name, newId);
        return newId;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Map<String, Integer> id = new HashMap<>();
        DSU dsu = new DSU(16);

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            int plus = line.indexOf('+');
            if (plus == -1) continue;

            String left  = line.substring(0, plus);
            String right = line.substring(plus + 1);

            int a = getId(left, id, dsu);
            int b = getId(right, id, dsu);
            dsu.union(a, b);
        }
        sc.close();

        Set<Integer> roots = new HashSet<>();
        for (int i = 0; i < dsu.count; i++) {
            roots.add(dsu.find(i));
        }

        List<Integer> sizes = new ArrayList<>();
        for (int r : roots) {
            sizes.add(dsu.size[r]);
        }

        sizes.sort((a, b) -> b - a);

        StringBuilder sb = new StringBuilder();
        for (int s : sizes) sb.append(s).append(' ');
        System.out.println(sb.toString().trim());
    }
}