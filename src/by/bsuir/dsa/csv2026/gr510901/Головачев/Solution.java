package by.bsuir.dsa.csv2026.gr510901.Головачев;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    private record Task(int duration, long deadline) {}

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String firstLine = br.readLine();
        if (firstLine == null || firstLine.isBlank()) {
            return;
        }

        int n = Integer.parseInt(firstLine.trim());
        Task[] tasks = new Task[n];
        for (int i = 0; i < n; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            int duration = Integer.parseInt(st.nextToken());
            long deadline = Long.parseLong(st.nextToken());
            tasks[i] = new Task(duration, deadline);
        }

        Arrays.sort(tasks, Comparator.comparingLong(Task::deadline));

        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
        long totalTime = 0L;

        for (Task task : tasks) {
            totalTime += task.duration();
            maxHeap.offer(task.duration());
            if (totalTime > task.deadline()) {
                totalTime -= maxHeap.poll();
            }
        }

        System.out.println(maxHeap.size() + " " + totalTime);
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

    @Test(timeout = 5000)
    public void test01_Sample() throws Exception {
        assertEquals("3 8", run("""
                5
                5 6
                7 11
                3 7
                2 11
                3 7
                """));
    }

    @Test(timeout = 5000)
    public void test02_SingleTaskBoundary() throws Exception {
        assertEquals("1 100", run("1\n100 100\n"));
    }

    @Test(timeout = 5000)
    public void test03_NoFeasibleTasks() throws Exception {
        assertEquals("0 0", run("""
                4
                10 9
                1000000 999999
                2 1
                500 100
                """));
    }

    @Test(timeout = 5000)
    public void test04_EqualDeadlinesAndDuplicates() throws Exception {
        assertEquals("5 15", run("""
                8
                7 15
                3 15
                5 15
                3 15
                2 15
                10 15
                5 15
                2 15
                """));
    }

    @Test(timeout = 5000)
    public void test05_TieBreakingMinTotalTime() throws Exception {
        assertEquals("3 9", run("""
                6
                6 8
                3 4
                4 10
                5 8
                2 10
                9 10
                """));
    }

    @Test(timeout = 5000)
    public void test06_ReverseDeadlinesCascadingEvictions() throws Exception {
        assertEquals("7 19", run("""
                12
                2 20
                3 20
                15 20
                4 15
                4 15
                12 15
                2 10
                2 10
                9 10
                3 6
                3 6
                6 6
                """));
    }

    @Test(timeout = 5000)
    public void test07_Int32OverflowCheck() throws Exception {
        List<long[]> t = new ArrayList<>(List.of(
                new long[]{1_000_000_000L, 1_000_000_000_000_000L},
                new long[]{1_000_000_000L, 1_000_000_000_000_000L},
                new long[]{1_000_000_000L, 1_000_000_000_000_000L},
                new long[]{900_000_000L, 3_000_000_000L},
                new long[]{900_000_000L, 3_000_000_000L},
                new long[]{900_000_000L, 3_000_000_000L},
                new long[]{800_000_000L, 2_500_000_000L},
                new long[]{900_000_000L, 5_000_000_000L},
                new long[]{1_000_000_000L, 999_999_999L},
                new long[]{1_000_000_000L, 2_000_000_000L}
        ));
        Collections.shuffle(t, new Random(7));
        assertEquals("7 6500000000", run(formatTasks(t)));
    }

    @Test(timeout = 5000)
    public void test08_MixedRandomizedEdgeValues() throws Exception {
        Random rng = new Random(42);
        List<long[]> t = new ArrayList<>(100);
        t.add(new long[]{1L, 1L});
        t.add(new long[]{1_000_000_000L, 1_000_000_000_000_000L});
        t.add(new long[]{1_000_000_000L, 999_999_999L});
        t.add(new long[]{1L, 1_000_000_000_000_000L});
        for (int i = 0; i < 96; i++) {
            double r = rng.nextDouble();
            long p, d;
            if (r < 0.12) {
                p = 100 + rng.nextInt(1_000_000_000 - 100);
                d = 1 + rng.nextInt((int) (p - 1));
            } else if (r < 0.85) {
                p = 1 + rng.nextInt(50_000);
                d = p + rng.nextInt((int) (2_000_001 - p));
            } else {
                p = 1 + rng.nextInt(1_000_000_000);
                d = 1_000_000_000L + (Math.abs(rng.nextLong()) % 999_999_000_000_001L);
            }
            t.add(new long[]{p, d});
        }
        assertEquals("88 9961472274", run(formatTasks(t)));
    }

    @Test(timeout = 5000)
    public void test09_StressHeavyHeapChurn() throws Exception {
        Random rng = new Random(2026);
        List<long[]> t = new ArrayList<>(100);
        long curD = 0L;
        for (int i = 0; i < 100; i++) {
            long p;
            if (i % 2 == 0) {
                p = Math.max(1L, 100_000L - (i / 2L) * 1_500L);
                curD += 35_000L;
            } else {
                p = 1 + rng.nextInt(25_000);
                curD += 15_000L;
            }
            t.add(new long[]{p, Math.min(curD, 1_000_000_000_000_000L)});
        }
        Collections.shuffle(t, rng);
        assertEquals("85 2394664", run(formatTasks(t)));
    }

    @Test(timeout = 5000)
    public void test10_StressMaxLongTotalTime() throws Exception {
        Random rng = new Random(9999);
        List<long[]> t = new ArrayList<>(80);
        for (int i = 0; i < 70; i++) {
            t.add(new long[]{1_000_000_000L - (i % 10), 1_000_000_000_000_000L - (i % 100)});
        }
        for (int i = 0; i < 10; i++) {
            t.add(new long[]{1_000_000_000L, 999_999_999L - i});
        }
        Collections.shuffle(t, rng);
        assertEquals("70 69999999685", run(formatTasks(t)));
    }

    private static String formatTasks(List<long[]> tasks) {
        StringBuilder sb = new StringBuilder(tasks.size() * 20);
        sb.append(tasks.size()).append('\n');
        for (long[] task : tasks) {
            sb.append(task[0]).append(' ').append(task[1]).append('\n');
        }
        return sb.toString();
    }
}
