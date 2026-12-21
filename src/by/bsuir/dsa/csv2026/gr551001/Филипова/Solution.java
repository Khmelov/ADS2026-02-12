package by.bsuir.dsa.csv2026.gr551001.Филипова;

import java.io.BufferedInputStream;
import java.io.IOException;

public class Solution {
    private static final long MOD1 = 1_000_000_007L;
    private static final long MOD2 = 1_000_000_009L;
    private static final long BASE1 = 911_382_323L;
    private static final long BASE2 = 972_663_749L;

    public static void main(String[] args) throws Exception {
        FastScanner scanner = new FastScanner();

        int n = scanner.nextInt();
        int q = scanner.nextInt();

        String[] strings = new String[n];
        int maxLength = 0;

        for (int i = 0; i < n; i++) {
            strings[i] = scanner.next();
            maxLength = Math.max(maxLength, strings[i].length());
        }

        long[] pow1 = new long[maxLength + 1];
        long[] pow2 = new long[maxLength + 1];
        pow1[0] = 1;
        pow2[0] = 1;

        for (int i = 1; i <= maxLength; i++) {
            pow1[i] = (pow1[i - 1] * BASE1) % MOD1;
            pow2[i] = (pow2[i - 1] * BASE2) % MOD2;
        }

        long[][] prefix1 = new long[n][];
        long[][] prefix2 = new long[n][];

        for (int i = 0; i < n; i++) {
            int length = strings[i].length();
            prefix1[i] = new long[length + 1];
            prefix2[i] = new long[length + 1];

            for (int j = 0; j < length; j++) {
                long value = strings[i].charAt(j) + 1L;

                prefix1[i][j + 1] =
                        (prefix1[i][j] * BASE1 + value) % MOD1;
                prefix2[i][j + 1] =
                        (prefix2[i][j] * BASE2 + value) % MOD2;
            }
        }

        StringBuilder answer = new StringBuilder();

        for (int i = 0; i < q; i++) {
            int string1 = scanner.nextInt() - 1;
            int left1 = scanner.nextInt() - 1;
            int right1 = scanner.nextInt();

            int string2 = scanner.nextInt() - 1;
            int left2 = scanner.nextInt() - 1;
            int right2 = scanner.nextInt();

            int length1 = right1 - left1;
            int length2 = right2 - left2;

            boolean equal = length1 == length2;

            if (equal) {
                long hash1a = getHash(prefix1[string1], left1, right1, pow1, MOD1);
                long hash1b = getHash(prefix1[string2], left2, right2, pow1, MOD1);

                long hash2a = getHash(prefix2[string1], left1, right1, pow2, MOD2);
                long hash2b = getHash(prefix2[string2], left2, right2, pow2, MOD2);

                equal = hash1a == hash1b && hash2a == hash2b;
            }

            answer.append(equal ? "YES" : "NO").append('\n');
        }

        System.out.print(answer);
    }

    // Границы [left, right) — левая включена, правая не включена.
    private static long getHash(
            long[] prefix,
            int left,
            int right,
            long[] powers,
            long mod
    ) {
        long result = prefix[right] - (prefix[left] * powers[right - left]) % mod;
        if (result < 0) {
            result += mod;
        }
        return result;
    }

    private static class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buffer = new byte[1 << 16];
        private int pointer = 0;
        private int length = 0;

        private int read() throws IOException {
            if (pointer >= length) {
                length = in.read(buffer);
                pointer = 0;
                if (length <= 0) {
                    return -1;
                }
            }
            return buffer[pointer++];
        }

        String next() throws IOException {
            StringBuilder result = new StringBuilder();
            int c;

            do {
                c = read();
            } while (c != -1 && Character.isWhitespace(c));

            while (c != -1 && !Character.isWhitespace(c)) {
                result.append((char) c);
                c = read();
            }

            return result.toString();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }
    }
}