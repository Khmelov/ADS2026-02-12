package by.bsuir.dsa.csv2026.gr551004.Харитонов;

import org.junit.Test;
import java.io.*;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {
  static class N implements Comparable<N> {
    long d; int i;
    N(long d, int i) { this.d = d; this.i = i; }
    public int compareTo(N o) { return d != o.d ? Long.compare(d, o.d) : Integer.compare(i, o.i); }
  }
  public static void main(String[] args) throws Exception {
    Scanner sc = new Scanner(System.in);
    if (!sc.hasNextInt()) return;
    int n = sc.nextInt(); long b = sc.nextLong();
    long[] s = new long[n], d = new long[n];
    int[] p = new int[n], x = new int[n];
    boolean[] al = new boolean[n];
    for (int i = 0; i < n; i++) { s[i] = sc.nextLong(); d[i] = sc.nextLong(); p[i] = i - 1; x[i] = i + 1 < n ? i + 1 : -1; al[i] = true; }
    PriorityQueue<N> pq = new PriorityQueue<>();
    for (int i = 1; i + 1 < n; i++) if (s[i - 1] == s[i + 1]) pq.add(new N(d[i], i));
    int r = n; long t = 0;
    while (!pq.isEmpty()) {
      N top = pq.poll(); int i = top.i;
      if (!al[i] || d[i] != top.d) continue;
      int l = p[i], k = x[i];
      if (l == -1 || k == -1 || s[l] != s[k]) continue;
      if (t + d[i] > b) break;
      t += d[i]; d[l] += d[i] + d[k]; al[i] = al[k] = false; r -= 2;
      int kk = x[k]; x[l] = kk; if (kk != -1) p[kk] = l;
      int ll = p[l]; if (ll != -1 && kk != -1 && s[ll] == s[kk]) pq.add(new N(d[l], l));
    }
    System.out.println(r + " " + t);
  }
  private String run(String input) throws Exception {
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    InputStream oldIn = System.in; PrintStream oldOut = System.out;
    System.setIn(in); System.setOut(new PrintStream(out));
    try { main(new String[0]); } finally { System.setIn(oldIn); System.setOut(oldOut); }
    return out.toString().trim().replace("\r\n", "\n");
  }
  @Test public void testExample1() throws Exception {
    String input = """
            7 10
            1 100
            2 4
            1 50
            2 3
            1 2
            2 6
            1 80
            """;
    assertEquals("""
3 6
""", run(input) + "\n");
  }
  @Test public void testExample2() throws Exception {
    String input = """
            1 0
            42 500
            """;
    assertEquals("""
1 0
""", run(input) + "\n");
  }
  @Test public void testExample3() throws Exception {
    String input = """
            2 1000
            1 10
            2 20
            """;
    assertEquals("""
2 0
""", run(input) + "\n");
  }
  @Test public void testExample4() throws Exception {
    String input = """
            5 0
            1 10
            2 1
            1 10
            2 2
            1 10
            """;
    assertEquals("""
5 0
""", run(input) + "\n");
  }
  @Test public void testExample5() throws Exception {
    String input = """
            5 100
            1 10
            2 2
            3 1
            4 3
            5 20
            """;
    assertEquals("""
5 0
""", run(input) + "\n");
  }
  @Test public void testExample6() throws Exception {
    String input = """
            7 5
            1 100
            2 4
            1 50
            2 3
            1 2
            2 6
            1 80
            """;
    assertEquals("""
5 2
""", run(input) + "\n");
  }
  @Test public void testExample7() throws Exception {
    String input = """
            7 100
            1 10
            2 2
            1 3
            2 4
            1 5
            2 6
            1 7
            """;
    assertEquals("""
1 15
""", run(input) + "\n");
  }
  @Test public void testExample8() throws Exception {
    String input = """
            7 20
            1000000000 5
            2 5
            1000000000 5
            3 5
            1000000000 5
            4 5
            1000000000 5
            """;
    assertEquals("""
1 15
""", run(input) + "\n");
  }
  @Test public void testExample9() throws Exception {
    String input = """
            5 2500000000
            1 1000000000
            2 500000000
            1 1000000000
            2 700000000
            1 1000000000
            """;
    assertEquals("""
1 1200000000
""", run(input) + "\n");
  }
  @Test public void testExample10() throws Exception {
    String input = """
            9 100000000000000
            1 1000000000
            2 999999999
            1 1000000000
            2 999999998
            1 1000000000
            2 999999997
            1 1000000000
            2 999999996
            1 1000000000
            """;
    assertEquals("""
1 3999999990
""", run(input) + "\n");
  }
}