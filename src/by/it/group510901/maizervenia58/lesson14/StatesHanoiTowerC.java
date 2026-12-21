
package by.it.group510901.maizervenia58.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] h = new int[3];     // высоты стержней A, B, C
    static int[] maxH;               // наибольшая высота после каждого шага
    static int step = 0;

    static int[] parent;
    static int[] size;

    // ханойские башни: перенести n колец с from на to через tmp
    static void hanoi(int n, int from, int to, int tmp) {
        if (n == 0) return;
        hanoi(n - 1, from, tmp, to);
        h[from]--;
        h[to]++;
        maxH[step] = Math.max(h[0], Math.max(h[1], h[2]));
        step++;
        hanoi(n - 1, tmp, to, from);
    }

    // поиск корня с сокращением пути
    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    // объединение по размеру
    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        step = 0;                   // обнуляем: тесты запускают main несколько раз
        h = new int[3];
        int steps = (1 << n) - 1;   // число ходов 2^n - 1
        maxH = new int[steps];
        h[0] = n;                   // все кольца на A
        hanoi(n, 0, 1, 2);          // переносим с A на B

        parent = new int[steps];
        size = new int[steps];
        for (int i = 0; i < steps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // first[k] - первый шаг с наибольшей высотой k
        int[] first = new int[n + 1];
        for (int i = 0; i <= n; i++) first[i] = -1;

        for (int i = 0; i < steps; i++) {
            int k = maxH[i];
            if (first[k] == -1) first[k] = i;
            else union(first[k], i);
        }

        // собираем размеры поддеревьев
        int[] res = new int[n + 1];
        int cnt = 0;
        for (int i = 0; i < steps; i++) {
            if (find(i) == i) res[cnt++] = size[i];
        }

        // сортировка пузырьком
        for (int i = 0; i < cnt; i++)
            for (int j = 0; j < cnt - 1 - i; j++)
                if (res[j] > res[j + 1]) {
                    int t = res[j]; res[j] = res[j + 1]; res[j + 1] = t;
                }

        for (int i = 0; i < cnt; i++) System.out.print(res[i] + " ");
    }
}
