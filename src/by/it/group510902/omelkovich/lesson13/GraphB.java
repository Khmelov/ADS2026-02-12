package by.it.group510902.omelkovich.lesson13;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, List<String>> edges = new TreeMap<>();
        Map<String, Integer> color = new TreeMap<>();

        for (String part : line.split(",")) {
            String[] ab = part.split("->");
            String from = ab[0].trim();
            String to = ab[1].trim();
            edges.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            edges.computeIfAbsent(to, k -> new ArrayList<>());
            color.put(from, 0);
            color.put(to, 0);
        }

        boolean cycle = false;
        for (String v : edges.keySet()) {
            if (color.get(v) == 0 && hasCycle(v, edges, color)) {
                cycle = true;
                break;
            }
        }
        System.out.println(cycle ? "yes" : "no");
    }

    private static boolean hasCycle(String v, Map<String, List<String>> edges, Map<String, Integer> color) {
        color.put(v, 1);
        for (String next : edges.get(v)) {
            int c = color.get(next);
            if (c == 1) return true;                          // вернулись в вершину текущего пути
            if (c == 0 && hasCycle(next, edges, color)) return true;
        }
        color.put(v, 2);
        return false;
    }
}
