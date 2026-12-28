package by.bsuir.dsa.csv2026.gr551004.Куникин;

import java.io.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Solution {
    private static final long MOD1 = 1_000_000_007L;
    private static final long MOD2 = 1_000_000_009L;

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = nextTokens(br);
        if (st == null) return;
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        int[] a = readArray(br, n);
        int[] b = readArray(br, m);
        int[] res = longestCommonBlock(a, b);
        System.out.println(res[0] + " " + res[1] + " " + res[2]);
    }

    private static StringTokenizer nextTokens(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            StringTokenizer st = new StringTokenizer(line);
            if (st.hasMoreTokens()) return st;
        }
        return null;
    }

    private static int[] readArray(BufferedReader br, int n) throws IOException {
        int[] arr = new int[n];
        int i = 0;
        StringTokenizer st = null;
        while (i < n) {
            while (st == null || !st.hasMoreTokens()) st = nextTokens(br);
            arr[i++] = Integer.parseInt(st.nextToken());
        }
        return arr;
    }

    public static int[] longestCommonBlock(int[] a, int[] b) {
        int n = a.length, m = b.length, maxLen = Math.min(n, m);
        if (maxLen == 0) return new int[]{0, -1, -1};

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        long b1 = rng.nextLong(100_000_000L, MOD1 - 1);
        long b2 = rng.nextLong(100_000_000L, MOD2 - 1);

        long[] pw1 = new long[maxLen + 1], pw2 = new long[maxLen + 1];
        pw1[0] = pw2[0] = 1L;
        for (int i = 1; i <= maxLen; i++) {
            pw1[i] = (pw1[i - 1] * b1) % MOD1;
            pw2[i] = (pw2[i - 1] * b2) % MOD2;
        }

        long[] pa1 = new long[n + 1], pa2 = new long[n + 1];
        long[] pb1 = new long[m + 1], pb2 = new long[m + 1];
        buildPrefix(a, b1, b2, pa1, pa2);
        buildPrefix(b, b1, b2, pb1, pb2);

        int lo = 0, hi = maxLen;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (hasCommon(mid, n, m, pa1, pa2, pb1, pb2, pw1[mid], pw2[mid])) lo = mid;
            else hi = mid - 1;
        }
        if (lo == 0) return new int[]{0, -1, -1};

        int L = lo, cntA = n - L + 1, cntB = m - L + 1;
        long p1 = pw1[L], p2 = pw2[L];
        Map<Long, Integer> firstInA = new HashMap<>((int) (cntA / 0.75f) + 1);
        for (int i = 0; i < cntA; i++) firstInA.putIfAbsent(winHash(pa1, pa2, i, L, p1, p2), i);

        int bestA = n, bestB = m;
        for (int j = 0; j < cntB; j++) {
            Integer posA = firstInA.get(winHash(pb1, pb2, j, L, p1, p2));
            if (posA != null && (posA < bestA || (posA == bestA && j < bestB))) {
                bestA = posA;
                bestB = j;
            }
        }
        return new int[]{L, bestA, bestB};
    }

    private static void buildPrefix(int[] arr, long b1, long b2, long[] p1, long[] p2) {
        long h1 = 0, h2 = 0;
        for (int i = 0; i < arr.length; i++) {
            h1 = (h1 * b1 + arr[i]) % MOD1;
            h2 = (h2 * b2 + arr[i]) % MOD2;
            p1[i + 1] = h1;
            p2[i + 1] = h2;
        }
    }

    private static long winHash(long[] p1, long[] p2, int s, int len, long pw1, long pw2) {
        long x1 = p1[s + len] - (p1[s] * pw1) % MOD1;
        if (x1 < 0) x1 += MOD1;
        long x2 = p2[s + len] - (p2[s] * pw2) % MOD2;
        if (x2 < 0) x2 += MOD2;
        return (x1 << 32) | x2;
    }

    private static boolean hasCommon(
            int len, int n, int m,
            long[] pa1, long[] pa2, long[] pb1, long[] pb2, long pw1, long pw2) {
        long[] s1 = n <= m ? pa1 : pb1, s2 = n <= m ? pa2 : pb2;
        long[] q1 = n <= m ? pb1 : pa1, q2 = n <= m ? pb2 : pa2;
        int cntS = Math.min(n, m) - len + 1, cntQ = Math.max(n, m) - len + 1;
        Set<Long> seen = new HashSet<>((int) (cntS / 0.75f) + 1);
        for (int i = 0; i < cntS; i++) seen.add(winHash(s1, s2, i, len, pw1, pw2));
        for (int j = 0; j < cntQ; j++) {
            if (seen.contains(winHash(q1, q2, j, len, pw1, pw2))) return true;
        }
        return false;
    }
}