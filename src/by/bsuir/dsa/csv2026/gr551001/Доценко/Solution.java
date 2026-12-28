package by.bsuir.dsa.csv2026.gr551001.Доценко;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {
    static int peakOrders(int[] times, int seconds) {
        int left = 0;
        int best = 0;
        for (int right = 0; right < times.length; right++) {
            // В K последовательных секундах разница времён не превышает K - 1.
            while (times[right] - times[left] >= seconds) {
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer header = new StringTokenizer(reader.readLine());
        int count = Integer.parseInt(header.nextToken());
        int seconds = Integer.parseInt(header.nextToken());
        int[] times = new int[count];
        if (count > 0) {
            StringTokenizer orders = new StringTokenizer(reader.readLine());
            for (int i = 0; i < count; i++) {
                times[i] = Integer.parseInt(orders.nextToken());
            }
        }
        System.out.println(peakOrders(times, seconds));
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testCase01() throws IOException {
        String input = """
                7 5
                10 58 59 60 60 62 63
                """;
        assertEquals("5\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase02() throws IOException {
        String input = """
                4 1
                7 7 7 8
                """;
        assertEquals("3\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase03() throws IOException {
        String input = """
                0 60
                """;
        assertEquals("0\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase04() throws IOException {
        String input = """
                1 1
                0
                """;
        assertEquals("1\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase05() throws IOException {
        String input = """
                4 5
                0 5 10 15
                """;
        assertEquals("1\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase06() throws IOException {
        String input = """
                5 5
                0 0 4 5 10
                """;
        assertEquals("3\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase07() throws IOException {
        String input = """
                6 3
                1 5 86397 86398 86399 86399
                """;
        assertEquals("4\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase08() throws IOException {
        String input = """
                4 86400
                0 2 43200 86399
                """;
        assertEquals("4\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase09() throws IOException {
        String input = """
                6 1
                86399 86399 86399 86399 86399 86399
                """;
        assertEquals("6\n", run(input));
    }

    @Test(timeout = 5000)
    public void testCase10() throws IOException {
        String input = """
                12 60
                0 10 70 95 118 119 120 120 125 129 130 210
                """;
        assertEquals("8\n", run(input));
    }
}