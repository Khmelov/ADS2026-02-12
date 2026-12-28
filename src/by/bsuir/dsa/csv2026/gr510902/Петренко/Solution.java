package by.bsuir.dsa.csv2026.gr510902.Петренко;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    static class Interval implements Comparable<Interval> {
        long start;
        long end;

        Interval(long start, long end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public int compareTo(Interval other) {
            return Long.compare(this.start, other.start);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();

        Interval[] intervals = new Interval[n];
        for (int i = 0; i < n; i++) {
            long l = sc.nextLong();
            long r = sc.nextLong();
            intervals[i] = new Interval(l, r);
        }

        Arrays.sort(intervals);

        long maxGap = 0;
        long currentEnd = intervals[0].end;

        for (int i = 1; i < n; i++) {
            if (intervals[i].start > currentEnd) {
                maxGap = Math.max(maxGap, intervals[i].start - currentEnd);
                currentEnd = intervals[i].end;
            } else {
                currentEnd = Math.max(currentEnd, intervals[i].end);
            }
        }

        System.out.println(maxGap);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = "5\n10 20\n15 25\n30 40\n35 50\n60 70\n";
        assertEquals("10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = "1\n10 20\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = "3\n10 50\n20 30\n40 60\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = "2\n10 20\n21 30\n";
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = "2\n0 100\n999999999 1000000000\n";
        assertEquals("999999899", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = "4\n10 100\n20 30\n40 50\n60 70\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = "3\n5 15\n5 15\n5 15\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = "3\n100 200\n300 400\n500 600\n";
        assertEquals("100", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = "5\n0 100000000\n200000000 300000000\n400000000 500000000\n600000000 700000000\n800000000 900000000\n";
        assertEquals("100000000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = "6\n0 10\n5 15\n20 30\n25 35\n40 50\n45 55\n";
        assertEquals("5", run(input));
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