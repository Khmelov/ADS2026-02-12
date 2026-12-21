package by.bsuir.dsa.csv2026.gr551003.Ступаков;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final int MINUTES_PER_DAY = 1440;
    private static final int CLEANING_MINUTES = 4;

    private static final int PENDING = 0;
    private static final int STARTED = 1;
    private static final int CANCELLED = 2;
    private static final int REJECTED = 3;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int eventCount = scanner.nextInt();
        int machineCount = scanner.nextInt();

        int[] load = new int[MINUTES_PER_DAY + CLEANING_MINUTES + 1];
        int[] bookingStart = new int[eventCount + 1];
        int[] bookingEnd = new int[eventCount + 1];
        int[] bookingState = new int[eventCount + 1];
        int[] machineBusyUntil = new int[eventCount + 1];

        PriorityQueue<int[]> pending = new PriorityQueue<>(
                Comparator.<int[]>comparingInt(booking -> booking[0])
                        .thenComparingInt(booking -> booking[1]));

        int requestCount = 0;
        int machinesInUse = 0;
        StringBuilder output = new StringBuilder();

        for (int event = 0; event < eventCount; event++) {
            String command = scanner.next();

            if (command.equals("BOOK")) {
                int requestId = ++requestCount;
                int start = parseTime(scanner.next());
                int end = parseTime(scanner.next());
                int occupiedUntil = end + CLEANING_MINUTES;

                if (hasFreeCapacity(load, start, occupiedUntil, machineCount)) {
                    changeLoad(load, start, occupiedUntil, 1);
                    bookingStart[requestId] = start;
                    bookingEnd[requestId] = end;
                    bookingState[requestId] = PENDING;
                    pending.add(new int[]{start, requestId});
                    output.append("REQUEST #").append(requestId).append(" ACCEPTED\n");
                } else {
                    bookingState[requestId] = REJECTED;
                    output.append("REQUEST #").append(requestId).append(" REJECTED\n");
                }

            } else if (command.equals("CANCEL")) {
                int requestId = scanner.nextInt();

                if (requestId >= 1 && requestId <= requestCount && bookingState[requestId] == PENDING) {
                    changeLoad(load, bookingStart[requestId], bookingEnd[requestId] + CLEANING_MINUTES, -1);
                    bookingState[requestId] = CANCELLED;
                    output.append("REQUEST #").append(requestId).append(" CANCELLED\n");
                } else {
                    output.append("REQUEST #").append(requestId).append(" CANCELLATION IMPOSSIBLE\n");
                }

            } else if (command.equals("TIME")) {
                int currentTime = parseTime(scanner.next());
                output.append("TIME ").append(formatTime(currentTime)).append("\n");

                while (!pending.isEmpty() && pending.peek()[0] <= currentTime) {
                    int requestId = pending.poll()[1];
                    if (bookingState[requestId] != PENDING) {
                        continue;
                    }
                    bookingState[requestId] = STARTED;

                    int machine = findFreeMachine(machineBusyUntil, machinesInUse, bookingStart[requestId]);
                    if (machine == 0) {
                        machine = ++machinesInUse;
                    }
                    machineBusyUntil[machine] = bookingEnd[requestId] + CLEANING_MINUTES;

                    output.append("REQUEST #").append(requestId)
                            .append(" MACHINE ").append(machine).append(" ASSIGNED\n");
                }
            }
        }

        System.out.print(output);
    }

    private static boolean hasFreeCapacity(int[] load, int start, int end, int machineCount) {
        int maxLoad = 0;
        for (int minute = start; minute <= end; minute++) {
            maxLoad = Math.max(maxLoad, load[minute]);
        }
        return maxLoad < machineCount;
    }

    private static void changeLoad(int[] load, int start, int end, int delta) {
        for (int minute = start; minute <= end; minute++) {
            load[minute] += delta;
        }
    }

    private static int findFreeMachine(int[] machineBusyUntil, int machinesInUse, int sessionStart) {
        for (int machine = 1; machine <= machinesInUse; machine++) {
            if (machineBusyUntil[machine] < sessionStart) {
                return machine;
            }
        }
        return 0;
    }

    private static int parseTime(String hhmm) {
        String[] parts = hhmm.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    private static String formatTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    // Тесты

    @Test(timeout = 5000)
    public void testA() throws Exception {
        String input = """
                4 1
                BOOK 09:00 09:30
                BOOK 09:34 10:00
                BOOK 09:35 10:00
                TIME 09:35
                """;

        assertEquals("""
                REQUEST #1 ACCEPTED
                REQUEST #2 REJECTED
                REQUEST #3 ACCEPTED
                TIME 09:35
                REQUEST #1 MACHINE 1 ASSIGNED
                REQUEST #3 MACHINE 1 ASSIGNED""", run(input));
    }

    @Test(timeout = 5000)
    public void testB() throws Exception {
        String input = """
                3 1
                BOOK 10:00 11:00
                BOOK 10:30 11:30
                CANCEL 2
                """;

        assertEquals("""
                REQUEST #1 ACCEPTED
                REQUEST #2 REJECTED
                REQUEST #2 CANCELLATION IMPOSSIBLE""", run(input));
    }

    @Test(timeout = 5000)
    public void testC() throws Exception {
        String input = """
                4 1
                BOOK 08:00 09:00
                BOOK 08:30 09:30
                CANCEL 1
                BOOK 08:30 09:30
                """;

        assertEquals("""
                REQUEST #1 ACCEPTED
                REQUEST #2 REJECTED
                REQUEST #1 CANCELLED
                REQUEST #3 ACCEPTED""", run(input));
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