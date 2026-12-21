package by.it.group551004.frantskevich.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Поиск цикла в орграфе: поиск в глубину с тремя цветами вершин.
// 0 - еще не посещена, 1 - в стеке текущего обхода, 2 - полностью обработана.
// Ребро в вершину цвета 1 означает возврат "назад", то есть цикл.
public class GraphB {

    private static List<List<Integer>> next = new ArrayList<>();
    private static int[] color;

    public static void main(String[] args) {
        // тест вызывает main много раз подряд, поэтому состояние сбрасывается
        next = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, Integer> ids = new HashMap<>();
        for (String part : line.split(",")) {
            String[] ends = part.split("->");
            if (ends.length != 2) {
                continue;
            }
            int from = idOf(ends[0].trim(), ids);
            int to = idOf(ends[1].trim(), ids);
            next.get(from).add(to);
        }

        color = new int[next.size()];
        boolean cycle = false;
        for (int v = 0; v < next.size() && !cycle; v++) {
            if (color[v] == 0) {
                cycle = hasCycle(v);
            }
        }
        System.out.println(cycle ? "yes" : "no");
    }

    private static boolean hasCycle(int v) {
        color[v] = 1;
        for (int to : next.get(v)) {
            if (color[to] == 1) {
                return true; // петля a -> a тоже попадает сюда
            }
            if (color[to] == 0 && hasCycle(to)) {
                return true;
            }
        }
        color[v] = 2;
        return false;
    }

    private static int idOf(String name, Map<String, Integer> ids) {
        Integer id = ids.get(name);
        if (id == null) {
            id = next.size();
            ids.put(name, id);
            next.add(new ArrayList<>());
        }
        return id;
    }
}
