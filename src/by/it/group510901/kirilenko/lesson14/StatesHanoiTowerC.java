package by.it.group510901.kirilenko.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] size;
    static int[] first;
    static int[] height = new int[3];
    static int step;

    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);

        if (a == b) return;

        if (size[a] < size[b]) {
            int temp = a;
            a = b;
            b = temp;
        }

        parent[b] = a;
        size[a] += size[b];
    }

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;

        hanoi(n - 1, from, aux, to);

        height[from]--;
        height[to]++;

        int currentStep = step++;

        int maxHeight = Math.max(
                height[0],
                Math.max(height[1], height[2])
        );

        if (first[maxHeight] == -1) {
            first[maxHeight] = currentStep;
        } else {
            union(currentStep, first[maxHeight]);
        }

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();

        step = 0;
        height[0] = n;
        height[1] = 0;
        height[2] = 0;

        int moves = (1 << n) - 1;

        parent = new int[moves];
        size = new int[moves];
        first = new int[n + 1];

        Arrays.fill(first, -1);

        for (int i = 0; i < moves; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        hanoi(n, 0, 1, 2);

        int[] result = new int[moves];
        int count = 0;

        for (int i = 0; i < moves; i++) {
            if (find(i) == i) {
                result[count++] = size[i];
            }
        }

        Arrays.sort(result, 0, count);

        for (int i = 0; i < count; i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result[i]);
        }
    }
}
