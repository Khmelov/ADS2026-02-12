package by.bsuir.dsa.csv2026.gr551003.Юркевич;

import java.io.*;

import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StreamTokenizer in = new StreamTokenizer(br);
        StringBuilder out = new StringBuilder();

        in.nextToken();
        int n = (int) in.nval;
        in.nextToken();
        long T = (long) in.nval;

        long[] tq = new long[n];
        long[] vq = new long[n];
        int head = 0, tail = 0;

        for (int i = 0; i < n; i++) {
            in.nextToken();
            long t = (long) in.nval;
            in.nextToken();
            long v = (long) in.nval;

            while (head < tail && tq[head] < t - T) {
                head++;
            }
            while (head < tail && vq[tail - 1] <= v) {
                tail--;
            }
            tq[tail] = t;
            vq[tail] = v;
            tail++;

            out.append(vq[head]).append('\n');
        }

        System.out.print(out);
    }
}

