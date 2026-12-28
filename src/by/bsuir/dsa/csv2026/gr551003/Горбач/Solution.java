package by.bsuir.dsa.csv2026.gr551003.Горбач;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    public record TaskInput(int start, int end, int priority, long cost) {}

    private record Task(int id, int priority, long cost) {}

    private record Event(int time, int type, int taskId) implements Comparable<Event> {
        @Override
        public int compareTo(Event other) {
            if (this.time != other.time) {
                return Integer.compare(this.time, other.time);
            }
            // -1 (end) comes before +1 (start) for half-open intervals [l, r)
            return Integer.compare(this.type, other.type);
        }
    }

    public static long calculateTotalCost(List<TaskInput> inputTasks) {
        int n = inputTasks.size();
        if (n == 0) {
            return 0L;
        }

        Task[] tasks = new Task[n];
        Event[] events = new Event[2 * n];

        for (int i = 0; i < n; i++) {
            TaskInput t = inputTasks.get(i);
            tasks[i] = new Task(i, t.priority(), t.cost());
            events[2 * i] = new Event(t.start(), 1, i);
            events[2 * i + 1] = new Event(t.end(), -1, i);
        }

        Arrays.sort(events);

        PriorityQueue<Task> activeTasks = new PriorityQueue<>(
                Comparator.comparingInt(Task::priority).reversed()
        );
        boolean[] isActive = new boolean[n];

        long totalCost = 0L;
        int prevTime = events[0].time();

        for (Event event : events) {
            int currTime = event.time();

            if (currTime > prevTime) {
                while (!activeTasks.isEmpty() && !isActive[activeTasks.peek().id()]) {
                    activeTasks.poll();
                }
                if (!activeTasks.isEmpty()) {
                    long duration = currTime - prevTime;
                    totalCost += duration * activeTasks.peek().cost();
                }
                prevTime = currTime;
            }

            if (event.type() == 1) {
                isActive[event.taskId()] = true;
                activeTasks.add(tasks[event.taskId()]);
            } else {
                isActive[event.taskId()] = false;
            }
        }

        return totalCost;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = reader.readLine();
        if (firstLine == null || firstLine.trim().isEmpty()) {
            return;
        }

        int n = Integer.parseInt(firstLine.trim());
        List<TaskInput> tasks = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            StringTokenizer tokenizer = new StringTokenizer(reader.readLine());
            int l = Integer.parseInt(tokenizer.nextToken());
            int r = Integer.parseInt(tokenizer.nextToken());
            int p = Integer.parseInt(tokenizer.nextToken());
            long c = Long.parseLong(tokenizer.nextToken());
            tasks.add(new TaskInput(l, r, p, c));
        }

        System.out.println(calculateTotalCost(tasks));
    }

    // ==================== TESTS ====================

    @Test(timeout = 5000)
    public void test1_BasicPreemptionAndResume() {
        List<TaskInput> tasks = List.of(
                new TaskInput(1, 10, 10, 2),
                new TaskInput(3, 7, 20, 5),
                new TaskInput(10, 12, 5, 3)
        );
        assertEquals(36L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test2_FullSubsumptionByHigherPriority() {
        List<TaskInput> tasks = List.of(
                new TaskInput(2, 8, 100, 10),
                new TaskInput(4, 6, 50, 99)
        );
        assertEquals(60L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test3_SingleMinimalTask() {
        List<TaskInput> tasks = List.of(
                new TaskInput(0, 1, 1, 1)
        );
        assertEquals(1L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test4_AdjacentIntervalsAndIdleGap() {
        List<TaskInput> tasks = List.of(
                new TaskInput(0, 2, 10, 5),
                new TaskInput(2, 4, 20, 10),
                new TaskInput(10, 15, 5, 4),
                new TaskInput(15, 20, 15, 2)
        );
        assertEquals(60L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test5_SimultaneousStartTimes() {
        List<TaskInput> tasks = List.of(
                new TaskInput(5, 10, 15, 3),
                new TaskInput(5, 12, 40, 7),
                new TaskInput(5, 8, 25, 100),
                new TaskInput(5, 15, 10, 2)
        );
        assertEquals(55L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test6_SimultaneousEndTimes() {
        List<TaskInput> tasks = List.of(
                new TaskInput(1, 20, 5, 10),
                new TaskInput(5, 20, 50, 4),
                new TaskInput(10, 20, 100, 1)
        );
        assertEquals(70L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test7_NestedPyramidIntervals() {
        List<TaskInput> tasks = List.of(
                new TaskInput(0, 10, 1, 1),
                new TaskInput(1, 9, 2, 2),
                new TaskInput(2, 8, 3, 3),
                new TaskInput(3, 7, 4, 4),
                new TaskInput(4, 6, 5, 5)
        );
        assertEquals(30L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test8_Int32OverflowMaxLimits() {
        List<TaskInput> tasks = List.of(
                new TaskInput(0, 1_000_000_000, 999_999_999, 1_000_000),
                new TaskInput(500_000_000, 1_000_000_000, 1_000_000_000, 999_999)
        );
        assertEquals(999_999_500_000_000L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test9_UnsortedInputAndUnitIntervals() {
        List<TaskInput> tasks = List.of(
                new TaskInput(10, 11, 30, 50),
                new TaskInput(2, 3, 10, 100),
                new TaskInput(5, 6, 20, 75),
                new TaskInput(0, 15, 1, 1)
        );
        assertEquals(237L, calculateTotalCost(tasks));
    }

    @Test(timeout = 5000)
    public void test10_ComplexStressAndLazyDeletion() {
        List<TaskInput> tasks = List.of(
                new TaskInput(450_000_000, 550_000_000, 200, 300_000),
                new TaskInput(800_000_000, 900_000_000, 500, 400_000),
                new TaskInput(100_000_000, 200_000_000, 50, 500_000),
                new TaskInput(0, 1_000_000_000, 10, 1_000_000),
                new TaskInput(600_000_000, 700_000_000, 5, 999_999),
                new TaskInput(200_000_000, 300_000_000, 60, 200_000),
                new TaskInput(800_000_000, 850_000_000, 600, 1),
                new TaskInput(150_000_000, 250_000_000, 40, 800_000),
                new TaskInput(500_000_000, 550_000_000, 150, 700_000),
                new TaskInput(850_000_000, 900_000_000, 450, 2),
                new TaskInput(400_000_000, 600_000_000, 100, 100_000),
                new TaskInput(200_000_000, 250_000_000, 30, 900_000)
        );
        assertEquals(630_000_050_000_000L, calculateTotalCost(tasks));
    }
}