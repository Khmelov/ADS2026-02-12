package by.it.group510901.sidorov.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        Map<String, List<String>> adj = new HashMap<>(); // Список смежности исходного графа
        Map<String, List<String>> revAdj = new HashMap<>(); // Список смежности транспонированного графа
        TreeSet<String> allNodes = new TreeSet<>(); // Все уникальные вершины

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            allNodes.add(u);
            allNodes.add(v);

            adj.putIfAbsent(u, new ArrayList<>());
            adj.get(u).add(v);

            revAdj.putIfAbsent(v, new ArrayList<>());
            revAdj.get(v).add(u);
        }

        // Гарантируем, что у всех вершин есть списки
        for (String node : allNodes) {
            adj.putIfAbsent(node, new ArrayList<>());
            revAdj.putIfAbsent(node, new ArrayList<>());
        }

        // Шаг 1: Первый обход DFS для получения порядка завершения
        Set<String> visited = new HashSet<>();
        List<String> finishOrder = new ArrayList<>();
        for (String node : allNodes) {
            if (!visited.contains(node)) {
                dfs1(node, adj, visited, finishOrder);
            }
        }

        // Шаг 2: Второй обход DFS по транспонированному графу для поиска КСС
        visited.clear();
        List<List<String>> sccList = new ArrayList<>();
        for (int i = finishOrder.size() - 1; i >= 0; i--) {
            String node = finishOrder.get(i);
            if (!visited.contains(node)) {
                List<String> component = new ArrayList<>();
                dfs2(node, revAdj, visited, component);
                // Сортировка вершин внутри компоненты лексикографически
                Collections.sort(component);
                sccList.add(component);
            }
        }

        // Шаг 3: Построение графа конденсации
        Map<String, Integer> nodeToScc = new HashMap<>();
        for (int i = 0; i < sccList.size(); i++) {
            for (String node : sccList.get(i)) {
                nodeToScc.put(node, i);
            }
        }

        int numScc = sccList.size();
        Set<Integer>[] condAdj = new HashSet[numScc];
        for (int i = 0; i < numScc; i++) {
            condAdj[i] = new HashSet<>();
        }
        int[] inDegree = new int[numScc];

        for (String u : allNodes) {
            int sccU = nodeToScc.get(u);
            for (String v : adj.get(u)) {
                int sccV = nodeToScc.get(v);
                if (sccU != sccV) {
                    if (condAdj[sccU].add(sccV)) {
                        inDegree[sccV]++;
                    }
                }
            }
        }

        // Шаг 4: Топологическая сортировка компонент (от истока к стоку)
        // TreeSet сортирует компоненты по их первой (минимальной) вершине для предсказуемости
        TreeSet<Integer> zeroIn = new TreeSet<>(Comparator.comparing(i -> sccList.get(i).get(0)));
        for (int i = 0; i < numScc; i++) {
            if (inDegree[i] == 0) {
                zeroIn.add(i);
            }
        }

        List<Integer> sortedSccOrder = new ArrayList<>();
        while (!zeroIn.isEmpty()) {
            int u = zeroIn.pollFirst();
            sortedSccOrder.add(u);
            for (int v : condAdj[u]) {
                inDegree[v]--;
                if (inDegree[v] == 0) {
                    zeroIn.add(v);
                }
            }
        }

        // Шаг 5: Вывод результата (без пробелов, каждая компонента слитно на новой строке)
        for (int sccIdx : sortedSccOrder) {
            StringBuilder sb = new StringBuilder();
            for (String node : sccList.get(sccIdx)) {
                sb.append(node);
            }
            System.out.println(sb.toString());
        }
    }

    private static void dfs1(String u, Map<String, List<String>> adj, Set<String> visited, List<String> finishOrder) {
        visited.add(u);
        for (String v : adj.get(u)) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, finishOrder);
            }
        }
        finishOrder.add(u);
    }

    private static void dfs2(String u, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(u);
        component.add(u);
        for (String v : revAdj.get(u)) {
            if (!visited.contains(v)) {
                dfs2(v, revAdj, visited, component);
            }
        }
    }
}
