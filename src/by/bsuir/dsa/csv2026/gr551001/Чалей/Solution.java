package by.bsuir.dsa.csv2026.gr551001.Чалей;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Solution {

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out));

        try {
            Solution.main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString().trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                3 2 12
                10 3 2 2
                8 2 2 1
                5 1 2 3
                0 1
                1 2
                """;
        assertEquals("8", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                1 0 100
                50 10 5 3
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                1 0 10
                100 30 5 2
                """;
        assertEquals("18", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                2 0 10
                20 10 2 1
                15 5 3 2
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                4 4 20
                10 5 2 1
                10 5 2 1
                10 5 2 1
                10 5 2 1
                0 1
                0 2
                1 3
                2 3
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                2 1 10
                100 50 2 0
                100 50 2 0
                0 1
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                1 0 20
                20 0 5 1
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                3 1 15
                10 5 2 1
                10 5 2 1
                10 5 2 1
                0 1
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                2 1 5
                100 100 1 1000000
                100 100 1 1000000
                0 1
                """;
        assertEquals("1000000", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                5 4 30
                10 2 3 1
                12 3 2 2
                8 2 4 1
                15 5 3 3
                9 1 2 1
                0 1
                1 2
                2 3
                3 4
                """;
        assertEquals("9", run(input));
    }

    static class Node {
        long baseTime;
        long stepGain;
        long maxSteps;
        long penaltyWeight;
    }

    static long maxStepsForPenalty(Node node, long penaltyCap) {
        if (node.maxSteps == 0 || node.penaltyWeight == 0 || penaltyCap <= 0) {
            return 0;
        }
        long low = 0;
        long high = node.maxSteps;
        long best = 0;
        while (low <= high) {
            long mid = low + (high - low) / 2;
            boolean ok;
            if (mid == 0) {
                ok = true;
            } else {
                long sq = mid * mid;
                ok = node.penaltyWeight <= penaltyCap / sq;
            }
            if (ok) {
                best = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return best;
    }

    static long nodeTimeAtSteps(Node node, long steps) {
        long reduction = steps * node.stepGain;
        long res = node.baseTime - reduction;
        return Math.max(1L, res);
    }

    static boolean canMeetBudget(int n, Node[] nodes,
                                 List<List<Integer>> adj, int[] inDegree,
                                 long budget, long penaltyLimit) {
        long[] nodeTime = new long[n];
        for (int i = 0; i < n; i++) {
            long steps = maxStepsForPenalty(nodes[i], penaltyLimit);
            nodeTime[i] = nodeTimeAtSteps(nodes[i], steps);
        }

        int[] deg = inDegree.clone();
        long[] dp = new long[n];
        ArrayDeque<Integer> q = new ArrayDeque<>();

        for (int i = 0; i < n; i++) {
            dp[i] = nodeTime[i];
            if (deg[i] == 0) {
                q.add(i);
            }
        }

        long criticalPath = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            if (dp[u] > criticalPath) {
                criticalPath = dp[u];
            }
            for (int v : adj.get(u)) {
                if (dp[u] + nodeTime[v] > dp[v]) {
                    dp[v] = dp[u] + nodeTime[v];
                }
                if (--deg[v] == 0) {
                    q.add(v);
                }
            }
        }

        return criticalPath <= budget;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) {
            return;
        }

        int n = sc.nextInt();
        int m = sc.nextInt();
        long budget = sc.nextLong();

        Node[] nodes = new Node[n];
        long maxPossiblePenalty = 0;
        for (int i = 0; i < n; i++) {
            Node nd = new Node();
            nd.baseTime = sc.nextLong();
            nd.stepGain = sc.nextLong();
            nd.maxSteps = sc.nextLong();
            nd.penaltyWeight = sc.nextLong();
            nodes[i] = nd;

            long k = nd.maxSteps;
            long s = nd.penaltyWeight;
            if (k > 0 && s > 0) {
                long p = s * k * k;
                if (p > maxPossiblePenalty) {
                    maxPossiblePenalty = p;
                }
            }
        }

        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        int[] inDegree = new int[n];

        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            adj.get(u).add(v);
            inDegree[v]++;
        }

        long low = 0;
        long high = maxPossiblePenalty;
        long ans = high;

        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (canMeetBudget(n, nodes, adj, inDegree, budget, mid)) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        System.out.println(ans);
    }
}