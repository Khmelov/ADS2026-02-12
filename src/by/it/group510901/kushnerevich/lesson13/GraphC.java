package by.it.group510901.kushnerevich.lesson13;

import java.util.*;

public class GraphC {
    private static Map<Character, List<Character>> adj = new TreeMap<>();
    private static Set<Character> vertices = new TreeSet<>();
    private static int time = 0;
    private static Map<Character, Integer> tin = new HashMap<>();
    private static Map<Character, Integer> low = new HashMap<>();
    private static Stack<Character> stack = new Stack<>();
    private static Set<Character> inStack = new HashSet<>();
    private static List<List<Character>> sccs = new ArrayList<>();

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

        for (char v : vertices) {
            if (!tin.containsKey(v)) {
                dfs(v);
            }
        }

        // Инвертируем список компонент, чтобы истоки были первыми
        Collections.reverse(sccs);

        for (List<Character> comp : sccs) {
            Collections.sort(comp); // Сортируем элементы внутри компоненты
            StringBuilder sb = new StringBuilder();
            for (char c : comp) sb.append(c);
            System.out.println(sb.toString());
        }
    }

    private static void dfs(char v) {
        tin.put(v, time);
        low.put(v, time);
        time++;
        stack.push(v);
        inStack.add(v);

        if (adj.containsKey(v)) {
            for (char to : adj.get(v)) {
                if (!tin.containsKey(to)) {
                    dfs(to);
                    low.put(v, Math.min(low.get(v), low.get(to)));
                } else if (inStack.contains(to)) {
                    low.put(v, Math.min(low.get(v), tin.get(to)));
                }
            }
        }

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