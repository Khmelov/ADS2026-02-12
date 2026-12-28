package by.it.group510901.filimonova.lesson01.lesson14;

import java.util.Scanner;

//система непересекающихся множеств (дсу) - хранит пабор эл-тов по группам
// группы не пересекаются, хранятся как дерево
// дано расстояние точек, две точки близкие, расстоояние строго меньше
// попадают в один кластер
public class PointsA {

    // parent[i] - "родитель" точки i в дереве DSU. Если parent[i] == i, то i - корень (представитель кластера)
    static int[] parent;
    // size[i] - сколько точек в дереве с корнем i (имеет смысл только для корней)
    static int[] size;

    // поиск корня  множества, в котором лежит точка x
    static int find(int x) {
        // идём вверх по родителям, пока не дойдём до корня
        while (parent[x] != x) {
            x = parent[x];
        }
        return x;
    }

    // Объединение двух множеств по размеру поддерева (меньшее к большему)
    static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return;
        }
        // меньшее дерево подвешиваем к большему, чтобы деревья оставались низкими
        if (size[rootA] < size[rootB]) {
            parent[rootA] = rootB;
            size[rootB] += size[rootA];
        } else {
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int d = scanner.nextInt(); // допустимое расстояние D (не включительно)
        int n = scanner.nextInt(); // количество точек N

        int[] x = new int[n];
        int[] y = new int[n];
        int[] z = new int[n];
        for (int i = 0; i < n; i++) {
            x[i] = scanner.nextInt();
            y[i] = scanner.nextInt();
            z[i] = scanner.nextInt();
        }

        // в начале каждая точка - отдельный кластер из одной точки
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // перебираем все пары точек (i, j), i < j
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int dx = x[i] - x[j];
                int dy = y[i] - y[j];
                int dz = z[i] - z[j];
                double distance = Math.hypot(Math.hypot(dx, dy), dz);
                if (distance < d) { // строго меньше: D не включается, [0, D)
                    union(i, j);
                }
            }
        }

        // собираем размеры кластеров: у каждого корня берём size
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) {
                sizes[count] = size[i];
                count++;
            }
        }

        // сортировка вставками по убыванию
        for (int i = 1; i < count; i++) {
            int current = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < current) {
                sizes[j + 1] = sizes[j]; // сдвигаем меньшие элементы вправо
                j--;
            }
            sizes[j + 1] = current;
        }

        // вывод размеров через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}
