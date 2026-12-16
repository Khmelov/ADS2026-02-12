package by.it.group510902.karcheuski.lesson14;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] size;

    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]); // сжатие пути
        }
        return parent[x];
    }

    static void union(int x, int y) {
        int rx = find(x), ry = find(y);
        if (rx == ry) return;
        // объединение по размеру поддерева
        if (size[rx] < size[ry]) {
            int t = rx; rx = ry; ry = t;
        }
        parent[ry] = rx;
        size[rx] += size[ry];
    }

    static int N;
    static int[] rods; // размеры стержней A, B, C (индексы 0,1,2)
    static int[] stepMax; // max высота для каждого шага (1..2^N-1)
    static int stepCount;

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to);
        // перемещаем диск n с from на to
        rods[from]--;
        rods[to]++;
        stepCount++;
        int mx = Math.max(rods[0], Math.max(rods[1], rods[2]));
        stepMax[stepCount] = mx;
        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        N = sc.nextInt();
        sc.close();

        int totalSteps = (1 << N) - 1; // 2^N - 1

        rods = new int[]{N, 0, 0}; // A=N, B=0, C=0
        stepMax = new int[totalSteps + 1];
        stepCount = 0;

        hanoi(N, 0, 1, 2); // A=0, B=1, C=2

        // DSU на totalSteps шагах (индексы 1..totalSteps)
        parent = new int[totalSteps + 1];
        size = new int[totalSteps + 1];
        for (int i = 1; i <= totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // Объединяем шаги с одинаковым значением max
        // Используем массив "первый шаг с данным max" — но max от 1 до N,
        // поэтому можно хранить последний шаг для каждого max.
        int[] lastStepForMax = new int[N + 1];
        for (int i = 0; i <= N; i++) lastStepForMax[i] = -1;

        for (int i = 1; i <= totalSteps; i++) {
            int m = stepMax[i];
            if (lastStepForMax[m] != -1) {
                union(i, lastStepForMax[m]);
            }
            lastStepForMax[m] = i;
        }

        // Считаем размеры кластеров
        // Кластеры — это корни DSU. Нужно вывести размеры по возрастанию.
        // Собираем размеры корней в массив.
        int[] clusterSizes = new int[totalSteps];
        int clusterCount = 0;
        for (int i = 1; i <= totalSteps; i++) {
            if (find(i) == i) {
                clusterSizes[clusterCount++] = size[i];
            }
        }

        // Сортировка вставками (коллекции запрещены)
        for (int i = 1; i < clusterCount; i++) {
            int key = clusterSizes[i];
            int j = i - 1;
            while (j >= 0 && clusterSizes[j] > key) {
                clusterSizes[j + 1] = clusterSizes[j];
                j--;
            }
            clusterSizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) sb.append(' ');
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb.toString());
    }
}
