package by.bsuir.dsa.csv2026.gr551002.Ермаков;

import java.io.*;
import java.util.*;

public class Solution {
    // Exact for integers up to 2^53, the input never exceeds 10^12.
    private static long nextLong(StreamTokenizer in) throws IOException {
        in.nextToken();
        return (long) in.nval;
    }

    public static void main(String[] args) throws IOException {
        // Created inside main: no state is shared between repeated runs.
        StreamTokenizer in = new StreamTokenizer(
                new BufferedReader(new InputStreamReader(System.in)));

        long size = nextLong(in);
        int n = (int) nextLong(in);
        long[][] parts = new long[n][2];
        for (int i = 0; i < n; i++) {
            parts[i][0] = nextLong(in);
            parts[i][1] = nextLong(in);
        }
        Arrays.sort(parts, Comparator.comparingLong((long[] p) -> p[0]));

        StringBuilder gaps = new StringBuilder();
        int count = 0;
        long missing = 0;
        long next = 0; // first byte not covered so far

        for (long[] p : parts) {
            if (p[0] > next) {
                gaps.append(next).append(' ').append(p[0] - 1).append('\n');
                count++;
                missing += p[0] - next;
            }
            next = Math.max(next, p[1] + 1);
        }
        if (next < size) {
            gaps.append(next).append(' ').append(size - 1).append('\n');
            count++;
            missing += size - next;
        }

        System.out.println(count + " " + missing);
        System.out.print(gaps);
        System.out.flush();
    }
}