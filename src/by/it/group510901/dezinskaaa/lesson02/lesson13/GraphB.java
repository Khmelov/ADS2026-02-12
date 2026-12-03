package by.it.group510901.dezinskaaa.lesson02.lesson13;

import java.util.*;

//провер ест ли в ориент графе замкн круг

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) return; //пустой ввод — выходим
        String line = sc.nextLine().trim(); //читаем строку вида "A->B, B->C"

        // Граф: вершина -> список исходящих
        Map<String, List<String>> graph = new HashMap<>(); //список смежности: from -> [to...]
        Set<String> vertices = new HashSet<>(); //все вершины

        // Парсим строку
        if (!line.isEmpty()) {
            String[] edges = line.split(","); //разбиваем по запятой на рёбра
            for (String edge : edges) {
                String[] parts = edge.split("->"); //ребро "A->B"
                if (parts.length != 2) continue; //кривое ребро — пропуск

                String from = parts[0].trim();
                String to = parts[1].trim();

                vertices.add(from); //добав вершины в множ
                vertices.add(to);

                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to); //from -> to
                graph.putIfAbsent(to, new ArrayList<>()); //чтобы не было null
            }
        }

        // Множества для отслеживания посещенных вершин при DFS
        Set<String> visited = new HashSet<>(); //верш, которые уже обошли
        Set<String> recStack = new HashSet<>(); //текущий путь рекурсии

        boolean hasCycle = false;
        for (String v : vertices) { //провер кажд верш (граф может быть несвязным)
            if (hasCycle(v, graph, visited, recStack)) {
                hasCycle = true;
                break; //нашли цикл — дальше не идем
            }
        }

        if (hasCycle) { //есть цикл — yes
            System.out.println("yes");
        } else { //нет — no
            System.out.println("no");
        }
    }

    // Вспомогательный метод для поиска в глубину (DFS)
    private static boolean hasCycle(String v, Map<String, List<String>> graph,
                                    Set<String> visited, Set<String> recStack) {
        if (recStack.contains(v)) {
            return true; //верш уже в текущ пути -> вернулись к ней -> цикл
        }
        if (visited.contains(v)) {
            return false; //уже проверяли эту ветку, цикла нет
        }

        visited.add(v); //помечаем посещ
        recStack.add(v); //добав в текущ путь

        List<String> neighbors = graph.get(v);
        if (neighbors != null) {
            for (String next : neighbors) { //идем по всем соседям
                if (hasCycle(next, graph, visited, recStack)) {
                    return true; //цикл нашелся глубже — пробрас
                }
            }
        }

        recStack.remove(v); //убираем из стека при возврате
        return false;
    }
}