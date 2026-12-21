package by.bsuir.dsa.csv2026.gr551003.Сысоев;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Solution {

    static class Operation {
        char type;
        long id;
        long l;
        long r;
        long x;

        Operation(char type, long id, long l, long r, long x) {
            this.type = type;
            this.id = id;
            this.l = l;
            this.r = r;
            this.x = x;
        }
    }

    static class Reservation {
        int left;
        int right;
        long load;

        Reservation(int left, int right, long load) {
            this.left = left;
            this.right = right;
            this.load = load;
        }
    }

    static class SegmentTree {
        int n;
        long[] max;
        long[] lazy;

        SegmentTree(int n) {
            this.n = n;
            max = new long[4 * n + 5];
            lazy = new long[4 * n + 5];
        }

        void apply(int node, long value) {
            max[node] += value;
            lazy[node] += value;
        }

        void push(int node) {
            if (lazy[node] != 0) {
                apply(node * 2, lazy[node]);
                apply(node * 2 + 1, lazy[node]);
                lazy[node] = 0;
            }
        }

        void update(int node, int left, int right,
                    int ql, int qr, long value) {
            if (ql <= left && right <= qr) {
                apply(node, value);
                return;
            }

            push(node);

            int mid = (left + right) / 2;

            if (ql <= mid) {
                update(node * 2, left, mid, ql, qr, value);
            }

            if (qr > mid) {
                update(node * 2 + 1, mid + 1, right, ql, qr, value);
            }

            max[node] = Math.max(max[node * 2], max[node * 2 + 1]);
        }

        void update(int left, int right, long value) {
            if (left <= right) {
                update(1, 0, n - 1, left, right, value);
            }
        }

        long query(int node, int left, int right,
                   int ql, int qr) {
            if (ql <= left && right <= qr) {
                return max[node];
            }

            push(node);

            int mid = (left + right) / 2;
            long result = Long.MIN_VALUE;

            if (ql <= mid) {
                result = Math.max(
                        result,
                        query(node * 2, left, mid, ql, qr)
                );
            }

            if (qr > mid) {
                result = Math.max(
                        result,
                        query(node * 2 + 1, mid + 1, right, ql, qr)
                );
            }

            return result;
        }

        long query(int left, int right) {
            return query(1, 0, n - 1, left, right);
        }
    }

    static class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws Exception {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;

                if (len <= 0) {
                    return -1;
                }
            }

            return buffer[ptr++];
        }

        String next() throws Exception {
            StringBuilder sb = new StringBuilder();
            int c;

            do {
                c = read();
            } while (c <= 32 && c != -1);

            while (c > 32) {
                sb.append((char) c);
                c = read();
            }

            return sb.toString();
        }

        int nextInt() throws Exception {
            return Integer.parseInt(next());
        }

        long nextLong() throws Exception {
            return Long.parseLong(next());
        }
    }

    public static void main(String[] args) throws Exception {
        FastScanner fs = new FastScanner(System.in);

        int q = fs.nextInt();

        List<Operation> operations = new ArrayList<>();
        List<Long> coordinates = new ArrayList<>();

        for (int i = 0; i < q; i++) {
            String command = fs.next();

            if (command.equals("+")) {
                long id = fs.nextLong();
                long l = fs.nextLong();
                long r = fs.nextLong();
                long x = fs.nextLong();

                operations.add(new Operation('+', id, l, r, x));
                coordinates.add(l);
                coordinates.add(r);
            } else if (command.equals("-")) {
                long id = fs.nextLong();
                operations.add(new Operation('-', id, 0, 0, 0));
            } else {
                long l = fs.nextLong();
                long r = fs.nextLong();

                operations.add(new Operation('?', 0, l, r, 0));
                coordinates.add(l);
                coordinates.add(r);
            }
        }

        long[] coords = new long[coordinates.size()];

        for (int i = 0; i < coordinates.size(); i++) {
            coords[i] = coordinates.get(i);
        }

        Arrays.sort(coords);

        int m = 0;

        for (int i = 0; i < coords.length; i++) {
            if (m == 0 || coords[i] != coords[m - 1]) {
                coords[m++] = coords[i];
            }
        }

        coords = Arrays.copyOf(coords, m);

        Map<Long, Integer> index = new HashMap<>();

        for (int i = 0; i < m; i++) {
            index.put(coords[i], i);
        }

        SegmentTree tree = new SegmentTree(m - 1);
        Map<Long, Reservation> active = new HashMap<>();

        StringBuilder output = new StringBuilder();

        for (Operation op : operations) {
            if (op.type == '+') {
                int left = index.get(op.l);
                int right = index.get(op.r);

                tree.update(left, right - 1, op.x);

                active.put(
                        op.id,
                        new Reservation(left, right - 1, op.x)
                );
            } else if (op.type == '-') {
                Reservation reservation = active.remove(op.id);

                tree.update(
                        reservation.left,
                        reservation.right,
                        -reservation.load
                );
            } else {
                int left = index.get(op.l);
                int right = index.get(op.r);

                output.append(tree.query(left, right - 1))
                        .append('\n');
            }
        }

        System.out.print(output);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)
        );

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

        return out.toString(StandardCharsets.UTF_8)
                .trim()
                .replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                1
                ? 0 10
                """;

        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                5
                + 1 2 8 5
                ? 0 10
                ? 2 8
                ? 8 9
                ? 3 4
                """;

        assertEquals("""
                5
                5
                0
                5
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                8
                + 1 1 10 4
                + 2 3 7 6
                + 3 5 12 2
                ? 0 15
                - 2
                ? 0 15
                ? 3 7
                ? 7 10
                """;

        assertEquals("""
                12
                6
                6
                6
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                7
                + 1 0 5 9
                + 2 5 10 4
                ? 0 5
                ? 5 10
                ? 0 10
                - 1
                ? 0 10
                """;

        assertEquals("""
                9
                4
                9
                4
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                10
                + 10 1 9 3
                + 20 2 8 5
                + 30 3 7 7
                ? 1 9
                - 20
                ? 1 9
                - 10
                ? 1 9
                - 30
                ? 1 9
                """;

        assertEquals("""
                15
                10
                7
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                8
                + 1 4 9 2
                + 2 4 9 3
                + 3 4 9 5
                ? 4 9
                ? 3 4
                ? 9 10
                - 2
                ? 4 9
                """;

        assertEquals("""
                10
                0
                0
                7
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                8
                + 1 0 1000000000 1
                + 2 999999999 1000000000 1000000
                ? 0 999999999
                ? 999999999 1000000000
                ? 0 1000000000
                - 1
                ? 0 1000000000
                ? 999999999 1000000000
                """;

        assertEquals("""
                1
                1000001
                1000001
                1000000
                1000000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                8
                + 1 100 200 1000000
                + 2 150 250 1000000
                + 3 175 225 1000000
                ? 100 250
                ? 150 200
                - 2
                ? 100 250
                ? 175 225
                """;

        assertEquals("""
                3000000
                3000000
                2000000
                2000000
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                12
                + 1 0 20 8
                ? 0 20
                + 2 5 15 3
                ? 0 20
                + 3 10 30 6
                ? 0 30
                - 1
                ? 0 30
                - 3
                ? 0 30
                - 2
                ? 0 30
                """;

        assertEquals("""
                8
                11
                17
                9
                3
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                14
                + 1 2 6 10
                + 2 4 8 20
                + 3 6 10 30
                ? 0 12
                ? 2 4
                ? 4 6
                ? 6 8
                ? 8 10
                - 2
                ? 0 12
                - 1
                ? 0 12
                - 3
                ? 0 12
                """;

        assertEquals("""
                50
                10
                30
                50
                30
                30
                30
                0
                """.trim(), run(input));
    }
}