package by.bsuir.dsa.csv2026.gr510902.Борисюк;

import org.junit.Test;
import java.io.*;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {
    static DataInputStream in;

    static int nextInt() throws IOException {
        int r = 0, b = in.read();
        while (b >= 0 && b < '0') b = in.read();
        if (b == -1) return -1;
        while (b >= '0') { r = r * 10 + b - '0'; b = in.read(); }
        return r;
    }

    public static void main(String[] args) throws IOException {
        in = new DataInputStream(new BufferedInputStream(System.in, 1 << 16));
        int n = nextInt(), m = nextInt();
        int[] head = new int[n + 1], nxt = new int[2 * m], to = new int[2 * m];
        Arrays.fill(head, -1);
        for (int i = 0; i < m; i++) {
            int u = nextInt(), v = nextInt();
            to[2 * i] = v; nxt[2 * i] = head[u]; head[u] = 2 * i;
            to[2 * i + 1] = u; nxt[2 * i + 1] = head[v]; head[v] = 2 * i + 1;
        }
        int[] tin = new int[n + 1], low = new int[n + 1], par = new int[n + 1];
        int[] pe = new int[n + 1], it = head.clone(), stack = new int[n + 1];
        int timer = 0, sp = 0;
        stack[sp++] = 1; tin[1] = low[1] = ++timer; pe[1] = -1;
        while (sp > 0) {
            int v = stack[sp - 1];
            if (it[v] != -1) {
                int e = it[v]; it[v] = nxt[e];
                if ((e >> 1) == pe[v]) continue;
                int u = to[e];
                if (tin[u] == 0) {
                    tin[u] = low[u] = ++timer; par[u] = v; pe[u] = e >> 1;
                    stack[sp++] = u;
                } else low[v] = Math.min(low[v], tin[u]);
            } else {
                sp--;
                if (sp > 0) { int p = stack[sp - 1]; low[p] = Math.min(low[p], low[v]); }
            }
        }
        int[] res = new int[n]; int k = 0;
        for (int v = n; v != 1; v = par[v])
            if (low[v] > tin[par[v]]) res[k++] = pe[v] + 1;
        Arrays.sort(res, 0, k);
        StringBuilder sb = new StringBuilder().append(k).append('\n');
        for (int i = 0; i < k; i++) { if (i > 0) sb.append(' '); sb.append(res[i]); }
        System.out.print(sb.append('\n'));
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                6 7
                1 2
                2 3
                2 4
                3 4
                4 5
                5 6
                5 6
                """;

        assertEquals("""
2
1 5
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                2 1
                1 2
                """;

        assertEquals("""
1
1
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                2 2
                1 2
                1 2
                """;

        assertEquals("""
0
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                4 3
                3 4
                2 3
                1 2
                """;

        assertEquals("""
3
1 2 3
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                5 5
                1 2
                2 3
                3 4
                4 1
                2 5
                """;

        assertEquals("""
1
5
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                4 4
                1 2
                2 3
                3 4
                4 1
                """;

        assertEquals("""
0
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                6 7
                1 2
                2 3
                3 1
                4 5
                5 6
                6 4
                3 4
                """;

        assertEquals("""
1
7
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                7 8
                1 2
                2 3
                3 4
                4 5
                5 3
                4 6
                3 7
                1 2
                """;

        assertEquals("""
2
2 7
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                5 4
                1 2
                1 3
                3 4
                3 5
                """;

        assertEquals("""
2
2 4
""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                4 5
                1 2
                2 3
                2 3
                2 3
                3 4
                """;

        assertEquals("""
2
1 5
""".trim(), run(input));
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