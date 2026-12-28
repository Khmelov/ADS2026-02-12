
package by.it.group510902.kozak.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DSU {
        int[] parent;
        int[] size;
        int[] representative;
        int count;

        DSU(int n) {
            parent = new int[n + 1];
            size = new int[n + 1];
            representative = new int[n + 1];

            count = 0;
        }

        // Добавление нового шага в DSU
        void addStep(int height) {
            count++;

            parent[count] = count;
            size[count] = 1;

            // Если уже есть шаг с такой высотой,
            // объединяем их
            if (representative[height] != 0) {
                union(count, representative[height]);
            } else {
                representative[height] = count;
            }
        }

        // Поиск корня со сжатием путей
        int find(int v) {
            if (parent[v] != v) {
                parent[v] = find(parent[v]);
            }

            return parent[v];
        }

        // Объединение по размеру
        void union(int a, int b) {
            a = find(a);
            b = find(b);

            if (a == b) {
                return;
            }

            if (size[a] < size[b]) {
                int temp = a;
                a = b;
                b = temp;
            }

            parent[b] = a;
            size[a] += size[b];
        }

        // Получение размеров всех полученных множеств
        int[] getClusterSizes() {
            int[] result = new int[count];
            int resultCount = 0;

            for (int i = 1; i <= count; i++) {
                if (parent[i] == i) {
                    result[resultCount] = size[i];
                    resultCount++;
                }
            }

            return Arrays.copyOf(result, resultCount);
        }
    }

    // Рекурсивное решение Ханойских башен
    static void hanoi(
            int n,
            int from,
            int to,
            int auxiliary,
            int[] heights,
            DSU dsu
    ) {
        if (n == 0) {
            return;
        }

        // Переносим n-1 дисков на вспомогательный стержень
        hanoi(n - 1, from, auxiliary, to, heights, dsu);

        // Перемещаем самый большой диск
        heights[from]--;
        heights[to]++;

        // Находим наибольшую высоту стержней
        int maxHeight = Math.max(
                heights[0],
                Math.max(heights[1], heights[2])
        );

        // Добавляем текущий шаг в DSU
        dsu.addStep(maxHeight);

        // Переносим n-1 дисков на целевой стержень
        hanoi(n - 1, auxiliary, to, from, heights, dsu);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int n = scanner.nextInt();

        // Общее количество ходов: 2^n - 1
        int totalMoves = (1 << n) - 1;

        DSU dsu = new DSU(totalMoves);

        // Высота каждого стержня
        int[] heights = new int[3];

        // В начале все диски находятся на стержне A
        heights[0] = n;

        // Переносим диски с A на B, используя C
        hanoi(n, 0, 1, 2, heights, dsu);

        // Получаем размеры кластеров
        int[] result = dsu.getClusterSizes();

        // Сортируем по возрастанию
        Arrays.sort(result);

        // Выводим результат
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < result.length; i++) {
            if (i > 0) {
                output.append(" ");
            }

            output.append(result[i]);
        }

        System.out.println(output);

        scanner.close();
    }
}
