package by.it.group551003.dobrolovich.lesson13;

import java.util.*;

public class GraphC {
    static Map<String, Set<String>> g = new TreeMap<>();
    static Map<String, Set<String>> rg = new TreeMap<>();
    static Set<String> visited = new HashSet<>();
    static List<String> order = new ArrayList<>();

    static void dfs1(String v) {
        visited.add(v);
        for (String u : g.get(v)) {
            if (!visited.contains(u)) {
                dfs1(u);
            }
        }
        order.add(v);
    }

    static void dfs2(String v, Set<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String u : rg.get(v)) {
            if (!visited.contains(u)) {
                dfs2(u, comp);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine();
        for (String e : line.split(",")) {
            String[] p = e.split("->");
            String a = p[0].trim();
            String b = p[1].trim();
            g.putIfAbsent(a, new TreeSet<>());
            g.putIfAbsent(b, new TreeSet<>());
            rg.putIfAbsent(a, new TreeSet<>());
            rg.putIfAbsent(b, new TreeSet<>());
            g.get(a).add(b);
            rg.get(b).add(a);
        }
        for (String v : g.keySet()) {
            if (!visited.contains(v)) {
                dfs1(v);
            }
        }
        visited.clear();
        StringBuilder sb = new StringBuilder();
        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (!visited.contains(v)) {
                Set<String> comp = new TreeSet<>();
                dfs2(v, comp);
                for (String s : comp) {
                    sb.append(s);
                }
                sb.append("\n");
            }
        }
        System.out.print(sb);
    }
}