package by.bsuir.dsa.csv2026.gr510902.Коваленко;

import java.io.*;

public class Solution {
  static StreamTokenizer in;

  static int next() throws IOException {
    in.nextToken();
    return (int) in.nval;
  }

  public static void main(String[] args) throws IOException {
    in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
    int n = next(), m = next(), k = 0, crit = 0;
    long[] t = new long[n + 1], es = new long[n + 1], ls = new long[n + 1];
    int[] head = new int[n + 1], nxt = new int[m + 1], to = new int[m + 1], deg = new int[n + 1], q = new int[n];
    for (int v = 1; v <= n; v++) t[v] = next();
    for (int e = 1, a; e <= m; e++) {
      a = next(); to[e] = next(); nxt[e] = head[a]; head[a] = e; deg[to[e]]++;
    }
    for (int v = 1; v <= n; v++) if (deg[v] == 0) q[k++] = v;
    for (int i = 0; i < k; i++)
      for (int e = head[q[i]]; e > 0; e = nxt[e]) {
        es[to[e]] = Math.max(es[to[e]], es[q[i]] + t[q[i]]);
        if (--deg[to[e]] == 0) q[k++] = to[e];
      }
    if (k < n) { System.out.println(-1); return; }
    long total = 0;
    for (int v = 1; v <= n; v++) total = Math.max(total, es[v] + t[v]);
    for (int i = n - 1; i >= 0; i--) {
      long end = total;
      for (int e = head[q[i]]; e > 0; e = nxt[e]) end = Math.min(end, ls[to[e]]);
      ls[q[i]] = end - t[q[i]];
      if (ls[q[i]] == es[q[i]]) crit++;
    }
    System.out.println(total + " " + crit);
  }
}
