package by.bsuir.dsa.csv2026.gr551002.Гиржон;

import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static org.junit.Assert.assertEquals;

public class Solution {
  public static void main(String[] args) throws IOException {
    StreamTokenizer in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
    int n = nextInt(in), m = nextInt(in);
    int[] cost = new int[n];
    for (int i = 0; i < n; i++) cost[i] = nextInt(in);

    int[] head = new int[n], revHead = new int[n];
    Arrays.fill(head, -1);
    Arrays.fill(revHead, -1);
    int[] edgeU = new int[m], edgeV = new int[m], next = new int[m], revNext = new int[m];
    for (int i = 0; i < m; i++) {
      int u = nextInt(in) - 1, v = nextInt(in) - 1;
      edgeU[i] = u; edgeV[i] = v;
      next[i] = head[u]; head[u] = i;
      revNext[i] = revHead[v]; revHead[v] = i;
    }

    // 1-й проход Косарайю (итеративный DFS по G)
    boolean[] vis = new boolean[n];
    int[] order = new int[n], stack = new int[n], curEdge = new int[n];
    int orderSize = 0;
    for (int s = 0; s < n; s++) {
      if (vis[s]) continue;
      int top = 0;
      vis[s] = true; stack[top] = s; curEdge[top++] = head[s];
      while (top > 0) {
        int u = stack[top - 1], e = curEdge[top - 1];
        if (e != -1) {
          curEdge[top - 1] = next[e];
          int v = edgeV[e];
          if (!vis[v]) { vis[v] = true; stack[top] = v; curEdge[top++] = head[v]; }
        } else {
          top--;
          order[orderSize++] = u;
        }
      }
    }

    // 2-й проход Косарайю (итеративный обход по G^T)
    int[] comp = new int[n], minCost = new int[n];
    Arrays.fill(comp, -1);
    int compCount = 0;
    for (int idx = n - 1; idx >= 0; idx--) {
      int s = order[idx];
      if (comp[s] != -1) continue;
      int cid = compCount++, best = cost[s], top = 0;
      comp[s] = cid; stack[top++] = s;
      while (top > 0) {
        int u = stack[--top];
        if (cost[u] < best) best = cost[u];
        for (int e = revHead[u]; e != -1; e = revNext[e]) {
          int v = edgeU[e];
          if (comp[v] == -1) { comp[v] = cid; stack[top++] = v; }
        }
      }
      minCost[cid] = best;
    }

    boolean[] hasIn = new boolean[compCount];
    for (int i = 0; i < m; i++) {
      if (comp[edgeU[i]] != comp[edgeV[i]]) hasIn[comp[edgeV[i]]] = true;
    }
    int seedCount = 0;
    long totalCost = 0L;
    for (int c = 0; c < compCount; c++) {
      if (!hasIn[c]) { seedCount++; totalCost += minCost[c]; }
    }
    System.out.println(seedCount + " " + totalCost);
  }

  private static int nextInt(StreamTokenizer in) throws IOException {
    in.nextToken();
    return (int) in.nval;
  }

  private String run(String input) throws Exception {
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    System.setIn(in);
    System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    try { main(new String[0]); }
    finally { System.setIn(oldIn); System.setOut(oldOut); }
    return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
  }

  @Test(timeout = 5000)
  public void test0() throws Exception { assertEquals("2 30", run("5 5\n50 20 80 10 30\n1 2\n2 1\n2 3\n4 5\n5 4")); }
  @Test(timeout = 5000)
  public void test1() throws Exception { assertEquals("2 200", run("4 4\n100 5 100 100\n1 2\n2 3\n3 2\n4 3")); }
  @Test(timeout = 5000)
  public void test2() throws Exception { assertEquals("1 1000000000", run("1 0\n1000000000")); }
  @Test(timeout = 5000)
  public void test3() throws Exception { assertEquals("4 110", run("5 6\n15 25 30 5 40\n1 1\n2 2\n2 2\n3 4\n3 4\n4 4")); }
  @Test(timeout = 5000)
  public void test4() throws Exception { assertEquals("1 12", run("8 10\n90 45 12 77 12 63 18 54\n1 2\n2 3\n3 4\n4 5\n5 6\n6 7\n7 8\n8 1\n3 6\n7 2")); }
  @Test(timeout = 5000)
  public void test5() throws Exception { assertEquals("3 80", run("7 8\n10 50 20 100 1 1 1\n1 4\n2 4\n3 5\n4 5\n4 6\n5 7\n6 7\n1 6")); }
  @Test(timeout = 5000)
  public void test6() throws Exception { assertEquals("5 4499999999", run("10 8\n1000000000 999999999 1000000000 800000000 900000000 1000000000 700000000 950000000 1000000000 1000000000\n1 2\n2 1\n2 3\n4 5\n5 4\n6 7\n7 8\n8 6")); }
  @Test(timeout = 5000)
  public void test7() throws Exception { assertEquals("3 130", run("12 17\n100 50 5 60 40 25 35 10 80 15 70 20\n1 2\n1 3\n3 2\n3 4\n4 3\n7 8\n8 9\n9 7\n7 7\n9 5\n5 6\n6 5\n5 6\n6 10\n10 11\n11 10\n12 12")); }
  @Test(timeout = 5000)
  public void test8() throws Exception {
    assertEquals("2 3385", run("""
60 110
4909 2433 2432 3340 3941 3933 2512 2974 2380 1483 2837 2405 1067 4117 4480 1797 2883 4467 2103 855 2974 1116 74 2501 921 227 1674 4086 885 2281 2036 4193 2036 1864 810 3842 415 4787 3307 3981 4163 2331 3588 731 4825 984 3573 2269 4133 3202 3508 1141 1477 1583 953 316 4988 4908 1082 2848
15 11
42 49
42 43
17 13
5 14
12 17
34 20
49 49
54 55
42 46
33 38
32 41
43 49
23 24
55 51
25 21
47 50
25 21
25 30
14 15
22 30
15 18
32 33
12 30
4 7
1 8
14 40
32 39
13 21
3 4
52 57
36 37
4 9
5 10
10 10
3 9
54 60
12 13
31 37
53 56
31 32
15 20
49 49
5 1
4 15
14 19
11 12
49 32
15 16
21 24
35 38
2 3
52 53
55 58
44 47
45 41
11 12
60 53
32 36
53 52
33 34
26 29
32 40
23 42
34 35
44 22
16 11
22 23
40 31
7 6
51 12
13 14
22 24
44 50
15 17
15 25
59 55
44 45
21 22
53 54
51 52
53 58
1 2
34 32
53 31
35 31
24 25
22 27
3 6
21 30
54 59
34 43
1 33
43 50
25 28
43 44
22 26
16 19
3 8
4 5
45 48
23 29
33 32
41 42
54 57
13 12
45 43
3 11
4 9
42 46
"""));
  }
  @Test(timeout = 5000)
  public void test9() throws Exception {
    assertEquals("11 6653666723", run("""
150 199
783248251 603544294 524148808 596255641 592551924 602855614 744335586 504494370 601172694 969246274 522462303 808962747 925650712 846312458 681472580 501994405 831563786 719297915 887547177 793476690 997223895 980854538 656483360 820714918 663209751 689203050 537601194 887079236 655462913 990001372 742210666 769614121 830728231 605162735 615352170 504238820 815628536 535440602 867654818 735901505 995122552 997614987 963199150 693799819 931261655 596219223 645844455 578988579 756396241 861677848 875611110 888803353 789959992 659184227 831698923 964496579 887862620 597304438 569029591 585668612 905316492 703847378 807590789 690355204 868860992 830496053 980291386 848507343 829456321 576907954 587858352 997426062 713228478 586121453 642918320 512950145 654300926 555205018 542789285 950807129 950160731 881509882 913512142 614309696 909435327 934373438 800744410 993116631 541264540 885940628 613197144 740677652 665702219 589638960 974558677 833160797 656122826 929918853 769877414 765134077 978509046 993658813 764840176 844206719 974445227 953482989 716640116 724230140 867471504 610370639 670384519 582379954 712163781 677741627 623897779 749238064 571339421 701147338 534342670 507061628 850933063 528708412 740036401 677255618 520904451 749973071 840375550 748821786 609712599 602971684 681100814 749088504 738023793 719823253 976643248 739852789 560772477 670052709 722251785 753524489 739121274 648499947 600387350 655956637 731409646 972415594 946137764 864258207 667826894 880470260
125 28
89 44
28 93
2 24
82 82
84 104
99 140
117 65
76 60
4 117
20 64
101 35
114 56
70 109
6 19
28 131
12 110
105 107
106 118
66 88
30 71
20 118
67 73
20 130
52 25
98 99
69 95
109 56
12 150
78 4
123 72
3 107
150 61
137 126
108 58
8 3
86 45
72 37
148 29
11 1
93 109
18 130
31 149
142 148
85 67
83 142
81 73
43 40
99 47
1 26
59 102
22 50
126 121
106 14
87 52
44 2
50 64
56 48
133 106
96 122
48 34
95 62
65 83
19 140
20 101
27 139
32 147
127 70
137 92
90 113
8 31
121 39
111 32
99 98
122 122
149 21
107 25
92 75
6 5
50 112
23 97
107 42
114 122
68 87
103 46
76 53
113 98
128 38
37 111
42 57
48 124
109 128
101 146
100 28
19 113
15 94
17 136
19 116
90 31
53 74
144 144
130 43
16 6
141 7
7 30
54 23
35 112
102 135
126 105
129 15
104 53
128 131
125 100
109 93
62 86
40 134
148 123
15 12
28 100
113 66
45 145
140 90
119 129
147 69
116 6
42 121
121 68
135 13
106 50
42 132
97 89
21 55
34 125
94 15
150 100
26 85
130 112
55 82
11 32
146 18
13 17
100 127
116 90
90 16
24 11
79 141
127 28
137 42
90 149
145 54
136 81
74 150
12 84
94 12
73 103
91 79
80 91
133 20
10 101
146 35
52 75
120 58
87 33
77 63
41 78
39 57
88 116
105 105
71 41
38 114
25 137
84 76
113 88
112 10
55 116
58 119
12 84
150 120
39 132
8 57
108 110
38 49
61 74
74 115
48 96
104 94
75 107
20 133
119 110
122 122
63 77
64 20
112 22
46 59
40 20
29 80
105 8
128 106
53 108
"""));
  }
}