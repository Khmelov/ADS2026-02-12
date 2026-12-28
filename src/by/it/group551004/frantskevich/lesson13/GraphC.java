package by.it.group551004.frantskevich.lesson13;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Компоненты сильной связности: алгоритм Тарьяна.
// Затем компоненты упорядочиваются топологически (исток первым, сток последним).
public class GraphC {

    private static List<String> names = new ArrayList<>();
    private static List<List<Integer>> next = new ArrayList<>();

    // состояние алгоритма Тарьяна
    private static int[] order;      // номер вершины при входе в обход
    private static int[] low;        // наименьший номер, достижимый из поддерева
    private static boolean[] onStack;
    private static int[] stack;
    private static int stackSize = 0;
    private static int counter = 0;
    private static int[] component;  // номер компоненты для каждой вершины
    private static int componentCount = 0;

    public static void main(String[] args) {
        // тест вызывает main много раз подряд, поэтому состояние сбрасывается
        names = new ArrayList<>();
        next = new ArrayList<>();
        stackSize = 0;
        counter = 0;
        componentCount = 0;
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

        int n = names.size();
        order = new int[n];
        low = new int[n];
        onStack = new boolean[n];
        stack = new int[n];
        component = new int[n];
        Arrays.fill(order, -1);
        for (int v = 0; v < n; v++) {
            if (order[v] == -1) {
                dfs(v);
            }
        }

        // вершины каждой компоненты в алфавитном порядке
        String[] text = new String[componentCount];
        for (int c = 0; c < componentCount; c++) {
            List<String> members = new ArrayList<>();
            for (int v = 0; v < n; v++) {
                if (component[v] == c) {
                    members.add(names.get(v));
                }
            }
            members.sort(null);
            StringBuilder sb = new StringBuilder();
            for (String member : members) {
                sb.append(member);
            }
            text[c] = sb.toString();
        }

        // граф компонент: ребро между разными компонентами (без повторов)
        boolean[][] edge = new boolean[componentCount][componentCount];
        int[] inDegree = new int[componentCount];
        for (int v = 0; v < n; v++) {
            for (int to : next.get(v)) {
                int a = component[v];
                int b = component[to];
                if (a != b && !edge[a][b]) {
                    edge[a][b] = true;
                    inDegree[b]++;
                }
            }
        }

        // топологический порядок компонент; при равенстве - по алфавиту
        boolean[] used = new boolean[componentCount];
        StringBuilder result = new StringBuilder();
        for (int step = 0; step < componentCount; step++) {
            int best = -1;
            for (int c = 0; c < componentCount; c++) {
                if (!used[c] && inDegree[c] == 0
                    && (best == -1 || text[c].compareTo(text[best]) < 0)) {
                    best = c;
                }
            }
            used[best] = true;
            if (step > 0) {
                result.append('\n');
            }
            result.append(text[best]);
            for (int c = 0; c < componentCount; c++) {
                if (edge[best][c]) {
                    inDegree[c]--;
                }
            }
        }
        System.out.println(result);
    }

    private static void dfs(int v) {
        order[v] = low[v] = counter++;
        stack[stackSize++] = v;
        onStack[v] = true;
        for (int to : next.get(v)) {
            if (order[to] == -1) {
                dfs(to);
                low[v] = Math.min(low[v], low[to]);
            } else if (onStack[to]) {
                low[v] = Math.min(low[v], order[to]);
            }
        }
        if (low[v] == order[v]) {
            // v - корень компоненты: снимаем со стека все вершины до v
            int w;
            do {
                w = stack[--stackSize];
                onStack[w] = false;
                component[w] = componentCount;
            } while (w != v);
            componentCount++;
        }
    }

    private static int idOf(String name, Map<String, Integer> ids) {
        Integer id = ids.get(name);
        if (id == null) {
            id = names.size();
            ids.put(name, id);
            names.add(name);
            next.add(new ArrayList<>());
        }
        return id;
    }
}
