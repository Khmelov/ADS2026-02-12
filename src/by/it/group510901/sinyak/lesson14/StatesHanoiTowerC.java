package by.it.group510901.sinyak.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] parent;
    private static int[] size;
    private static int[] rodCount;
    private static int[] firstMove;
    private static int moveIndex;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        int totalMoves = (1 << n) - 1; //общее колчиство шагов 2^𝑛 - 1
        parent = new int[totalMoves];
        size = new int[totalMoves];
        for (int i = 0; i < totalMoves; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        rodCount = new int[3]; //массив количества колец на каждом столбе
        rodCount[0] = n;

        firstMove = new int[n + 1]; //вспомогательный массив
        for (int i = 0; i <= n; i++) {
            firstMove[i] = -1; //если впервые такая высота на столбце
        }

        moveIndex = 0;
        hanoi(n, 0, 1, 2);

        int[] componentSize = new int[totalMoves];
        for (int i = 0; i < totalMoves; i++) {
            componentSize[find(i)]++;
        }

        int[] frequency = new int[totalMoves + 1];
        for (int i = 0; i < totalMoves; i++) {
            if (componentSize[i] > 0) {
                frequency[componentSize[i]]++;
            }
        }

        StringBuilder out = new StringBuilder();
        boolean first = true;
        for (int s = 1; s <= totalMoves; s++) {
            for (int k = 0; k < frequency[s]; k++) {
                if (!first) {
                    out.append(' ');
                }
                out.append(s);
                first = false;
            }
        }
        System.out.println(out);
    }

    private static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to);
        rodCount[from]--; //обновление высот
        rodCount[to]++;

        int max = rodCount[0]; //нахождение ч-ла элементов на самом высоком кольлце
        if (rodCount[1] > max) {
            max = rodCount[1];
        }
        if (rodCount[2] > max) {
            max = rodCount[2];
        }

        int index = moveIndex++; //номер столбика который осуществляет ход
        if (firstMove[max] == -1) {
            firstMove[max] = index; //представитель группы
        } else {
            union(index, firstMove[max]);// или добавляем в группу
        }

        hanoi(n - 1, aux, to, from);
    }

    private static int find(int v) {
        int root = v;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[v] != root) {
            int next = parent[v];
            parent[v] = root;
            v = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) {
            return;
        }
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }
}
