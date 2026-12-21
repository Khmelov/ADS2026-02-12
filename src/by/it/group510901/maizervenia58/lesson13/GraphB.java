package by.it.group510901.maizervenia58.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        TreeSet<String> vertices = new TreeSet<>();   // все вершины
        List<String[]> edges = new ArrayList<>();     // все стрелки {откуда, куда}

        for (String edge : line.split(",")) {
            String[] p = edge.split("->");
            String a = p[0].trim();
            String b = p[1].trim();
            vertices.add(a);
            vertices.add(b);
            edges.add(new String[]{a, b});
        }

        while (!vertices.isEmpty()) {
            // ищем вершину, в которую не входит ни одна стрелка
            String found = null;
            for (String v : vertices) {
                boolean free = true;
                for (String[] e : edges) {
                    if (e[1].equals(v) && vertices.contains(e[0])) {
                        free = false;
                    }
                }
                if (free) {
                    found = v;
                    break;
                }
            }

            // не нашли: в каждую оставшуюся вершину что-то входит, значит есть цикл
            if (found == null) {
                System.out.println("yes");
                return;
            }
            vertices.remove(found);
        }

        System.out.println("no");
    }
}
