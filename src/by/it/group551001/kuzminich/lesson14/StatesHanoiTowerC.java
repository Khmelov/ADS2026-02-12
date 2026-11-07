package by.it.group551001.kuzminich.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] size;

    static int[] pegHeight = new int[3];   // сколько колец на стержнях A, B, C
    static int[] firstStepOfHeight;
    static int stepNumber = 0;             // номер текущего хода (счётчик)

    static int find(int x) {
        int root = x;

        while (parent[root] != root) {
            root = parent[root];
        }

        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }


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


    static void move(int from, int to) {
        pegHeight[from]--;
        pegHeight[to]++;
        stepNumber++;

        int maxHeight = Math.max(pegHeight[0], Math.max(pegHeight[1], pegHeight[2]));

        if (firstStepOfHeight[maxHeight] == 0) {
            firstStepOfHeight[maxHeight] = stepNumber;          // первый ход с такой высотой
        } else {
            union(stepNumber, firstStepOfHeight[maxHeight]);    // присоединяем к уже существующей группе
        }
    }

    /**
      Классическое рекурсивное решение: перенести n колец со стержня from на стержень to,
      используя стержень via как вспомогательный.
     n    сколько колец переносим
    from откуда
    to   куда
     via  вспомогательный стержень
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


        parent = new int[steps + 1]; // ходы нумеруются с 1, поэтому +1
        size = new int[steps + 1];
        for (int i = 1; i <= steps; i++) {
            parent[i] = i;           // сначала каждый ход - отдельное множество
            size[i] = 1;
        }

        firstStepOfHeight = new int[n + 1];  // высоты бывают от 1 до n

        pegHeight[0] = n;                    // все n колец стоят на стержне A
        pegHeight[1] = 0;                    // стержни B и C пусты
        pegHeight[2] = 0;
        stepNumber = 0;                      // счётчик ходов начинаем с нуля

        hanoi(n, 0, 1, 2);                   // A -> B, вспомогательный C

        int[] sizes = new int[n];
        int count = 0;
        for (int i = 1; i <= steps; i++) {
            if (find(i) == i) {              // i - корень множества
                sizes[count] = size[i];
                count++;
            }
        }

        // Сортировка вставками
        for (int i = 1; i < count; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(sizes[i]);
        }
        System.out.println(out.toString());
    }
}
