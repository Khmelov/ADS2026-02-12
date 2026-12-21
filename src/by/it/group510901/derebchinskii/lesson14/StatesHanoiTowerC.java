package by.it.group510901.derebchinskii.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private final int[] heights = new int[3];
    private final int[] representatives;
    private final DisjointSets groups;
    private int step;

    private StatesHanoiTowerC(int disks) {
        heights[0] = disks;
        representatives = new int[disks + 1];
        Arrays.fill(representatives, -1);
        groups = new DisjointSets((1 << disks) - 1);
    }

    private void transfer(int disks, int from, int to, int spare) {
        if (disks == 0) return;
        transfer(disks - 1, from, spare, to);
        heights[from]--;
        heights[to]++;
        int max = Math.max(heights[0], Math.max(heights[1], heights[2]));
        int representative = representatives[max];
        if (representative < 0) representatives[max] = step;
        else groups.union(representative, step);
        step++;
        transfer(disks - 1, spare, to, from);
    }

    public static void main(String[] args) {
        int disks = new Scanner(System.in).nextInt();
        if (disks < 0 || disks >= 31) throw new IllegalArgumentException("Invalid disk count");
        StatesHanoiTowerC solution = new StatesHanoiTowerC(disks);
        solution.transfer(disks, 0, 1, 2);
        System.out.println(solution.groups.sortedSizes(true));
    }
}
