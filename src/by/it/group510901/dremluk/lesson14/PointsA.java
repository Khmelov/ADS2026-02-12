package by.it.group510901.dremluk.lesson14;
import java.util.*;
public class PointsA {

    static class DSU {
        private final int[] parent;
        private final int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n]; // создаём массив размеров размера n
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        public int find(int x) {
            if (parent[x] != x) { // если x не корень
                // Сжатие путей: сразу подвешиваем x к корню группы.
                parent[x] = find(parent[x]); // рекурсивно находим корень и сразу подвешиваем x к нему
            }
            return parent[x];
        }

        public void union(int a, int b) {
            int ra = find(a);
            int rb = find(b); // находим корень группы b
            if (ra == rb) return;

            if (size[ra] < size[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }

            parent[rb] = ra; // корень меньшей группы становится потомком корня большей
            size[ra] += size[rb]; // обновляем размер новой объединённой группы
        }

        public int getSize(int x) {
            return size[find(x)]; // находим корень x и возвращаем размер этой группы
        }
    }

    static class Point {
        final long x, y, z;

        Point(long x, long y, long z) {
            this.x = x;
            this.y = y;
            this.z = z; // сохраняем координату z в поле объекта
        }

        long distSq(Point other) { // метод считает квадрат расстояния от текущей точки до other
            long dx = x - other.x; // разность координат по x
            long dy = y - other.y;
            long dz = z - other.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLong()) {
            return;
        }

        long D = scanner.nextLong(); // порог расстояния
        int N = scanner.nextInt();   // количество точек

        Point[] points = new Point[N]; // создаём массив точек длины N
        for (int i = 0; i < N; i++) {
            long x = scanner.nextLong();
            long y = scanner.nextLong();
            long z = scanner.nextLong(); // читаем координату z очередной точки
            points[i] = new Point(x, y, z); // создаём объект Point и кладём его в массив
        }

        long Dsq = D * D;   // сравниваем квадраты расстояний, чтобы не извлекать корень
        DSU dsu = new DSU(N);
        for (int i = 0; i < N; i++) { // внешний цикл по точкам
            for (int j = i + 1; j < N; j++) { // внутренний цикл только по последующим точкам, чтобы не дублировать пары
                if (points[i].distSq(points[j]) < Dsq) { // если квадрат расстояния строго меньше D²
                    dsu.union(i, j); // объединяем группы
                }
            }
        }

        // Считаем количество точек в каждой группе по её корню.
        Map<Integer, Integer> clusterSizes = new HashMap<>(); // карта: корень группы -> количество точек в ней
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i); // находим корень группы, к которой относится точка i
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1); // увеличиваем счётчик для этого корня на 1
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values()); // копируем все размеры групп в список

        sizes.sort(Collections.reverseOrder()); // сортируем размеры по убыванию

        // Собираем ответ через пробел в одной строке.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) { // цикл по всем размерам
            if (i > 0) sb.append(' '); // перед каждым размером, кроме первого, добавляем пробел
            sb.append(sizes.get(i)); // добавляем очередной размер группы
        }
        System.out.println(sb);
        scanner.close(); // закрываем сканер
    }
}