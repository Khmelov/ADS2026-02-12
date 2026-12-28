package by.bsuir.dsa.csv2026.gr510902.Климантович;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        int n = Integer.parseInt(br.readLine().trim());

        long[] b = new long[n + 1];
        b[0] = 0;

        st = new StringTokenizer(br.readLine());
        for (int i = 1; i <= n; i++) {
            b[i] = b[i - 1] + Long.parseLong(st.nextToken());
        }

        int log = 1;
        while ((1 << log) <= n) {
            log++;
        }

        long[][] sparse = new long[log][n + 1];
        for (int i = 1; i <= n; i++) {
            sparse[0][i] = b[i];
        }

        for (int k = 1; k < log; k++) {
            for (int i = 1; i + (1 << k) - 1 <= n; i++) {
                sparse[k][i] = Math.min(sparse[k - 1][i], sparse[k - 1][i + (1 << (k - 1))]);
            }
        }

        int q = Integer.parseInt(br.readLine().trim());
        StringBuilder sb = new StringBuilder();

        for (int qi = 0; qi < q; qi++) {
            st = new StringTokenizer(br.readLine());
            int l = Integer.parseInt(st.nextToken());
            int r = Integer.parseInt(st.nextToken());

            int len = r - l + 1;
            int k = 31 - Integer.numberOfLeadingZeros(len);
            long mn = Math.min(sparse[k][l], sparse[k][r - (1 << k) + 1]);

            long drawdown = Math.max(0L, b[l - 1] - mn);
            sb.append(drawdown).append('\n');
        }

        System.out.print(sb);
    }
}