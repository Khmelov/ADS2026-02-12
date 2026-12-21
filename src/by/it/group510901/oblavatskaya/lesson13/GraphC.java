package by.it.group510901.oblavatskaya.lesson13;

import java.util.*;

public class GraphC {
    private static Map<Character, List<Character>> adj = new TreeMap<>();
    private static Set<Character> vertices = new TreeSet<>();
    private static int time = 0;                                         // счётчик времени входа
    private static Map<Character, Integer> tin = new HashMap<>();         // tin[v] — время входа
    private static Map<Character, Integer> low = new HashMap<>();         // low[v] — минимальное достижимое время
    private static Stack<Character> stack = new Stack<>();                // стек тек комп
    private static Set<Character> inStack = new HashSet<>();              // кто сейчас в стеке
    private static List<List<Character>> sccs = new ArrayList<>();        // найденные компоненты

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
                adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v); // добавляю ребро u-v
            }
        }

        for (char v : vertices) {
            if (!tin.containsKey(v)) {   // если ещё не входили
                dfs(v);
            }
        }
        // переворачиваю, чтобы истоки были первыми
        Collections.reverse(sccs);

        for (List<Character> comp : sccs) {
            Collections.sort(comp);              // сортирую
            StringBuilder sb = new StringBuilder();
            for (char c : comp) sb.append(c);
            System.out.println(sb.toString());
        }
    }

    private static void dfs(char v) {
        tin.put(v, time);       // время входа
        low.put(v, time);       // low изнач = время входа
        time++;
        stack.push(v);          // кладу в стек
        inStack.add(v);

        if (adj.containsKey(v)) { // если есть соседи
            for (char to : adj.get(v)) {
                if (!tin.containsKey(to)) {           // белый — в него
                    dfs(to);
                    low.put(v, Math.min(low.get(v), low.get(to))); // обновляю low
                } else if (inStack.contains(to)) {    // сосед в стеке = обратное ребро
                    low.put(v, Math.min(low.get(v), tin.get(to))); // обновляю low временем входа to
                }
            }
        }

        if (low.get(v).equals(tin.get(v))) {             // если low=tin — корень
            List<Character> comp = new ArrayList<>();
            while (true) {                               // вытаскиваю из стека до v включительно
                char u = stack.pop();                    // верхний элемент
                inStack.remove(u);
                comp.add(u);
                if (u == v) break;
            }
            sccs.add(comp);                              // сохраняю компоненту
        }
    }
}