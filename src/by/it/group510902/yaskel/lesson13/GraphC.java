package by.it.group510902.yaskel.lesson13;

import java.util.*;

public class GraphC {

    private static Map<String, Set<String>> adj = new TreeMap<>();
    private static Map<String, Integer> index = new HashMap<>();
    private static Map<String, Integer> low = new HashMap<>();
    private static Set<String> onStack = new HashSet<>();
    private static Deque<String> stack = new ArrayDeque<>();
    private static List<List<String>> components = new ArrayList<>();
    private static int counter = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

        if (!line.isEmpty()) {
            for (String part : line.split(",")) {
                String[] edge = part.split("->");
                if (edge.length != 2) {
                    System.out.println("Ошибка формата: " + part.trim());
                    return;
                }
                String from = edge[0].trim();
                String to = edge[1].trim();
                adj.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
                adj.computeIfAbsent(to, k -> new TreeSet<>());
            }
        }

        // 1. Компоненты сильной связности (алгоритм Тарьяна)
        for (String v : adj.keySet()) {
            if (!index.containsKey(v)) {
                strongConnect(v);
            }
        }

        // имя компоненты = её вершины по алфавиту, слитно
        int n = components.size();
        String[] names = new String[n];
        Map<String, Integer> compOf = new HashMap<>();
        for (int i = 0; i < n; i++) {
            List<String> comp = components.get(i);
            Collections.sort(comp);
            names[i] = String.join("", comp);
            for (String v : comp) {
                compOf.put(v, i);
            }
        }

        // 2. Конденсация графа
        List<Set<Integer>> compAdj = new ArrayList<>();
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) {
            compAdj.add(new HashSet<>());
        }
        for (Map.Entry<String, Set<String>> e : adj.entrySet()) {
            int a = compOf.get(e.getKey());
            for (String to : e.getValue()) {
                int b = compOf.get(to);
                if (a != b && compAdj.get(a).add(b)) {
                    inDegree[b]++;
                }
            }
        }

        // 3. Топологическая сортировка компонент: исток первый, сток последний
        PriorityQueue<Integer> queue = new PriorityQueue<>(Comparator.comparing(i -> names[i]));
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
            }
        }

        StringBuilder out = new StringBuilder();
        while (!queue.isEmpty()) {
            int c = queue.poll();
            out.append(names[c]).append('\n');
            for (int next : compAdj.get(c)) {
                if (--inDegree[next] == 0) {
                    queue.add(next);
                }
            }
        }

        System.out.print(out);
    }

    private static void strongConnect(String v) {
        index.put(v, counter);
        low.put(v, counter);
        counter++;
        stack.push(v);
        onStack.add(v);

        for (String w : adj.get(v)) {
            if (!index.containsKey(w)) {
                strongConnect(w);
                low.put(v, Math.min(low.get(v), low.get(w)));
            } else if (onStack.contains(w)) {
                low.put(v, Math.min(low.get(v), index.get(w)));
            }
        }

        if (low.get(v).equals(index.get(v))) {
            List<String> comp = new ArrayList<>();
            String w;
            do {
                w = stack.pop();
                onStack.remove(w);
                comp.add(w);
            } while (!w.equals(v));
            components.add(comp);
        }
    }
}