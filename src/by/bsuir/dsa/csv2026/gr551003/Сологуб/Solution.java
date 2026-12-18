package by.bsuir.dsa.csv2026.gr551003.Сологуб;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Scanner;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final class CacheEntry implements Comparable<CacheEntry> {
        final int nextUse;
        final long key;

        CacheEntry(int nextUse, long key) {
            this.nextUse = nextUse;
            this.key = key;
        }

        @Override
        public int compareTo(CacheEntry other) {
            if (this.nextUse != other.nextUse) {
                return Integer.compare(this.nextUse, other.nextUse);
            }
            return Long.compare(this.key, other.key);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CacheEntry)) return false;
            CacheEntry that = (CacheEntry) o;
            return nextUse == that.nextUse && key == that.key;
        }

        @Override
        public int hashCode() {
            return Objects.hash(nextUse, key);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();
        int k = scanner.nextInt();

        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextLong();
        }

        int inf = n;
        int[] nextUse = new int[n];
        Map<Long, Integer> lastPos = new HashMap<>();

        for (int i = n - 1; i >= 0; i--) {
            Integer nextIdx = lastPos.get(a[i]);
            nextUse[i] = (nextIdx != null) ? nextIdx : inf;
            lastPos.put(a[i], i);
        }

        Map<Long, Integer> cachedNext = new HashMap<>();
        NavigableSet<CacheEntry> futureOrder = new TreeSet<>();
        long misses = 0;

        for (int i = 0; i < n; i++) {
            long x = a[i];
            int nxt = nextUse[i];

            Integer oldNxt = cachedNext.get(x);
            if (oldNxt != null) {
                futureOrder.remove(new CacheEntry(oldNxt, x));
                futureOrder.add(new CacheEntry(nxt, x));
                cachedNext.put(x, nxt);
            } else {
                misses++;
                if (cachedNext.size() >= k && !futureOrder.isEmpty()) {
                    CacheEntry victim = futureOrder.pollLast();
                    if (victim != null) {
                        cachedNext.remove(victim.key);
                    }
                }
                cachedNext.put(x, nxt);
                futureOrder.add(new CacheEntry(nxt, x));
            }
        }

        System.out.println(misses);
    }

    private String run(String input) {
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
    public void testExample1() {
        String input = """
                6 3
                1 2 3 1 4 2
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() {
        String input = """
                1 1
                1000000000000
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() {
        String input = """
                5 1
                7 7 8 7 8
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() {
        String input = """
                4 10
                -5 0 5 9223372036854775807
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() {
        String input = """
                6 2
                42 42 42 42 42 42
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() {
        String input = """
                7 3
                1 2 3 4 1 2 5
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() {
        String input = """
                5 2
                -9223372036854775808 -9223372036854775808 9223372036854775807 -9223372036854775808 9223372036854775807
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() {
        String input = """
                8 2
                10 20 10 30 20 10 40 20
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() {
        String input = """
                6 2
                1 2 3 4 5 6
                """;
        assertEquals("6", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() {
        String input = """
                10 3
                5 1 2 5 3 1 4 5 2 3
                """;
        assertEquals("6", run(input));
    }
}