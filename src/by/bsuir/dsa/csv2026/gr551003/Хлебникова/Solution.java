package by.bsuir.dsa.csv2026.gr551003.Хлебникова;

import java.io.*;
import java.util.*;

public class Solution {
    static final long M1 = 1_000_000_007L;
    static final long M2 = 1_000_000_009L;

    static int n, k;
    static int[] a;
    static long[] h1, h2, pw1, pw2;

    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new BufferedInputStream(System.in));
        in.nextToken();
        n = (int) in.nval;
        in.nextToken();
        k = (int) in.nval;
        a = new int[n];
        for (int i = 0; i < n; i++) {
            in.nextToken();
            a[i] = (int) in.nval;
        }

        buildHashes();

        int lo = 0, hi = n / k, bestPos = -1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            int pos = firstPosition(mid);
            if (pos >= 0) {
                lo = mid;
                bestPos = pos;
            } else {
                hi = mid - 1;
            }
        }

        System.out.println(lo == 0 ? "0" : lo + " " + (bestPos + 1));
    }

    static void buildHashes() {
        Random rnd = new Random(System.nanoTime());
        long b1 = 2 + Math.floorMod(rnd.nextLong(), M1 - 3);
        long b2 = 2 + Math.floorMod(rnd.nextLong(), M2 - 3);
        h1 = new long[n + 1];
        h2 = new long[n + 1];
        pw1 = new long[n + 1];
        pw2 = new long[n + 1];
        pw1[0] = 1;
        pw2[0] = 1;
        for (int i = 0; i < n; i++) {
            h1[i + 1] = (h1[i] * b1 + a[i]) % M1;
            h2[i + 1] = (h2[i] * b2 + a[i]) % M2;
            pw1[i + 1] = pw1[i] * b1 % M1;
            pw2[i + 1] = pw2[i] * b2 % M2;
        }
    }

    static long windowKey(int from, int len) {
        long x = (h1[from + len] - h1[from] * pw1[len] % M1 + M1) % M1;
        long y = (h2[from + len] - h2[from] * pw2[len] % M2 + M2) % M2;
        return x * M2 + y;
    }

    static int firstPosition(int len) {
        HashMap<Long, int[]> seen = new HashMap<>(2 * (n - len + 1));
        int best = -1;
        for (int i = 0; i + len <= n; i++) {
            long key = windowKey(i, len);
            int[] state = seen.get(key);
            if (state == null) {
                state = new int[]{i, 1, i + len};
                seen.put(key, state);
            } else if (i >= state[2]) {
                state[1]++;
                state[2] = i + len;
            }
            if (state[1] >= k && (best < 0 || state[0] < best)) {
                best = state[0];
            }
        }
        return best;
    }
}