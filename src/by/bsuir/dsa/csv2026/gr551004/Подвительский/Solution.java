package by.bsuir.dsa.csv2026.gr551004.Подвительский;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

/**
 * Решение задачи:
 * «Подбор минимального пула воркеров CI/CD под SLA времени ожидания (средняя сложность)».
 *
 * Автор: Подвительский Михаил Александрович
 * Группа: 551004
 */
public class Solution {

    public static final String IMPOSSIBLE = "IMPOSSIBLE";

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringBuilder allInput = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.isEmpty()) {
                if (allInput.length() > 0) {
                    allInput.append(' ');
                }
                allInput.append(line);
            }
        }
        String input = allInput.toString().trim();
        if (input.isEmpty()) {
            return;
        }
        System.out.println(solve(input));
    }

    public static String solve(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input must not be empty");
        }
        StringTokenizer st = new StringTokenizer(input);
        int n = Integer.parseInt(st.nextToken());
        long m = Long.parseLong(st.nextToken());
        long maxWait = Long.parseLong(st.nextToken());

        long[] arrivalTimes = new long[n];
        long[] durations = new long[n];
        for (int i = 0; i < n; i++) {
            arrivalTimes[i] = Long.parseLong(st.nextToken());
            durations[i] = Long.parseLong(st.nextToken());
        }

        int answer = findMinimumRunners(n, m, maxWait, arrivalTimes, durations);
        return answer == -1 ? IMPOSSIBLE : Integer.toString(answer);
    }

    public static int findMinimumRunners(
            int n,
            long maxRunnersQuota,
            long maxWait,
            long[] arrivalTimes,
            long[] durations
    ) {
        validateInput(n, maxRunnersQuota, maxWait, arrivalTimes, durations);

        int lo = 1;
        int hi = (int) Math.min((long) n, maxRunnersQuota);
        int best = -1;

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (canServe(mid, arrivalTimes, durations, maxWait)) {
                best = mid;
                hi = mid - 1;
            } else {
                lo = mid + 1;
            }
        }
        return best;
    }

    public static boolean canServe(
            int runners,
            long[] arrivalTimes,
            long[] durations,
            long maxWait
    ) {
        if (runners <= 0) {
            return false;
        }
        if (runners >= arrivalTimes.length) {
            return true;
        }

        long[] minHeap = new long[runners];
        for (int i = 0; i < arrivalTimes.length; i++) {
            long earliestFree = minHeap[0];
            long startTime = Math.max(arrivalTimes[i], earliestFree);
            if (startTime - arrivalTimes[i] > maxWait) {
                return false;
            }
            minHeap[0] = startTime + durations[i];
            siftDown(minHeap, runners, 0);
        }
        return true;
    }

    private static void siftDown(long[] heap, int size, int idx) {
        long value = heap[idx];
        int half = size >>> 1;
        while (idx < half) {
            int left = (idx << 1) + 1;
            int right = left + 1;
            int smallest = left;
            if (right < size && heap[right] < heap[left]) {
                smallest = right;
            }
            if (value <= heap[smallest]) {
                break;
            }
            heap[idx] = heap[smallest];
            idx = smallest;
        }
        heap[idx] = value;
    }

    private static void validateInput(
            int n,
            long maxRunnersQuota,
            long maxWait,
            long[] arrivalTimes,
            long[] durations
    ) {
        if (n < 1) {
            throw new IllegalArgumentException("N must be >= 1");
        }
        if (maxRunnersQuota < 1) {
            throw new IllegalArgumentException("M must be >= 1");
        }
        if (maxWait < 0) {
            throw new IllegalArgumentException("L must be >= 0");
        }
        if (arrivalTimes == null || durations == null
                || arrivalTimes.length != n || durations.length != n) {
            throw new IllegalArgumentException("Arrays must have length N");
        }
        long prevTime = -1L;
        for (int i = 0; i < n; i++) {
            if (arrivalTimes[i] < 0) {
                throw new IllegalArgumentException("Arrival times must be >= 0");
            }
            if (arrivalTimes[i] < prevTime) {
                throw new IllegalArgumentException("Arrival times must be non-decreasing");
            }
            if (durations[i] < 1) {
                throw new IllegalArgumentException("Durations must be >= 1");
            }
            prevTime = arrivalTimes[i];
        }
    }

    @Test(timeout = 5000)
    public void testCase01_BasicExample() throws Exception {
        String input = "5 4 3 0 5 1 4 2 6 4 3 6 2";
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testCase02_MinimalInput() throws Exception {
        String input = "1 1 0 0 1";
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase03_ImpossibleSla() throws Exception {
        String input = "4 2 2 0 10 1 10 2 10 3 10";
        assertEquals("IMPOSSIBLE", run(input));
    }

    @Test(timeout = 5000)
    public void testCase04_ZeroWaitTolerance() throws Exception {
        String input = "5 5 0 0 4 1 4 2 4 4 3 5 2";
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testCase05_ExactBoundaryWait() throws Exception {
        String input = "4 4 5 0 7 0 6 1 3 2 4";
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testCase06_SimultaneousBurstDuplicates() throws Exception {
        String input = "6 10 4 100 3 100 4 100 5 100 2 100 3 100 2";
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void testCase07_CascadingBacklog() throws Exception {
        String input = "6 6 3 0 5 0 5 3 5 3 5 6 5 6 5";
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testCase08_LongOverflowProtection() throws Exception {
        String input = "5 2 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 2000000000 1000000000";
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testCase09_LargeQuotaSequentialStream() throws Exception {
        String input = "5 1000000000 0 0 10 10 10 20 10 30 10 40 10";
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase10_MultiWaveMixedWorkload() throws Exception {
        String input = "24 12 6 0 8 0 7 1 9 1 6 2 5 2 8 3 4 4 6 4 7 5 3 6 9 6 5 15 10 15 10 15 10 15 10 16 8 16 8 17 6 18 5 19 4 25 3 26 2 30 1";
        assertEquals("7", run(input));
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
