package by.it.group510901.kushnerevich.lesson13;

import java.util.*;

public class GraphC {
    private static Map<Character, List<Character>> adj = new TreeMap<>(); // список смежности
    private static Set<Character> vertices = new TreeSet<>();              // все вершины графа
    private static int time = 0;                                           // счётчик времени входа
    private static Map<Character, Integer> tin = new HashMap<>();          // время входа в вершину
    private static Map<Character, Integer> low = new HashMap<>();          // минимальное достижимое время входа
    private static Stack<Character> stack = new Stack<>();                 // стек вершин
    private static Set<Character> inStack = new HashSet<>();               // лежит ли вершина в стеке
    private static List<List<Character>> sccs = new ArrayList<>();         // найденные компоненты

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine();

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length == 2) {
                char u = parts[0].trim().charAt(0);
                char v = parts[1].trim().charAt(0);
                vertices.add(u); vertices.add(v);
                adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            }
        }

        // запускаем поиск из каждой непосещённой вершины
        for (char v : vertices) {
            if (!tin.containsKey(v)) {
                dfs(v);
            }
        }

        // задача требует порядок от истоков к стокам. реверсируем список
        Collections.reverse(sccs);

        for (List<Character> comp : sccs) {
            Collections.sort(comp); // сортируем вершины внутри компоненты
            StringBuilder sb = new StringBuilder();
            for (char c : comp) sb.append(c);
            System.out.println(sb.toString());
        }
    }

    private static void dfs(char v) {
        // при входе в вершину: записываем время входа, инициализируем low тем же временем,
        // кладём в стек и помечаем, что она в стеке
        tin.put(v, time);
        low.put(v, time);
        time++;
        stack.push(v);
        inStack.add(v);

        if (adj.containsKey(v)) {
            for (char to : adj.get(v)) {
                if (!tin.containsKey(to)) {
                    // сосед ещё не посещён — рекурсивно идём в него
                    dfs(to);
                    low.put(v, Math.min(low.get(v), low.get(to)));
                } else if (inStack.contains(to)) {
                    // сосед уже в стеке — это обратное ребро
                    low.put(v, Math.min(low.get(v), tin.get(to)));
                }
                // если сосед посещён, но не в стеке — это ребро в уже обработанную компоненту
            }
        }

        // если low == tin — нельзя дойти до предков
        // вынимаем из стека всё до — это и есть компонента
        if (low.get(v).equals(tin.get(v))) {
            List<Character> comp = new ArrayList<>();
            while (true) {
                char u = stack.pop();
                inStack.remove(u);
                comp.add(u);
                if (u == v) break;
            }
            sccs.add(comp);
        }
    }
}