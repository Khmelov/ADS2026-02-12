package by.it.group551001.biarezina.lesson13;

//Создайте класс GraphC в методе main которого считывается строка структуры орграфа вида:
//C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G
//
//Затем в консоль выводятся вершины компонент сильной связности
//каждый компонент с новой строки, первый - исток, последний - сток,
//пробелов и табуляции в выводе нигде нет, пример для введенного выше графа:
//C
//ABDHI
//E
//FGK
//
//P.S. При равнозначности вершин в компоненте порядок их вывода
// - лексикографический (т.е. по алфавиту)

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, List<String>> revAdj = new HashMap<>();
        Set<String> allNodes = new TreeSet<>(); // TreeSet автоматически сортирует вершины лексикографически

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

        // Шаг 1: Алгоритм Косарайю — первый обход в глубину для получения порядка завершения
        List<String> finishOrder = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        // Чтобы порядок был детерминированным при равных условиях, обходим узлы по алфавиту
        List<String> sortedNodes = new ArrayList<>(allNodes);
        for (String node : sortedNodes) {
            if (!visited.contains(node)) {
                dfs1(node, adj, visited, finishOrder);
            }
        }

        Collections.reverse(finishOrder);

        // Шаг 2: Второй обход по транспонированному графу для нахождения SCC
        visited.clear();
        List<Set<String>> sccList = new ArrayList<>();

        for (String node : finishOrder) {
            if (!visited.contains(node)) {
                TreeSet<String> component = new TreeSet<>(); // для лексикографической сортировки внутри компоненты
                dfs2(node, revAdj, visited, component);
                sccList.add(component);
            }
        }

        // Шаг 3: Строим граф компонент (конденсат) и находим топологический порядок SCC
        Map<Integer, Set<Integer>> sccAdj = new HashMap<>();
        Map<Integer, Integer> sccInDegree = new HashMap<>();

        for (int i = 0; i < sccList.size(); i++) {
            sccAdj.put(i, new HashSet<>());
            sccInDegree.put(i, 0);
        }

        // Маппинг: вершина -> индекс компоненты
        Map<String, Integer> nodeToScc = new HashMap<>();
        for (int i = 0; i < sccList.size(); i++) {
            for (String node : sccList.get(i)) {
                nodeToScc.put(node, i);
            }
        }

        // Заполняем ребра между компонентами
        for (String u : adj.keySet()) {
            int sccU = nodeToScc.get(u);
            for (String v : adj.get(u)) {
                int sccV = nodeToScc.get(v);
                if (sccU != sccV) {
                    if (sccAdj.get(sccU).add(sccV)) {
                        sccInDegree.put(sccV, sccInDegree.get(sccV) + 1);
                    }
                }
            }
        }

        // Топологическая сортировка компонент (от истока к стоку)
        // Используем PriorityQueue для детерминированного выбора, если степени входа одинаковы
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < sccList.size(); i++) {
            if (sccInDegree.get(i) == 0) {
                queue.add(i);
            }
        }

        List<Integer> sortedSccIndices = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            sortedSccIndices.add(u);

            for (int v : sccAdj.get(u)) {
                sccInDegree.put(v, sccInDegree.get(v) - 1);
                if (sccInDegree.get(v) == 0) {
                    queue.add(v);
                }
            }
        }

        // Шаг 4: Вывод результатов (без пробелов, каждая компонента на новой строке)
        for (int idx : sortedSccIndices) {
            StringBuilder sb = new StringBuilder();
            for (String node : sccList.get(idx)) {
                sb.append(node);
            }
            System.out.println(sb.toString());
        }
    }

    private static void dfs1(String u, Map<String, List<String>> adj, Set<String> visited, List<String> finishOrder) {
        visited.add(u);
        if (adj.containsKey(u)) {
            List<String> neighbors = new ArrayList<>(adj.get(u));
            Collections.sort(neighbors); // для стабильности порядка
            for (String v : neighbors) {
                if (!visited.contains(v)) {
                    dfs1(v, adj, visited, finishOrder);
                }
            }
        }
        finishOrder.add(u);
    }

    private static void dfs2(String u, Map<String, List<String>> revAdj, Set<String> visited, Set<String> component) {
        visited.add(u);
        component.add(u);
        if (revAdj.containsKey(u)) {
            List<String> neighbors = new ArrayList<>(revAdj.get(u));
            Collections.sort(neighbors);
            for (String v : neighbors) {
                if (!visited.contains(v)) {
                    dfs2(v, revAdj, visited, component);
                }
            }
        }
    }
}