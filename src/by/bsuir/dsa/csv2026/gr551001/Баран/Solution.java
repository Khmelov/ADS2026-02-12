package by.bsuir.dsa.csv2026.gr551001.Баран;

import org.junit.Test;
import java.io.*;
import java.util.*;

import static org.junit.Assert.assertEquals;

public class Solution {

    // ---------- Структура данных: декартово дерево (treap) ----------
    static class Node {
        long p;          // приоритет
        long id;         // идентификатор
        long w;          // вес
        long prio;       // случайный приоритет узла treap
        long sum;        // сумма весов в поддереве
        Node left, right;

        Node(long p, long id, long w, long prio) {
            this.p = p;
            this.id = id;
            this.w = w;
            this.prio = prio;
            this.sum = w;
        }
    }

    static long calcSum(Node t) {
        return t == null ? 0 : t.sum;
    }

    static void upd(Node t) {
        if (t != null) {
            t.sum = t.w + calcSum(t.left) + calcSum(t.right);
        }
    }

    static Node merge(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        if (a.prio > b.prio) {
            a.right = merge(a.right, b);
            upd(a);
            return a;
        } else {
            b.left = merge(a, b.left);
            upd(b);
            return b;
        }
    }

    // ключ сравнения: (p, -id)
    static boolean keyLE(Node t, long p, long negId) {
        if (t.p != p) return t.p < p;
        return -t.id < negId;
    }

    static Node[] split(Node t, long p, long negId) {
        if (t == null) return new Node[]{null, null};
        if (keyLE(t, p, negId)) {
            Node[] ab = split(t.right, p, negId);
            t.right = ab[0];
            upd(t);
            return new Node[]{t, ab[1]};
        } else {
            Node[] ab = split(t.left, p, negId);
            t.left = ab[1];
            upd(t);
            return new Node[]{ab[0], t};
        }
    }

    static Random rnd = new Random(123456789L);

    // ---------- Основная логика ----------
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int q = Integer.parseInt(br.readLine().trim());

        Node root = null;
        Map<Long, Node> nodes = new HashMap<>();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < q; i++) {
            String line = br.readLine();
            if (line == null) break;
            line = line.trim();
            if (line.isEmpty()) { i--; continue; }
            String[] parts = line.split("\\s+");
            String op = parts[0];

            if (op.equals("ADD")) {
                long id = Long.parseLong(parts[1]);
                long p = Long.parseLong(parts[2]);
                long w = Long.parseLong(parts[3]);
                Node nd = new Node(p, id, w, rnd.nextLong());
                nodes.put(id, nd);
                Node[] ab = split(root, p, -id);
                root = merge(merge(ab[0], nd), ab[1]);
            } else if (op.equals("DEL")) {
                long id = Long.parseLong(parts[1]);
                Node nd = nodes.remove(id);
                // отделяем всё с ключом < (nd.p, -nd.id)
                Node[] a1b1 = split(root, nd.p, -nd.id - 1);
                // отделяем всё <= (nd.p, -nd.id)
                Node[] midC = split(a1b1[1], nd.p, -nd.id);
                root = merge(a1b1[0], midC[1]);
            } else if (op.equals("UPD")) {
                long id = Long.parseLong(parts[1]);
                long np = Long.parseLong(parts[2]);
                Node nd = nodes.get(id);
                Node[] a1b1 = split(root, nd.p, -nd.id - 1);
                Node[] midC = split(a1b1[1], nd.p, -nd.id);
                root = merge(a1b1[0], midC[1]);

                nd.p = np;
                nd.left = null;
                nd.right = null;
                nd.sum = nd.w;
                nd.prio = rnd.nextLong();

                Node[] ab = split(root, np, -id);
                root = merge(merge(ab[0], nd), ab[1]);
            } else if (op.equals("TOP")) {
                if (root == null) {
                    sb.append("-1\n");
                } else {
                    Node t = root;
                    while (t.right != null) t = t.right;
                    sb.append(t.id).append('\n');
                }
            } else if (op.equals("SUM")) {
                long P = Long.parseLong(parts[1]);
                long res = 0;
                Node t = root;
                while (t != null) {
                    if (t.p >= P) {
                        res += t.w + calcSum(t.right);
                        t = t.left;
                    } else {
                        t = t.right;
                    }
                }
                sb.append(res).append('\n');
            }
        }
        System.out.print(sb.toString());
    }

    // ---------- Обёртка для JUnit4 ----------
    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes("UTF-8"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, "UTF-8"));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }

    // ---------- 10 тестов ----------

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = "8\n" +
                "ADD 10 5 100\n" +
                "ADD 20 7 200\n" +
                "ADD 30 7 50\n" +
                "TOP\n" +
                "SUM 6\n" +
                "UPD 30 9\n" +
                "TOP\n" +
                "SUM 8\n";
        assertEquals("20\n250\n30\n50", run(input));
    }

    @Test(timeout = 5000)
    public void testEmptyTop() throws Exception {
        String input = "1\nTOP\n";
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testEmptySum() throws Exception {
        String input = "1\nSUM 100\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testSingleTask() throws Exception {
        String input = "4\n" +
                "ADD 1 5 10\n" +
                "TOP\n" +
                "SUM 5\n" +
                "DEL 1\n";
        assertEquals("1\n10", run(input));
    }

    @Test(timeout = 5000)
    public void testEqualPriorities() throws Exception {
        String input = "4\n" +
                "ADD 5 10 1\n" +
                "ADD 3 10 1\n" +
                "ADD 7 10 1\n" +
                "TOP\n";
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testSumThresholdBoundary() throws Exception {
        String input = "4\n" +
                "ADD 1 5 10\n" +
                "ADD 2 6 20\n" +
                "ADD 3 7 30\n" +
                "SUM 6\n";
        assertEquals("50", run(input));
    }

    @Test(timeout = 5000)
    public void testDeleteMax() throws Exception {
        String input = "5\n" +
                "ADD 1 10 5\n" +
                "ADD 2 9 5\n" +
                "TOP\n" +
                "DEL 1\n" +
                "TOP\n";
        assertEquals("1\n2", run(input));
    }

    @Test(timeout = 5000)
    public void testUpdateChangesOrder() throws Exception {
        String input = "4\n" +
                "ADD 1 1 100\n" +
                "ADD 2 2 100\n" +
                "UPD 1 5\n" +
                "TOP\n";
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testBigWeights64Bit() throws Exception {
        String input = "3\n" +
                "ADD 1 1000000000 1000000000\n" +
                "ADD 2 1000000000 1000000000\n" +
                "SUM 1000000000\n";
        assertEquals("2000000000", run(input));
    }

    @Test(timeout = 5000)
    public void testCombinedLoad() throws Exception {
        String input = "8\n" +
                "ADD 1 1 1\n" +
                "ADD 2 2 2\n" +
                "ADD 3 3 3\n" +
                "SUM 1\n" +
                "SUM 2\n" +
                "DEL 3\n" +
                "TOP\n" +
                "SUM 2\n";
        assertEquals("6\n5\n2\n2", run(input));
    }
}