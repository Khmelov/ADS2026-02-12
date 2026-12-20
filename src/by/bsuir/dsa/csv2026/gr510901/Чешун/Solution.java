package by.bsuir.dsa.csv2026.gr510901.Чешун;

import static org.junit.Assert.assertEquals;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class Solution {

    private static final class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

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

        String next() throws IOException {
            int c;
            do {
                c = readByte();
                if (c == -1) {
                    return null;
                }
            } while (c <= ' ');

            StringBuilder sb = new StringBuilder();
            while (c > ' ') {
                sb.append((char) c);
                c = readByte();
            }
            return sb.toString();
        }

        int nextInt() throws IOException {
            String s = next();
            return s == null ? 0 : Integer.parseInt(s);
        }

        long nextLong() throws IOException {
            String s = next();
            return s == null ? 0L : Long.parseLong(s);
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(new BufferedInputStream(System.in));
        String first = scanner.next();
        if (first == null) {
            return;
        }

        int n = Integer.parseInt(first);
        int k = scanner.nextInt();
        long maxBytesBudget = scanner.nextLong();
        long maxLingerMs = scanner.nextLong();

        long[] t = new long[n];
        int[] keys = new int[n];
        long[] b = new long[n];

        for (int i = 0; i < n; i++) {
            t[i] = scanner.nextLong();
            keys[i] = scanner.nextInt();
            b[i] = scanner.nextLong();
        }

        long batchCount = 0L;
        long maxBatchBytes = 0L;
        long totalHoldMs = 0L;

        Map<Integer, Long> keySize = new HashMap<>(Math.min(k * 2 + 4, 1 << 16));
        int l = 0;

        while (l < n) {
            keySize.clear();
            long startTime = t[l];
            long firstSize = b[l];
            keySize.put(keys[l], firstSize);
            long curBytes = firstSize;

            int r = l;
            while (r + 1 < n) {
                int nextIdx = r + 1;
                long nextTime = t[nextIdx];
                int nextKey = keys[nextIdx];
                long nextSize = b[nextIdx];

                if (nextTime - startTime > maxLingerMs) {
                    break;
                }

                Long oldValObj = keySize.get(nextKey);
                long oldSize = (oldValObj == null) ? 0L : oldValObj;
                int nextDistinct = keySize.size() + (oldValObj == null ? 1 : 0);
                long nextBytes = curBytes - oldSize + nextSize;

                if (nextDistinct > k || nextBytes > maxBytesBudget) {
                    break;
                }

                r = nextIdx;
                keySize.put(nextKey, nextSize);
                curBytes = nextBytes;
            }

            batchCount++;
            if (curBytes > maxBatchBytes) {
                maxBatchBytes = curBytes;
            }
            totalHoldMs += (t[r] - startTime);

            l = r + 1;
        }

        System.out.println(batchCount + " " + maxBatchBytes + " " + totalHoldMs);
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
    public void testExample1() throws Exception {
        String input = ""
                + "5 2 10 500\n"
                + "100 1 7\n"
                + "150 1 2\n"
                + "250 2 6\n"
                + "300 3 2\n"
                + "500 1 5\n";
        assertEquals("2 8 350", run(input));
    }

    @Test(timeout = 5000)
    public void testMinN1() throws Exception {
        String input = ""
                + "1 1 50 0\n"
                + "1000 42 50\n";
        assertEquals("1 50 0", run(input));
    }

    @Test(timeout = 5000)
    public void testCompactionShrinksBytes() throws Exception {
        String input = ""
                + "3 2 10 1000\n"
                + "10 1 8\n"
                + "20 1 2\n"
                + "30 2 7\n";
        assertEquals("1 9 20", run(input));
    }

    @Test(timeout = 5000)
    public void testCompactionGrowsBytes() throws Exception {
        String input = ""
                + "3 2 10 1000\n"
                + "10 1 4\n"
                + "20 2 4\n"
                + "30 1 9\n";
        assertEquals("2 9 10", run(input));
    }

    @Test(timeout = 5000)
    public void testTimeoutFlush() throws Exception {
        String input = ""
                + "5 5 1000 200\n"
                + "0 1 2\n"
                + "100 1 2\n"
                + "200 1 2\n"
                + "201 1 2\n"
                + "500 1 2\n";
        assertEquals("2 6 499", run(input));
    }

    @Test(timeout = 5000)
    public void testZeroLinger() throws Exception {
        String input = ""
                + "4 2 100 0\n"
                + "500 1 3\n"
                + "500 2 3\n"
                + "500 1 5\n"
                + "501 1 3\n";
        assertEquals("2 8 0", run(input));
    }

    @Test(timeout = 5000)
    public void testLargeLongValues() throws Exception {
        String input = ""
                + "3 2 100000000000 1000\n"
                + "1700000000000 100 40000000000\n"
                + "1700000000250 200 50000000000\n"
                + "1700000002000 100 30000000000\n";
        assertEquals("2 90000000000 250", run(input));
    }

    @Test(timeout = 5000)
    public void testRepeatedCompactionOnSingleKey() throws Exception {
        String input = ""
                + "5 1 10 1000\n"
                + "10 7 10\n"
                + "20 7 9\n"
                + "30 7 8\n"
                + "40 7 7\n"
                + "50 7 6\n";
        assertEquals("1 10 40", run(input));
    }

    @Test(timeout = 5000)
    public void testKeyLimitOne() throws Exception {
        String input = ""
                + "4 1 100 1000\n"
                + "1 1 5\n"
                + "2 2 5\n"
                + "3 3 5\n"
                + "4 4 5\n";
        assertEquals("4 5 0", run(input));
    }

    @Test(timeout = 5000)
    public void testMultipleFlushTriggers() throws Exception {
        String input = ""
                + "6 2 12 300\n"
                + "1000 1 6\n"
                + "1100 2 5\n"
                + "1200 1 7\n"
                + "1305 3 4\n"
                + "1400 4 12\n"
                + "1500 5 1\n";
        assertEquals("4 12 200", run(input));
    }
}