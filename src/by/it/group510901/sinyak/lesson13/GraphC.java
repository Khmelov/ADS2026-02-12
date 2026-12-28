package by.it.group510901.sinyak.lesson13;

import java.util.*;

public class GraphC {

    private static final Map<String, List<String>> Graph = new HashMap<>();
    private static Map<String, List<String>> GraphR = new HashMap<>();

    private static final Map<String, Integer> inDegree = new HashMap<>();
    private static Map<String, Integer> inDegreeR = new HashMap<>();

    private static List<String> visited = new ArrayList<String>();
    private static List<String> order = new ArrayList<String>();
    private static List<List<String>> components = new ArrayList<>();

    private static List<String> currentComponent = null;

    // void MAIN
    public static void main(String[] args) {

        Graph.clear();
        GraphR.clear();
        inDegree.clear();
        inDegreeR.clear();
        visited.clear();
        order.clear();
        components.clear();

        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        parse(input);

        findSCC();

        for (List<String> comp : components) {
            System.out.println(String.join("", comp));
        }
    }


    // метод для нахождения КСС
    private static void findSCC() {
        inverse(); //перезапись инвертированного графа в GraphR
        for (var v : GraphR.keySet()) {
            if (!visited.contains(v)) {
                DFS(v);
            }
        }
        order = order.reversed();
        visited.clear();

        for(var el : order) {

            if (!visited.contains(el)) {
                currentComponent = new ArrayList<>();
                colorComponents(el, components.size() - 1);

                Collections.sort(currentComponent);
                components.add(currentComponent);
            }
        }

        Collections.reverse(components); //так как мы запускаем DFS
        // на инвертированном графе, то нужно инвертировать и порядок компонент
    }


    // Метод для окраски компонент сильной связности
    private static void colorComponents(String v, int color) {

        visited.add(v);
        currentComponent.add(v);

        for(var el : Graph.getOrDefault(v, Collections.emptyList())) {
            if(!visited.contains(el)) {
                colorComponents(el, color);
            }
        }
    }


    //DFS
    private static void DFS(String v) {
        visited.add(v);

        for(var el : GraphR.getOrDefault(v, Collections.emptyList())) {
            if(!visited.contains(el)) {
                DFS(el);
            }
        }
        order.add(v);
    }


    // Инверсия графа
    private static void inverse() {
        GraphR.clear();
        inDegreeR.clear();

        for (Map.Entry<String, List<String>> entry : Graph.entrySet()) {
            String key = entry.getKey();

            GraphR.putIfAbsent(key, new ArrayList<>());
            inDegreeR.putIfAbsent(key, 0);

            for (String val : entry.getValue()) {
                addEdgeToInversed(val, key);
            }
        }
    }





    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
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

    private static void addEdgeToInversed(String key, String value) {
        GraphR.computeIfAbsent(key, k -> new ArrayList<>()).add(value);

        inDegreeR.putIfAbsent(key, 0);
        inDegreeR.put(value, inDegree.getOrDefault(value, 0) + 1);
    }
}
