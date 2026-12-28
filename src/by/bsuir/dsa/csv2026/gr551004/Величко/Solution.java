package by.bsuir.dsa.csv2026.gr551004.Величко;

import java.util.Scanner;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    static int[] tree;
    static int[] a;

    static void build(int v, int tl, int tr) {
        if (tl == tr) {
            tree[v] = a[tl];
        } else {
            int tm = (tl + tr) / 2;

            build(v * 2, tl, tm);
            build(v * 2 + 1, tm + 1, tr);

            tree[v] = Math.max(tree[v * 2], tree[v * 2 + 1]);
        }
    }

    static void update(int v, int tl, int tr, int pos, int value) {
        if (tl == tr) {
            tree[v] = value;
            a[pos] = value;
        } else {
            int tm = (tl + tr) / 2;

            if (pos <= tm) {
                update(v * 2, tl, tm, pos, value);
            } else {
                update(v * 2 + 1, tm + 1, tr, pos, value);
            }

            tree[v] = Math.max(tree[v * 2], tree[v * 2 + 1]);
        }
    }

    static int query(int v, int tl, int tr, int l, int r) {
        if (l > r) {
            return 0;
        }

        if (l == tl && r == tr) {
            return tree[v];
        }

        int tm = (tl + tr) / 2;

        int leftMax = query(
            v * 2,
            tl,
            tm,
            l,
            Math.min(r, tm)
        );

        int rightMax = query(
            v * 2 + 1,
            tm + 1,
            tr,
            Math.max(l, tm + 1),
            r
        );

        return Math.max(leftMax, rightMax);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int q = sc.nextInt();

        a = new int[n];

        for (int i = 0; i < n; i++) {
            a[i] = sc.nextInt();
        }

        tree = new int[4 * n];

        build(1, 0, n - 1);

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < q; i++) {
            String operation = sc.next();

            if (operation.equals("UPDATE")) {
                int pos = sc.nextInt() - 1;
                int value = sc.nextInt();

                update(1, 0, n - 1, pos, value);
            } else if (operation.equals("QUERY")) {
                int l = sc.nextInt() - 1;
                int r = sc.nextInt() - 1;

                int answer = query(1, 0, n - 1, l, r);

                result.append(answer).append('\n');
            }
        }

        System.out.print(result);
        sc.close();
    }

    // Проверка работы программы через консольный ввод и вывод
    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(
            input.getBytes(StandardCharsets.UTF_8)
        );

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

        return out.toString(StandardCharsets.UTF_8)
            .trim()
            .replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                5 5
                10 25 15 30 20
                QUERY 1 5
                QUERY 2 4
                UPDATE 3 40
                QUERY 1 5
                QUERY 3 5
                """;

        assertEquals("""
                30
                30
                40
                40
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 4
                50
                QUERY 1 1
                UPDATE 1 100
                QUERY 1 1
                UPDATE 1 0
                """;

        assertEquals("""
                50
                100
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                6 5
                15 15 15 15 15 15
                QUERY 1 6
                QUERY 2 5
                UPDATE 4 20
                QUERY 1 6
                QUERY 3 4
                """;

        assertEquals("""
                15
                15
                20
                20
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                5 5
                0 0 0 0 0
                QUERY 1 5
                UPDATE 3 10
                QUERY 1 5
                UPDATE 3 0
                QUERY 2 4
                """;

        assertEquals("""
                0
                10
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                5 5
                100 20 30 40 90
                QUERY 1 3
                QUERY 3 5
                QUERY 1 5
                UPDATE 1 10
                QUERY 1 5
                """;

        assertEquals("""
                100
                90
                100
                90
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                5 5
                10 90 30 40 50
                QUERY 1 5
                UPDATE 2 5
                QUERY 1 5
                QUERY 2 4
                QUERY 3 5
                """;

        assertEquals("""
                90
                50
                40
                50
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                4 7
                5 10 15 20
                QUERY 1 4
                UPDATE 2 30
                QUERY 1 4
                UPDATE 2 8
                QUERY 1 4
                UPDATE 2 25
                QUERY 1 4
                """;

        assertEquals("""
                20
                30
                20
                25
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                5 6
                12 45 7 89 23
                QUERY 1 1
                QUERY 2 2
                QUERY 3 3
                QUERY 4 4
                QUERY 5 5
                QUERY 2 4
                """;

        assertEquals("""
                12
                45
                7
                89
                23
                89
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                7 8
                8 16 24 32 40 48 56
                QUERY 1 7
                UPDATE 7 5
                QUERY 1 7
                UPDATE 1 100
                QUERY 1 3
                UPDATE 4 120
                QUERY 3 6
                QUERY 5 7
                """;

        assertEquals("""
                56
                48
                100
                120
                48
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                10 10
                12 85 34 67 91 23 56 78 45 60
                QUERY 1 10
                QUERY 1 5
                QUERY 6 10
                UPDATE 5 10
                QUERY 1 10
                UPDATE 8 100
                QUERY 6 10
                UPDATE 1 150
                QUERY 1 3
                QUERY 2 9
                """;

        assertEquals("""
                91
                91
                78
                85
                100
                150
                100
                """.trim(), run(input));
    }
}