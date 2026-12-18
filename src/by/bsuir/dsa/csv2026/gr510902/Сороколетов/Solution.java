package by.bsuir.dsa.csv2026.gr510902.Сороколетов;

import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.PriorityQueue;
import static org.junit.Assert.assertEquals;

public class Solution {
  private static final class HeapEntry implements Comparable<HeapEntry> {
    final int group, node, version;
    final long key;
    HeapEntry(long a, long b, int node, int version) {
      this.group = (b >= a) ? 0 : 1;
      this.key = (b >= a) ? a : -b;
      this.node = node;
      this.version = version;
    }
    @Override public int compareTo(HeapEntry o) {
      if (group != o.group) return Integer.compare(group, o.group);
      if (key != o.key) return Long.compare(key, o.key);
      return Integer.compare(node, o.node);
    }
  }

  private static int find(int[] dsu, int x) {
    int r = x;
    while (dsu[r] != r) r = dsu[r];
    while (dsu[x] != r) { int nx = dsu[x]; dsu[x] = r; x = nx; }
    return r;
  }

  public static long solve(int n, int[] parent, long[] a, long[] b) {
    if (n <= 0) return 0L;
    long[] ca = a.clone(), cb = b.clone();
    int[] dsu = new int[n + 1], ver = new int[n + 1];
    boolean[] alive = new boolean[n + 1];
    for (int i = 1; i <= n; i++) { dsu[i] = i; alive[i] = true; }
    PriorityQueue<HeapEntry> pq = new PriorityQueue<>(Math.max(1, n));
    for (int i = 2; i <= n; i++) pq.add(new HeapEntry(ca[i], cb[i], i, 0));

    while (!pq.isEmpty()) {
      HeapEntry e = pq.poll();
      int u = e.node;
      if (!alive[u] || ver[u] != e.version) continue;
      int p = find(dsu, parent[u]);
      long a1 = ca[p], b1 = cb[p], a2 = ca[u], b2 = cb[u];
      if (a2 >= b1) { ca[p] = a1 + (a2 - b1); cb[p] = b2; }
      else { ca[p] = a1; cb[p] = b2 + (b1 - a2); }
      alive[u] = false;
      dsu[u] = p;
      if (p != 1) pq.add(new HeapEntry(ca[p], cb[p], p, ++ver[p]));
    }
    return ca[1];
  }

  private static final class FastScanner {
    private final InputStream in;
    private final byte[] buf = new byte[1 << 16];
    private int ptr, len;
    FastScanner(InputStream in) { this.in = new BufferedInputStream(in, 1 << 16); }
    private int read() throws IOException {
      if (ptr >= len) { len = in.read(buf); ptr = 0; if (len <= 0) return -1; }
      return buf[ptr++];
    }
    boolean hasNext() throws IOException {
      int c;
      while ((c = read()) != -1) if (c > ' ') { ptr--; return true; }
      return false;
    }
    long nextLong() throws IOException {
      int c = read();
      while (c != -1 && c <= ' ') c = read();
      long s = 1, v = 0;
      if (c == '-') { s = -1; c = read(); }
      while (c > ' ') { v = v * 10 + (c - '0'); c = read(); }
      return v * s;
    }
  }

  public static void main(String[] args) throws IOException {
    FastScanner fs = new FastScanner(System.in);
    if (!fs.hasNext()) return;
    int n = (int) fs.nextLong();
    int[] p = new int[n + 1];
    long[] a = new long[n + 1], b = new long[n + 1];
    for (int i = 1; i <= n; i++) {
      p[i] = (int) fs.nextLong();
      a[i] = fs.nextLong();
      b[i] = fs.nextLong();
    }
    System.out.println(solve(n, p, a, b));
  }

  private String run(String input) throws Exception {
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    System.setIn(in);
    System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    try { main(new String[0]); } finally { System.setIn(oldIn); System.setOut(oldOut); }
    return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
  }

  @Test(timeout = 2000)
  public void testCase01() throws Exception {
    assertEquals("10", run("""
5
0 2 2
1 10 0
1 5 0
2 0 20
1 12 0
"""));
  }

  @Test(timeout = 2000)
  public void testCase02() throws Exception {
    assertEquals("14", run("""
4
0 4 1
1 6 2
2 5 5
3 7 0
"""));
  }

  @Test(timeout = 2000)
  public void testCase03() throws Exception {
    assertEquals("100", run("""
1
0 100 40
"""));
  }

  @Test(timeout = 2000)
  public void testCase04() throws Exception {
    assertEquals("8", run("""
12
0 0 0
1 5 5
1 5 5
2 3 7
2 7 3
3 0 10
3 10 0
4 4 4
5 2 6
6 6 2
7 1 1
8 8 0
"""));
  }

  @Test(timeout = 2000)
  public void testCase05() throws Exception {
    assertEquals("13", run("""
15
0 7 7
11 39 39
2 46 36
8 2 33
9 26 11
5 49 4
4 10 6
12 11 1
10 43 50
1 33 40
10 3 48
1 13 42
14 45 0
12 40 7
13 0 200
"""));
  }

  @Test(timeout = 2000)
  public void testCase06() throws Exception {
    assertEquals("10000000000", run("""
10
0 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
1 1000000000 0
"""));
  }

  @Test(timeout = 2000)
  public void testCase07() throws Exception {
    assertEquals("2031219365", run("""
25
0 98815077 327170396
3 367386864 77610072
4 946494417 40780303
5 256159453 177170819
6 974691090 735899343
7 87403143 321423034
8 876368336 595465962
9 65518071 699625929
10 588992650 26991135
11 985601665 126341038
12 122446976 659126649
13 661651600 776687327
14 989526356 614111430
15 35710446 555743699
16 436881315 197818138
17 835848852 70865827
18 182803918 113497931
19 200766018 32842208
20 722427226 842671862
21 943022065 561012771
22 861735482 674999308
23 66332303 813246413
24 231918123 711933516
25 213931286 609967664
1 682668185 118488850
"""));
  }

  @Test(timeout = 2000)
  public void testCase08() throws Exception {
    assertEquals("1301864806", run("""
25
0 337228373 486447171
1 961696412 742719693
1 657341323 788608017
1 230898123 929618530
1 199248931 900981124
1 695264363 315239687
1 57852352 980154707
1 326316410 932112621
1 406153311 222972282
1 724710341 738713272
1 654387514 361068248
1 666133781 186455252
1 186084622 215046383
1 780119085 753405323
1 546276821 433572559
1 765085708 816018360
1 849460833 133517073
1 581898114 281441454
1 789107774 151176397
1 386273123 375748877
1 656976847 792718538
1 674699826 62150555
1 684085368 221548327
1 774266628 742697898
1 576663163 364382547
"""));
  }

  @Test(timeout = 2000)
  public void testCase09() throws Exception {
    assertEquals("793336494", run("""
30
0 793336494 7956225
1 1849501 949334963
2 461054146 258183403
3 47411054 316173656
1 985797334 324767979
2 906815405 2638285
1 2714896 848437752
5 857238023 488644430
6 435006668 474840081
6 637657383 617597113
5 846621639 5095032
10 4302103 896051484
11 641709651 403658675
5 466357057 985772342
7 947499371 131643458
4 883292690 5863596
10 4386328 929126476
8 173079037 582711251
3 180530058 261720842
12 204100525 750988314
20 989178793 393775
9 3079587 832532445
9 267438347 784414462
20 599272464 565730031
9 228673440 517712442
13 823582173 3175119
24 3345204 785324236
20 453286898 514745139
26 355761040 295961621
14 573849592 576784235
"""));
  }

  @Test(timeout = 2000)
  public void testCase10() throws Exception {
    assertEquals("780446640", run("""
40
0 780446640 627594505
38 424911779 176191517
40 835659899 585441351
22 236768906 590985702
11 111037332 256866974
9 143518313 395900274
27 807436899 872645938
16 457239680 97287212
27 812547184 327450222
8 655226390 16619481
28 385025428 80755547
28 95798314 917059092
7 152835814 74582804
39 134958089 944787635
40 297214663 186068855
1 284936215 755971124
38 444011521 372602819
39 48181266 186492636
10 719369807 482957917
11 276290653 68799891
7 221261128 100912452
32 969031283 764479631
1 438484173 393689645
10 691562289 519923332
29 939115172 365380765
12 517898736 693717850
23 218805331 9231179
16 52410466 67456065
23 334586994 219427643
25 948702362 608285671
30 900859740 596668512
29 390692085 684738845
22 325522194 901712882
21 149105161 860876519
9 456285043 488146774
30 871811294 856267193
12 781271443 297211109
8 89915911 294323331
25 490192852 600005568
32 483494337 629797469
"""));
  }
}
