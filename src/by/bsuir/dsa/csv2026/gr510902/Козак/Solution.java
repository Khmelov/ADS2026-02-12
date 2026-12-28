package by.bsuir.dsa.csv2026.gr510902.Козак;

import org.junit.Test;
import java.io.*;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    static final class SparseTable {
        private final long[][] st;

        SparseTable(long[] times) {
            int m = times.length - 1;
            int levels = 32 - Integer.numberOfLeadingZeros(m);

            st = new long[levels][];
            st[0] = new long[m];

            // Промежутки между соседними событиями.
            for (int i = 0; i < m; i++) {
                st[0][i] = times[i + 1] - times[i];
            }

            // Построение разреженной таблицы.
            for (int k = 1; k < levels; k++) {
                int size = 1 << k;
                int half = size / 2;

                st[k] = new long[m - size + 1];

                for (int i = 0; i < st[k].length; i++) {
                    st[k][i] = gcd(
                            st[k - 1][i],
                            st[k - 1][i + half]
                    );
                }
            }
        }

        long maxStep(int left, int right) {
            int k = 31 - Integer.numberOfLeadingZeros(right - left);

            return gcd(
                    st[k][left],
                    st[k][right - (1 << k)]
            );
        }

        // Алгоритм Евклида.
        private static long gcd(long a, long b) {
            while (b != 0) {
                long rem = a % b;
                a = b;
                b = rem;
            }
            return a;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in)
        );

        PrintWriter out = new PrintWriter(System.out);

        run(in, out);
        out.flush();
    }

    static void run(BufferedReader in, PrintWriter out)
            throws IOException {

        StringTokenizer header = new StringTokenizer(in.readLine());

        int n = Integer.parseInt(header.nextToken());
        int q = Integer.parseInt(header.nextToken());

        long[] times = new long[n];

        StringTokenizer events = new StringTokenizer(in.readLine());

        for (int i = 0; i < n; i++) {
            times[i] = Long.parseLong(events.nextToken());
        }

        SparseTable table = new SparseTable(times);

        for (int i = 0; i < q; i++) {
            StringTokenizer query = new StringTokenizer(in.readLine());

            int left = Integer.parseInt(query.nextToken()) - 1;
            int right = Integer.parseInt(query.nextToken()) - 1;

            out.println(table.maxStep(left, right));
        }
    }

    // Вспомогательный метод для проверки результатов.
    private static void check(String input, String expected)
            throws IOException {

        StringWriter result = new StringWriter();

        run(
                new BufferedReader(new StringReader(input)),
                new PrintWriter(result)
        );

        assertEquals(
                expected,
                result.toString().replace("\r\n", "\n")
        );
    }

    // Тест 1. Пример из условия.
    @Test(timeout = 5000)
    public void testExample01() throws IOException {
        check("""
                5 4
                100 140 200 240 300
                1 5
                2 3
                2 4
                4 5
                """, """
                20
                60
                20
                60
                """);
    }

    // Тест 2. Минимальный промежуток.
    @Test(timeout = 5000)
    public void testExample02() throws IOException {
        check("""
                2 1
                0 1
                1 2
                """, """
                1
                """);
    }

    // Тест 3. Сдвинутое начало сетки записи.
    @Test(timeout = 5000)
    public void testExample03() throws IOException {
        check("""
                5 3
                103 143 183 223 263
                1 5
                2 4
                3 5
                """, """
                40
                40
                40
                """);
    }

    // Тест 4. Взаимно простые промежутки.
    @Test(timeout = 5000)
    public void testExample04() throws IOException {
        check("""
                5 4
                0 12 25 42 60
                1 3
                2 4
                1 5
                4 5
                """, """
                1
                1
                1
                18
                """);
    }

    // Тест 5. Повторяющиеся запросы.
    @Test(timeout = 5000)
    public void testExample05() throws IOException {
        check("""
                6 5
                7 13 31 43 73 78
                2 5
                1 5
                2 6
                5 6
                2 5
                """, """
                6
                6
                1
                5
                6
                """);
    }

    // Тест 6. Восемь промежутков и короткие фрагменты.
    @Test(timeout = 5000)
    public void testExample06() throws IOException {
        check("""
                9 5
                11 23 47 83 131 191 263 347 443
                1 9
                1 8
                3 7
                4 6
                8 9
                """, """
                12
                12
                12
                12
                96
                """);
    }

    // Тест 7. Один короткий промежуток меняет ответ.
    @Test(timeout = 5000)
    public void testExample07() throws IOException {
        check("""
                8 5
                0 30 60 90 104 134 164 194
                1 4
                5 8
                1 8
                4 5
                2 7
                """, """
                30
                30
                2
                14
                2
                """);
    }

    // Тест 8. Значения за пределами типа int.
    @Test(timeout = 5000)
    public void testExample08() throws IOException {
        check("""
                5 4
                2147483640 2147483650 2147483675 6442450975 10737418275
                1 3
                3 5
                1 5
                4 5
                """, """
                5
                4294967300
                5
                4294967300
                """);
    }

    // Тест 9. Максимально возможный шаг.
    @Test(timeout = 5000)
    public void testExample09() throws IOException {
        check("""
                2 1
                0 1000000000000
                1 2
                """, """
                1000000000000
                """);
    }

    // Тест 10. Пересекающиеся фрагменты с разными ритмами.
    @Test(timeout = 5000)
    public void testExample10() throws IOException {
        check("""
                11 8
                2 44 114 219 254 331 422 565 708 994 1566
                1 4
                3 7
                6 11
                7 11
                1 11
                2 5
                8 10
                3 4
                """, """
                7
                7
                13
                143
                1
                35
                143
                105
                """);
    }
}