package by.it.group510901.parkhomenko.lesson14;

import java.util.Arrays;
import java.util.Scanner;

// Задание C. Группировка ходов Ханойской башни по максимальной высоте.
public class StatesHanoiTowerC {
    // Число колец на каждом стержне.
    private final int[] heights;
    // Первый ход для каждой максимальной высоты.
    private final int[] firstStepByHeight;
    // Группы ходов с одинаковой максимальной высотой.
    private final DisjointSets states;

    // Размещаем все кольца на первом стержне и создаём пустые группы ходов.
    private StatesHanoiTowerC(int rings) {
        heights = new int[]{rings, 0, 0};
        firstStepByHeight = new int[rings + 1];
        Arrays.fill(firstStepByHeight, -1);
        //Создаём объект DSU в конструкторе
        states = new DisjointSets((1 << Math.min(rings, 21)) - 1);
    }

    // Рекурсивно переносим кольца с исходного стержня на целевой.
    private void move(int rings, int source, int target, int spare) {
        // 1. Проверяем условие выхода из рекурсии.
        if (rings == 0) {
            return;
        }
        // Переносим верхние кольца на вспомогательный стержень.
        move(rings - 1, source, spare, target);
        // Перемещаем самое большое из оставшихся колец на целевой стержень. в методе move
        heights[source]--;
        heights[target]++;
        // Определяем высоту самой высокой башни после хода.
        int height = Math.max(heights[0], Math.max(heights[1], heights[2]));
        // 5. Создаём элемент DSU для текущего хода. add
        int step = states.add();
        // 6. Проверяем, встречалась ли такая высота ранее
        int first = firstStepByHeight[height];

        if (first == -1) {
            firstStepByHeight[height] = step;
        } else {
            // Объединяем текущий ход с первым ходом той же высоты. union
            states.union(first, step);
        }
        // Переносим верхние кольца на целевой стержень.
        move(rings - 1, spare, target, source);
    }

    // Решаем задачу и выводим размеры групп по возрастанию.
    public static void main(String[] args) {
        int rings = new Scanner(System.in).nextInt();
        // создаем башнии
        StatesHanoiTowerC tower = new StatesHanoiTowerC(rings);
        // Запускаем рекурсивный алгоритм
        tower.move(rings, 0, 1, 2);
        System.out.println(tower.states.formatSizes(true));
    }
}
