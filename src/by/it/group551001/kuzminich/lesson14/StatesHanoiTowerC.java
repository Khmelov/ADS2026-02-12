package by.it.group551001.kuzminich.lesson14;
import java.util.Scanner;

/**
 * Ханойские башни + DSU.
 *
 * Идея:
 *  1. Решаем Ханойские башни рекурсивно (оптимальное решение: 2^N - 1 ходов).
 *  2. После каждого хода смотрим, какая из трёх пирамид самая высокая (сколько на ней колец).
 *  3. Все ходы с одинаковой наибольшей высотой объединяем в одно множество DSU.
 *  4. Выводим размеры получившихся множеств по возрастанию.
 *
 * Коллекции (ArrayList, HashMap и т.п.) НЕ используются: только обычные массивы.
 * Эвристики DSU: объединение по размеру поддерева + сжатие путей.
 */
public class StatesHanoiTowerC {

    // ---------- данные DSU (по одному элементу на каждый ход, нумерация ходов с 1) ----------
    static int[] parent;   // parent[i] - родитель элемента i (у корня parent[i] == i)
    static int[] size;     // size[i]   - размер поддерева (корректен только для корней)

    // ---------- состояние решения ----------
    static int[] pegHeight = new int[3];   // сколько колец на стержнях A, B, C (индексы 0, 1, 2)
    static int[] firstStepOfHeight;        // firstStepOfHeight[h] - номер первого хода с наибольшей высотой h (0 = ещё не было)
    static int stepNumber = 0;             // номер текущего хода (счётчик)

    /**
     * Ищет корень множества, в котором лежит элемент x (с сжатием путей).
     *
     * @param x номер элемента (хода)
     * @return номер корня множества
     */
    static int find(int x) {
        int root = x;
        // 1-й проход: поднимаемся по родителям до корня
        while (parent[root] != root) {
            root = parent[root];
        }
        // 2-й проход (эвристика сжатия путей): все встреченные вершины подвешиваем прямо к корню
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    /**
     * Объединяет множества, содержащие элементы a и b (с эвристикой по размеру).
     * Ничего не возвращает (void): меняет массивы parent и size.
     *
     * @param a номер первого элемента
     * @param b номер второго элемента
     */
    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) {
            return;                      // уже в одном множестве
        }
        if (size[ra] < size[rb]) {       // меньшее поддерево подвешиваем к большему
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    /**
     * Выполняет один ход: переносит верхнее кольцо со стержня from на стержень to,
     * затем определяет наибольшую высоту пирамид и «вешает» этот ход в DSU.
     *
     * @param from номер стержня-источника (0 = A, 1 = B, 2 = C)
     * @param to   номер стержня-приёмника
     */
    static void move(int from, int to) {
        pegHeight[from]--;
        pegHeight[to]++;
        stepNumber++;

        // наибольшая высота среди трёх пирамид (Math.max(x, y) возвращает большее из двух чисел)
        int maxHeight = Math.max(pegHeight[0], Math.max(pegHeight[1], pegHeight[2]));

        if (firstStepOfHeight[maxHeight] == 0) {
            firstStepOfHeight[maxHeight] = stepNumber;          // первый ход с такой высотой
        } else {
            union(stepNumber, firstStepOfHeight[maxHeight]);    // присоединяем к уже существующей группе
        }
    }

    /**
     * Классическое рекурсивное решение: перенести n колец со стержня from на стержень to,
     * используя стержень via как вспомогательный.
     *
     * @param n    сколько колец переносим
     * @param from откуда
     * @param to   куда
     * @param via  вспомогательный стержень
     */
    static void hanoi(int n, int from, int to, int via) {
        if (n == 0) {
            return;                  // нечего переносить
        }
        hanoi(n - 1, from, via, to); // 1) n-1 верхних колец убираем на вспомогательный стержень
        move(from, to);              // 2) самое большое кольцо переносим на целевой стержень
        hanoi(n - 1, via, to, from); // 3) n-1 колец возвращаем сверху на большое
    }

    public static void main(String[] args) {
        // Scanner(System.in) - объект для чтения ввода с консоли
        Scanner sc = new Scanner(System.in);
        // nextInt() - читает следующее целое число и возвращает int
        int n = sc.nextInt();

        int steps = (1 << n) - 1;    // 1 << n == 2^n (сдвиг битов влево); число ходов = 2^n - 1

        // new int[k] - создаёт массив из k нулей
        parent = new int[steps + 1]; // ходы нумеруются с 1, поэтому +1
        size = new int[steps + 1];
        for (int i = 1; i <= steps; i++) {
            parent[i] = i;           // сначала каждый ход - отдельное множество
            size[i] = 1;
        }

        firstStepOfHeight = new int[n + 1];  // высоты бывают от 1 до n

        // ВАЖНО: поля static живут, пока работает JVM. Тесты вызывают main несколько раз подряд,
        // поэтому состояние от прошлого запуска нужно обязательно сбросить.
        pegHeight[0] = n;                    // все n колец стоят на стержне A
        pegHeight[1] = 0;                    // стержни B и C пусты
        pegHeight[2] = 0;
        stepNumber = 0;                      // счётчик ходов начинаем с нуля

        hanoi(n, 0, 1, 2);                   // A -> B, вспомогательный C

        // Собираем размеры корней. Групп не больше n (по одной на каждую высоту).
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 1; i <= steps; i++) {
            if (find(i) == i) {              // i - корень множества
                sizes[count] = size[i];
                count++;
            }
        }

        // Сортировка вставками (чтобы не использовать никакие библиотечные классы)
        for (int i = 1; i < count; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }

        // StringBuilder - изменяемая строка; append(x) дописывает x в конец, toString() возвращает готовую строку
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(sizes[i]);
        }
        // System.out.println(s) - печатает строку s и переводит строку
        System.out.println(out.toString());
    }
}
