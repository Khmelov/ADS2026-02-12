package by.bsuir.dsa.csv2026.gr551001.Злотников;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.PriorityQueue;
import java.util.StringTokenizer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static final class Node implements Comparable<Node> {
        final int id;
        final long a;
        final long b;
        final int ver;

        Node(int id, long a, long b, int ver) {
            this.id = id;
            this.a = a;
            this.b = b;
            this.ver = ver;
        }

        @Override
        public int compareTo(Node o) {
            boolean gain1 = this.b >= this.a;
            boolean gain2 = o.b >= o.a;
            if (gain1 != gain2) {
                return gain1 ? -1 : 1;
            }
            int cmp = gain1 ? Long.compare(this.a, o.a) : Long.compare(o.b, this.b);
            return cmp != 0 ? cmp : Integer.compare(this.id, o.id);
        }
    }

    private static int find(int[] dsu, int x) {
        while (dsu[x] != x) {
            dsu[x] = dsu[dsu[x]];
            x = dsu[x];
        }
        return x;
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String first = br.readLine();
        if (first == null || first.trim().isEmpty()) {
            return;
        }
        int n = Integer.parseInt(first.trim());

        int[] treeParent = new int[n + 1];
        int[] dsu = new int[n + 1];
        long[] A = new long[n + 1];
        long[] B = new long[n + 1];
        int[] ver = new int[n + 1];

        StringTokenizer st = new StringTokenizer("");
        for (int i = 1; i <= n; i++) {
            while (!st.hasMoreTokens()) {
                st = new StringTokenizer(br.readLine());
            }
            treeParent[i] = Integer.parseInt(st.nextToken());
            A[i] = Long.parseLong(st.nextToken());
            B[i] = Long.parseLong(st.nextToken());
            dsu[i] = i;
        }

        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (int i = 2; i <= n; i++) {
            pq.add(new Node(i, A[i], B[i], 0));
        }

        while (!pq.isEmpty()) {
            Node cur = pq.poll();
            int u = cur.id;
            if (cur.ver != ver[u] || find(dsu, u) != u || u == 1) {
                continue;
            }
            int p = find(dsu, treeParent[u]);
            long newA = A[p] + Math.max(0L, A[u] - B[p]);
            long newB = B[u] + Math.max(0L, B[p] - A[u]);
            A[p] = newA;
            B[p] = newB;
            dsu[u] = p;
            ver[u]++;
            ver[p]++;
            if (p != 1) {
                pq.add(new Node(p, A[p], B[p], ver[p]));
            }
        }

        System.out.println(A[1]);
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
    public void testExample1() throws Exception {
        String input = """
                1
                0 42 10
                """;
        assertEquals("42", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3
                0 20 5
                1 30 10
                1 10 25
                """;
        assertEquals("30", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                4
                0 10 0
                1 100 0
                2 0 500
                1 400 0
                """;
        assertEquals("110", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                5
                0 15 5
                1 20 30
                2 50 10
                3 5 40
                4 60 0
                """;
        assertEquals("65", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                5
                0 10 2
                1 50 40
                1 30 10
                2 20 15
                3 40 35
                """;
        assertEquals("78", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                5
                0 0 0
                1 10 10
                1 0 0
                2 5 5
                3 20 20
                """;
        assertEquals("20", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                4
                0 1000000000 0
                1 1000000000 0
                1 1000000000 0
                2 1000000000 500000000
                """;
        assertEquals("3500000000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                7
                0 25 10
                1 40 60
                1 80 30
                2 10 5
                2 50 90
                3 20 100
                3 70 10
                """;
        assertEquals("55", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                9
                0 50 10
                1 200 0
                1 120 20
                2 150 0
                2 30 10
                4 0 600
                3 80 150
                3 40 20
                7 10 5
                """;
        assertEquals("390", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                12
                0 30 5
                1 100 20
                1 40 60
                2 80 10
                2 10 200
                3 90 30
                3 20 5
                4 0 300
                5 50 10
                6 15 80
                7 70 100
                10 25 0
                """;
        assertEquals("90", run(input));
    }
}