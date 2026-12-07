package by.it.group510901.kostykovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private final int[] heights;
    private final int[] firstMoveAtHeight;
    private final int[] parent;
    private final int[] size;
    private int nextMove;

    private StatesHanoiTowerC(int diskCount) {
        heights = new int[]{diskCount, 0, 0};
        firstMoveAtHeight = new int[diskCount + 1];
        Arrays.fill(firstMoveAtHeight, -1);

        int moveCount = 0;
        for (int i = 0; i < diskCount; i++) {
            moveCount = Math.addExact(Math.multiplyExact(2, moveCount), 1);
        }
        parent = new int[moveCount];
        size = new int[moveCount];
    }

    private int findRoot(int move) {
        if (parent[move] != move) {
            parent[move] = findRoot(parent[move]);
        }
        return parent[move];
    }

    private void union(int firstMove, int secondMove) {
        int firstRoot = findRoot(firstMove);
        int secondRoot = findRoot(secondMove);
        if (firstRoot == secondRoot) {
            return;
        }
        if (size[firstRoot] < size[secondRoot]) {
            int temporary = firstRoot;
            firstRoot = secondRoot;
            secondRoot = temporary;
        }
        parent[secondRoot] = firstRoot;
        size[firstRoot] += size[secondRoot];
    }

    private void moveTower(int diskCount, int from, int to, int spare) {
        if (diskCount == 0) {
            return;
        }

        moveTower(diskCount - 1, from, spare, to);
        moveDisk(from, to);
        moveTower(diskCount - 1, spare, to, from);
    }

    private void moveDisk(int from, int to) {
        heights[from]--;
        heights[to]++;
        int maxHeight = Math.max(heights[0], Math.max(heights[1], heights[2]));

        int move = nextMove++;
        parent[move] = move;
        size[move] = 1;

        int firstMove = firstMoveAtHeight[maxHeight];
        if (firstMove == -1) {
            firstMoveAtHeight[maxHeight] = move;
        } else {
            union(firstMove, move);
        }
    }

    private void printGroupSizes() {
        int[] groupSizes = new int[firstMoveAtHeight.length];
        int groupCount = 0;
        for (int firstMove : firstMoveAtHeight) {
            if (firstMove != -1) {
                groupSizes[groupCount++] = size[findRoot(firstMove)];
            }
        }

        Arrays.sort(groupSizes, 0, groupCount);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < groupCount; i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(groupSizes[i]);
        }
        System.out.println(result);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int diskCount = scanner.nextInt();
        StatesHanoiTowerC hanoi = new StatesHanoiTowerC(diskCount);
        hanoi.moveTower(diskCount, 0, 1, 2);
        hanoi.printGroupSizes();
    }
}
