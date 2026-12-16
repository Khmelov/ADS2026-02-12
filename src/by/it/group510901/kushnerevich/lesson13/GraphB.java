package by.it.group510901.kushnerevich.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine();

        // собираем все пары вершин в список и находим максимальную, чтобы знать размер матрицы смежности заранее
        String[] edges = line.split(",");
        List<int[]> parsed = new ArrayList<>();
        int maxV = -1;

        for (String edge : edges) {
            edge = edge.trim();
            if (edge.isEmpty()) continue;
            String[] parts = edge.split("->"); //разбиваем ребра по стрелке
            int u = Integer.parseInt(parts[0].trim());
            int v = Integer.parseInt(parts[1].trim());
            parsed.add(new int[]{u, v});
            maxV = Math.max(maxV, Math.max(u, v)); // запоминаем самую большую вершину
        }

        int n = maxV + 1; // тк вершины нумеруются с 0
        boolean[][] adj = new boolean[n][n];
        int[] indegree = new int[n]; // входящая степень каждой вершины

        //заполняем матрицу смежности
        for (int[] e : parsed) {
            int u = e[0], v = e[1];
            // защита от дубликатов: если ребро уже было, степень не увеличиваем
            if (!adj[u][v]) {
                adj[u][v] = true;
                indegree[v]++;
            }
        }

        // если удалось обработать все вершины — цикла нет
        boolean[] visited = new boolean[n];
        int processed = 0;

        for (int step = 0; step < n; step++) {
            int best = -1;
            // ищем первую необработанную вершину с нулевой входящей степенью
            for (int i = 0; i < n; i++) {
                if (!visited[i] && indegree[i] == 0) {
                    best = i;
                    break;
                }
            }

            if (best == -1) {
                break; // застряли — среди необработанных вершин есть цикл
            }

            visited[best] = true;
            processed++;

            // убираем вершину best из графа: уменьшаем степени всех её соседей.
            // когда степень соседа станет 0 — все его зависимости выполнены, он попадёт
            // в очередь на следующем шаге.
            for (int v = 0; v < n; v++) {
                if (adj[best][v]) {
                    indegree[v]--;
                }
            }
        }

        // если обработали все вершины — граф ациклический ("no"), иначе цикл есть ("yes").
        System.out.println(processed == n ? "no" : "yes");
    }
}