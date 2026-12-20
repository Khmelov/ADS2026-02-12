package by.bsuir.dsa.csv2026.gr510902.Кудан;

import java.io.*;
import java.util.*;

public class Solution {
  static StreamTokenizer in;

  static long next() throws IOException {
    in.nextToken();
    return (long) in.nval;
  }

  public static void main(String[] args) throws IOException {
    in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
    int n = (int) next(), m = (int) next(), D = 100000;
    long[] cap = new long[D + 1];
    cap[0] = next();
    long[][] inv = new long[n][];
    for (int i = 0; i < n; i++) inv[i] = new long[] {next(), next()};
    for (int j = 0; j < m; j++) cap[(int) next()] += next();
    for (int t = 0; t <= D; t++) {
      if (t > 0) cap[t] += cap[t - 1];
      if (cap[t] < 0) {
        System.out.println("-1 " + t);
        return;
      }
    }
    for (int t = D - 1; t >= 0; t--) cap[t] = Math.min(cap[t], cap[t + 1]);
    Arrays.sort(inv, (a, b) -> Long.compare(a[0], b[0]));
    PriorityQueue<Long> paid = new PriorityQueue<>(Collections.reverseOrder());
    long total = 0;
    for (long[] x : inv) {
      paid.add(x[1]);
      total += x[1];
      if (total > cap[(int) x[0]]) total -= paid.poll();
    }
    System.out.println(paid.size() + " " + total);
  }
}