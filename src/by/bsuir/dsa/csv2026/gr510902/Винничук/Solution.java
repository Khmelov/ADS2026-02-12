package by.bsuir.dsa.csv2026.gr510902.Винничук;

import org.junit.Test;
import java.io.*;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(
                new BufferedReader(new InputStreamReader(System.in)));
        int n = read(in), m = read(in);
        int[] head = new int[n + 1], next = new int[2 * m], to = new int[2 * m];
        Arrays.fill(head, -1);
        for (int i = 0; i < m; i++) {
            int u = read(in), v = read(in);
            to[2 * i] = v;
            next[2 * i] = head[u];
            head[u] = 2 * i;
            to[2 * i + 1] = u;
            next[2 * i + 1] = head[v];
            head[v] = 2 * i + 1;
        }

        /* DFS with an explicit stack; tin == 0 means "not visited" */
        int[] tin = new int[n + 1], low = new int[n + 1], size = new int[n + 1];
        int[] parentEdge = new int[n + 1], stack = new int[n], order = new int[n];
        int timer = 0, best = -1;
        long bestDamage = 0;

        for (int root = 1; root <= n; root++) {
            if (tin[root] != 0) continue;
            int top = 0, len = 0;
            stack[top++] = order[len++] = root;
            tin[root] = low[root] = ++timer;
            size[root] = 1;
            parentEdge[root] = -1;

            while (top > 0) {
                int v = stack[top - 1], e = head[v];
                if (e != -1) {
                    head[v] = next[e];
                    if ((e ^ 1) == parentEdge[v]) continue;
                    int u = to[e];
                    if (tin[u] == 0) {
                        tin[u] = low[u] = ++timer;
                        size[u] = 1;
                        parentEdge[u] = e;
                        stack[top++] = order[len++] = u;
                    } else {
                        low[v] = Math.min(low[v], tin[u]);
                    }
                } else if (--top > 0) {
                    int p = stack[top - 1];
                    low[p] = Math.min(low[p], low[v]);
                    size[p] += size[v];
                }
            }

            for (int i = 1; i < len; i++) {
                int v = order[i], e = parentEdge[v];
                if (low[v] > tin[to[e ^ 1]]) {
                    long damage = (long) size[v] * (len - size[v]);
                    int cable = e / 2 + 1;
                    if (damage > bestDamage || damage == bestDamage && cable < best) {
                        bestDamage = damage;
                        best = cable;
                    }
                }
            }
        }
        System.out.println(best == -1 ? "-1" : best + " " + bestDamage);
    }

    private static int read(StreamTokenizer in) throws IOException {
        in.nextToken();
        return (int) in.nval;
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        assertEquals("4 12", run("7 8\n1 2\n2 3\n3 1\n3 4\n4 5\n5 6\n6 4\n6 7\n"));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        assertEquals("3 2", run("3 3\n1 2\n1 2\n2 3\n"));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        assertEquals("-1", run("1 0\n"));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        assertEquals("-1", run("5 5\n1 2\n2 3\n3 4\n4 5\n5 1\n"));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        assertEquals("5 4", run("9 6\n1 2\n3 4\n4 5\n6 7\n7 8\n8 9\n"));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        assertEquals("-1", run("2 2\n1 2\n2 1\n"));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        assertEquals("1 5", run("6 5\n1 2\n1 3\n1 4\n1 5\n1 6\n"));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        assertEquals("5 25", run("10 9\n9 10\n1 2\n7 8\n3 4\n5 6\n2 3\n8 9\n4 5\n6 7\n"));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        assertEquals("1 1", run("200000 1\n1 200000\n"));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        assertEquals("4 15", run("12 13\n1 2\n2 3\n3 1\n3 4\n4 5\n4 5\n5 6\n6 7\n7 8\n8 6\n9 10\n10 11\n10 11\n"));
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(input.getBytes()));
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