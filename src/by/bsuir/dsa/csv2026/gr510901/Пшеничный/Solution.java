package by.bsuir.dsa.csv2026.gr510901.Пшеничный;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final class DisjointSetUnion {
        private final int[] parent;
        private final int[] size;
        int components;
        int maxSize;
        long connectedPairs;

        DisjointSetUnion(int n) {
            parent = new int[n + 1];
            size = new int[n + 1];
            for (int i = 1; i <= n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
            components = n;
            maxSize = 1;
            connectedPairs = 0;
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[x] != root) {
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            if (size[rootA] < size[rootB]) {
                int tmp = rootA;
                rootA = rootB;
                rootB = tmp;
            }
            connectedPairs += (long) size[rootA] * size[rootB];
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
            components--;
            if (size[rootA] > maxSize) {
                maxSize = size[rootA];
            }
        }
    }

    private static final class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int offset;
        private int length;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int readByte() throws IOException {
            if (offset >= length) {
                offset = 0;
                length = in.read(buffer);
                if (length <= 0) {
                    return -1;
                }
            }
            return buffer[offset++] & 0xFF;
        }

        int nextInt() throws IOException {
            int c = readByte();
            while (c <= 32) {
                if (c == -1) {
                    throw new IOException("Unexpected EOF");
                }
                c = readByte();
            }
            int value = 0;
            while (c > 32) {
                value = value * 10 + (c - '0');
                c = readByte();
            }
            return value;
        }

        String nextToken() throws IOException {
            int c = readByte();
            while (c <= 32) {
                if (c == -1) {
                    throw new IOException("Unexpected EOF");
                }
                c = readByte();
            }
            StringBuilder sb = new StringBuilder();
            while (c > 32) {
                sb.append((char) c);
                c = readByte();
            }
            return sb.toString();
        }
    }

    public static void main(String[] args) throws Exception {
        FastScanner scanner = new FastScanner(System.in);
        int n = scanner.nextInt();
        int m = scanner.nextInt();
        int q = scanner.nextInt();

        int[] u = new int[m + 1];
        int[] v = new int[m + 1];
        for (int i = 1; i <= m; i++) {
            u[i] = scanner.nextInt();
            v[i] = scanner.nextInt();
        }

        int[] failCount = new int[m + 1];
        int[] events = new int[q]; // 0 denotes AUDIT; e >= 1 denotes FAIL e
        int auditCount = 0;

        for (int i = 0; i < q; i++) {
            String op = scanner.nextToken();
            if ("AUDIT".equals(op)) {
                events[i] = 0;
                auditCount++;
            } else {
                int edgeId = scanner.nextInt();
                events[i] = edgeId;
                failCount[edgeId]++;
            }
        }

        DisjointSetUnion dsu = new DisjointSetUnion(n);
        for (int i = 1; i <= m; i++) {
            if (failCount[i] == 0) {
                dsu.union(u[i], v[i]);
            }
        }

        long totalPairs = (long) n * (n - 1) / 2;
        int[] ansComponents = new int[auditCount];
        int[] ansMaxSize = new int[auditCount];
        long[] ansDisconnected = new long[auditCount];

        int writePos = auditCount - 1;
        for (int i = q - 1; i >= 0; i--) {
            int ev = events[i];
            if (ev == 0) {
                ansComponents[writePos] = dsu.components;
                ansMaxSize[writePos] = dsu.maxSize;
                ansDisconnected[writePos] = totalPairs - dsu.connectedPairs;
                writePos--;
            } else if (--failCount[ev] == 0) {
                dsu.union(u[ev], v[ev]);
            }
        }

        StringBuilder out = new StringBuilder(auditCount * 24);
        for (int i = 0; i < auditCount; i++) {
            out.append(ansComponents[i])
               .append(' ')
               .append(ansMaxSize[i])
               .append(' ')
               .append(ansDisconnected[i])
               .append('\n');
        }
        System.out.print(out.toString());
        System.out.flush();
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                6 7 8
                1 2
                2 3
                2 3
                3 4
                4 5
                5 6
                4 6
                FAIL 2
                AUDIT
                FAIL 4
                AUDIT
                FAIL 3
                FAIL 3
                FAIL 5
                AUDIT
                """;
        assertEquals("""
                1 6 0
                2 3 9
                3 3 11
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 0 2
                AUDIT
                AUDIT
                """;
        assertEquals("""
                1 1 0
                1 1 0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                2 2 5
                1 1
                2 2
                AUDIT
                FAIL 1
                FAIL 1
                FAIL 2
                AUDIT
                """;
        assertEquals("""
                2 1 1
                2 1 1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                7 5 9
                1 2
                1 2
                1 2
                3 4
                5 6
                AUDIT
                FAIL 1
                FAIL 2
                AUDIT
                FAIL 3
                AUDIT
                AUDIT
                FAIL 4
                AUDIT
                """;
        assertEquals("""
                4 2 18
                4 2 18
                5 2 19
                5 2 19
                6 2 20
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                5 4 11
                1 2
                2 3
                3 4
                4 5
                AUDIT
                FAIL 2
                AUDIT
                FAIL 2
                FAIL 3
                AUDIT
                FAIL 2
                FAIL 1
                AUDIT
                FAIL 4
                AUDIT
                """;
        assertEquals("""
                1 5 0
                2 3 6
                3 2 8
                4 2 9
                5 1 10
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                7 6 10
                1 2
                1 3
                1 4
                1 5
                1 6
                1 7
                AUDIT
                FAIL 1
                AUDIT
                FAIL 2
                FAIL 3
                AUDIT
                FAIL 4
                FAIL 5
                FAIL 6
                AUDIT
                """;
        assertEquals("""
                1 7 0
                2 6 6
                4 4 15
                7 1 21
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                8 9 12
                1 2
                2 3
                3 4
                4 1
                4 5
                5 6
                6 7
                7 8
                5 8
                AUDIT
                FAIL 5
                AUDIT
                FAIL 1
                FAIL 4
                AUDIT
                FAIL 7
                FAIL 9
                FAIL 3
                FAIL 6
                FAIL 8
                AUDIT
                """;
        assertEquals("""
                1 8 0
                2 4 16
                3 4 19
                7 2 27
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                6 6 8
                1 2
                2 3
                3 1
                4 5
                5 6
                3 4
                FAIL 6
                AUDIT
                FAIL 1
                AUDIT
                FAIL 2
                FAIL 3
                FAIL 4
                FAIL 5
                """;
        assertEquals("""
                2 3 9
                2 3 9
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                200000 5 8
                1 2
                2 3
                1 3
                100000 100001
                199999 200000
                AUDIT
                FAIL 1
                AUDIT
                FAIL 2
                FAIL 4
                AUDIT
                FAIL 5
                AUDIT
                """;
        assertEquals("""
                199996 3 19999899995
                199996 3 19999899995
                199998 2 19999899998
                199999 2 19999899999
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                200000 6 10
                1 200000
                1 50000
                50000 100000
                100000 150000
                150000 200000
                1 1
                AUDIT
                FAIL 6
                AUDIT
                FAIL 1
                FAIL 3
                AUDIT
                FAIL 2
                FAIL 4
                FAIL 5
                AUDIT
                """;
        assertEquals("""
                199996 5 19999899990
                199996 5 19999899990
                199997 3 19999899996
                200000 1 19999900000
                """.trim(), run(input));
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
}
