package by.it.group551003.guk.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    static int[] parent;
    static int[] size;
    static int[] rank;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) {
            int t = ra; ra = rb; rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    static int[][] towers;
    static int[] heights;
    static int stepCount;
    static int maxH;

    static void move(int disk, int from, int to) {
        towers[to][heights[to]++] = disk;
        heights[from]--;
        stepCount++;
        int m = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (m > maxH) maxH = m;
    }

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to);
        move(n, from, to);
        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt();

        int totalMoves = (1 << N) - 1;

        towers = new int[3][N];
        heights = new int[3];
        for (int i = 0; i < N; i++) {
            towers[0][i] = N - i;
        }
        heights[0] = N;

        stepCount = 0;
        maxH = 0;

        int[] stepMax = new int[totalMoves + 1];

        hanoiRecorder(N, 0, 1, 2, stepMax);

        int groups = maxH + 1;
        parent = new int[groups];
        size = new int[groups];
        rank = new int[groups];
        for (int i = 0; i < groups; i++) {
            parent[i] = i;
            size[i] = 0;
        }

        for (int i = 1; i <= totalMoves; i++) {
            size[stepMax[i]]++;
        }

        int[] result = new int[groups];
        int cnt = 0;
        for (int i = 0; i < groups; i++) {
            if (size[i] > 0) {
                result[cnt++] = size[i];
            }
        }

        for (int i = 0; i < cnt - 1; i++) {
            for (int j = 0; j < cnt - 1 - i; j++) {
                if (result[j] > result[j + 1]) {
                    int t = result[j];
                    result[j] = result[j + 1];
                    result[j + 1] = t;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(result[i]);
        }
        System.out.println(sb);
    }

    static void hanoiRecorder(int n, int from, int to, int aux, int[] stepMax) {
        if (n == 0) return;
        hanoiRecorder(n - 1, from, aux, to, stepMax);
        towers[to][heights[to]++] = n;
        heights[from]--;
        stepCount++;
        int m = Math.max(heights[0], Math.max(heights[1], heights[2]));
        stepMax[stepCount] = m;
        if (m > maxH) maxH = m;
        hanoiRecorder(n - 1, aux, to, from, stepMax);
    }
}