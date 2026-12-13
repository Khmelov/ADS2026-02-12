package by.it.group510901.halavachou.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {
    int[] parent;
    int[] size;
    int[] h = new int[3];
    int[] group;
    int step = 0;

    int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent[i]);
    }

    void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if (rootI != rootJ) {
            if (size[rootI] < size[rootJ]) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
            } else {
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }

    void move(int from, int to) {
        step++;
        h[from]--;
        h[to]++;

        int max = h[0];
        if (h[1] > max) max = h[1];
        if (h[2] > max) max = h[2];

        if (group[max] == 0) {
            group[max] = step;
        } else {
            union(group[max], step);
        }
    }

    void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to);
        move(from, to);
        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        StatesHanoiTowerC tower = new StatesHanoiTowerC();
        int totalSteps = (1 << n) - 1;

        tower.parent = new int[totalSteps + 1];
        tower.size = new int[totalSteps + 1];
        tower.group = new int[n + 1];

        for (int i = 1; i <= totalSteps; i++) {
            tower.parent[i] = i;
            tower.size[i] = 1;
        }

        tower.h[0] = n;
        tower.h[1] = 0;
        tower.h[2] = 0;

        tower.hanoi(n, 0, 1, 2);

        int count = 0;
        for (int i = 1; i <= totalSteps; i++) {
            if (tower.parent[i] == i) {
                count++;
            }
        }

        int[] result = new int[count];
        int idx = 0;
        for (int i = 1; i <= totalSteps; i++) {
            if (tower.parent[i] == i) {
                result[idx++] = tower.size[i];
            }
        }

        for (int i = 0; i < count - 1; i++) {
            for (int j = i + 1; j < count; j++) {
                if (result[i] > result[j]) {
                    int tmp = result[i];
                    result[i] = result[j];
                    result[j] = tmp;
                }
            }
        }

        for (int i = 0; i < count; i++) {
            System.out.print(result[i] + (i == count - 1 ? "" : " "));
        }
        System.out.println();
    }
}