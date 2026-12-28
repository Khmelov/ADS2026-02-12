package by.bsuir.dsa.csv2026.gr551004.Подвительский;

import org.junit.Test;
import java.io.*;
import java.util.*;
import static org.junit.Assert.*;

public class Solution {
  public static void main(String[] a) throws Exception {
    var st = new StringTokenizer(new String(System.in.readAllBytes()));
    if (!st.hasMoreTokens()) return;
    int n = Integer.parseInt(st.nextToken());
    long m = Long.parseLong(st.nextToken()), L = Long.parseLong(st.nextToken());
    long[] t = new long[n], d = new long[n];
    for (int i = 0; i < n; i++) { t[i] = Long.parseLong(st.nextToken()); d[i] = Long.parseLong(st.nextToken()); }
    int lo = 1, hi = (int) Math.min(n, m), ans = -1;
    while (lo <= hi) {
      int mid = (lo + hi) >>> 1;
      if (ok(mid, t, d, L)) { ans = mid; hi = mid - 1; } else lo = mid + 1;
    }
    System.out.println(ans < 0 ? "IMPOSSIBLE" : ans);
  }

  static boolean ok(int r, long[] t, long[] d, long L) {
    if (r >= t.length) return true;
    long[] h = new long[r];
    for (int i = 0; i < t.length; i++) {
      long s = Math.max(t[i], h[0]);
      if (s - t[i] > L) return false;
      h[0] = s + d[i];
      for (int j = 0, half = r >>> 1; j < half; ) {
        int p = 2 * j + 1;
        if (p + 1 < r && h[p + 1] < h[p]) p++;
        if (h[j] <= h[p]) break;
        long tmp = h[j]; h[j] = h[p]; h[p] = tmp; j = p;
      }
    }
    return true;
  }

  @Test public void t0() throws Exception { c("2", "5 4 3 0 5 1 4 2 6 4 3 6 2"); }
  @Test public void t1() throws Exception { c("1", "1 1 0 0 1"); }
  @Test public void t2() throws Exception { c("IMPOSSIBLE", "4 2 2 0 10 1 10 2 10 3 10"); }
  @Test public void t3() throws Exception { c("3", "5 5 0 0 4 1 4 2 4 4 3 5 2"); }
  @Test public void t4() throws Exception { c("2", "4 4 5 0 7 0 6 1 3 2 4"); }
  @Test public void t5() throws Exception { c("4", "6 10 4 100 3 100 4 100 5 100 2 100 3 100 2"); }
  @Test public void t6() throws Exception { c("3", "6 6 3 0 5 0 5 3 5 3 5 6 5 6 5"); }
  @Test public void t7() throws Exception { c("2", "5 2 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 2000000000 1000000000"); }
  @Test public void t8() throws Exception { c("1", "5 1000000000 0 0 10 10 10 20 10 30 10 40 10"); }
  @Test public void t9() throws Exception { c("7", "24 12 6 0 8 0 7 1 9 1 6 2 5 2 8 3 4 4 6 4 7 5 3 6 9 6 5 15 10 15 10 15 10 15 10 16 8 16 8 17 6 18 5 19 4 25 3 26 2 30 1"); }

  private void c(String e, String s) throws Exception { assertEquals(e, run(s)); }

  private String run(String s) throws Exception {
    var in = new ByteArrayInputStream(s.getBytes());
    var out = new ByteArrayOutputStream();
    var oi = System.in; var oo = System.out;
    System.setIn(in); System.setOut(new PrintStream(out));
    try { main(new String[0]); } finally { System.setIn(oi); System.setOut(oo); }
    return out.toString().trim().replace("\r\n", "\n");
  }
}