package by.bsuir.dsa.csv2026.gr551003.Молчан;

import org.junit.Test;

import java.io.*;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer first = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(first.nextToken());
        int windows = Integer.parseInt(first.nextToken());
        long minutes = Long.parseLong(first.nextToken());
        long maxSpeed = Long.parseLong(first.nextToken());
        long[] sizes = new long[n];
        StringTokenizer line = new StringTokenizer(in.readLine());
        for (int i = 0; i < n; i++) {
            sizes[i] = Long.parseLong(line.nextToken());
        }
        if (!fits(sizes, windows, minutes, maxSpeed)) {
            System.out.println(-1);
            return;
        }
        long low = 1;
        long high = maxSpeed;
        while (low < high) {
            long middle = low + (high - low) / 2;
            if (fits(sizes, windows, minutes, middle)) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }
        System.out.println(low);
    }

    private static boolean fits(long[] sizes, int windows, long minutes, long speed) {
        long capacity = speed * minutes;
        int used = 1;
        long filled = 0;
        for (long size : sizes) {
            if (size > capacity) {
                return false;
            }
            if (filled + size > capacity) {
                used++;
                filled = size;
            } else {
                filled += size;
            }
        }
        return used <= windows;
    }

    private void check(String expected, String input) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        System.setOut(new PrintStream(out));
        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        assertEquals(expected, out.toString().trim().replace("\r\n", "\n"));
    }

    @Test
    public void testExample1() throws Exception {
        check("16", "8 3 10 100\n40 70 30 50 90 20 60 80\n");
    }

    @Test
    public void testExample2() throws Exception {
        check("7", "1 1 1 10\n7\n");
    }

    @Test
    public void testExample3() throws Exception {
        check("-1", "1 1 10 99\n1000\n");
    }

    @Test
    public void testExample4() throws Exception {
        check("4", "5 5 3 100\n10 1 1 1 7\n");
    }

    @Test
    public void testExample5() throws Exception {
        check("3", "4 1 7 100\n5 5 5 5\n");
    }

    @Test
    public void testExample6() throws Exception {
        check("10", "10 3 5 100\n12 12 12 12 12 12 12 12 12 12\n");
    }

    @Test
    public void testExample7() throws Exception {
        check("-1", "6 2 5 20\n60 50 40 30 20 10\n");
    }

    @Test
    public void testExample8() throws Exception {
        check("31", "12 3 3 1000000\n13 2 21 3 21 8 2 1 91 1 2 8\n");
    }

    @Test
    public void testExample9() throws Exception {
        check("4580838431", "6 1 1 100000000000000\n610575192 856471579 713376942 848548529 937538938 614327251\n");
    }

    @Test
    public void testExample10() throws Exception {
        check("15555", "10 2 10000 100000000000000\n16 522 16 16 1816 16 155540591 16 1629 16\n");
    }
}