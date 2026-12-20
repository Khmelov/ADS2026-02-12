package by.bsuir.dsa.csv2026.gr551002.Бруцкий;

import java.io.*;
import java.util.*;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        long p = Long.parseLong(st.nextToken());

        int[] a = new int[n];
        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < n; i++) {
            a[i] = Integer.parseInt(st.nextToken());
        }

        Arrays.sort(a);

        long[] pref = new long[n + 1];
        for (int i = 0; i < n; i++) {
            pref[i + 1] = pref[i] + a[i];
        }

        long minCost = calcCost(a, pref, n, p, 0);
        int bestT = 0;

        for (int i = 0; i < n; i++) {
            if (i == 0 || a[i] != a[i - 1]) {
                long cost = calcCost(a, pref, n, p, a[i]);
                if (cost < minCost) { 
                    minCost = cost;
                    bestT = a[i];
                }
            }
        }

        System.out.println(bestT);
    }


    private static int upperBound(int[] a, int n, int T) {
        int lo = 0, hi = n;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1; 
            if (a[mid] <= T) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    private static long calcCost(int[] a, long[] pref, int n, long p, int T) {
        int k = upperBound(a, n, T);       
        long costLe = pref[k];
        long costGt = (long)(n - k) * ((long)T + p);
        return costLe + costGt;
    }
}