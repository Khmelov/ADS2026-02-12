package by.it.group510901.maizervenia58.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        TreeSet<String> vertices = new TreeSet<>();   // все вершины, по алфавиту
        List<String[]> edges = new ArrayList<>();     // все стрелки {откуда, куда}

        for (String edge : line.split(",")) {
            String[] p = edge.split("->");
            String a = p[0].trim();
            String b = p[1].trim();
            vertices.add(a);
            vertices.add(b);
            edges.add(new String[]{a, b});
        }

        // 1) для каждой вершины находим, до каких вершин из неё можно дойти
        Map<String, Set<String>> reach = new HashMap<>();
        for (String v : vertices) {
            Set<String> r = new HashSet<>();
            r.add(v);
            boolean changed = true;
            while (changed) {
                changed = false;
                for (String[] e : edges) {
                    if (r.contains(e[0]) && !r.contains(e[1])) {
                        r.add(e[1]);
                        changed = true;
                    }
                }
            }
            reach.put(v, r);
        }

        // 2) собираем компоненты: u и v вместе, если из u можно дойти до v и из v до u
        List<String> components = new ArrayList<>();
        List<Integer> sizes = new ArrayList<>();      // сколько вершин достижимо из компоненты
        Set<String> used = new HashSet<>();   //уже использованные вершины
        for (String v : vertices) {
            if (used.contains(v)) continue;
            String comp = "";
            for (String u : vertices) {       // по алфавиту, поэтому буквы уже отсортированы
                if (reach.get(v).contains(u) && reach.get(u).contains(v)) {
                    comp += u;
                    used.add(u);
                }
            }
            components.add(comp);
            sizes.add(reach.get(v).size());
        }

        // 3) вывод
        while (!components.isEmpty()) {
            int best = 0;
            for (int i = 0; i < components.size(); i++) {
                if (sizes.get(i) > sizes.get(best)) best = i;
            }
            System.out.println(components.get(best));
            components.remove(best);
            sizes.remove(best);
        }
    }
}
