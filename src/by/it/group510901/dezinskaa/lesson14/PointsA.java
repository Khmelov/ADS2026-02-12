package by.it.group510901.dezinskaa.lesson14;
import java.util.*;
//групп трехмерные точ в кластеры на основе их близости др к др и вывод размеры этих кластеров в порд убыв.
public class PointsA {
    static int[] parent, rank, size; //DSU: родитель, ранг, размер кластера

    static int find(int x) { //находим корень кластера с сжатием путей
        while (parent[x] != x) {
            parent[x] = parent[parent[x]]; //сжатие: переподвеш к деду
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) { //объед два кластера
        a = find(a);
        b = find(b);
        if (a == b) return; //уже в одном кластере
        if (rank[a] < rank[b]) { int t = a; a = b; b = t; }
        parent[b] = a; //меньший подвеш к большему
        size[a] += size[b]; //складываем размеры
        if (rank[a] == rank[b]) rank[a]++; //если ранги равны - увелич
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int D = sc.nextInt(); //макс расстояние
        int N = sc.nextInt(); //колво точек

        int[][] pts = new int[N][3]; //координаты точек
        for (int i = 0; i < N; i++) {
            pts[i][0] = sc.nextInt(); //x
            pts[i][1] = sc.nextInt(); //y
            pts[i][2] = sc.nextInt(); //z
        }

        parent = new int[N]; //иниц DSU
        rank = new int[N];
        size = new int[N];
        for (int i = 0; i < N; i++) { parent[i] = i; size[i] = 1; } //кажд точкам - свой кластер

        long d2 = (long) D * D; //квадрат D, long чтобы не переполнить
        for (int i = 0; i < N; i++) { //проход по всем парам точек
            for (int j = i + 1; j < N; j++) {
                long dx = pts[i][0] - pts[j][0];
                long dy = pts[i][1] - pts[j][1];
                long dz = pts[i][2] - pts[j][2];
                if (dx * dx + dy * dy + dz * dz < d2) { //расст меньше D
                    union(i, j); //объединяем кластеры
                }
            }
        }

        int[] ans = new int[N]; //размеры кластеров
        int cnt = 0;
        for (int i = 0; i < N; i++) {
            if (find(i) == i) ans[cnt++] = size[i]; //i — корень — это кластер
        }
        Arrays.sort(ans, 0, cnt); //сортируем по возраст
        for (int i = 0; i < cnt / 2; i++) { //разворач - убывание
            int t = ans[i];
            ans[i] = ans[cnt - 1 - i];
            ans[cnt - 1 - i] = t;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) { //вывод
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}