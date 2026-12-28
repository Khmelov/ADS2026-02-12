package by.bsuir.dsa.csv2026.gr551002.Романович;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Random;

import static org.junit.Assert.assertEquals;

/**
 * Reference solution for "Latency Percentile Calculation on Arbitrary SLA Windows"
 * ("Расчёт перцентилей задержек на произвольных окнах SLA").
 *
 * Algorithm: Coordinate Compression + Persistent Segment Tree (flat primitive arrays).
 * Time complexity:  O((N + Q) log N)
 * Space complexity: O(N log N)
 */
public class Solution {

    private static int[] left;
    private static int[] right;
    private static int[] count;
    private static int nodesCount = 0;

    public static void main(String[] args) throws IOException {
        nodesCount = 0;
        FastScanner sc = new FastScanner(System.in);

        int n = sc.nextInt();
        int q = sc.nextInt();

        int[] latencies = new int[n];
        for (int i = 0; i < n; i++) {
            latencies[i] = sc.nextInt();
        }

        // 1. Coordinate compression: map latencies from [0, 10^9] to [0, m - 1]
        int[] uniqueValues = compressCoordinates(latencies);
        int m = uniqueValues.length;

        // 2. Allocate flat primitive arrays for the Persistent Segment Tree
        // Max path length from root to leaf is ceil(log2(m)) + 1 <= logM + 2
        int logM = 32 - Integer.numberOfLeadingZeros(m);
        int maxNodes = n * (logM + 2) + 5;
        left = new int[maxNodes];
        right = new int[maxNodes];
        count = new int[maxNodes];

        // root[i] holds the version of the frequency tree for prefix latencies[0 .. i - 1]
        int[] roots = new int[n + 1];
        roots[0] = 0; // node 0 represents an empty tree

        for (int i = 0; i < n; i++) {
            int compressedIdx = Arrays.binarySearch(uniqueValues, latencies[i]);
            roots[i + 1] = update(roots[i], m, compressedIdx);
        }

        // 3. Process Q SLA percentile queries online
        StringBuilder output = new StringBuilder(q * 12);
        for (int j = 0; j < q; j++) {
            int l = sc.nextInt();
            int r = sc.nextInt();
            int p = sc.nextInt();

            // Nearest-rank formula: k = ceil(P * (R - L + 1) / 100)
            long windowLength = (long) (r - l + 1);
            int k = (int) ((windowLength * p + 99L) / 100L);

            int compressedAnswer = query(roots[l - 1], roots[r], m, k);
            output.append(uniqueValues[compressedAnswer]).append('\n');
        }

        System.out.print(output);
    }

    private static int[] compressCoordinates(int[] arr) {
        int n = arr.length;
        int[] sorted = Arrays.copyOf(arr, n);

        Random rng = new Random(42L);
        for (int i = n - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = sorted[i];
            sorted[i] = sorted[j];
            sorted[j] = tmp;
        }

        Arrays.sort(sorted);

        int uniqueCount = 0;
        for (int i = 0; i < n; i++) {
            if (i == 0 || sorted[i] != sorted[i - 1]) {
                sorted[uniqueCount++] = sorted[i];
            }
        }
        return Arrays.copyOf(sorted, uniqueCount);
    }

    private static int update(int prevRoot, int m, int pos) {
        int newRoot = ++nodesCount;
        int curr = newRoot;
        int prev = prevRoot;
        int segL = 0;
        int segR = m - 1;

        while (segL < segR) {
            count[curr] = count[prev] + 1;
            int mid = (segL + segR) >>> 1;
            if (pos <= mid) {
                right[curr] = right[prev];
                int nextNode = ++nodesCount;
                left[curr] = nextNode;
                curr = nextNode;
                prev = left[prev];
                segR = mid;
            } else {
                left[curr] = left[prev];
                int nextNode = ++nodesCount;
                right[curr] = nextNode;
                curr = nextNode;
                prev = right[prev];
                segL = mid + 1;
            }
        }

        count[curr] = count[prev] + 1;
        return newRoot;
    }

    private static int query(int leftRoot, int rightRoot, int m, int k) {
        int u = leftRoot;
        int v = rightRoot;
        int segL = 0;
        int segR = m - 1;

        while (segL < segR) {
            int mid = (segL + segR) >>> 1;
            int leftCount = count[left[v]] - count[left[u]];
            if (k <= leftCount) {
                u = left[u];
                v = left[v];
                segR = mid;
            } else {
                k -= leftCount;
                u = right[u];
                v = right[v];
                segL = mid + 1;
            }
        }

        return segL;
    }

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

        int nextInt() throws IOException {
            int c = readByte();
            while (c >= 0 && c <= ' ') {
                c = readByte();
            }
            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = readByte();
            }
            int val = 0;
            while (c > ' ') {
                val = val * 10 + (c - '0');
                c = readByte();
            }
            return val * sign;
        }
    }

    @Test(timeout = 5000)
    public void test01() throws Exception {
        String input = """
                6 5
                120 450 80 9500 210 150
                1 6 50
                1 6 95
                1 6 99
                1 3 50
                2 5 75
                """;

        assertEquals("""
                150
                9500
                9500
                120
                450""", run(input));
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