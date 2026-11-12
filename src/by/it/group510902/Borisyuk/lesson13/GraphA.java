package by.it.group510902.Borisyuk.lesson13;
import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // если входных данных нет, завершаем работу программы
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        // список смежности: хранит каждую вершину и список вершин, в которые из неё ведут стрелки
        Map<String, List<String>> graph = new HashMap<>();
        // карта входящих степеней (сколько рёбер входит в каждую вершину)
        Map<String, Integer> inDegree = new HashMap<>();

        // разбиваем входную строку по запятым на отдельные рёбра
        String[] edges = input.split(",");
        for (String edge : edges) {
            // убираем лишние пробелы по краям и делим ребро по стрелке
            String[] parts = edge.trim().split("->");
            if (parts.length == 2) {
                // извлекаем начальную и конечную вершины без пробелов
                String from = parts[0].trim();
                String to = parts[1].trim();
                // регистрируем обе вершины в графе, если их там ещё нет
                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                // инициализируем счётчик входящих рёбер нулём для новых вершин
                inDegree.putIfAbsent(from, 0);
                inDegree.putIfAbsent(to, 0);

                graph.get(from).add(to);
                // увеличиваем количество входящих рёбер для вершины назначения на 1
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        // очередь с приоритетом автоматически сортирует вершины по алфавиту
        PriorityQueue<String> queue = new PriorityQueue<>();
        // находим все стартовые вершины, в которые не входит ни одно ребро
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }
        // список для сохранения итогового порядка вершин после топологической сортировки
        List<String> result = new ArrayList<>();
        // пока в очереди есть доступные для обработки вершины
        while (!queue.isEmpty()) {
            // достаём наименьшую по алфавиту свободную вершину и добавляем её в результат
            String current = queue.poll();
            result.add(current);
            // проходим по всем соседям, в которые ведут стрелки из текущей вершины
            for (String neighbor : graph.get(current)) {
                // удаляем ребро, уменьшая счётчик входящих рёбер у соседа на 1
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);
                // если у соседа не осталось входящих рёбер, добавляем его в очередь
                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }
        // объединяем отсортированные вершины через пробел и выводим в консоль
        System.out.println(String.join(" ", result));
    }
}
