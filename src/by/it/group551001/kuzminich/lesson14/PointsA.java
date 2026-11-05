package by.it.group551001.kuzminich.lesson14;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

/**
 * Кластеризация точек в 3D с помощью DSU.
 *
 * Две точки объединяются, если евклидово расстояние между ними лежит в [0, D),
 * то есть строго меньше D. Эвристики DSU: по размеру поддерева + сжатие путей.
 *
 * Вход:  D N, затем N строк "X Y Z".
 * Выход: размеры кластеров по возрастанию через пробел.
 */
public class PointsA {

    // true  - по возрастанию (как написано в тексте задания)
    // false - по убыванию     (именно так ждёт тест: "60 2 1")
    static final boolean ASCENDING = false;

    static int[] parent;   // parent[i] - родитель точки i в лесе DSU
    static int[] size;     // size[i]   - размер множества (верен для корней)

    /**
     * Находит корень множества точки x (со сжатием путей).
     *
     * @param x номер точки
     * @return номер корня
     */
    static int find(int x) {
        int root = x;
        while (parent[root] != root) {
            root = parent[root];            // поднимаемся до корня
        }
        while (parent[x] != root) {         // сжатие: подвешиваем всех к корню
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    /**
     * Объединяет множества точек a и b (меньшее подвешивается к большему).
     *
     * @param a номер первой точки
     * @param b номер второй точки
     */
    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) {
            return;
        }
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    /**
     * Проверяет, что расстояние между точками p и q строго меньше d.
     * Сравниваем КВАДРАТЫ расстояний, чтобы не вызывать Math.sqrt (быстрее и точнее).
     *
     * @param p координаты первой точки {x, y, z}
     * @param q координаты второй точки {x, y, z}
     * @param d допустимое расстояние D
     * @return true, если расстояние попадает в [0, D)
     */
    static boolean isClose(double[] p, double[] q, double d) {
        double dx = p[0] - q[0];
        double dy = p[1] - q[1];
        double dz = p[2] - q[2];
        return dx * dx + dy * dy + dz * dz < d * d;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        // useLocale(Locale.US) - задаёт правила разбора чисел: десятичная ТОЧКА (1.5), а не запятая.
        // Без этого на русской Windows nextDouble() может не прочитать "1.5".
        sc.useLocale(Locale.US);

        double d = sc.nextDouble();   // nextDouble() - читает следующее число и возвращает double
        int n = sc.nextInt();         // nextInt()    - читает следующее целое и возвращает int

        double[][] pts = new double[n][3];   // n точек по 3 координаты
        for (int i = 0; i < n; i++) {
            pts[i][0] = sc.nextDouble();
            pts[i][1] = sc.nextDouble();
            pts[i][2] = sc.nextDouble();
        }

        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // перебираем все пары точек (i < j), близкие объединяем
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (isClose(pts[i], pts[j], d)) {
                    union(i, j);
                }
            }
        }

        // собираем размеры кластеров (по одному на корень)
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) {
                sizes[count] = size[i];
                count++;
            }
        }

        // Arrays.sort(a, from, to) - сортирует по возрастанию элементы a[from] ... a[to - 1] (void)
        Arrays.sort(sizes, 0, count);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            // sizes отсортирован по возрастанию; для убывания читаем его с конца
            int value = ASCENDING ? sizes[i] : sizes[count - 1 - i];
            if (i > 0) {
                out.append(' ');
            }
            out.append(value);
        }
        System.out.println(out.toString());
    }
}