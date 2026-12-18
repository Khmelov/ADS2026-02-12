package by.it.group510902.vinnichuk.lesson13;

import java.util.Scanner;
import java.util.*;
//дается строка связей в ориентированном графе
//посчитать сколько стрелок входит в каждую вершину
//расставить вершины так, чтобы ни одна стрелка не вела назад, алфавитный порядок
public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine(); //сохранение всей строки в переменную

        //карта связей(вершина-значение)
        Map<String, Set<String>> adjList = new TreeMap<>();
        //кол-во входящих в вершину стрелок
        Map<String, Integer> inDegree = new TreeMap<>();

        //разделение большой строки на кусочки
        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            if (edge.trim().isEmpty()) continue;

            //режем по стрелочке
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length != 2) continue;

            //левая часть, перед стрелкой
            String u = parts[0].trim();
            //правая часть
            String v = parts[1].trim();

            //если вершины новые, то создаем пустые списки для них
            adjList.putIfAbsent(u, new TreeSet<>());
            adjList.putIfAbsent(v, new TreeSet<>());
            //в этих новых вершинах 0 стрелок
            inDegree.putIfAbsent(u, 0);
            inDegree.putIfAbsent(v, 0);

            //добавляем вершину v в список путей вершины u
            if (adjList.get(u).add(v)) {
                //увеличиваем счетчик входящих стрелок v
                inDegree.put(v, inDegree.get(v) + 1);
            }
        }

        //записываются вершины с 0 входящих стрелок
            PriorityQueue<String> queue = new PriorityQueue<>(); //очередь с приоритетом
            for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
                //если 0, то в вершину очереди queue
                if (entry.getValue() == 0) {
                    queue.add(entry.getKey());
                }
            }

            //список ответа
            List<String> result = new ArrayList<>();
            while (!queue.isEmpty()) {
                //забираем самую младшую, удаляем и добавляем в результат
                String currentVertex = queue.poll();
                result.add(currentVertex);

                //вели ли из этой вершины стрелки дальше
                if (adjList.containsKey(currentVertex)) {
                    //да, обходим каждую эту вершину(v)
                    for (String neighbor : adjList.get(currentVertex)) {
                        //у v на одну стрелку меньше, так как удалили u
                        inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                        if (inDegree.get(neighbor) == 0) {
                            //не осталось у v вход стрелок, добавляем в очередь
                            queue.add(neighbor);
                        }
                    }
                }
            }

            System.out.println(String.join(" ", result));
        }
    }

