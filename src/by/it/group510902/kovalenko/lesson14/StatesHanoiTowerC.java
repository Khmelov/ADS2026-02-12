package by.it.group510902.kovalenko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    //уровень ц, суть задания решить задачу ханойских башен для н дисков и сгруппировать все шаги
    //с одинаковой максимальной высотой пирамид через систему непересекающихся множеств без использования коллекций,
    //отличие от уровней а и б в группировке состояний рекурсивного алгоритма и выводе размеров групп по возрастанию
    //через сортировку вставками

    //текущие высоты 3 стержней, массив максимальных высот после каждого шага и счетчик шагов
    private static int[] h;
    private static int[] max;
    private static int step;

    //массивы родителей и размеров для системы непересекающихся множеств по шагам
    private static int[] parent;
    private static int[] size;

    //рекурсивно переносим верхние диски на вспомогательный стержень, затем самый большой диск на целевой
    //и возвращаем верхние диски
    private static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to);

        //фиксируем ход, снимаем 1 диск с исходного стержня на целевой и запоминаем максимум из 3 высот
        h[from]--;
        h[to]++;
        max[step++] = Math.max(h[0], Math.max(h[1], h[2]));

        hanoi(n - 1, aux, to, from);
    }

    //поиск корня с эвристикой сокращения пути
    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    //объединение поддеревьев с эвристикой по размеру
    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        //число ходов без стартового состояния равно 2 в степени н минус 1, вычисляем сдвигом и запускаем перенос со стержня 0
        //яа стержень 1
        int steps = (1 << n) - 1;
        max = new int[steps];
        h = new int[3];
        h[0] = n;
        step = 0;
        hanoi(n, 0, 1, 2);

        //инициализируем каждый шаг как отдельное множество размером 1
        parent = new int[steps];
        size = new int[steps];
        for (int i = 0; i < steps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        //запоминаем 1 встреченный шаг для каждой возможной максимальной высоты от 0 до н,
        //остальные шаги с такой же высотой объединяем с ним
        int[] first = new int[n + 1];
        for (int k = 0; k <= n; k++) {
            first[k] = -1;
        }
        for (int i = 0; i < steps; i++) {
            if (first[max[i]] == -1) {
                first[max[i]] = i;
            } else {
                union(first[max[i]], i);
            }
        }

        //собираем размеры итоговых поддеревьев из корней, различных значений максимума не больше н
        int[] res = new int[n];
        int count = 0;
        for (int i = 0; i < steps; i++) {
            if (parent[i] == i) {
                res[count++] = size[i];
            }
        }

        //коллекции по условию запрещены, поэтому сортируем массив по возрастанию вставками, элементов не больше н
        for (int i = 1; i < count; i++) {
            int x = res[i];
            int j = i - 1;
            while (j >= 0 && res[j] > x) {
                res[j + 1] = res[j];
                j--;
            }
            res[j + 1] = x;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(res[i]).append(" ");
        }
        System.out.println(sb.toString().trim());
    }
}