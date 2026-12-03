package by.it.group510902.tereshkin.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] size;

    static int[] heights;
    static int[] firstStepByHeight;

    static int stepCount = 0;

    // Поиск корня со сжатием путей
    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    // Объединение по размеру
    static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);

        if (rootA == rootB) {
            return;
        }

        if (size[rootA] < size[rootB]) {
            int temp = rootA;
            rootA = rootB;
            rootB = temp;
        }

        parent[rootB] = rootA;
        size[rootA] += size[rootB];
    }

    // Выполнение одного перемещения
    static void moveDisk(int from, int to) {

        heights[from]--;
        heights[to]++;

        int maxHeight = Math.max(
                heights[0],
                Math.max(heights[1], heights[2])
        );

        int currentStep = stepCount++;

        parent[currentStep] = currentStep;
        size[currentStep] = 1;

        // Объединяем шаги с одинаковой максимальной высотой
        if (firstStepByHeight[maxHeight] == -1) {
            firstStepByHeight[maxHeight] = currentStep;
        } else {
            union(currentStep, firstStepByHeight[maxHeight]);
        }
    }

    // Рекурсивное решение Ханойских башен
    static void hanoi(int n, int from, int to, int auxiliary) {

        if (n == 0) {
            return;
        }

        hanoi(n - 1, from, auxiliary, to);

        moveDisk(from, to);

        hanoi(n - 1, auxiliary, to, from);
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int n = scanner.nextInt();

        if (n < 1 || n > 21) {
            return;
        }

        int totalSteps = (1 << n) - 1;

        parent = new int[totalSteps];
        size = new int[totalSteps];

        heights = new int[]{n, 0, 0};

        firstStepByHeight = new int[n + 1];
        Arrays.fill(firstStepByHeight, -1);

        stepCount = 0;

        // Переносим все кольца с A на B через C
        hanoi(n, 0, 1, 2);

        // Подсчитываем размеры компонент
        int[] frequency = new int[totalSteps + 1];

        for (int i = 0; i < totalSteps; i++) {
            if (parent[i] == i) {
                frequency[size[i]]++;
            }
        }

        // Вывод по возрастанию
        StringBuilder result = new StringBuilder();

        for (int i = 1; i <= totalSteps; i++) {

            for (int j = 0; j < frequency[i]; j++) {

                if (result.length() > 0) {
                    result.append(" ");
                }

                result.append(i);
            }
        }

        System.out.println(result);
    }
}