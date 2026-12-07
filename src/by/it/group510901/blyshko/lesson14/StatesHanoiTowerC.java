package by.it.group510901.blyshko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    private final int[] heights = new int[3];
    private final int[] firstStep;
    private final DisjointSet dsu;
    private int step;

    private StatesHanoiTowerC(int disks) {
        heights[0] = disks;
        firstStep = new int[disks + 1];
        for (int i = 0; i < firstStep.length; i++) firstStep[i] = -1;
        dsu = new DisjointSet((1 << disks) - 1);
    }

    private void move(int disks, int from, int to, int spare) {
        if (disks == 0) return;
        move(disks - 1, from, spare, to);
        heights[from]--;
        heights[to]++;
        int maximum = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (firstStep[maximum] == -1) firstStep[maximum] = step;
        else dsu.union(firstStep[maximum], step);
        step++;
        move(disks - 1, spare, to, from);
    }

    public static void main(String[] args) {
        int disks = new Scanner(System.in).nextInt();
        if (disks < 0 || disks >= 31) throw new IllegalArgumentException("Invalid disk count");
        StatesHanoiTowerC tower = new StatesHanoiTowerC(disks);
        tower.move(disks, 0, 1, 2);
        System.out.println(tower.dsu.sortedSizes(true));
    }
}
