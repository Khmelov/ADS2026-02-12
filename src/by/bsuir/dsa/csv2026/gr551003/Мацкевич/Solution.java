package by.bsuir.dsa.csv2026.gr551003.Мацкевич;

import org.junit.Test;

import java.io.*;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader(System.in);
        int n = in.nextInt();
        int k = in.nextInt();
        long[] w = new long[n];
        for (int i = 0; i < n; i++) {
            w[i] = in.nextLong();
        }

        long m = minimalMaxLoad(w, k);
        int[] counts = buildPlan(w, k, m);

        StringBuilder sb = new StringBuilder();
        sb.append(m).append('\n');
        for (int j = 0; j < k; j++) {
            if (j > 0) sb.append(' ');
            sb.append(counts[j]);
        }
        sb.append('\n');
        PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out)));
        out.print(sb);
        out.flush();
    }

    static long minimalMaxLoad(long[] w, int k) {
        long lo = 0, hi = 0;
        for (long x : w) {
            lo = Math.max(lo, x);
            hi += x;
        }
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (minParts(w, mid) <= k) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        return lo;
    }

    static int minParts(long[] w, long m) {
        int parts = 1;
        long cur = 0;
        for (long x : w) {
            if (cur + x > m) {
                parts++;
                cur = x;
            } else {
                cur += x;
            }
        }
        return parts;
    }

    static int[] buildPlan(long[] w, int k, long m) {
        int n = w.length;
        int[] counts = new int[k];
        int i = 0;
        for (int node = 1; node <= k; node++) {
            int limit = n - (k - node);
            int start = i;
            long sum = 0;
            while (i < limit && sum + w[i] <= m) {
                sum += w[i];
                i++;
            }
            counts[node - 1] = i - start;
        }
        return counts;
    }

    static final class FastReader {
        private final DataInputStream stream;
        private final byte[] buf = new byte[1 << 16];
        private int len = 0, ptr = 0;

        FastReader(InputStream is) {
            stream = new DataInputStream(is);
        }

        private int read() throws IOException {
            if (ptr == len) {
                len = stream.read(buf, 0, buf.length);
                ptr = 0;
                if (len <= 0) return -1;
            }
            return buf[ptr++];
        }

        long nextLong() throws IOException {
            int c = read();
            while (c != '-' && (c < '0' || c > '9')) c = read();
            boolean neg = c == '-';
            if (neg) c = read();
            long res = 0;
            while (c >= '0' && c <= '9') {
                res = res * 10 + (c - '0');
                c = read();
            }
            return neg ? -res : res;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    @Test
    public void test01Example1() throws Exception {
        String input = """
                7 3
                4 2 7 1 3 5 2
                """;

        assertEquals("""
                10
                2 2 3""", run(input));
    }

    @Test
    public void test02Example2ZerosReserveOneShardPerNode() throws Exception {
        String input = """
                5 4
                0 0 5 0 0
                """;

        assertEquals("""
                5
                2 1 1 1""", run(input));
    }

    @Test
    public void test03MinimalInput() throws Exception {
        String input = """
                1 1
                42
                """;

        assertEquals("""
                42
                1""", run(input));
    }

    @Test
    public void test04KEqualsN() throws Exception {
        String input = """
                6 6
                3 1 4 1 5 9
                """;

        assertEquals("""
                9
                1 1 1 1 1 1""", run(input));
    }

    @Test
    public void test05SingleNodeSumExceeds32Bit() throws Exception {
        String input = """
                8 1
                1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000
                """;

        assertEquals("""
                8000000000
                8""", run(input));
    }

    @Test
    public void test06AllZeroLoads() throws Exception {
        String input = """
                6 3
                0 0 0 0 0 0
                """;

        assertEquals("""
                0
                4 1 1""", run(input));
    }

    @Test
    public void test07EqualLoads() throws Exception {
        String input = """
                10 4
                5 5 5 5 5 5 5 5 5 5
                """;

        assertEquals("""
                15
                3 3 3 1""", run(input));
    }

    @Test
    public void test08HotShardDominates() throws Exception {
        String input = """
                9 3
                1 1 1 1 100 1 1 1 1
                """;

        assertEquals("""
                100
                4 1 4""", run(input));
    }

    @Test
    public void test09RandomLargeLoads() throws Exception {
        String input = """
                100 7
                50335869 727884452 75994053 731941277 479564971 602342692 71330376 251215976 253672113 141370284 805057001 58413705 208920063 284411601 690797437 706398079 540461120 560141984 826415171 233455648 661252377 115129981 160085356 875199687 548745127 467542462 20082032 671785436 954749903 421062618 547285391 293907554 201029334 716910735 909526427 78057109 190540311 461549933 200140396 719066033 623360867 436943780 562869319 719200308 157846275 566633331 744575653 244340659 618090802 890095114 784645290 250026590 404848 610171818 38233128 332522312 707769976 770884396 178102035 76042475 689263492 238135349 860244857 860614042 335757844 856909723 776163529 676681237 160648373 642974308 707618939 865957184 318250295 155065514 110194833 87213887 963343168 533922855 960391149 471075815 902116800 803693620 282378209 868295722 402234609 297216845 681049465 877350244 302354588 190552704 763473102 876981283 670172221 793515890 332921915 933269034 750272924 415029374 949909270 448841041
                """;

        assertEquals("""
                7517392876
                18 15 15 15 14 12 11""", run(input));
    }

    @Test
    public void test10EqualMaxLoadsUnevenTail() throws Exception {
        String input = """
                60 7
                1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000
                """;

        assertEquals("""
                9000000000
                9 9 9 9 9 9 6""", run(input));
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
}