package by.it.group551003.dobrolovich.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine();
        Map<String, Set<String>> g = new TreeMap<>();
        Map<String, Integer> in = new TreeMap<>();
        for (String e : line.split(",")) {
            String[] p = e.split("->");
            String a = p[0].trim();
            String b = p[1].trim();
            g.putIfAbsent(a, new TreeSet<>());
            g.putIfAbsent(b, new TreeSet<>());
            in.putIfAbsent(a, 0);
            in.putIfAbsent(b, 0);
            if (g.get(a).add(b)) {
                in.merge(b, 1, Integer::sum);
            }
        }
        PriorityQueue<String> q = new PriorityQueue<>();
        for (Map.Entry<String, Integer> en : in.entrySet()) {
            if (en.getValue() == 0) {
                q.add(en.getKey());
            }
        }
        List<String> res = new ArrayList<>();
        while (!q.isEmpty()) {
            String v = q.poll();
            res.add(v);
            for (String u : g.get(v)) {
                in.put(u, in.get(u) - 1);
                if (in.get(u) == 0) {
                    q.add(u);
                }
            }
        }
        System.out.println(String.join(" ", res));
    }
}