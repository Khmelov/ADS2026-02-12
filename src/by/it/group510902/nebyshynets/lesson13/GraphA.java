package by.it.group510902.nebyshynets.lesson13;

import java.util.*;

public class GraphA {

    static Map<String, Set<String>> parseGraph(String line){
        Map<String, Set<String>> graph = new TreeMap<>();
        for(String edge : line.split(",")){
            String[] parts = edge.split("->");
            if (parts.length != 2){
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());
        }
        return graph;
    }

    static List<String> topologicalSort(Map<String, Set<String>> graph){
        Map<String, Integer> inDegree = new HashMap<>();
        for (String v : graph.keySet()){
            inDegree.put(v, 0);
        }
        for(Set<String> targets : graph.values()){
            for (String to : targets){
                inDegree.put(to, inDegree.get(to)+1);
            }
        }

        PriorityQueue<String> ready = new PriorityQueue<>();
        for (String v : graph.keySet()){
            if(inDegree.get(v) == 0){
                ready.add(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!ready.isEmpty()){
            String v = ready.poll();
            result.add(v);
            for (String to : graph.get(v)){
                int d = inDegree.get(to) - 1;
                inDegree.put(to, d);
                if (d == 0){
                    ready.add(to);
                }
            }
        }
        return result;
    }


    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        Map<String, Set<String>> graph = parseGraph(line);
        List<String> order = topologicalSort(graph);
        System.out.println(String.join(" ", order));
    }
}
