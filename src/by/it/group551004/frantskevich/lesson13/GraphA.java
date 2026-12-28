package by.it.group551004.frantskevich.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Топологическая сортировка орграфа (алгоритм Кана).
// Из всех доступных вершин всегда берется лексикографически наименьшая.
public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        // имена вершин -> номера
        Map<String, Integer> ids = new HashMap<>();
        List<String> names = new ArrayList<>();
        List<int[]> edges = new ArrayList<>();

        for (String part : line.split(",")) {
            String[] ends = part.split("->");
            if (ends.length != 2) {
                continue;
            }
            int from = idOf(ends[0].trim(), ids, names);
            int to = idOf(ends[1].trim(), ids, names);
            edges.add(new int[]{from, to});
        }

        int n = names.size();
        // матрица смежности: повторяющиеся ребра (2 -> 3, 2 -> 3) считаются один раз
        boolean[][] edge = new boolean[n][n];
        int[] inDegree = new int[n];
        for (int[] e : edges) {
            if (!edge[e[0]][e[1]]) {
                edge[e[0]][e[1]] = true;
                inDegree[e[1]]++;
            }
        }

        boolean[] used = new boolean[n];
        StringBuilder result = new StringBuilder();
        for (int step = 0; step < n; step++) {
            // ищем доступную вершину с наименьшим именем
            int best = -1;
            for (int v = 0; v < n; v++) {
                if (!used[v] && inDegree[v] == 0
                    && (best == -1 || names.get(v).compareTo(names.get(best)) < 0)) {
                    best = v;
                }
            }
            if (best == -1) {
                break; // остались только вершины внутри циклов
            }
            used[best] = true;
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(names.get(best));
            for (int to = 0; to < n; to++) {
                if (edge[best][to]) {
                    inDegree[to]--;
                }
            }
        }
        System.out.println(result);
    }

    private static int idOf(String name, Map<String, Integer> ids, List<String> names) {
        Integer id = ids.get(name);
        if (id == null) {
            id = names.size();
            ids.put(name, id);
            names.add(name);
        }
        return id;
    }
}
