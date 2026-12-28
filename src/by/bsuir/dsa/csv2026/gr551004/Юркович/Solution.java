package by.bsuir.dsa.csv2026.gr551004.Юркович;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {
    static int size;
    static int[] matched;
    static int[] openL;
    static int[] closeR;

    static void build(String s) {
        int n = s.length();
        size = 1;
        while (size < n) {
            size <<= 1;
        }
        matched = new int[2 * size];
        openL = new int[2 * size];
        closeR = new int[2 * size];

        for (int i = 0; i < n; i++) {
            if (s.charAt(i) == 'L') {
                openL[size + i] = 1;
            } else {
                closeR[size + i] = 1;
            }
        }
        for (int i = size - 1; i > 0; i--) {
            pull(i);
        }
    }

    static void pull(int i) {
        int l = i << 1;
        int r = l | 1;
        int k = Math.min(openL[l], closeR[r]);
        matched[i] = matched[l] + matched[r] + k;
        openL[i] = openL[l] + openL[r] - k;
        closeR[i] = closeR[l] + closeR[r] - k;
    }

    static void update(int idx) {
        int pos = size + idx - 1;
        if (openL[pos] == 1) {
            openL[pos] = 0;
            closeR[pos] = 1;
        } else {
            openL[pos] = 1;
            closeR[pos] = 0;
        }
        pos >>= 1;
        while (pos > 0) {
            pull(pos);
            pos >>= 1;
        }
    }

    static int query(int l, int r) {
        int lm = 0, lo = 0, lc = 0;
        int rm = 0, ro = 0, rc = 0;
        l += size - 1;
        r += size - 1;

        while (l <= r) {
            if ((l & 1) == 1) {
                int k = Math.min(lo, closeR[l]);
                lm = lm + matched[l] + k;
                lo = lo + openL[l] - k;
                lc = lc + closeR[l] - k;
                l++;
            }
            if ((r & 1) == 0) {
                int k = Math.min(openL[r], rc);
                rm = matched[r] + rm + k;
                ro = openL[r] + ro - k;
                rc = closeR[r] + rc - k;
                r--;
            }
            l >>= 1;
            r >>= 1;
        }

        int k = Math.min(lo, rc);
        return 2 * (lm + rm + k);
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line = br.readLine();
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        StringTokenizer st = new StringTokenizer(line);
        String s = st.nextToken();
        int m = Integer.parseInt(st.nextToken());
        build(s);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < m; i++) {
            String op = st.nextToken();
            if (op.equals("U")) {
                int idx = Integer.parseInt(st.nextToken());
                update(idx);
            } else if (op.equals("Q")) {
                int l = Integer.parseInt(st.nextToken());
                int r = Integer.parseInt(st.nextToken());
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(query(l, r));
            }
        }
        System.out.println(out.toString());
    }
}