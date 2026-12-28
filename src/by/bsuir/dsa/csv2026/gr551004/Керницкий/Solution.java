package by.bsuir.dsa.csv2026.gr551004.Керницкий;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;

        int n = sc.nextInt();
        int m = sc.nextInt();
        int r1 = sc.nextInt() - 1;
        int c1 = sc.nextInt() - 1;
        int r2 = sc.nextInt() - 1;
        int c2 = sc.nextInt() - 1;

        int[][] grid = new int[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                grid[i][j] = sc.nextInt();
            }
        }

        if (r1 == r2 && c1 == c2) {
            System.out.println(0);
            return;
        }

        final int INF = Integer.MAX_VALUE / 2;
        int[][] dist = new int[n][m];
        for (int[] row : dist) {
            Arrays.fill(row, INF);
        }

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        dist[r1][c1] = 0;
        pq.offer(new int[]{0, r1, c1});

        int[] dr = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dc = {-1, 0, 1, -1, 1, -1, 0, 1};

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int d = cur[0];
            int r = cur[1];
            int c = cur[2];

            if (d > dist[r][c]) continue;
            if (r == r2 && c == c2) break;

            for (int k = 0; k < 8; k++) {
                int nr = r + dr[k];
                int nc = c + dc[k];

                if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
                if (grid[nr][nc] == 2) continue; // стена

                int cost = (grid[nr][nc] == 1) ? 10 : 5;
                int nd = d + cost;

                if (nd < dist[nr][nc]) {
                    dist[nr][nc] = nd;
                    pq.offer(new int[]{nd, nr, nc});
                }
            }
        }

        if (dist[r2][c2] >= INF) {
            System.out.println(-1);
        } else {
            System.out.println(dist[r2][c2]);
        }
    }

    // ==================== JUNIT 4 TESTS ====================

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                2 2 1 1 2 2 0 0 0 0
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 3 1 1 3 3 0 0 0 0 0 0 0 0 0
                """;
        assertEquals("10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                2 3 1 1 1 3 0 1 0 0 0 0
                """;
        assertEquals("10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                3 3 1 1 1 3 0 2 0 0 2 0 0 2 0
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                1 5 1 1 1 5 0 1 1 0 0
                """;
        assertEquals("30", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                3 3 2 2 2 2 0 0 0 0 1 0 0 0 0
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                2 2 1 1 2 2 0 2 2 0
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                4 4 1 1 4 4 0 0 0 0 0 1 1 0 0 1 1 0 0 0 0 0
                """;
        assertEquals("25", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                3 3 1 1 3 3 0 0 1 0 2 0 1 0 0
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10UnreachableSurrounded() throws Exception {
        String input = """
                5 5 1 1 3 3 0 0 0 0 0 0 2 2 2 0 0 2 0 2 0 0 2 2 2 0 0 0 0 0 0
                """;
        assertEquals("-1", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString().trim().replace("\r\n", "\n");
    }
}