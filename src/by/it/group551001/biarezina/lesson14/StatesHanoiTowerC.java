package by.it.group551001.biarezina.lesson14;

//Создайте класс StatesHanoiTowerC с методом main.
//
//Самостоятельно или с помощью интернета, или с помощью ботов типа ChatGPT
//найдите и реализуйте решение задачи "Ханойские башни":
//
//Даны три стержня A B C, на один из которых нанизаны N колец,
//причём кольца отличаются размером и лежат меньшее на большем.
//Задача состоит в том, чтобы перенести пирамиду из N колец за
//наименьшее число ходов на другой стержень.
//За один раз разрешается переносить только одно кольцо,
//причём нельзя класть большее кольцо на меньшее.
//
//В методе main вводится высота N стартовой пирамиды А.
//Переместить кольца нужно на пустую пирамиду B.
//В задаче есть еще одна пустая пирамида С.
//
//Сгруппируйте с помощью DSU в поддеревья все те шаги решения задачи
//у которых одинаковая наибольшая высота пирамид A B C.
//Стартовое состояние учитывать не нужно.
//
//Выведите на консоль размеры получившихся поддеревьев в порядке возрастания.
//Коллекциями пользоваться нельзя!
//Эвристики DSU:
//1. по размеру поддерева
//2. по сокращению пути поддерева
//
//=====================================================================
//Пример1:
//Ввод:
//10
//
//Вывод:
//1 4 38 64 252 324 340
//
//Шаги решения не приведены (их много).
//
//=====================================================================
//Пример2:
//Ввод:
//5
//
//Вывод:
//1 4 8 18
//
//Шаги решения:
//
//Стартовое состояние (не учитывается)
//A: [5, 4, 3, 2, 1]
//B: []
//C: []
//Перемещаем диск 1 со стержня A на стержень B
//A: [5, 4, 3, 2]
//B: [1]
//C: []
//Перемещаем диск 2 со стержня A на стержень C
//A: [5, 4, 3]
//B: [1]
//C: [2]
//Перемещаем диск 1 со стержня B на стержень C
//A: [5, 4, 3]
//B: []
//C: [2, 1]
//Перемещаем диск 3 со стержня A на стержень B
//A: [5, 4]
//B: [3]
//C: [2, 1]
//Перемещаем диск 1 со стержня C на стержень A
//A: [5, 4, 1]
//B: [3]
//C: [2]
//Перемещаем диск 2 со стержня C на стержень B
//A: [5, 4, 1]
//B: [3, 2]
//C: []
//Перемещаем диск 1 со стержня A на стержень B
//A: [5, 4]
//B: [3, 2, 1]
//C: []
//Перемещаем диск 4 со стержня A на стержень C
//A: [5]
//B: [3, 2, 1]
//C: [4]
//Перемещаем диск 1 со стержня B на стержень C
//A: [5]
//B: [3, 2]
//C: [4, 1]
//Перемещаем диск 2 со стержня B на стержень A
//A: [5, 2]
//B: [3]
//C: [4, 1]
//Перемещаем диск 1 со стержня C на стержень A
//A: [5, 2, 1]
//B: [3]
//C: [4]
//Перемещаем диск 3 со стержня B на стержень C
//A: [5, 2, 1]
//B: []
//C: [4, 3]
//Перемещаем диск 1 со стержня A на стержень B
//A: [5, 2]
//B: [1]
//C: [4, 3]
//Перемещаем диск 2 со стержня A на стержень C
//A: [5]
//B: [1]
//C: [4, 3, 2]
//Перемещаем диск 1 со стержня B на стержень C
//A: [5]
//B: []
//C: [4, 3, 2, 1]
//Перемещаем диск 5 со стержня A на стержень B
//A: []
//B: [5]
//C: [4, 3, 2, 1]
//Перемещаем диск 1 со стержня C на стержень A
//A: [1]
//B: [5]
//C: [4, 3, 2]
//Перемещаем диск 2 со стержня C на стержень B
//A: [1]
//B: [5, 2]
//C: [4, 3]
//Перемещаем диск 1 со стержня A на стержень B
//A: []
//B: [5, 2, 1]
//C: [4, 3]
//Перемещаем диск 3 со стержня C на стержень A
//A: [3]
//B: [5, 2, 1]
//C: [4]
//Перемещаем диск 1 со стержня B на стержень C
//A: [3]
//B: [5, 2]
//C: [4, 1]
//Перемещаем диск 2 со стержня B на стержень A
//A: [3, 2]
//B: [5]
//C: [4, 1]
//Перемещаем диск 1 со стержня C на стержень A
//A: [3, 2, 1]
//B: [5]
//C: [4]
//Перемещаем диск 4 со стержня C на стержень B
//A: [3, 2, 1]
//B: [5, 4]
//C: []
//Перемещаем диск 1 со стержня A на стержень B
//A: [3, 2]
//B: [5, 4, 1]
//C: []
//Перемещаем диск 2 со стержня A на стержень C
//A: [3]
//B: [5, 4, 1]
//C: [2]
//Перемещаем диск 1 со стержня B на стержень C
//A: [3]
//B: [5, 4]
//C: [2, 1]
//Перемещаем диск 3 со стержня A на стержень B
//A: []
//B: [5, 4, 3]
//C: [2, 1]
//Перемещаем диск 1 со стержня C на стержень A
//A: [1]
//B: [5, 4, 3]
//C: [2]
//Перемещаем диск 2 со стержня C на стержень B
//A: [1]
//B: [5, 4, 3, 2]
//C: []
//Перемещаем диск 1 со стержня A на стержень B
//A: []
//B: [5, 4, 3, 2, 1]
//C: []

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] sz;

    // DSU: поиск с эвристикой сокращения пути (path compression)
    public static int find(int i) {
        int root = i;
        while (root != parent[root]) {
            root = parent[root];
        }
        int curr = i;
        while (curr != root) {
            int nxt = parent[curr];
            parent[curr] = root;
            curr = nxt;
        }
        return root;
    }

    // DSU: объединение с эвристикой по размеру поддерева (union by size)
    public static void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if (rootI != rootJ) {
            if (sz[rootI] < sz[rootJ]) {
                parent[rootI] = rootJ;
                sz[rootJ] += sz[rootI];
            } else {
                parent[rootJ] = rootI;
                sz[rootI] += sz[rootJ];
            }
        }
    }

    static int stepCount = 0;
    static int topA, topB, topC;
    static int[] firstOccurrence;

    // Рекурсивная генерация шагов Ханойских башен
    public static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to);

        // Перенос диска с стержня 'from' на 'to'
        if (from == 0) topA--;
        else if (from == 1) topB--;
        else topC--;

        if (to == 0) topA++;
        else if (to == 1) topB++;
        else topC++;

        // Находим наибольшую высоту среди стержней A, B, C
        int maxH = Math.max(topA, Math.max(topB, topC));

        // Группируем шаги с одинаковой наибольшей высотой через DSU
        if (firstOccurrence[maxH] == -1) {
            firstOccurrence[maxH] = stepCount;
        } else {
            union(firstOccurrence[maxH], stepCount);
        }
        stepCount++;

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null) return;
        int N = Integer.parseInt(line.trim());

        int totalSteps = (1 << N) - 1; // 2^N - 1 шагов
        parent = new int[totalSteps];
        sz = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            sz[i] = 1;
        }

        // Стартовое состояние: все N дисков на стержне A, B и C пусты
        topA = N;
        topB = 0;
        topC = 0;

        firstOccurrence = new int[N + 1];
        Arrays.fill(firstOccurrence, -1);

        stepCount = 0;
        // Стержни: 0 = A, 1 = B, 2 = C
        hanoi(N, 0, 1, 2);

        // Собираем размеры получившихся поддеревьев (кластеров)
        int[] componentSizes = new int[totalSteps];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (parent[i] == i) {
                componentSizes[count++] = sz[i];
            }
        }

        // Сортируем размеры по возрастанию
        int[] result = new int[count];
        System.arraycopy(componentSizes, 0, result, 0, count);
        Arrays.sort(result);

        // Вывод результатов через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(result[i]);
            if (i < count - 1) {
                sb.append(" ");
            }
        }
        System.out.println(sb.toString());
    }
}