package by.it.group510901.dezinskaa.lesson14;
//реш Ханойской башни для N диск, групп все шаги игры по макс высот пирамид на кажд ходу и вывод размеры получивш групп по возраст
import java.util.*;

public class StatesHanoiTowerC {
    static int[] parent, sz; //DSU: родитель, размер кластера
    static int N; //колво дисков
    static int[][] rods; //стержни: rods[i] - массив дисков на стержне i
    static int[] top; //top[i] - сколько дисков на стержне i (верхний индекс)
    static int[] maxHeight; //max(hA,hB,hC) после каждого шага
    static int steps; //счетчик шагов

    static int find(int x) { //находим корень с сжатием путей
        while (parent[x] != x) {
            parent[x] = parent[parent[x]]; //сжатие: переподвеш к деду
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) { //объединяем два кластера
        a = find(a);
        b = find(b);
        if (a == b) return; //уже в одном
        if (sz[a] < sz[b]) { int t = a; a = b; b = t; }
        parent[b] = a; //меньший подвеш к большему
        sz[a] += sz[b];
    }

    static void hanoi(int n, int from, int to, int via) { //рекурс Ханойск башня
        if (n == 0) return;
        hanoi(n - 1, from, via, to); //n-1 с from на via через to
        move(from, to); //самый больш с from на to
        hanoi(n - 1, via, to, from); //n-1 с via на to через from
    }

    static void move(int from, int to) { //переклад один диск, пишем maxHeight
        int disk = rods[from][top[from] - 1]; //берем верхний диск
        top[from]--; //убираем со стерж from
        rods[to][top[to]] = disk; //кладем на стерж to
        top[to]++;

        maxHeight[steps++] = Math.max(top[0], Math.max(top[1], top[2])); //запомнили пик высоты
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        N = sc.nextInt(); //колво дисков

        int total = (1 << N) - 1; //2^N - 1 ходов
        maxHeight = new int[total]; //по шагу на каждый ход
        steps = 0;

        rods = new int[3][N]; //3 стержня
        top = new int[3];
        for (int i = 0; i < N; i++) rods[0][i] = N - i; //старт: все на стержне 0, от N до 1
        top[0] = N; //на стержне 0 — N дисков

        hanoi(N, 0, 1, 2); //генерим все ходы, пишем maxHeight

        parent = new int[total]; //иниц DSU на total шагов
        sz = new int[total];
        for (int i = 0; i < total; i++) { parent[i] = i; sz[i] = 1; } //кажд шаг — свой кластер

        // группировка по значению maxHeight - через сортировку индексов
        Integer[] idx = new Integer[total]; //массив индексов шагов
        for (int i = 0; i < total; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Integer.compare(maxHeight[a], maxHeight[b])); //сорт индексов по maxHeight

        for (int i = 1; i < total; i++) { //объедин в одну группу с одинак maxHeight
            int a = idx[i - 1], b = idx[i];
            if (maxHeight[a] == maxHeight[b]) union(a, b);
        }

        int[] ans = new int[total]; //размеры кластеров
        int cnt = 0;
        for (int i = 0; i < total; i++) {
            if (find(i) == i) ans[cnt++] = sz[i]; //i - корень - это кластер
        }
        Arrays.sort(ans, 0, cnt); //по возраст

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) { //вывод
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}