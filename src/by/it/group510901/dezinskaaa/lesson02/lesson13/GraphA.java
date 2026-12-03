package by.it.group510901.dezinskaaa.lesson02.lesson13;

import java.util.*;
//топологичч сорт ориент граф, выстр верш в поряд чтоб все стрелк шли ->

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) return;
        String line = sc.nextLine().trim(); //счит вс строк и обрез проб по край

        Set<String> vertices = new TreeSet<>(); //множ все верш, сорт по алф
        Map<String, List<String>> graph = new HashMap<>(); //список смежн: from -> [to...]
        Map<String, Integer> indegree = new HashMap<>(); //вход степень: сколь стрелок входит

        String[] edges = line.split(","); //разбив по запятой на рёбра
        for (String edge : edges) {
            String[] parts = edge.split("->"); //ребро "A->B"
            if (parts.length != 2) continue; //кривое ребро  пропуск
            String from = parts[0].trim();
            String to = parts[1].trim();

            vertices.add(from); //добав вершины в общ спис
            vertices.add(to);

            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to); //from -> to созд пуст спис
            graph.putIfAbsent(to, new ArrayList<>()); //to может быть без исходящ

            indegree.putIfAbsent(from, 0); //from вход степень не меняется
            indegree.put(to, indegree.getOrDefault(to, 0) + 1); //to тож появ в пуст спис
        }

        // очередь с приоритетом для лексикографич порядка
        PriorityQueue<String> pq = new PriorityQueue<>();
        for (String v : vertices) {
            if (indegree.getOrDefault(v, 0) == 0) { //верш без вход реб — готова
                pq.add(v);
            }
        }

        List<String> result = new ArrayList<>(); //сюда копим порядок
        while (!pq.isEmpty()) {
            String v = pq.poll(); //берем лекс наим готовую верш
            result.add(v);
            for (String next : graph.get(v)) { //уменьш вход степень у соседей
                indegree.put(next, indegree.get(next) - 1);
                if (indegree.get(next) == 0) { //сосед стал готов  в очередь
                    pq.add(next);
                }
            }
        }

        System.out.println(String.join(" ", result)); //вывод через пробел
    }
}