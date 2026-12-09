package by.it.group510902.vinnichuk.lesson13;

import java.util.*;

//ищем циклы по карте графа
public class GraphB {
    public static void main(String[] args){
        Scanner scanner=new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input=scanner.nextLine();

        //карта графа, вершины из 1 вершины
        Map<Integer, List<Integer>> adj=new HashMap<>();
        //хранение всех уникальных номеров вершин
        Set<Integer> allNodes=new HashSet<>();

        String[] pairs=input.split(",\\s*");
        //берем каждый кусок со стрелкой
        for (String pair: pairs){
            if (pair.isBlank()) continue;
            //массив, из того, что справа и слева по стрелке
            String[] parts=pair.split("\\s->\\s*");
            //должна делить на 2 части
            if (parts.length==2){
                int u=Integer.parseInt(parts[0].trim()); //левая часть
                int v=Integer.parseInt(parts[1].trim()); //правая часть

                //если впервые u, то создаем новый список для стрелок
                adj.putIfAbsent(u, new ArrayList<>());
                //число v в список соседей
                adj.get(u).add(v);

                //оба числа в общее количество вершин
                allNodes.add(u);
                allNodes.add(v);
            }
        }

        //множество проверенных вершин
        Set<Integer> visited=new HashSet<>();
        //список текущего пути
        Set<Integer> recStack=new HashSet<>();

        //проходимся по каждой вершине из списка
        for (int node : allNodes){
            if (!visited.contains(node)){
                //если не посещали, запускаем метод на проверку цикла
                if (hasCycle(node, adj, visited, recStack)){
                    System.out.println("yes");
                    return;
                }
            }
        }
        System.out.println("no");
    }

    private static boolean hasCycle(int node, Map<Integer, List<Integer>> adj, Set<Integer> visited, Set<Integer> recStack){
        //текущая вершина
        visited.add(node);
        //добавляем ее в текущий путь
        recStack.add(node);

        //достаем всех ее соседей
        List<Integer> neighbors=adj.get(node);
        if (neighbors !=null){
            for (int neighbor : neighbors){
                if (recStack.contains(neighbor)){
                    //если мы 2 раз нашли одного и того же соседа именно в recStack, то получаем цикл
                    return true;
                }
                //если раньше не изучали соседа
                if (!visited.contains(neighbor)){
                    //запускаем для него тот же hasCycle
                    if (hasCycle(neighbor, adj, visited, recStack)){
                        return true;
                    }
                }
            }
        }

        //не нашли, то удаляем из текущего пути
        recStack.remove(node);
        //не нашли
        return false;
    }
}
