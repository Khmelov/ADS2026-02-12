package by.bsuir.dsa.csv2026.gr510902.Рыжков;

import org.junit.Test;
import java.io.*;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {
    static int timer;
    static ArrayList<ArrayList<int[]>> g;
    static int[] tin, low;
    static boolean[] bridge;

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());

        g = new ArrayList<>();
        for (int i = 0; i <= n; i++)
            g.add(new ArrayList<>());
        for (int i = 0; i < m; i++) {
            st = new StringTokenizer(br.readLine());
            int u = Integer.parseInt(st.nextToken());
            int v = Integer.parseInt(st.nextToken());
            g.get(u).add(new int[] { v, i });
            g.get(v).add(new int[] { u, i });
        }

        timer = 0;
        tin = new int[n + 1];
        low = new int[n + 1];
        bridge = new boolean[m];

        for (int s = 1; s <= n; s++)
            if (tin[s] == 0)
                dfs(s, -1);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < m; i++)
            if (bridge[i])
                sb.append(i + 1).append(' ');
        System.out.println(sb.toString().trim());
    }

    static void dfs(int v, int parentEdge) {
        tin[v] = low[v] = ++timer;
        for (int[] e : g.get(v)) {
            int to = e[0], id = e[1];
            if (id == parentEdge)
                continue;
            if (tin[to] != 0) {
                low[v] = Math.min(low[v], tin[to]);
            } else {
                dfs(to, id);
                low[v] = Math.min(low[v], low[to]);
                if (low[to] > tin[v])
                    bridge[id] = true;
            }
        }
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

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                6 7
                1 2
                2 3
                3 1
                3 4
                4 5
                5 6
                5 6
                """;

        assertEquals("""
                4 5
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                2 1
                1 2
                """;

        assertEquals("""
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                8 7
                1 2
                1 3
                2 4
                2 5
                3 6
                6 7
                6 8
                """;

        assertEquals("""
                1 2 3 4 5 6 7
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 6
                1 2
                2 1
                2 3
                3 4
                4 3
                4 3
                """;

        assertEquals("""
                3
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                12 12
                1 2
                2 3
                3 1
                3 4
                6 7
                7 8
                8 6
                9 10
                10 11
                11 9
                10 12
                12 11
                """;

        assertEquals("""
                4
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                9 11
                2 3
                9 7
                4 5
                8 9
                7 8
                5 6
                6 7
                1 2
                3 4
                3 1
                6 4
                """;

        assertEquals("""
                7 9
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                6 7
                1 2
                2 3
                3 1
                3 4
                4 5
                5 3
                5 6
                """;

        assertEquals("""
                7
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                7 8
                1 2
                2 3
                3 4
                4 1
                1 3
                4 5
                5 6
                6 7
                """;

        assertEquals("""
                6 7 8
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                7 9
                2 3
                5 6
                1 2
                2 1
                5 3
                4 5
                3 4
                6 7
                6 5
                """;

        assertEquals("""
                1 8
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                10 11
                4 5
                7 8
                6 7
                1 2
                8 6
                8 9
                4 2
                2 3
                3 4
                9 10
                10 9
                """;

        assertEquals("""
                1 4 6
                """.trim(), run(input));
    }
}