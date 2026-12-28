package by.bsuir.dsa.csv2026.gr510901.Гур;

import java.util.Scanner;

public class Solution {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int k = sc.nextInt();
        long h = sc.nextLong();
        int m = sc.nextInt();

        long[] vals = new long[m];
        int[] counts = new int[m];
        int n = 0;
        long maxVal = 0;
        long totalSum = 0;

        for (int i = 0; i < m; i++) {
            vals[i] = sc.nextLong();
            counts[i] = sc.nextInt();
            n += counts[i];
            maxVal = Math.max(maxVal, vals[i]);
            totalSum += vals[i] * counts[i];
        }

        if (k == 1) {
            System.out.println(h + totalSum);
            return;
        }
        if (k >= n) {
            System.out.println(h + maxVal);
            return;
        }

        long[] a = new long[n];
        int idx = 0;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < counts[i]; j++) {
                a[idx++] = vals[i];
            }
        }

        long low = h + maxVal;
        long high = h + totalSum;
        long ans = high;

        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (canSplit(a, n, k, h, mid)) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        System.out.println(ans);
    }

    private static boolean canSplit(long[] a, int n, int k, long h, long x) {
        long limit = x - h;
        long[] pref = new long[2 * n + 1];
        for (int i = 0; i < 2 * n; i++) {
            pref[i + 1] = pref[i] + a[i % n];
        }

        int[] nxt = new int[2 * n + 1];
        int r = 0;
        for (int l = 0; l < 2 * n; l++) {
            if (r < l) r = l;
            while (r < 2 * n && pref[r + 1] - pref[l] <= limit) {
                r++;
            }
            nxt[l] = r;
        }
        nxt[2 * n] = 2 * n;

        int maxLog = 0;
        while ((1 << maxLog) <= k) maxLog++;
        int[][] up = new int[maxLog][2 * n + 1];
        up[0] = nxt;
        for (int j = 1; j < maxLog; j++) {
            for (int i = 0; i <= 2 * n; i++) {
                up[j][i] = up[j - 1][up[j - 1][i]];
            }
        }

        for (int s = 0; s < n; s++) {
            int pos = s;
            int bits = k;
            int j = 0;
            while (bits > 0 && pos < s + n) {
                if ((bits & 1) != 0) {
                    pos = up[j][pos];
                }
                bits >>= 1;
                j++;
            }
            if (pos >= s + n) {
                return true;
            }
        }
        return false;
    }
}