package by.bsuir.dsa.csv2026.gr551004.Довгаш;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {

    // Читатель создаётся заново при каждом вызове main, без статических полей:
    // тест вызывает main много раз в одной JVM и подменяет System.in перед каждым запуском.
    private static final class NumberReader {
        private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer tokens = new StringTokenizer("");

        long nextLong() throws IOException {
            while (!tokens.hasMoreTokens()) {
                String line = reader.readLine();
                if (line == null) {
                    throw new IOException("Unexpected end of input");
                }
                tokens = new StringTokenizer(line);
            }
            return Long.parseLong(tokens.nextToken());
        }
    }

    private static boolean feasible(long[] a, long k, long m, long limit) {
        long segments = 1;
        long curSum = 0;
        long curLen = 0;
        for (long x : a) {
            if (x > limit) {
                return false;
            }
            if (curSum + x > limit || curLen + 1 > m) {
                segments++;
                if (segments > k) {
                    return false;
                }
                curSum = 0;
                curLen = 0;
            }
            curSum += x;
            curLen++;
        }
        return true;
    }

    public static void main(String[] args) throws IOException {
        NumberReader in = new NumberReader();
        int n = (int) in.nextLong();
        long k = in.nextLong();
        long m = in.nextLong();

        long[] a = new long[n];
        long total = 0;
        long biggest = 0;
        for (int i = 0; i < n; i++) {
            a[i] = in.nextLong();
            total += a[i];
            biggest = Math.max(biggest, a[i]);
        }

        if (!feasible(a, k, m, total)) {
            System.out.println(-1);
            return;
        }

        long lo = biggest;
        long hi = total;
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (feasible(a, k, m, mid)) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        System.out.println(lo);
    }
}