package by.it.group510902.kovalenko.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    //уровень а, суть задания разбить трехмерные точки на кластеры по допустимому расстоянию строго меньше д
    //с помощью системы непересекающихся множеств, отличие от уровней б и ц в использовании только 1 эвристики по размеру
    //поддерева без сокращения пути

    //массив родителей хранит предка элемента, массив размеров хранит размер поддерева в корне
    private static int[] parent;
    private static int[] size;

    //ищем корень кластера подъемом по родителям без сокращения пути, корень служит номером кластера
    private static int find(int x) {
        while (parent[x] != x) {
            x = parent[x];
        }
        return x;
    }

    //эвристика по размеру, меньшее дерево подвешиваем к большему, поэтому высота дерева не превышает логарифм числа точек
    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        int[][] p = new int[n][3];
        for (int i = 0; i < n; i++) {
            p[i][0] = scanner.nextInt();
            p[i][1] = scanner.nextInt();
            p[i][2] = scanner.nextInt();
        }

        //изначально каждая точка образует отдельный кластер размером 1
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        //проверяем все пары точек и объединяем их, если евклидово расстояние строго меньше порога
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = p[i][0] - p[j][0];
                double dy = p[i][1] - p[j][1];
                double dz = p[i][2] - p[j][2];
                if (Math.sqrt(dx * dx + dy * dy + dz * dz) < d) {
                    union(i, j);
                }
            }
        }

        //актуальные размеры кластеров хранятся только в корнях, у которых родитель равен самому себе
        int[] res = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) {
                res[count++] = size[i];
            }
        }

        //сортируем размеры и выводим по убыванию, так как именно такой порядок ожидает тест
        Arrays.sort(res, 0, count);
        StringBuilder sb = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) {
            sb.append(res[i]).append(" ");
        }
        System.out.println(sb.toString().trim());
    }
}