package by.bsuir.dsa.csv2026.gr510902.Карчевский;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

import org.junit.Test;

public class Solution {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        int[] pools = new int[in.nextInt()];
        for (int j = 0; j < pools.length; j++) {
            pools[j] = in.nextInt();
        }

        NimAllocator allocator = new NimAllocator(pools);
        for (int q = in.nextInt(); q > 0; q--) {
            int i = in.nextInt();
            int k = in.nextInt();
            NimAllocator.Result r = allocator.submit(i, k);
            System.out.println(r.granted() + " " + r.nimAfter());
        }

        StringBuilder state = new StringBuilder();
        for (int v : allocator.state()) {
            state.append(v).append(' ');
        }
        System.out.println(state.toString().trim());
    }

    public static class NimAllocator {

        public static final class Result {
            private final int category, requested, granted, nimBefore, nimAfter;
            private final String reason;

            private Result(int category, int requested, int granted,
                           int nimBefore, int nimAfter, String reason) {
                this.category = category;
                this.requested = requested;
                this.granted = granted;
                this.nimBefore = nimBefore;
                this.nimAfter = nimAfter;
                this.reason = reason;
            }

            public int category()     { return category; }
            public int requested()    { return requested; }
            public int granted()      { return granted; }
            public boolean approved() { return granted > 0; }
            public int nimBefore()    { return nimBefore; }
            public int nimAfter()     { return nimAfter; }
            public String reason()    { return reason; }
        }

        private final int[] pools;
        private int nimSum;

        public NimAllocator(int[] initial) {
            if (initial == null) {
                throw new IllegalArgumentException("initial == null");
            }
            pools = Arrays.copyOf(initial, initial.length);
            for (int v : pools) {
                if (v < 0) {
                    throw new IllegalArgumentException("pool values must be >= 0");
                }
                nimSum ^= v;
            }
        }

        public int nimSum() {
            return nimSum;
        }

        public int[] state() {
            return Arrays.copyOf(pools, pools.length);
        }

        public Result submit(int i, int k) {
            if (i < 0 || i >= pools.length) {
                throw new IndexOutOfBoundsException("category index: " + i);
            }
            if (k <= 0) {
                throw new IllegalArgumentException("k must be > 0");
            }

            int before = nimSum;
            int available = pools[i];
            int granted;
            String reason;

            if (available == 0) {
                granted = 0;
                reason = "пул пуст";
            } else if (before == 0) {
                granted = Math.min(k, available);
                reason = "позиция сбалансирована";
            } else {
                int ideal = available - (available ^ before);
                granted = Math.max(0, Math.min(k, ideal));
                if (granted == 0) {
                    reason = "отклонено: нарушает баланс";
                } else if (granted < k) {
                    reason = "урезано для восстановления баланса";
                } else {
                    reason = "выдано полностью";
                }
            }

            pools[i] = available - granted;
            nimSum ^= available ^ pools[i];
            return new Result(i, k, granted, before, nimSum, reason);
        }
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                3
                3 4 5
                4
                0 3
                0 1
                0 1
                1 5
                """;

        assertEquals("""
2 0
1 1
0 1
0 1
0 4 5""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3
                1 2 4
                2
                0 1
                2 2
                """;

        assertEquals("""
0 7
1 0
1 2 3""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                2
                0 0
                1
                1 3
                """;

        assertEquals("""
0 0
0 0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                3
                3 4 5
                1
                0 2
                """;

        assertEquals("""
2 0
1 4 5""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                3
                3 4 5
                1
                0 1
                """;

        assertEquals("""
1 3
2 4 5""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                1
                10
                2
                0 100
                0 1
                """;

        assertEquals("""
10 0
0 0
0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                2
                2 2
                2
                0 5
                1 5
                """;

        assertEquals("""
2 2
2 0
0 0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                3
                7 7 7
                3
                0 10
                1 3
                2 10
                """;

        assertEquals("""
7 0
3 3
3 0
0 4 4""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                3
                1 2 3
                3
                2 1
                2 5
                1 1
                """;

        assertEquals("""
1 1
0 1
0 1
1 2 2""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                4
                8 1 6 0
                4
                3 2
                0 10
                1 1
                2 4
                """;

        assertEquals("""
0 15
1 0
1 1
0 1
7 0 6 0""", run(input));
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