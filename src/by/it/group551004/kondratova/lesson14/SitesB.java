package by.it.group551004.kondratova.lesson14;

import java.util.Scanner;

public class SitesB {

    static int[] parent, sz;
    static String[] names;
    static int size;

    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    static void union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return;
        if (sz[ra] < sz[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        sz[ra] += sz[rb];
    }

    static int getId(String s) {
        for (int i = 0; i < size; i++) {
            if (names[i].equals(s)) return i;
        }
        if (size == names.length) {
            int newCap = names.length * 2;
            String[] nn = new String[newCap];
            int[] np = new int[newCap];
            int[] ns = new int[newCap];
            for (int i = 0; i < size; i++) {
                nn[i] = names[i];
                np[i] = parent[i];
                ns[i] = sz[i];
            }
            names = nn;
            parent = np;
            sz = ns;
        }
        names[size] = s;
        parent[size] = size;
        sz[size] = 1;
        return size++;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Начальная ёмкость
        int cap = 1024;
        names = new String[cap];
        parent = new int[cap];
        sz = new int[cap];
        size = 0;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;
            int ia = getId(parts[0].trim());
            int ib = getId(parts[1].trim());
            if (ia != ib) union(ia, ib);
        }
        sc.close();

        int[] sizes = new int[size];
        int cnt = 0;
        for (int i = 0; i < size; i++) {
            if (find(i) == i) sizes[cnt++] = sz[i];
        }
        // сортировка по УБЫВАНИЮ (пример: 5 3 2 2 2 2 и 20 5 3 3 ...)
        for (int i = 1; i < cnt; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < key) { sizes[j + 1] = sizes[j]; j--; }
            sizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}