package by.it.group551001.romanov.lesson13;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Задание C: вершины компонент сильной связности (СКС) орграфа.
 * Вход:  "C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G"
 * Выход: каждая компонента на отдельной строке, от истока к стоку:
 * C / ABDHI / E / FGK
 */
public class GraphC {

    private final Map<String, Set<String>> graph = new TreeMap<>();
    private final Map<String, Integer> ids = new HashMap<>();
    private final Map<String, Integer> low = new HashMap<>();
    private final Deque<String> stack = new ArrayDeque<>();
    private final Set<String> onStack = new HashSet<>();
    private final List<List<String>> components = new ArrayList<>();
    private int counter = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        System.out.print(new GraphC().solve(input));
    }

    /**
     * Находит СКС алгоритмом Тарьяна, затем топологически сортирует
     * конденсацию (граф компонент) алгоритмом Кана.
     * @return компоненты по строкам, каждая строка заканчивается '\n'
     */
    public String solve(String input) {
        // 1. разбор входа
        for (String edge : input.split(",")) {
            String[] ends = edge.split("->");
            if (ends.length != 2) continue;
            String from = ends[0].trim();
            String to = ends[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;
            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());   // вершина-сток тоже должна быть в графе
        }

        // 2. Тарьян
        for (String v : graph.keySet()) {
            if (!ids.containsKey(v)) {
                strongConnect(v);
            }
        }

        // 3. сортируем компоненты по их наименьшей вершине (для детерминированности)
        Collections.sort(components, (a, b) -> a.get(0).compareTo(b.get(0)));

        int n = components.size();
        Map<String, Integer> compOf = new HashMap<>();
        for (int i = 0; i < n; i++) {
            for (String v : components.get(i)) {
                compOf.put(v, i);
            }
        }

        // 4. конденсация: рёбра между разными компонентами
        List<Set<Integer>> compNext = new ArrayList<>();
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) compNext.add(new HashSet<>());

        for (Map.Entry<String, Set<String>> e : graph.entrySet()) {
            int a = compOf.get(e.getKey());
            for (String to : e.getValue()) {
                int b = compOf.get(to);
                if (a != b && compNext.get(a).add(b)) {
                    inDegree[b]++;
                }
            }
        }

        // 5. топологическая сортировка конденсации (Кан)
        PriorityQueue<Integer> ready = new PriorityQueue<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) ready.add(i);
        }

        StringBuilder out = new StringBuilder();
        while (!ready.isEmpty()) {
            int c = ready.poll();
            for (String v : components.get(c)) {
                out.append(v);
            }
            out.append('\n');
            for (int d : compNext.get(c)) {
                if (--inDegree[d] == 0) ready.add(d);
            }
        }
        return out.toString();
    }

    /**
     * Алгоритм Тарьяна: один DFS, стек вершин и low-значения.
     * Когда low[v] == ids[v], v — корень компоненты, и со стека снимается вся компонента.
     */
    private void strongConnect(String v) {
        ids.put(v, counter);
        low.put(v, counter);
        counter++;
        stack.push(v);
        onStack.add(v);

        for (String u : graph.get(v)) {
            if (!ids.containsKey(u)) {
                strongConnect(u);
                low.put(v, Math.min(low.get(v), low.get(u)));
            } else if (onStack.contains(u)) {
                low.put(v, Math.min(low.get(v), ids.get(u)));
            }
        }

        if (low.get(v).intValue() == ids.get(v).intValue()) {
            List<String> comp = new ArrayList<>();
            String w;
            do {
                w = stack.pop();
                onStack.remove(w);
                comp.add(w);
            } while (!w.equals(v));
            Collections.sort(comp);
            components.add(comp);
        }
    }
}
