package by.it.group551003.dobrolovich.lesson13;

import java.util.*;

public class GraphB {
    static Map<String, Set<String>> g = new TreeMap<>();
    static Map<String, Integer> color = new HashMap<>();

    static boolean dfs(String v) {
        color.put(v, 1);
        for (String u : g.get(v)) {
            int c = color.get(u);
            if (c == 1) {
                return true;
            }
            if (c == 0 && dfs(u)) {
                return true;
            }
        }
        color.put(v, 2);
        return false;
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
            g.get(a).add(b);
        }
        for (String v : g.keySet()) {
            color.put(v, 0);
        }
        boolean cycle = false;
        for (String v : g.keySet()) {
            if (color.get(v) == 0 && dfs(v)) {
                cycle = true;
                break;
            }
        }
        System.out.println(cycle ? "yes" : "no");
    }
}