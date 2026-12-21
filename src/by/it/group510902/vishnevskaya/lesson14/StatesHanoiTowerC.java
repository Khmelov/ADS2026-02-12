package by.it.group510902.vishnevskaya.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {

    // 1. Структура данных DSU (система непересекающихся множеств) на примитивных массивах (без коллекций)
    static class DSU {
        int[] parent; // хранит индекс родительского шага
        int[] size;   // хранит размер поддерева (группы шагов), если элемент является корнем

        // Изначально каждый шаг решения находится в своей отдельной группе размером 1
        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Поиск корня группы с эвристикой "сжатие путей" (укорачиваем путь, перепрыгивая через родителя)
        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        // Объединение двух групп с эвристикой по размеру:
        // всегда прикрепляем меньшее поддерево к большему, чтобы дерево оставалось плоским
        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) return;
            if (size[ra] < size[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
        }
    }

    // 2. Состояние трёх стержней (0 — A, 1 — B, 2 — C) и их текущих высот
    static int[][] towers;
    static int[] heights;

    // Перекладывает верхнее кольцо со стержня 'from' на стержень 'to' и обновляет их высоты
    static void move(int from, int to) {
        int disk = towers[from][heights[from] - 1];
        heights[from]--;
        towers[to][heights[to]] = disk;
        heights[to]++;
    }

    // 3. Рекурсивный алгоритм решения Ханойских башен:
    // Переносит n колец с 'from' на 'to' через вспомогательный 'aux'.
    // После каждого хода записывает в массив stepKeys максимальную из трёх текущих высот пирамид.
    static int solve(int n, int from, int to, int aux, int stepIndex, int[] stepKeys) {
        if (n == 0) return stepIndex;

        // Переносим верхние n-1 колец на вспомогательный стержень
        stepIndex = solve(n - 1, from, aux, to, stepIndex, stepKeys);

        // Переносим самое большое кольцо на целевой стержень и фиксируем максимальную высоту на этом шаге
        move(from, to);
        stepKeys[stepIndex] = Math.max(heights[0], Math.max(heights[1], heights[2]));
        stepIndex++;

        // Переносим n-1 колец со вспомогательного стержня на целевой
        stepIndex = solve(n - 1, aux, to, from, stepIndex, stepKeys);

        return stepIndex;
    }

    public static void main(String[] args) {
        // 4. Считывание высоты пирамиды N и вычисление общего числа ходов (2^N - 1)
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt();
        scanner.close();

        if (N <= 0) {
            System.out.println();
            return;
        }

        long stepsLong = (1L << N) - 1;
        if (stepsLong > Integer.MAX_VALUE - 8) {
            System.out.println("N слишком велико");
            return;
        }
        int steps = (int) stepsLong;

        // 5. Инициализация стержней: надеваем все N колец на первый стержень A (индекс 0) от большего к меньшему
        towers = new int[3][N];
        heights = new int[3];
        for (int i = 0; i < N; i++) {
            towers[0][i] = N - i;
        }
        heights[0] = N;
        heights[1] = 0;
        heights[2] = 0;

        // Запуск рекурсии: заполняем массив stepKeys максимальными высотами для каждого из (2^N - 1) шагов
        int[] stepKeys = new int[steps];
        solve(N, 0, 1, 2, 0, stepKeys);

        // 6. Группировка шагов с одинаковой максимальной высотой с помощью DSU:
        // В массиве firstStepOfKey запоминаем индекс первого шага с каждой конкретной высотой,
        // а все последующие шаги с такой же высотой объединяем с ним через dsu.union()
        DSU dsu = new DSU(steps);

        int[] firstStepOfKey = new int[N + 2];
        for (int k = 0; k <= N + 1; k++) firstStepOfKey[k] = -1;

        for (int i = 0; i < steps; i++) {
            int key = stepKeys[i];
            if (firstStepOfKey[key] == -1) {
                firstStepOfKey[key] = i;
            } else {
                dsu.union(i, firstStepOfKey[key]);
            }
        }

        // 7. Сбор размеров полученных поддеревьев:
        // Находим уникальные корни в DSU и выписываем их размеры в отдельный массив rootSizes
        int[] rootSizes = new int[steps];
        int countRoots = 0;

        boolean[] isRoot = new boolean[steps];
        for (int i = 0; i < steps; i++) {
            isRoot[dsu.find(i)] = true;
        }
        for (int i = 0; i < steps; i++) {
            if (isRoot[i]) {
                rootSizes[countRoots++] = dsu.size[i];
            }
        }

        // 8. Ручная сортировка вставками по возрастанию (так как Arrays.sort/Collections запрещены условием)
        for (int i = 1; i < countRoots; i++) {
            int key = rootSizes[i];
            int j = i - 1;
            while (j >= 0 && rootSizes[j] > key) {
                rootSizes[j + 1] = rootSizes[j];
                j--;
            }
            rootSizes[j + 1] = key;
        }

        // 9. Формирование итоговой строки и вывод размеров групп через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < countRoots; i++) {
            if (i > 0) sb.append(' ');
            sb.append(rootSizes[i]);
        }
        System.out.println(sb);
    }
}