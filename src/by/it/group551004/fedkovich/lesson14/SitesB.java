package by.it.group551004.fedkovich.lesson14;

import java.util.Scanner;

public class SitesB {
    static String[] names;
    static int nameCount;
    static int[] parent;
    static int[] size;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        names = new String[10000];
        nameCount = 0;
        parent = new int[10000];
        size = new int[10000];

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end"))
                break;
            if (line.isEmpty())
                continue;

            String[] parts = line.split("\\+");
            if (parts.length != 2)
                continue;
            String a = parts[0].trim();
            String b = parts[1].trim();

            int ia = findOrAdd(a);
            int ib = findOrAdd(b);
            union(ia, ib);
        }
        sc.close();

        int[] sizes = new int[nameCount];
        int count = 0;
        for (int i = 0; i < nameCount; i++) {
            if (parent[i] == i) {
                sizes[count++] = size[i];
            }
        }

        for (int i = 1; i < count; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0)
                sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb.toString());
    }

    static int findOrAdd(String name) {
        for (int i = 0; i < nameCount; i++) {
            if (names[i].equals(name))
                return i;
        }
        int idx = nameCount++;
        names[idx] = name;
        parent[idx] = idx;
        size[idx] = 1;
        return idx;
    }

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b)
            return;
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}
