package by.it.group510901.sinyak.lesson13;

import java.util.*;

public class GraphB {

    private static final Map<String, List<String>> Graph = new HashMap<>();
    private static final Map<String, Integer> inDegree = new HashMap<>();
    private static final List<String> order = new ArrayList<>();

    // void MAIN
    public static void main(String[] args) {
        Graph.clear();
        inDegree.clear();
        order.clear();

        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        parse(input);
        boolean hasCycle = findCycle();
        System.out.print(hasCycle ? "yes" : "no");
    }


    // метод для обработки строки и создания графа
    private static void parse(String inp) {
        StringBuilder sb = new StringBuilder();
        String key = null;

        for (int i = 0; i < inp.length(); i++) {
            char ch = inp.charAt(i);

            if (ch == '-' && i + 1 < inp.length() && inp.charAt(i + 1) == '>') {
                key = sb.toString().trim();
                sb.setLength(0);
                i++;
            } else if (ch == ',') {
                addEdge(key, sb.toString().trim());
                sb.setLength(0);
                key = null;
            } else {
                sb.append(ch);
            }
        }

        if (key != null && sb.length() > 0) {
            addEdge(key, sb.toString().trim());
        }
    }

    private static void addEdge(String key, String value) {
        Graph.computeIfAbsent(key, k -> new ArrayList<>()).add(value);

        // Регистрируем обе вершины в карте входящих степеней
        inDegree.putIfAbsent(key, 0);
        inDegree.put(value, inDegree.getOrDefault(value, 0) + 1);
    }


    //Метод для нахождения циклов на основе DAG (алгоритм Кана)
    private static boolean findCycle() {
        Map<String, Integer> localInDegree = new HashMap<>(inDegree);
        Deque<String> queue = new ArrayDeque<String>();
        int counter = 0;

        for (var el : localInDegree.keySet()) {
            int currInDegree = localInDegree.get(el);
            if(currInDegree == 0) {
                queue.add(el);
            }
        }

        while (!queue.isEmpty()) {
            String v = queue.pop();
            counter++;
            for (var neighbour : Graph.getOrDefault(v, Collections.emptyList())) {
                int prevDeg = localInDegree.get(neighbour);
                localInDegree.put(neighbour, prevDeg-1);
                if(prevDeg - 1 == 0) {
                    queue.add(neighbour);
                }
            }
        }

        if (counter < Graph.size()) return true;

        return false;
    }
}


