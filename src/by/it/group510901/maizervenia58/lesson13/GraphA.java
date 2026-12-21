package by.it.group510901.maizervenia58.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        TreeSet<String> vertices = new TreeSet<>();   // все вершины, сразу по алфавиту
        List<String[]> edges = new ArrayList<>();     // все стрелки {откуда, куда}

        for (String edge : line.split(",")) {
            String[] p = edge.split("->");
            String a = p[0].trim();
            String b = p[1].trim();
            vertices.add(a);
            vertices.add(b);
            edges.add(new String[]{a, b});
        }

        String result = "";
        while (!vertices.isEmpty()) {
            // ищем первую по алфавиту вершину, в которую не входит ни одна стрелка
            for (String v : vertices) {
                boolean free = true;
                for (String[] e : edges) {
                    if (e[1].equals(v) && vertices.contains(e[0])) {
                        free = false;
                    }
                }
                if (free) {
                    result += v + " ";
                    vertices.remove(v);
                    break;
                }
            }
        }

        System.out.println(result.trim());
    }
}
