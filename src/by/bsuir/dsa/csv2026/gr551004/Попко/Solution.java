package by.bsuir.dsa.csv2026.gr551004.Попко;

import java.io.BufferedInputStream;
import java.util.Scanner;

public class Solution {
    public static void main(String[] args) {
        Scanner in = new Scanner(new BufferedInputStream(System.in));
        int n = in.nextInt();
        int k = in.nextInt();
        int[] a = new int[n];
        long sum = 0;
        for (int i = 0; i < n; i++) {
            a[i] = in.nextInt();
            if (i < k) sum += a[i];
        }
        long best = sum;
        int start = 1;
        for (int i = 1; i < n; i++) {
            sum -= a[i - 1];
            sum += a[(i + k - 1) % n];
            if (sum > best) {
                best = sum;
                start = i + 1;
            }
        }
        System.out.println(best + " " + start);
    }
}