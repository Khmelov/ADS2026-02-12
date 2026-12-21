package by.bsuir.dsa.csv2026.gr551002.Пукало;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final class Event implements Comparable<Event> {
        final long ts;
        final int delta; // -1 for close, +1 for open

        Event(long ts, int delta) {
            this.ts = ts;
            this.delta = delta;
        }

        @Override
        public int compareTo(Event other) {
            int cmp = Long.compare(this.ts, other.ts);
            if (cmp != 0) {
                return cmp;
            }
            // Close (-1) must come before open (+1) at the same timestamp
            return Integer.compare(this.delta, other.delta);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            System.out.println("0 0");
            return;
        }

        int n = scanner.nextInt();
        Event[] events = new Event[n * 2];
        int eventCount = 0;

        for (int i = 0; i < n; i++) {
            long l = scanner.nextLong();
            long r = scanner.nextLong();
            if (l < r) {
                events[eventCount++] = new Event(l, 1);
                events[eventCount++] = new Event(r, -1);
            }
        }

        Arrays.sort(events, 0, eventCount);

        long current = 0;
        long bestCount = 0;
        long bestTime = 0;

        for (int i = 0; i < eventCount; i++) {
            current += events[i].delta;
            if (current > bestCount) {
                bestCount = current;
                bestTime = events[i].ts;
            }
        }

        System.out.println(bestCount + " " + bestTime);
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
    public void test1BasicExample() throws Exception {
        String input = "4\n1 5\n2 6\n5 8\n1 3\n";
        assertEquals("3 2", run(input));
    }

    @Test(timeout = 5000)
    public void test2EmptyLog() throws Exception {
        String input = "0\n";
        assertEquals("0 0", run(input));
    }

    @Test(timeout = 5000)
    public void test3DegenerateIntervals() throws Exception {
        String input = "3\n10 10\n0 0\n1000000000000000000 1000000000000000000\n";
        assertEquals("0 0", run(input));
    }

    @Test(timeout = 5000)
    public void test4SingleSession() throws Exception {
        String input = "1\n42 100\n";
        assertEquals("1 42", run(input));
    }

    @Test(timeout = 5000)
    public void test5BoundaryTouchSameTimestamp() throws Exception {
        String input = "2\n0 10\n10 20\n";
        assertEquals("1 0", run(input));
    }

    @Test(timeout = 5000)
    public void test6TieBreakerEarliestTime() throws Exception {
        String input = "4\n1 4\n2 3\n10 13\n11 12\n";
        assertEquals("2 2", run(input));
    }

    @Test(timeout = 5000)
    public void test7NestedAndIdenticalIntervals() throws Exception {
        String input = "4\n5 50\n5 50\n10 20\n15 25\n";
        assertEquals("4 15", run(input));
    }

    @Test(timeout = 5000)
    public void test8DisjointIntervals() throws Exception {
        String input = "3\n1 2\n5 6\n9 10\n";
        assertEquals("1 1", run(input));
    }

    @Test(timeout = 5000)
    public void test9Large64BitTimestamps() throws Exception {
        String input = "3\n900000000000000000 1000000000000000000\n950000000000000000 999999999999999999\n0 1000000000000000000\n";
        assertEquals("3 950000000000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test10PeakAtZero() throws Exception {
        String input = "3\n0 5\n0 10\n0 15\n";
        assertEquals("3 0", run(input));
    }
}
