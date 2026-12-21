package by.bsuir.dsa.csv2026.gr551002.Марочков;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;
import org.junit.Test;

public class Solution {

    private static double a3, a2, a1, a0, b3, b2, b1, b0;

    private static double evalX(double t) {
        return (((a3 * t + a2) * t + a1) * t + a0);
    }

    private static double evalY(double t) {
        return (((b3 * t + b2) * t + b1) * t + b0);
    }

    private static double speed(double t) {
        double dx = (3.0 * a3 * t + 2.0 * a2) * t + a1;
        double dy = (3.0 * b3 * t + 2.0 * b2) * t + b1;
        return Math.hypot(dx, dy);
    }

    private static double arcLength(double t) {
        if (t <= 0.0) {
            return 0.0;
        }
        int n = 2000;
        double h = t / n;
        double sum = speed(0.0) + speed(t);
        for (int i = 1; i < n; i++) {
            double coeff = (i % 2 == 0) ? 2.0 : 4.0;
            sum += coeff * speed(i * h);
        }
        return sum * h / 3.0;
    }

    private static double findParamForLength(double targetS, double initialT, double eps) {
        double lo = 0.0;
        double hi = 1.0;
        double t = Math.min(1.0, Math.max(0.0, initialT));
        for (int iter = 0; iter < 100; iter++) {
            double s = arcLength(t);
            double diff = s - targetS;
            if (Math.abs(diff) < 1e-15) {
                break;
            }
            if (diff < 0.0) {
                lo = Math.max(lo, t);
            } else {
                hi = Math.min(hi, t);
            }
            double v = speed(t);
            double nextT;
            if (v > 1e-12) {
                nextT = t - diff / v;
                if (nextT <= lo || nextT >= hi) {
                    nextT = 0.5 * (lo + hi);
                }
            } else {
                nextT = 0.5 * (lo + hi);
            }
            if (Math.abs(nextT - t) < eps) {
                t = nextT;
                break;
            }
            t = nextT;
        }
        return t;
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextDouble()) {
            return;
        }
        a3 = scanner.nextDouble();
        a2 = scanner.nextDouble();
        a1 = scanner.nextDouble();
        a0 = scanner.nextDouble();
        b3 = scanner.nextDouble();
        b2 = scanner.nextDouble();
        b1 = scanner.nextDouble();
        b0 = scanner.nextDouble();
        int k = scanner.nextInt();
        double eps = scanner.nextDouble();

        double totalLength = arcLength(1.0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= k; i++) {
            double t;
            if (i == 0) {
                t = 0.0;
            } else if (i == k) {
                t = 1.0;
            } else {
                double targetS = totalLength * i / k;
                t = findParamForLength(targetS, (double) i / k, eps);
            }
            sb.append(String.format("%.6f %.6f%n", evalX(t), evalY(t)));
        }
        System.out.print(sb.toString());
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                0 0 1 0 0 0 0 0
                4
                1e-7
                """;
        String expected = """
                0.000000 0.000000
                0.250000 0.000000
                0.500000 0.000000
                0.750000 0.000000
                1.000000 0.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                0 0 3 2 0 0 4 -5
                1
                1e-6
                """;
        String expected = """
                2.000000 -5.000000
                5.000000 -1.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                0 1 0 0 0 0 0 0
                2
                1e-8
                """;
        String expected = """
                0.000000 0.000000
                0.500000 0.000000
                1.000000 0.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                0 0 -2 1 0 0 0 0
                2
                1e-7
                """;
        String expected = """
                1.000000 0.000000
                0.000000 0.000000
                -1.000000 0.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                0 0 0 -10 0 0 6 -3
                3
                1e-7
                """;
        String expected = """
                -10.000000 -3.000000
                -10.000000 -1.000000
                -10.000000 1.000000
                -10.000000 3.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                0 0 0.5 1.25 0 0 -1.5 2.75
                2
                1e-12
                """;
        String expected = """
                1.250000 2.750000
                1.500000 2.000000
                1.750000 1.250000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                0 0 10 0 0 0 0 0
                5
                1e-3
                """;
        String expected = """
                0.000000 0.000000
                2.000000 0.000000
                4.000000 0.000000
                6.000000 0.000000
                8.000000 0.000000
                10.000000 0.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                1 0 0 0 0 0 0 0
                2
                1e-8
                """;
        String expected = """
                0.000000 0.000000
                0.500000 0.000000
                1.000000 0.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                0 0 4 -2 0 2 -4 1
                2
                1e-7
                """;
        String expected = """
                -2.000000 1.000000
                -0.190557 -0.400183
                2.000000 -1.000000
                """.trim();
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                0 0 8 0 0 0 6 0
                8
                1e-8
                """;
        String expected = """
                0.000000 0.000000
                1.000000 0.750000
                2.000000 1.500000
                3.000000 2.250000
                4.000000 3.000000
                5.000000 3.750000
                6.000000 4.500000
                7.000000 5.250000
                8.000000 6.000000
                """.trim();
        assertEquals(expected, run(input));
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