package by.bsuir.dsa.csv2026.gr551004.Пархонюк;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        DataInputStream in = new DataInputStream(System.in);
        length = 0;
        position = 0;

        int n = (int) nextLong(in);
        int maxCount = (int) nextLong(in);
        long unit = nextLong(in);
        long header = nextLong(in);
        long maxBytes = nextLong(in);
        long capacity = maxBytes - header;

        long[] pref = new long[n + 1];
        boolean fits = true;
        for (int i = 1; i <= n; i++) {
            long size = nextLong(in);
            if (size > capacity) {
                fits = false;
            }
            pref[i] = pref[i - 1] + size;
        }
        if (!fits) {
            System.out.println(-1);
            return;
        }


        long[] v = new long[n];
        long[] b = new long[n];
        int[] index = new int[n];
        int head = 0;
        int tail = 0;

        long dp = 0;
        int left = 0;

        for (int i = 1; i <= n; i++) {
            int j = i - 1;
            long newV = dp - pref[j] / unit;
            long newB = pref[j] % unit;
            while (tail > head
                    && (v[tail - 1] > newV || (v[tail - 1] == newV && b[tail - 1] <= newB))) {
                tail--;
            }
            v[tail] = newV;
            b[tail] = newB;
            index[tail] = j;
            tail++;

            while (i - left > maxCount || pref[i] - pref[left] > capacity) {
                left++;
            }
            while (index[head] < left) {
                head++;
            }

            long total = pref[i] + header + unit - 1;
            long q = total / unit;
            long r = total % unit;
            dp = q + v[head] - (b[head] > r ? 1 : 0);
        }

        System.out.println(dp);
    }

    /** Читает следующее неотрицательное целое число. */
    private static long nextLong(DataInputStream in) throws IOException {
        int c = read(in);
        while (c != -1 && c <= ' ') {
            c = read(in);
        }
        long result = 0;
        while (c > ' ') {
            result = result * 10 + (c - '0');
            c = read(in);
        }
        return result;
    }

    private static final byte[] BUFFER = new byte[1 << 16];
    private static int length = 0;
    private static int position = 0;

    private static int read(DataInputStream in) throws IOException {
        if (position == length) {
            length = in.read(BUFFER);
            position = 0;
            if (length <= 0) {
                length = 0;
                return -1;
            }
        }
        return BUFFER[position++];
    }

    @Test(timeout = 5000)
    public void check0_Basic() throws Exception {
        runTest(
                "3 10 10 1 16" + "\n"
                        + "8 4 4",
                "2");
    }

    @Test(timeout = 5000)
    public void check1_EmptyBuffer() throws Exception {
        runTest(
                "0 5 100 10 1000",
                "0");
    }

    @Test(timeout = 5000)
    public void check2_EventDoesNotFit() throws Exception {
        runTest(
                "4 3 10 4 20" + "\n"
                        + "5 6 17 2",
                "-1");
    }

    @Test(timeout = 5000)
    public void check3_SingleEventAtLimit() throws Exception {
        runTest(
                "1 1 7 5 21" + "\n"
                        + "16",
                "3");
    }

    @Test(timeout = 5000)
    public void check4_OneEventPerRequest() throws Exception {
        runTest(
                "6 1 10 2 100" + "\n"
                        + "8 9 18 1 28 29",
                "13");
    }

    @Test(timeout = 5000)
    public void check5_GreedyTrap() throws Exception {
        runTest(
                "9 10 10 0 15" + "\n"
                        + "8 5 5 8 5 5 8 5 5",
                "6");
    }

    @Test(timeout = 5000)
    public void check6_OverflowsInt() throws Exception {
        runTest(
                "10 1 1 1000000000 1000000000000000" + "\n"
                        + "1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000",
                "20000000000");
    }

    @Test(timeout = 5000)
    public void check7_WindowCoversAll() throws Exception {
        runTest(
                "20 20 4096 128 1000000000000000" + "\n"
                        + "927 1774 1147 1755 1893 1600 954 926 1041 1752 1203 389 379 1647 1049 975 1290 1258 1625 382",
                "6");
    }

    @Test(timeout = 5000)
    public void check8_RealisticLimits() throws Exception {
        runTest(
                "20 500 25600 200 5242880" + "\n"
                        + "6218 29317 19933 9342 5992 35353 2794 39072 26012 29737 10371 1033 34677 4189 3952 2386 12515 15905 39346 2021",
                "13");
    }

    @Test(timeout = 5000)
    public void check9_EqualSizes() throws Exception {
        runTest(
                "20 10 1000000000 0 1000000000000000" + "\n"
                        + "1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1",
                "2");
    }

    private static void runTest(String input, String expected) throws IOException {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        InputStream originalIn = System.in;

        try {
            System.setIn(in);
            System.setOut(new PrintStream(out));

            main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        assertEquals(expected, out.toString().trim());
    }
}