package by.bsuir.dsa.csv2026.gr551004.Атик;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static long[] sum, max;
    static int n;

    static void build(int v, int tl, int tr, long[] a) {
        if (tl == tr) { sum[v] = max[v] = a[tl]; return; }
        int tm = (tl + tr) >>> 1;
        build(v << 1, tl, tm, a);
        build(v << 1 | 1, tm + 1, tr, a);
        sum[v] = sum[v << 1] + sum[v << 1 | 1];
        max[v] = Math.max(max[v << 1], max[v << 1 | 1]);
    }

    static void add(int v, int tl, int tr, int pos, long delta) {
        if (tl == tr) { sum[v] += delta; max[v] += delta; return; }
        int tm = (tl + tr) >>> 1;
        if (pos <= tm) add(v << 1, tl, tm, pos, delta);
        else add(v << 1 | 1, tm + 1, tr, pos, delta);
        sum[v] = sum[v << 1] + sum[v << 1 | 1];
        max[v] = Math.max(max[v << 1], max[v << 1 | 1]);
    }

    static int findFirst(int v, int tl, int tr, int l, int r, long req) {
        if (tl > r || tr < l || max[v] < req) return -1;
        if (tl == tr) return tl;
        int tm = (tl + tr) >>> 1;
        int res = findFirst(v << 1, tl, tm, l, r, req);
        return res != -1 ? res : findFirst(v << 1 | 1, tm + 1, tr, l, r, req);
    }

    static void query(int v, int tl, int tr, int l, int r, long[] out) {
        if (tl > r || tr < l) return;
        if (l <= tl && tr <= r) {
            out[0] += sum[v];
            if (max[v] > out[1]) out[1] = max[v];
            return;
        }
        int tm = (tl + tr) >>> 1;
        query(v << 1, tl, tm, l, r, out);
        query(v << 1 | 1, tm + 1, tr, l, r, out);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());

        long[] a = new long[n + 1];
        st = new StringTokenizer("");
        for (int i = 1; i <= n; i++) {
            while (!st.hasMoreTokens()) st = new StringTokenizer(br.readLine());
            a[i] = Long.parseLong(st.nextToken());
        }

        sum = new long[4 * n + 1];
        max = new long[4 * n + 1];
        build(1, 1, n, a);

        HashMap<Integer, long[]> active = new HashMap<>();
        long[] res = new long[2];
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < q; i++) {
            st = new StringTokenizer(br.readLine());
            char t = st.nextToken().charAt(0);
            if (t == 'A') {
                int id = Integer.parseInt(st.nextToken());
                long req = Long.parseLong(st.nextToken());
                int l = Integer.parseInt(st.nextToken());
                int r = Integer.parseInt(st.nextToken());
                int node = findFirst(1, 1, n, l, r, req);
                if (node != -1) {
                    add(1, 1, n, node, -req);
                    active.put(id, new long[]{node, req});
                }
                sb.append(node).append('\n');
            } else if (t == 'F') {
                int id = Integer.parseInt(st.nextToken());
                long[] prev = active.remove(id);
                if (prev != null) add(1, 1, n, (int) prev[0], prev[1]);
            } else {
                int l = Integer.parseInt(st.nextToken());
                int r = Integer.parseInt(st.nextToken());
                res[0] = res[1] = 0L;
                query(1, 1, n, l, r, res);
                sb.append(res[0]).append(' ').append(res[1]).append('\n');
            }
        }
        System.out.print(sb);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out));
        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString().trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test01() throws Exception {
        String input = """
5 8
100 250 180 400 120
ALLOC 101 150 1 5
ALLOC 102 180 1 3
STATS 1 3
ALLOC 103 150 1 3
FREE 103
FREE 101
ALLOC 104 200 1 4
STATS 1 5
""";
        assertEquals("""
2
3
200 100
-1
2
670 400
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test02() throws Exception {
        String input = """
3 7
1000000000 0 1000000000
STATS 1 3
ALLOC 10 1000000000 2 3
ALLOC 20 1 2 3
FREE 10
FREE 10
FREE 999
STATS 1 3
""";
        assertEquals("""
2000000000 1000000000
3
-1
2000000000 1000000000
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test03() throws Exception {
        String input = """
1 10
500
STATS 1 1
ALLOC 1 200 1 1
ALLOC 2 300 1 1
STATS 1 1
ALLOC 3 1 1 1
FREE 1
FREE 3
ALLOC 4 201 1 1
ALLOC 5 200 1 1
STATS 1 1
""";
        assertEquals("""
500 500
1
1
0 0
-1
-1
1
0 0
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test04() throws Exception {
        String input = """
10 14
0 0 0 0 0 0 0 0 0 0
STATS 1 10
ALLOC 1 1 1 10
ALLOC 2 1000000000 1 1
ALLOC 3 50 5 10
FREE 1
FREE 2
FREE 777777777
STATS 1 5
STATS 6 10
ALLOC 4 1 10 10
ALLOC 5 1 1 10
FREE 5
STATS 1 1
STATS 1 10
""";
        assertEquals("""
0 0
-1
-1
-1
0 0
0 0
-1
-1
0 0
0 0
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test05() throws Exception {
        String input = """
10 12
1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000
STATS 1 10
ALLOC 1000000000 1000000000 1 10
ALLOC 999999999 500000000 1 10
ALLOC 999999998 500000000 1 10
STATS 1 10
STATS 1 2
STATS 3 10
FREE 1000000000
FREE 999999999
ALLOC 999999997 1000000000 1 10
FREE 999999997
STATS 1 10
""";
        assertEquals("""
10000000000 1000000000
1
2
2
8000000000 1000000000
0 0
8000000000 1000000000
1
9500000000 1000000000
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test06() throws Exception {
        String input = """
8 20
100 300 150 300 500 150 300 1000
ALLOC 1 120 1 8
ALLOC 2 150 1 8
ALLOC 3 150 1 8
ALLOC 4 150 1 8
ALLOC 5 150 4 8
STATS 1 4
STATS 5 8
FREE 1
ALLOC 6 150 1 8
ALLOC 7 300 1 8
ALLOC 8 300 1 8
ALLOC 9 300 1 7
FREE 2
FREE 4
ALLOC 10 150 3 7
STATS 1 8
FREE 6
FREE 2
ALLOC 11 300 1 8
STATS 1 8
""";
        assertEquals("""
2
2
3
4
4
130 100
1950 1000
2
5
7
-1
4
1600 1000
2
1450 1000
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test07() throws Exception {
        String input = """
15 22
1000000000 0 1000000000 0 500 500 500 500 100 100 1000000000 1000 50 500 1000000000
ALLOC 1 500 7 9
STATS 1 14
ALLOC 50 500 7 10
FREE 50
ALLOC 91 50 3 10
STATS 9 14
ALLOC 133 500 8 11
FREE 1
FREE 91
ALLOC 174 299 3 15
FREE 174
ALLOC 216 1000 7 14
ALLOC 240 1000000000 15 15
ALLOC 286 10 3 5
ALLOC 297 1000000000 13 15
ALLOC 334 306 4 4
FREE 919815739
ALLOC 377 10 14 14
ALLOC 386 120 6 15
FREE 334
ALLOC 410 10 4 4
FREE 133
""";
        assertEquals("""
7
3000003250 1000000000
8
3
1000001750 1000000000
8
3
11
15
3
-1
-1
14
6
-1
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test08() throws Exception {
        String input = """
16 20
717951901 317592085 910486217 820119344 904242611 514277268 310691484 313990826 801003728 538408876 234234893 274404165 388529989 909096049 326517882 218200248
ALLOC 100 936383782 8 9
FREE 104929881
ALLOC 1793843 716259090 13 16
FREE 100
FREE 296178011
FREE 418430904
ALLOC 2624358 715658976 6 7
STATS 2 5
FREE 1793843
ALLOC 4942081 697299601 1 15
ALLOC 13958165 599239267 12 14
FREE 13958165
FREE 4942081
ALLOC 16069584 446346529 1 4
FREE 16069584
STATS 5 12
ALLOC 17672269 357735108 4 7
ALLOC 18326124 932276129 2 8
FREE 2624358
ALLOC 23423735 440880812 2 5
""";
        assertEquals("""
-1
14
-1
2952440257 910486217
1
14
1
3891253851 904242611
4
-1
3
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test09() throws Exception {
        String input = """
20 21
999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 999999999 1000000000
ALLOC 1 1000000000 1 20
STATS 1 20
FREE 1
ALLOC 2 1000000000 2 20
STATS 1 20
FREE 2
ALLOC 3 1000000000 3 20
STATS 1 20
FREE 3
ALLOC 4 1000000000 4 20
STATS 1 20
FREE 4
ALLOC 5 1000000000 5 20
STATS 1 20
FREE 5
ALLOC 6 1000000000 6 20
STATS 1 20
FREE 6
ALLOC 7 1000000000 7 20
STATS 1 20
FREE 7
""";
        assertEquals("""
20
18999999981 999999999
20
18999999981 999999999
20
18999999981 999999999
20
18999999981 999999999
20
18999999981 999999999
20
18999999981 999999999
20
18999999981 999999999
""".trim(), run(input));
    }
    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
16 18
635227924 519947418 547989928 966416443 502093099 677602465 518155749 786280271 817300807 801288968 661392575 909540867 614305318 676235871 764852342 682453853
STATS 1 16
ALLOC 1 342177410 1 16
STATS 5 10
STATS 1 11
ALLOC 3390724 586235015 1 2
STATS 2 16
FREE 1
FREE 1
ALLOC 22427733 657211771 4 11
STATS 2 15
STATS 12 15
ALLOC 22561900 706114858 4 14
FREE 22427733
ALLOC 31966227 606751846 1 16
FREE 22427733
FREE 31966227
ALLOC 46528784 517497806 13 14
STATS 1 16
""";
        assertEquals("""
11081083898 966416443
1
4102721359 817300807
7091518237 966416443
-1
10445855974 966416443
4
9106190350 909540867
2964934398 909540867
8
1
13
9857471234 966416443
""".trim(), run(input));
    }
}