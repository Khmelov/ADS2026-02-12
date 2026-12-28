package by.it.group510902.mikhnovets.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] parent;
    private static int[] size;
    private static int moveCounter; //глобальный счётчик для подсчета ходов

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt(); //кол во дисков

        int totalMoves = (1 << n) - 1; //кол во ходов
        int[] maxHeight = new int[totalMoves]; //инфа для каждого хода
        int[] top = {n, 0, 0}; //состояние стержней (каждое число соответсвует состоянию одного из трех стержней, число - кол во дисков)

        moveCounter = 0;
        generateMoves(n, 0, 1, 2, top, maxHeight); //aux вспомогательный стержень(третий)

        parent = new int[totalMoves];
        size = new int[totalMoves];
        for (int i = 0; i < totalMoves; i++) { //вершины графа это ходы
            parent[i] = i;
            size[i] = 1;
        }

        int[] firstIndex = new int[n + 1];
        Arrays.fill(firstIndex, -1);

        for (int i = 0; i < totalMoves; i++) {
            int h = maxHeight[i];
            if (firstIndex[h] == -1) {
                firstIndex[h] = i; //запоминаем индекс хода
            } else {
                union(firstIndex[h], i);
            }
        }

        int[] clusterSizes = new int[n + 1];
        int count = 0; //сколько групп нашли
        for (int first : firstIndex) {
            if (first != -1) {
                clusterSizes[count++] = size[find(first)];
            }
        }

        Arrays.sort(clusterSizes, 0, count);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb);
    }

    private static void generateMoves(int n, int from, int to, int aux,
                                      int[] top, int[] maxHeight) {
        if (n == 0) { //если дисков ноль
            return;
        }

        generateMoves(n - 1, from, aux, to, top, maxHeight); //все кроме самого нижнего на aux
        moveDisk(from, to, top, maxHeight); //перекдалываем вот этот самый нижний
        generateMoves(n - 1, aux, to, from, top, maxHeight);
    }

    private static void moveDisk(int from, int to, int[] top, int[] maxHeight) {
        top[from]--; //уменьшаем количество дисков на фром
        top[to]++;
        maxHeight[moveCounter++] = Math.max(top[0], Math.max(top[1], top[2])); //считаем мах высоту стопки среди 3-х стержней
    }

    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    private static void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);

        if (rootX == rootY) {
            return;
        }

        if (size[rootX] < size[rootY]) {
            parent[rootX] = rootY;
            size[rootY] += size[rootX];
        } else {
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        }
    }
}