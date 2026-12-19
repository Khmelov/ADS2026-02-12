package by.bsuir.dsa.csv2026.gr551002.Кузьменя;

import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringTokenizer st = null;
        int[] header = new int[3];
        for (int i = 0; i < 3; i++) {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) return;
                st = new StringTokenizer(line);
            }
            header[i] = Integer.parseInt(st.nextToken());
        }
        int n = header[0], m = header[1], source = header[2];

        List<List<Integer>> graph = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) graph.add(new ArrayList<>());

        for (int i = 0; i < m; i++) {
            int u = nextInt(br, st = ensure(br, st));
            int v = nextInt(br, st = ensure(br, st));
            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        int k = nextInt(br, st = ensure(br, st));
        boolean[] offline = new boolean[n + 1];
        for (int i = 0; i < k; i++) {
            int id = nextInt(br, st = ensure(br, st));
            if (id >= 1 && id <= n) offline[id] = true;
        }

        int[] dist = bfs(n, source, graph, offline);

        int q = nextInt(br, st = ensure(br, st));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < q; i++) {
            int target = nextInt(br, st = ensure(br, st));
            if (i > 0) sb.append(' ');
            sb.append(dist[target]);
        }
        System.out.println(sb);
    }

    private static StringTokenizer ensure(BufferedReader br, StringTokenizer st) throws IOException {
        while (st == null || !st.hasMoreTokens()) {
            st = new StringTokenizer(br.readLine());
        }
        return st;
    }

    private static int nextInt(BufferedReader br, StringTokenizer st) {
        return Integer.parseInt(st.nextToken());
    }

    private static int[] bfs(int n, int source, List<List<Integer>> graph, boolean[] offline) {
        int[] dist = new int[n + 1];
        Arrays.fill(dist, -1);
        if (offline[source]) return dist;

        Queue<Integer> queue = new ArrayDeque<>();
        dist[source] = 0;
        queue.add(source);
        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v : graph.get(u)) {
                if (!offline[v] && dist[v] == -1) {
                    dist[v] = dist[u] + 1;
                    queue.add(v);
                }
            }
        }
        return dist;
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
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
        assertEquals("0 -1 4 2 3", run("""
6 7 1
1 2
2 6
2 3
3 6
1 4
4 5
5 6
1 2
5 1 2 3 5 6
"""));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        assertEquals("1 2 2 -1", run("""
6 5 1
1 2
2 3
3 5
1 4
4 5
0
4 2 3 5 6
"""));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        assertEquals("-1 -1 -1", run("""
5 4 3
1 2
2 3
3 4
4 5
2 3 5
3 1 3 4
"""));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        assertEquals("0 0", run("""
1 0 1
0
2 1 1
"""));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        assertEquals("1 1 -1 -1 -1 -1", run("""
7 8 1
1 2
2 3
1 3
3 4
4 5
5 6
6 7
5 7
1 4
6 2 3 4 5 6 7
"""));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        assertEquals("1 0 1 -1 2", run("""
5 9 2
1 1
2 2
1 2
2 1
2 3
3 2
3 4
4 1
3 5
1 4
5 1 2 3 4 5
"""));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        assertEquals("-1 -1 -1 0 -1", run("""
5 0 4
2 2 5
5 1 2 3 4 5
"""));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        assertEquals("0 3 6 -1 -1", run("""
10 9 1
1 2
2 3
3 4
4 5
5 6
6 7
7 8
8 9
9 10
1 8
5 1 4 7 8 10
"""));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        assertEquals("6 7 -1 5 6 3 5", run("""
12 17 1
1 2
2 3
3 4
5 6
6 7
7 8
9 10
10 11
11 12
1 5
5 9
2 6
6 10
3 7
7 11
4 8
8 12
2 2 6
7 3 4 6 7 8 10 12
"""));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        assertEquals("0 -1 3 4 6 5 6 -1 7 8", run("""
20 30 1
1 2
1 3
2 4
2 5
3 5
3 6
4 7
5 7
5 8
6 8
6 9
7 10
8 10
8 11
9 12
10 13
10 14
11 14
11 15
12 15
13 16
14 16
14 17
15 17
16 18
17 18
17 19
18 20
19 20
12 16
4 4 9 13 18
10 1 4 7 11 12 15 16 18 19 20
"""));
    }
}