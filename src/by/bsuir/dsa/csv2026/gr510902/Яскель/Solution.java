package by.bsuir.dsa.csv2026.gr510902.Яскель;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static final int[] DR = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DC = {-1, 0, 1, -1, 1, -1, 0, 1};

    private static class State {
        final int r;
        final int c;
        final int v;
        final int turns;

        State(int r, int c, int v, int turns) {
            this.r = r;
            this.c = c;
            this.v = v;
            this.turns = turns;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringTokenizer st = nextTokens(br, null);
        if (st == null || !st.hasMoreTokens()) {
            System.out.println(-1);
            return;
        }

        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        int vMax = Integer.parseInt(st.nextToken());

        int[][] grid = new int[n][m];
        int startR = -1;
        int startC = -1;
        boolean hasFinish = false;

        for (int r = 0; r < n; r++) {
            st = nextTokens(br, st);
            for (int c = 0; c < m; c++) {
                int val = Integer.parseInt(st.nextToken());
                grid[r][c] = val;
                if (val == 2) {
                    startR = r;
                    startC = c;
                } else if (val == 3) {
                    hasFinish = true;
                }
            }
        }

        if (startR == -1 || !hasFinish) {
            System.out.println(-1);
            return;
        }

        System.out.println(solve(grid, n, m, vMax, startR, startC));
    }

    private static int solve(int[][] grid, int n, int m, int vMax, int startR, int startC) {
        if (grid[startR][startC] == 3) {
            return 0;
        }

        boolean[][][] visited = new boolean[n][m][vMax + 1];
        Queue<State> queue = new ArrayDeque<>();

        visited[startR][startC][0] = true;
        queue.add(new State(startR, startC, 0, 0));

        while (!queue.isEmpty()) {
            State cur = queue.poll();

            int minV = Math.max(0, cur.v - 1);
            int maxV = Math.min(vMax, cur.v + 1);

            for (int nv = minV; nv <= maxV; nv++) {
                if (nv == 0) {
                    if (!visited[cur.r][cur.c][0]) {
                        visited[cur.r][cur.c][0] = true;
                        queue.add(new State(cur.r, cur.c, 0, cur.turns + 1));
                    }
                    continue;
                }

                for (int dir = 0; dir < 8; dir++) {
                    int dr = DR[dir];
                    int dc = DC[dir];

                    boolean blocked = false;
                    boolean reachedFinish = false;
                    int nr = cur.r;
                    int nc = cur.c;

                    for (int step = 1; step <= nv; step++) {
                        nr += dr;
                        nc += dc;

                        if (nr < 0 || nr >= n || nc < 0 || nc >= m || grid[nr][nc] == 0) {
                            blocked = true;
                            break;
                        }

                        if (grid[nr][nc] == 3) {
                            reachedFinish = true;
                            break;
                        }
                    }

                    if (blocked) {
                        continue;
                    }

                    if (reachedFinish) {
                        return cur.turns + 1;
                    }

                    if (!visited[nr][nc][nv]) {
                        visited[nr][nc][nv] = true;
                        queue.add(new State(nr, nc, nv, cur.turns + 1));
                    }
                }
            }
        }

        return -1;
    }

    private static StringTokenizer nextTokens(BufferedReader br, StringTokenizer current) throws IOException {
        while (current == null || !current.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) {
                return null;
            }
            current = new StringTokenizer(line);
        }
        return current;
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, false, StandardCharsets.UTF_8));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                3 5 3
                0 0 0 0 0
                2 1 1 1 3
                0 0 0 0 0
                """;

        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 4 2
                2 0 1 3
                1 0 1 1
                1 1 1 1
                """;

        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                2 2 2
                2 3
                1 1
                """;

        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                3 3 2
                2 1 1
                1 1 1
                1 1 1
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                3 3 2
                1 1 1
                1 1 1
                1 1 3
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                4 4 3
                2 1 1 0
                1 1 0 0
                1 1 0 3
                1 1 0 0
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                5 6 3
                2 1 1 1 1 1
                1 1 1 1 1 1
                1 1 1 1 1 1
                1 1 1 1 1 1
                1 1 1 1 1 3
                """;

        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                5 5 3
                2 1 0 1 3
                0 1 0 1 0
                0 1 0 1 0
                0 1 1 1 0
                0 0 0 0 0
                """;

        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                1 1 1
                2
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                1 8 3
                2 1 1 1 1 1 1 3
                """;

        assertEquals("4", run(input));
    }
}