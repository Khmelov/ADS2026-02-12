package by.bsuir.dsa.csv2026.gr510901.Чернявская;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        private int readByte() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }

        long nextLong() throws IOException {
            int c;
            while ((c = readByte()) <= ' ') {
                if (c == -1) {
                    return -1;
                }
            }
            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = readByte();
            }
            long val = 0;
            while (c > ' ') {
                val = val * 10 + (c - '0');
                c = readByte();
            }
            return val * sign;
        }
    }

    private static class Segment implements Comparable<Segment> {
        final int l;
        final int r;
        final long w;

        Segment(int l, int r, long w) {
            this.l = l;
            this.r = r;
            this.w = w;
        }

        @Override
        public int compareTo(Segment other) {
            if (this.r != other.r) {
                return Integer.compare(this.r, other.r);
            }
            return Integer.compare(this.l, other.l);
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner();
        long nLong = scanner.nextLong();
        if (nLong == -1) {
            return;
        }
        int n = (int) nLong;
        int t = (int) scanner.nextLong();

        Segment[] segments = new Segment[n];
        for (int i = 0; i < n; i++) {
            int l = (int) scanner.nextLong();
            int r = (int) scanner.nextLong();
            long w = scanner.nextLong();
            segments[i] = new Segment(l, r, w);
        }

        Arrays.sort(segments);

        TreeMap<Integer, Long> dp = new TreeMap<>();
        dp.put(0, 0L);

        for (Segment seg : segments) {
            Map.Entry<Integer, Long> entry = dp.ceilingEntry(seg.l);
            if (entry == null) {
                continue;
            }

            long newCost = entry.getValue() + seg.w;

            Map.Entry<Integer, Long> rightOrEqual = dp.ceilingEntry(seg.r);
            if (rightOrEqual != null && rightOrEqual.getValue() <= newCost) {
                continue;
            }

            while (true) {
                Map.Entry<Integer, Long> prev = dp.lowerEntry(seg.r);
                if (prev != null && prev.getValue() >= newCost) {
                    dp.remove(prev.getKey());
                } else {
                    break;
                }
            }

            dp.put(seg.r, newCost);
        }

        Long answer = dp.get(t);
        System.out.println(answer == null ? -1 : answer);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                5 10
                0 4 10
                0 6 25
                3 8 12
                5 10 15
                7 10 8
                """;
        assertEquals("30", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                3 10
                0 4 5
                5 10 5
                2 4 3
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                1 1
                0 1 1000000000
                """;
        assertEquals("1000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                4 100
                0 25 10
                25 50 20
                50 75 30
                75 100 40
                """;
        assertEquals("100", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                4 4
                0 1 1000000000
                1 2 1000000000
                2 3 1000000000
                3 4 1000000000
                """;
        assertEquals("4000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                6 20
                0 10 50
                0 10 30
                2 8 5
                10 20 40
                10 20 25
                12 18 1
                """;
        assertEquals("55", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                3 10
                1 5 10
                4 8 10
                7 10 10
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                3 1000000000
                0 500000000 100
                400000000 999999999 100
                0 999999998 50
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                5 1000000000
                0 1000000000 500
                0 300000000 100
                250000000 600000000 120
                550000000 850000000 110
                800000000 1000000000 90
                """;
        assertEquals("420", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                4 15
                0 6 10
                5 12 100
                2 10 15
                9 15 12
                """;
        assertEquals("37", run(input));
    }
}