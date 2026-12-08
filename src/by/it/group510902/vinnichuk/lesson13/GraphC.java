package by.it.group510902.vinnichuk.lesson13;

import java.util.*;
//ищем компоненты связи-закольцованности
//расположить группы от "истока"(в нее не ведут) к "стоку"(только можно зайти, из нее не ведут)
public class GraphC {
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input=scanner.nextLine();

        //карта куда можно пойти из вершины
        Map<String, Set<String>> adj=new TreeMap<>();
        //откуда приехали
        Map<String, Set<String>> revAdj=new TreeMap<>();
        //список всех вершин
        Set<String> allVertices=new TreeSet<>();

        String[] pairs=input.split(",\\s*");
        for (String pair : pairs){
            String[] edge=pair.split("->");
            if (edge.length==2){
                String u=edge[0].trim();
                String v=edge[1].trim();

                //список соседей для u
                adj.putIfAbsent(u, new TreeSet<>());
                adj.get(u).add(v); //сами соседи

                //из u в v
                revAdj.putIfAbsent(v, new TreeSet<>());
                revAdj.get(v).add(u);

                //в общий список
                allVertices.add(u);
                allVertices.add(v);
            }
        }

        Set<String> visited=new HashSet<>();
        //порядок обхода
        List<String> order=new ArrayList<>();
        //первый проход в глубину
        for (String v: allVertices){
            if (!visited.contains(v)){
                dfs1(v, adj, visited, order);
            }
        }

        //проход по развернутому графу
        visited.clear();
        //хранение групп
        List<List<String>> sccList=new ArrayList<>();
        //идем с конца списка order
        for (int i=order.size() - 1; i>=0; i--){
            //каждую букву
            String v=order.get(i);
            //если нигде не добавлена, создаем новую группу
            if (!visited.contains(v)){
                //список для группы
                List<String> component=new ArrayList<>();
                //сборщик
                dfs2(v, revAdj, visited, component);
                //сортировка букв в самих группках
                Collections.sort(component);
                //добавляем в общий список
                sccList.add(component);
            }
        }

        //сколько стрелок входит снаружи для каждой группы
        Map<Integer, Integer> inDegree=new HashMap<>();
        for (int i=0; i<sccList.size(); i++){
            inDegree.put(i, 0);
        }

        //в каждой группе проходимся по каждой u
        for (int i=0; i<sccList.size(); i++){
            for (String u : sccList.get(i)){
                //в обычной карте смотрим в какие v ведут стрелки из u
                if (adj.containsKey(u)){
                    for (String v: adj.get(u)){
                        //узнаем номер группы j, в которой лежит сосед v
                        int j=findComponentIndex(sccList, v);
                        //стрелка в другой группе, то увеличиваем j++
                        if (i!=j){
                            inDegree.put(j, inDegree.get(j) +1);
                        }
                    }
                }
            }
        }

        //группу, у которой 0 входящих стрелок, записываем в sourceIdx
        //это исток
        int sourceIdx=0;
        for (int i=0; i<sccList.size(); i++){
            if (inDegree.get(i)==0){
                sourceIdx=i;
                break;
            }
        }

        //список посещенных групп и список их правильного порядка(индексы групп)
        Set<Integer> compVisited=new HashSet<>();
        List<Integer> compOrder=new ArrayList<>();
        //обход по группам, начиная с истока
        dfsComponent(sourceIdx, sccList, adj, compVisited, compOrder);
        //переворачиваем список, чтобы было исток->сток
        Collections.reverse(compOrder);

        //выводим
        for (int idx : compOrder){
            StringBuilder sb=new StringBuilder();
            for (String vertex:sccList.get(idx)){
                sb.append(vertex);
            }
        System.out.println(sb.toString());
        }
    }

    private static void dfs1(String v, Map<String, Set<String>> adj, Set<String> visited, List<String> order){
        //галочка прохода для v
        visited.add(v);
        //если есть стрелки в обычной карте
        if (adj.containsKey(v)){
            //посещаем соседей, если не были, то рекурсивно проходимся
            for (String neighbor : adj.get(v)){
                if (!visited.contains(neighbor)){
                    dfs1(neighbor, adj, visited, order);
                }
            }
        }
        //проверили все у v, записываем в order
        //получаем от истоков к тупикам
        order.add(v);
    }

    //работаем с перевернутой картой
    private static void dfs2(String v, Map<String, Set<String>> revAdj, Set<String> visited, List<String> component){
        visited.add(v);
        component.add(v);
        if (revAdj.containsKey(v)){
            //куда из v можно пройти по обратным стрелкам
            for (String neighbor : revAdj.get(v)){
                if (!visited.contains(neighbor)){
                    dfs2(neighbor, revAdj, visited, component);
                    //если сосед еще не посещен, то записываем в группу
                }
            }
        }
    }


    //проходимся по всем группам и возвращаем индекс той, в которой есть vertex
    private static int findComponentIndex(List<List<String>> sccList, String vertex){
        for (int i=0; i<sccList.size(); i++){
            if (sccList.get(i).contains(vertex)){
                return i;
            }
        }
        return -1;
    }

    //перебираем все буквы u в группе i
    //смотри в какие j ведут стрелки
    //когда все проверили записываем в order
    private static void dfsComponent(int i, List<List<String>> sccList, Map<String, Set<String>> adj, Set<Integer> visited, List<Integer> order){
        visited.add(i);
        for (String u : sccList.get(i)){
            if (adj.containsKey(u)){
                for (String v: adj.get(u)){
                    int j=findComponentIndex(sccList, v);
                    if (i != j && !visited.contains(j)){
                        dfsComponent(j, sccList, adj, visited, order);
                    }
                }
            }
        }
        order.add(i);
    }
}
