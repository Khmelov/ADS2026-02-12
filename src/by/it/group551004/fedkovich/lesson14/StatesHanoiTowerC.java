package by.it.group551004.fedkovich.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    static int[] tops;
    static int[] count;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        sc.close();

        tops = new int[3];
        count = new int[N + 1];
        tops[0] = N;

        hanoi(N, 0, 1, 2);

        int[] result = new int[N + 1];
        int rlen = 0;
        for (int h = 1; h <= N; h++) {
            if (count[h] > 0)
                result[rlen++] = count[h];
        }

        for (int i = 1; i < rlen; i++) {
            int key = result[i];
            int j = i - 1;
            while (j >= 0 && result[j] > key) {
                result[j + 1] = result[j];
                j--;
            }
            result[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rlen; i++) {
            if (i > 0)
                sb.append(' ');
            sb.append(result[i]);
        }
        System.out.println(sb.toString());
    }

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0)
            return;
        hanoi(n - 1, from, aux, to);
        tops[from]--;
        tops[to]++;
        int h = Math.max(tops[0], Math.max(tops[1], tops[2]));
        count[h]++;
        hanoi(n - 1, aux, to, from);
    }
}
