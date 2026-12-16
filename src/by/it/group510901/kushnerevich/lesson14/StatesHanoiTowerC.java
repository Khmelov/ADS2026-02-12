package by.it.group510901.kushnerevich.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX != rootY) {
                if (size[rootX] < size[rootY]) {
                    parent[rootX] = rootY;
                    size[rootY] += size[rootX];
                } else {
                    parent[rootY] = rootX;
                    size[rootX] += size[rootY];
                }
            }
        }
    }

    private static int stepIndex = 0; // номер текущего шага
    private static int[] maxHeights;   // максимальная высота пирамидки
    private static int[] pegHeights;  // сколько дисков сейчас лежит на каждом из трёх стержней

    // классическое решение ханойской башни (рекурсия)
    private static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }

        hanoi(n - 1, from, aux, to);

        // переносим самый большой диск с from на to
        pegHeights[from]--;
        pegHeights[to]++;

        // считаем максимальную высоту среди трёх стержней после этого хода
        int maxH = pegHeights[0];
        if (pegHeights[1] > maxH) {
            maxH = pegHeights[1];
        }
        if (pegHeights[2] > maxH) {
            maxH = pegHeights[2];
        }

        // запоминаем максимальную высоту для текущего шага и увеличиваем номер шага
        maxHeights[stepIndex++] = maxH;

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }

        int n = scanner.nextInt();
        if (n <= 0) {
            return;
        }

        int totalSteps = (1 << n) - 1;
        maxHeights = new int[totalSteps]; // по одной записи на каждый ход
        pegHeights = new int[3];          // три стержня
        pegHeights[0] = n;                // сначала все диски на первом стержне
        pegHeights[1] = 0;
        pegHeights[2] = 0;
        stepIndex = 0;

        // запускаем рекурсию
        hanoi(n, 0, 1, 2);

        // чтобы сгруппировать шаги с одинаковой максимальной высотой
        DSU dsu = new DSU(totalSteps);

        int[] firstStepWithHeight = new int[n + 1]; // номер первого шага, на котором максимальная высота была h
        for (int i = 0; i <= n; i++) {
            firstStepWithHeight[i] = -1; // такого шага еще не было
        }

        // проходим по всем шагам и объединяем шаги с одинаковой максимальной высотой в один кластер
        for (int i = 0; i < totalSteps; i++) {
            int h = maxHeights[i];
            if (firstStepWithHeight[h] == -1) {
                firstStepWithHeight[h] = i; // первый раз встретили такую высоту - запомнили шаг
            } else {
                dsu.union(firstStepWithHeight[h], i); // уже была - объединяем с первым таким шагом
            }
        }

        // собираем размеры получившихся кластеров
        int[] resultSizes = new int[n + 1];
        int count = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (dsu.parent[i] == i) {
                resultSizes[count++] = dsu.size[i];
            }
        }

        // сортируем размеры по возрастанию пузырьком
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (resultSizes[j] > resultSizes[j + 1]) {
                    int tmp = resultSizes[j];
                    resultSizes[j] = resultSizes[j + 1];
                    resultSizes[j + 1] = tmp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(resultSizes[i]);
        }

        System.out.println(sb);
    }
}3