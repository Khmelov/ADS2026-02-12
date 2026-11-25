package by.it.group510901.kushnerevich.lesson13;

import java.util.Scanner;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine(); // читаем строку целиком

        // сначала найдем максимальную вершину, чтобы понять размер массива
        // (предполагаем что номера вершин однозначные, как в примере)
        int maxV = -1;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c >= '0' && c <= '9') {
                int v = c - '0';
                if (v > maxV) maxV = v;
            }
        }
        int n = maxV + 1; // количество вершин

        // строим матрицу смежности
        boolean[][] adj = new boolean[n][n];
        int[] indegree = new int[n]; // входящие степени для алгоритма кана

        // парсим строку
        String[] edges = line.split(",");
        for (String edge : edges) {
            edge = edge.trim();
            if (edge.isEmpty()) continue;

            String[] parts = edge.split("->");
            int u = Integer.parseInt(parts[0].trim());
            int v = Integer.parseInt(parts[1].trim());

            if (!adj[u][v]) { // если ребро уже было, не увеличиваем степень второй раз
                adj[u][v] = true;
                indegree[v]++;
            }
        }

        // алгоритм кана: если удалось обработать все вершины — цикла нет,
        // иначе (где-то застряли) — цикл есть
        boolean[] visited = new boolean[n];
        int processed = 0;

        for (int step = 0; step < n; step++) {
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (!visited[i] && indegree[i] == 0) {
                    best = i;
                    break; // лексикографически минимальная
                }
            }

            if (best == -1) {
                break; // застряли — есть цикл среди необработанных вершин
            }

            visited[best] = true;
            processed++;

            for (int v = 0; v < n; v++) {
                if (adj[best][v]) {
                    indegree[v]--;
                }
            }
        }

        // если обработали все вершины — граф ациклический, иначе цикл есть
        System.out.println(processed == n ? "no" : "yes");
    }
}
