package by.bsuir.dsa.csv2026.gr551002.Рыбик;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    static long[] sum, mp; // sum[v] - сумма отрезка, mp[v] - минимальный непустой префикс

    static void pull(int v) {
        sum[v] = sum[2 * v] + sum[2 * v + 1];
        mp[v] = Math.min(mp[2 * v], sum[2 * v] + mp[2 * v + 1]);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());

        int size = 1;
        while (size < n) size <<= 1;
        sum = new long[2 * size];
        mp = new long[2 * size];
        final long INF = Long.MAX_VALUE / 4; // нейтральный элемент для min

        Arrays.fill(mp, INF);
        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < n; i++) {
            long a = Long.parseLong(st.nextToken());
            sum[size + i] = a;
            mp[size + i] = a;
        }
        for (int v = size - 1; v >= 1; v--) pull(v);

        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < q; k++) {
            st = new StringTokenizer(br.readLine());
            int type = Integer.parseInt(st.nextToken());
            if (type == 1) {
                int i = Integer.parseInt(st.nextToken()) - 1;
                long x = Long.parseLong(st.nextToken());
                int v = size + i;
                sum[v] = x;
                mp[v] = x;
                for (v >>= 1; v >= 1; v >>= 1) pull(v);
            } else {
                int l = Integer.parseInt(st.nextToken()) - 1;
                int r = Integer.parseInt(st.nextToken()) - 1;
                long b = Long.parseLong(st.nextToken());
                // слева и справа накапливаем (sum, mp); объединение строго по порядку
                long ls = 0, lm = INF, rs = 0, rm = INF;
                for (int lo = l + size, hi = r + size + 1; lo < hi; lo >>= 1, hi >>= 1) {
                    if ((lo & 1) == 1) {
                        lm = Math.min(lm, ls + mp[lo]);
                        ls += sum[lo];
                        lo++;
                    }
                    if ((hi & 1) == 1) {
                        hi--;
                        rm = Math.min(mp[hi], sum[hi] + rm);
                        rs += sum[hi];
                    }
                }
                long total = ls + rs;
                long minPref = Math.min(lm, ls + rm);
                sb.append(b + minPref).append(' ').append(b + total).append('\n');
            }
        }
        System.out.print(sb);
    }

    // ===================== JUnit-тесты =====================

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                5 5
                100 -250 40 -30 200
                2 1 5 0
                2 2 4 50
                1 2 -50
                2 1 5 0
                2 3 3 -100
                """;

        assertEquals("""
                -150 60
                -200 -190
                50 260
                -60 -60
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 5
                -7
                2 1 1 0
                2 1 1 10
                1 1 5
                2 1 1 -5
                2 1 1 0
                """;

        assertEquals("""
                -7 -7
                3 3
                0 0
                5 5
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                8 12
                8 21 33 33 42 7 15 39
                2 7 8 92
                2 8 8 -100
                2 2 4 -75
                2 8 8 -47
                2 6 7 -4
                2 2 7 -13
                1 5 19
                2 5 5 81
                2 8 8 -77
                2 8 8 8
                2 8 8 34
                2 7 8 31
                """;

        assertEquals("""
                107 146
                -61 -61
                -54 12
                -8 -8
                3 18
                8 138
                100 100
                -38 -38
                47 47
                73 73
                46 85
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                8 12
                -17 -49 -14 -36 -1 -42 -47 -5
                2 2 7 59
                2 3 6 -42
                2 2 7 79
                2 8 8 43
                2 5 8 2
                2 5 7 -98
                1 8 -17
                2 6 6 -34
                2 8 8 11
                2 1 5 -19
                2 2 5 76
                2 5 8 -54
                """;

        assertEquals("""
                -130 -130
                -135 -135
                -110 -110
                38 38
                -93 -93
                -188 -188
                -76 -76
                -6 -6
                -136 -136
                -24 -24
                -161 -161
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                30 60
                7 0 0 0 -8 0 0 0 8 0 0 0 0 0 0 0 0 17 11 -12 0 0 18 0 0 0 0 0 0 0
                1 4 0
                1 12 0
                1 16 0
                1 11 0
                2 19 28 21
                1 19 0
                2 11 25 8
                1 23 -16
                1 7 0
                2 30 30 -2
                2 21 24 0
                2 29 29 -22
                2 7 23 27
                2 6 27 24
                1 9 7
                2 3 15 -11
                1 6 0
                2 25 28 -12
                2 11 27 0
                2 17 29 3
                2 27 27 24
                1 1 0
                2 14 19 -29
                1 6 2
                2 26 30 -17
                1 23 -3
                2 24 25 6
                1 9 0
                1 9 0
                1 22 0
                2 6 26 10
                1 11 -3
                2 10 20 -20
                1 3 0
                2 29 30 -4
                2 2 5 -15
                1 4 -14
                2 30 30 -10
                2 20 30 11
                2 2 14 -10
                2 20 27 -3
                2 29 29 13
                1 17 0
                1 27 0
                2 14 14 -12
                2 10 13 -11
                2 11 29 27
                1 11 -8
                1 4 -10
                1 2 -12
                1 21 0
                2 5 16 -4
                1 8 6
                1 5 -9
                1 23 14
                2 29 30 20
                1 1 0
                2 14 22 -10
                1 21 0
                2 18 18 11
                """;

        assertEquals("""
                20 38
                8 31
                -2 -2
                -16 -16
                -22 -22
                24 24
                21 21
                -19 -12
                -12 -12
                -11 -11
                -8 -8
                24 24
                -29 -12
                -17 -17
                6 6
                12 14
                -23 -18
                -4 -4
                -23 -23
                -10 -10
                -4 -4
                -33 -33
                -18 -18
                13 13
                -12 -12
                -14 -14
                24 26
                -18 -18
                20 20
                -10 -5
                28 28
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                6 6
                1000000000 1000000000 1000000000 1000000000 1000000000 1000000000
                2 1 6 0
                2 1 6 -1000000000000000
                2 2 5 1000000000000000
                1 3 -1000000000
                2 1 6 -1000000000
                2 3 3 -1000000000000000
                """;

        assertEquals("""
                1000000000 6000000000
                -999999000000000 -999994000000000
                1000001000000000 1000004000000000
                0 3000000000
                -1000001000000000 -1000001000000000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                5 6
                -1000000000 -1000000000 -1000000000 -1000000000 -1000000000
                2 1 5 -1000000000000000
                2 1 1 -1000000000000000
                1 5 1000000000
                2 1 5 -1000000000000000
                2 5 5 1000000000000000
                2 2 4 0
                """;

        assertEquals("""
                -1000005000000000 -1000005000000000
                -1000001000000000 -1000001000000000
                -1000004000000000 -1000003000000000
                1000001000000000 1000001000000000
                -3000000000 -3000000000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                7 8
                500 -900 300 -100 700 -50 -50
                2 1 7 0
                2 3 7 -200
                2 1 7 0
                1 2 -100
                2 1 7 0
                1 4 -2000
                2 1 7 0
                2 5 7 0
                """;

        assertEquals("""
                -400 400
                0 600
                -400 400
                400 1200
                -1300 -700
                600 600
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                8 10
                1000000000 -1000000000 1000000000 -1000000000 1000000000 -1000000000 1000000000 -1000000000
                2 1 8 0
                1 1 -1000000000
                2 1 8 0
                1 2 1000000000
                2 1 2 0
                1 4 1000000000
                2 2 5 -1
                2 1 8 5
                1 8 1000000000
                2 7 8 0
                """;

        assertEquals("""
                0 0
                -2000000000 -2000000000
                -1000000000 0
                999999999 3999999999
                -999999995 2000000005
                1000000000 2000000000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                10 14
                21 -14 -10 -18 -15 -18 22 30 -23 -12
                2 2 8 -22
                2 3 7 -5
                1 1 23
                2 2 8 -16
                2 3 10 -17
                1 6 -10
                2 1 7 30
                2 2 10 -14
                1 4 -18
                2 1 7 -15
                2 3 10 36
                1 9 -26
                2 1 8 2
                2 1 7 33
                """;

        assertEquals("""
                -97 -45
                -66 -44
                -91 -39
                -78 -61
                -14 8
                -81 -64
                -59 -37
                -17 0
                -42 10
                -11 11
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