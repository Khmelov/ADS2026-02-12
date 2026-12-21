package by.bsuir.dsa.csv2026.gr510902.Кислый;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static final class Input {
        private final BufferedReader reader;
        private StringTokenizer tokens = new StringTokenizer("");

        Input(InputStream in) {
            reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }

        int nextInt() throws IOException {
            while (!tokens.hasMoreTokens()) {
                String line = reader.readLine();
                if (line == null) {
                    throw new EOFException();
                }
                tokens = new StringTokenizer(line);
            }
            return Integer.parseInt(tokens.nextToken());
        }
    }

    public static String solve(InputStream in) throws IOException {
        Input input = new Input(in);
        int n = input.nextInt();
        int limit = input.nextInt();
        int[] loads = new int[n];

        // Очереди хранят индексы. Их активные участки имеют границы [head, tail).
        int[] maxDeque = new int[n];
        int[] minDeque = new int[n];
        int maxHead = 0;
        int maxTail = 0;
        int minHead = 0;
        int minTail = 0;

        int left = 0;
        int best = 0;
        for (int right = 0; right < n; right++) {
            int load = input.nextInt();
            loads[right] = load;

            // Значения в очереди максимума убывают, а в очереди минимума возрастают.
            while (maxHead < maxTail && loads[maxDeque[maxTail - 1]] <= load) {
                maxTail--;
            }
            maxDeque[maxTail++] = right;
            while (minHead < minTail && loads[minDeque[minTail - 1]] >= load) {
                minTail--;
            }
            minDeque[minTail++] = right;

            // Сужаем окно до первой допустимой левой границы.
            while (loads[maxDeque[maxHead]] - loads[minDeque[minHead]] > limit) {
                if (maxDeque[maxHead] == left) {
                    maxHead++;
                }
                if (minDeque[minHead] == left) {
                    minHead++;
                }
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return Integer.toString(best);
    }

    public static void main(String[] args) throws IOException {
        System.out.println(solve(System.in));
    }

    private static String run(String input) throws IOException {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        try (PrintStream capturedOut = new PrintStream(out, true, StandardCharsets.UTF_8)) {
            System.setIn(in);
            System.setOut(capturedOut);
            try {
                main(new String[0]);
            } finally {
                System.setIn(oldIn);
                System.setOut(oldOut);
            }
        }

        return out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
    }

    @Test(timeout = 5000)
    public void firstExample() throws IOException {
        assertEquals("4", run("""
                7 3
                12 14 15 12 19 18 17
                """));
    }

    @Test(timeout = 5000)
    public void secondExample() throws IOException {
        assertEquals("3", run("""
                5 0
                8 4 4 4 9
                """));
    }

    @Test(timeout = 5000)
    public void singleMeasurement() throws IOException {
        assertEquals("1", run("""
                1 0
                1000000000
                """));
    }

    @Test(timeout = 5000)
    public void allMeasurementsEqual() throws IOException {
        assertEquals("6", run("""
                6 0
                0 0 0 0 0 0
                """));
    }

    @Test(timeout = 5000)
    public void everyAdjacentPairExceedsLimit() throws IOException {
        assertEquals("1", run("""
                5 999999999
                0 1000000000 0 1000000000 0
                """));
    }

    @Test(timeout = 5000)
    public void maximumLimitIncludesEntireInterval() throws IOException {
        assertEquals("7", run("""
                7 1000000000
                0 1000000000 46 0 1000000000 1 0
                """));
    }

    @Test(timeout = 5000)
    public void increasingMeasurementsWithBestIntervalAtEnd() throws IOException {
        assertEquals("5", run("""
                8 4
                0 3 6 9 10 11 12 13
                """));
    }

    @Test(timeout = 5000)
    public void decreasingMeasurementsWithBestIntervalInMiddle() throws IOException {
        assertEquals("4", run("""
                9 3
                30 28 26 24 20 19 18 17 10
                """));
    }

    @Test(timeout = 5000)
    public void repeatedExtremesWhileWindowShrinks() throws IOException {
        assertEquals("5", run("""
                10 2
                4 4 6 6 7 9 9 8 7 10
                """));
    }

    @Test(timeout = 5000)
    public void increasingMeasurementsWithThirtyValues() throws IOException {
        String input = "30 10 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29";
        assertEquals("11", run(input));
    }
}