package by.it.group551004.karpovich.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static int[] parent;
    private static int[] size;
    private static int count;
    private static Map<String, Integer> ids;

    public static void main(String[] args) {
        parent = new int[16];
        size = new int[16];
        count = 0;
        ids = new HashMap<>();

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\+");
            union(id(parts[0].trim()), id(parts[1].trim()));
        }

        int[] sizes = new int[count];
        int cnt = 0;
        for (int i = 0; i < count; i++) {
            if (find(i) == i) sizes[cnt++] = size[i];
        }
        sizes = Arrays.copyOf(sizes, cnt);
        Arrays.sort(sizes);

        StringBuilder sb = new StringBuilder();
        for (int i = cnt - 1; i >= 0; i--) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }

    private static int id(String s) {
        Integer v = ids.get(s);
        if (v != null) return v;
        if (count == parent.length) {
            parent = Arrays.copyOf(parent, count * 2);
            size = Arrays.copyOf(size, count * 2);
        }
        parent[count] = count;
        size[count] = 1;
        ids.put(s, count);
        return count++;
    }

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}