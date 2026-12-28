package by.bsuir.dsa.csv2026.gr551004.Пучинец;

import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.StringTokenizer;
import org.junit.Test;

public class Solution {

    static final class SegmentTree {
        private static final long INF = Long.MAX_VALUE / 2;

        private final int size;
        private final long[] sum;
        private final long[] min;

        SegmentTree(long[] a) {
            int s = 1;
            while (s < a.length) {
                s <<= 1;
            }
            size = s;
            sum = new long[2 * s];
            min = new long[2 * s];
            java.util.Arrays.fill(min, INF);
            for (int i = 0; i < a.length; i++) {
                sum[s + i] = a[i];
                min[s + i] = a[i];
            }
            for (int v = s - 1; v >= 1; v--) {
                pull(v);
            }
        }

        private void pull(int v) {
            sum[v] = sum[2 * v] + sum[2 * v + 1];
            min[v] = Math.min(min[2 * v], sum[2 * v] + min[2 * v + 1]);
        }

        private void update(int pos, long value) {
            int v = size + pos;
            sum[v] = value;
            min[v] = value;
            for (v >>= 1; v >= 1; v >>= 1) {
                pull(v);
            }
        }

        private long queryMin(int l, int r) {
            long leftSum = 0, leftMin = INF;
            long rightMin = INF;
            for (l += size, r += size + 1; l < r; l >>= 1, r >>= 1) {
                if ((l & 1) == 1) {
                    leftMin = Math.min(leftMin, leftSum + min[l]);
                    leftSum += sum[l];
                    l++;
                }
                if ((r & 1) == 1) {
                    r--;
                    rightMin = Math.min(min[r], sum[r] + rightMin);
                }
            }
            return Math.min(leftMin, leftSum + rightMin);
        }
    }

    private static long signed(String type, long amount) {
        return type.equals("C") ? amount : -amount;
    }

    public static String solve(String line) {
        StringTokenizer st = new StringTokenizer(line);
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());
        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            String type = st.nextToken();
            a[i] = signed(type, Long.parseLong(st.nextToken()));
        }
        SegmentTree tree = new SegmentTree(a);
        StringBuilder out = new StringBuilder();
        for (int k = 0; k < q; k++) {
            String op = st.nextToken();
            if (op.equals("U")) {
                int i = Integer.parseInt(st.nextToken());
                String type = st.nextToken();
                long x = Long.parseLong(st.nextToken());
                tree.update(i - 1, signed(type, x));
            } else {
                int l = Integer.parseInt(st.nextToken());
                int r = Integer.parseInt(st.nextToken());
                long b = Long.parseLong(st.nextToken());
                long result = b + tree.queryMin(l - 1, r - 1);
                if (out.length() > 0) {
                    out.append(' ');
                }
                if (result >= 0) {
                    out.append("OK ").append(result);
                } else {
                    out.append("OVERDRAFT ").append(-result);
                }
            }
        }
        return out.toString();
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        System.out.print(solve(line));
    }

    private static final long M = 1_000_000_000L;

    private static String naive(String line) {
        StringTokenizer st = new StringTokenizer(line);
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());
        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            String t = st.nextToken();
            long x = Long.parseLong(st.nextToken());
            a[i] = t.equals("C") ? x : -x;
        }
        StringBuilder out = new StringBuilder();
        for (int k = 0; k < q; k++) {
            String op = st.nextToken();
            if (op.equals("U")) {
                int i = Integer.parseInt(st.nextToken());
                String t = st.nextToken();
                long x = Long.parseLong(st.nextToken());
                a[i - 1] = t.equals("C") ? x : -x;
            } else {
                int l = Integer.parseInt(st.nextToken());
                int r = Integer.parseInt(st.nextToken());
                long cur = Long.parseLong(st.nextToken());
                long best = Long.MAX_VALUE;
                for (int j = l - 1; j < r; j++) {
                    cur += a[j];
                    best = Math.min(best, cur);
                }
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(best >= 0 ? "OK " + best : "OVERDRAFT " + (-best));
            }
        }
        return out.toString();
    }

    private static String entry(Random rnd, long maxAmount) {
        return (rnd.nextBoolean() ? "C " : "D ") + (long) (rnd.nextDouble() * (maxAmount + 1));
    }

    private static String randomInput(Random rnd, int n, int q, long maxAmount, long maxB) {
        StringBuilder sb = new StringBuilder();
        sb.append(n).append(' ').append(q);
        for (int i = 0; i < n; i++) {
            sb.append(' ').append(entry(rnd, maxAmount));
        }
        for (int k = 0; k < q; k++) {
            if (k < q - 1 && rnd.nextBoolean()) {
                sb.append(" U ").append(1 + rnd.nextInt(n)).append(' ').append(entry(rnd, maxAmount));
            } else {
                int l = 1 + rnd.nextInt(n);
                int r = l + rnd.nextInt(n - l + 1);
                sb.append(" A ").append(l).append(' ').append(r).append(' ')
                        .append((long) (rnd.nextDouble() * (maxB + 1)));
            }
        }
        return sb.toString();
    }

    @Test(timeout = 5000)
    public void test01_exampleFromStatement() {
        String in = "5 5 C 100 D 30 D 80 C 50 D 20 A 1 5 50 A 1 5 0 U 3 D 20 A 1 5 0 A 3 4 10";
        assertEquals("OK 40 OVERDRAFT 10 OK 50 OVERDRAFT 10", Solution.solve(in));
    }

    @Test(timeout = 5000)
    public void test02_singleTransaction() {
        assertEquals("OVERDRAFT 7", Solution.solve("1 1 D 7 A 1 1 0"));
    }

    @Test(timeout = 5000)
    public void test03_singleTransactionWithExtremeCorrections() {
        String in = "1 5 C 5 A 1 1 3 U 1 D 1000000000 A 1 1 0 U 1 C 0 A 1 1 100000000000000";
        assertEquals("OK 8 OVERDRAFT 1000000000 OK 100000000000000", Solution.solve(in));
    }

    @Test(timeout = 5000)
    public void test04_onlyCredits() {
        String in = "8 5 C 5 C 1 C 0 C 3 C 10 C 2 C 7 C 1 A 1 8 0 A 3 6 4 A 8 8 0 U 1 C 1000000000 A 1 8 0";
        assertEquals("OK 5 OK 4 OK 1 OK 1000000000", Solution.solve(in));
    }

    @Test(timeout = 5000)
    public void test05_zerosAndCorrectionsRemoveOverdraft() {
        String in = "10 8 C 0 C 0 C 0 C 0 C 0 C 0 C 0 C 0 C 0 C 0 "
                + "A 1 10 0 U 4 D 5 A 1 10 0 A 5 10 0 U 2 C 5 A 1 10 3 U 4 C 0 A 1 10 0";
        assertEquals("OK 0 OVERDRAFT 5 OK 0 OK 3 OK 0", Solution.solve(in));
    }

    @Test(timeout = 5000)
    public void test06_singleElementRangesAndSegments() {
        String in = "6 6 D 10 C 5 C 5 D 1 D 1 C 3 "
                + "A 1 1 0 A 1 1 10 A 2 3 0 A 4 5 2 U 6 D 100 A 4 6 50";
        assertEquals("OVERDRAFT 10 OK 0 OK 5 OK 0 OVERDRAFT 52", Solution.solve(in));
    }

    @Test(timeout = 2000)
    public void test07_maxSizeOverflowOf32Bit() {
        int n = 200_000;
        int q = 200_000;
        StringBuilder in = new StringBuilder();
        in.append(n).append(' ').append(q);
        for (int i = 0; i < n; i++) {
            in.append(" D ").append(M);
        }
        StringBuilder expected = new StringBuilder();
        for (int k = 0; k < q; k++) {
            if (k % 4 == 0) {
                in.append(" U ").append(1 + (k * 7919) % n).append(" D ").append(M);
            } else {
                in.append(" A 1 ").append(n).append(" 100000000000000");
                if (expected.length() > 0) {
                    expected.append(' ');
                }
                expected.append("OVERDRAFT 100000000000000");
            }
        }
        String input = in.toString();
        String result = Solution.solve(input);
        assertEquals(expected.toString(), result);
    }

    @Test(timeout = 5000)
    public void test08_randomMediumAgainstNaive() {
        Random rnd = new Random(2026);
        String in = randomInput(rnd, 2000, 2000, M, 100_000_000_000_000L);
        assertEquals(naive(in), Solution.solve(in));
    }

    @Test(timeout = 2000)
    public void test09_maxSizePrefixAudits() {
        int n = 200_000;
        int q = 200_000;
        Random rnd = new Random(9);
        long[] a = new long[n];
        StringBuilder in = new StringBuilder();
        in.append(n).append(' ').append(q);
        for (int i = 0; i < n; i++) {
            long x = (long) (rnd.nextDouble() * (M + 1));
            boolean credit = rnd.nextBoolean();
            a[i] = credit ? x : -x;
            in.append(credit ? " C " : " D ").append(x);
        }
        long[] prefixMin = new long[n];
        long cur = 0;
        long best = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            cur += a[i];
            best = Math.min(best, cur);
            prefixMin[i] = best;
        }
        StringBuilder expected = new StringBuilder();
        for (int k = 0; k < q; k++) {
            int r = 1 + rnd.nextInt(n);
            long b = (long) (rnd.nextDouble() * 100_000_000_000_001L);
            in.append(" A 1 ").append(r).append(' ').append(b);
            long res = b + prefixMin[r - 1];
            if (k > 0) {
                expected.append(' ');
            }
            expected.append(res >= 0 ? "OK " + res : "OVERDRAFT " + (-res));
        }
        String input = in.toString();
        String result = Solution.solve(input);
        assertEquals(expected.toString(), result);
    }

    @Test(timeout = 5000)
    public void test10_manySmallRandomCasesAgainstNaive() {
        Random rnd = new Random(10);
        for (int iter = 0; iter < 500; iter++) {
            int n = 1 + rnd.nextInt(12);
            int q = 1 + rnd.nextInt(12);
            long amp = (iter % 2 == 0) ? 5 : M;
            String in = randomInput(rnd, n, q, amp, 20);
            assertEquals(in, naive(in), Solution.solve(in));
        }
    }
}