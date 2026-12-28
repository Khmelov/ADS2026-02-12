package by.it.group510901.oblavatskaya.lesson14;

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

        // find со сжатием пути
        int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);   // сжимаем путь к корню
        }

        // union по размеру
        void union(int i, int j) {
            int ri = find(i);
            int rj = find(j);
            if (ri == rj) return;                 // уже вместе
            if (size[ri] < size[rj]) {            // меньшее подвешиваем к большему
                int t = ri; ri = rj; rj = t;
            }
            parent[rj] = ri;
            size[ri] += size[rj];                 // обновляем размер
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;        // нет ввода — выходим
        int n = scanner.nextInt();                // высота пирамиды

        int[] height = new int[3];                // height[0]=A, height[1]=B, height[2]=C
        height[0] = n;                            // старт: все диски на A

        int totalMoves = (1 << n) - 1;            // 2^n - 1 ходов
        DSU dsu = new DSU(totalMoves);            // DSU на все шаги

        // первый шаг для каждого ключа (max-высота 1..n)
        int[] firstWithKey = new int[n + 1];
        for (int i = 0; i <= n; i++) firstWithKey[i] = -1;

        int[] moveIdx = new int[]{0};             // счётчик шагов

        hanoi(n, 0, 1, 2, height, dsu, firstWithKey, moveIdx);   // генерируем ходы

        // собираем размеры групп по ключам
        int count = 0;
        int[] result = new int[n + 1];
        for (int key = 1; key <= n; key++) {
            if (firstWithKey[key] != -1) {
                int root = dsu.find(firstWithKey[key]);
                result[count++] = dsu.size[root];   // размер группы
            }
        }

        // сортировка по возрастанию
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (result[j] > result[j + 1]) {
                    int t = result[j];
                    result[j] = result[j + 1];
                    result[j + 1] = t;
                }
            }
        }

        // вывод через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(result[i]);
            if (i < count - 1) sb.append(" ");
        }
        System.out.println(sb.toString());
    }

    // рекурсивная генерация ходов Ханойской башни
    static void hanoi(int n, int from, int to, int aux,
                      int[] height, DSU dsu, int[] firstWithKey, int[] moveIdx) {
        if (n == 0) return;                       // нечего переносить

        hanoi(n - 1, from, aux, to, height, dsu, firstWithKey, moveIdx);   // n-1 с from на aux

        height[from]--;                           // убрали диск со from
        height[to]++;                             // положили на to

        int key = Math.max(height[0], Math.max(height[1], height[2]));   // ключ = max высота

        int step = moveIdx[0]++;                  // номер шага
        if (firstWithKey[key] == -1) {
            firstWithKey[key] = step;             // первый шаг с таким ключом — представитель
        } else {
            dsu.union(firstWithKey[key], step);   // объединяем с представителем
        }

        hanoi(n - 1, aux, to, from, height, dsu, firstWithKey, moveIdx);   // n-1 с aux на to
    }
}