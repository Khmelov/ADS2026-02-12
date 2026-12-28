package by.bsuir.dsa.csv2026.gr551003.Паскаль;

import java.util.Locale;
import java.util.Scanner;

public class Solution {

    // Схема Горнера
    static double horner(double[] c, double x) {
        double result = 0;
        for (double coefficient : c) {
            result = result * x + coefficient;
        }
        return result;
    }

    // Коэффициенты производной (от старшей степени к младшей)
    static double[] derivative(double[] c) {
        int degree = c.length - 1;
        double[] d = new double[Math.max(degree, 0)];
        for (int i = 0; i < degree; i++) {
            d[i] = c[i] * (degree - i);
        }
        return d;
    }

    static void bisection(double[] c, double l, double r, double eps) {
        int iterations = 0;
        while ((r - l) / 2 > eps) {
            double m = (l + r) / 2;
            double fm = horner(c, m);
            iterations++;
            if (fm == 0) {
                l = m;
                r = m;
                break;
            }
            if (horner(c, l) * fm < 0) {
                r = m;
            } else {
                l = m;
            }
        }
        print((l + r) / 2, iterations);
    }

    static void newton(double[] c, double l, double r, double eps) {
        double[] d1 = derivative(c);
        double[] d2 = derivative(d1);
        double x = horner(c, r) * horner(d2, r) > 0 ? r : l;
        int iterations = 0;
        while (true) {
            double next = x - horner(c, x) / horner(d1, x);
            iterations++;
            boolean done = Math.abs(next - x) <= eps;
            x = next;
            if (done) {
                break;
            }
        }
        print(x, iterations);
    }

    static void print(double root, int iterations) {
        System.out.printf(Locale.US, "%.6f %d%n", root, iterations);
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.next());
        double[] c = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            c[i] = Double.parseDouble(in.next());
        }
        double l = Double.parseDouble(in.next());
        double r = Double.parseDouble(in.next());
        double eps = Double.parseDouble(in.next());

        bisection(c, l, r, eps);
        newton(c, l, r, eps);
    }
}