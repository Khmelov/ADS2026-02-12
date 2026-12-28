package by.bsuir.dsa.csv2026.gr551003.Бровка;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static class Event {
        String name;
        long frequency;
        int length;
        String code;

        Event(String name, long frequency) {
            this.name = name;
            this.frequency = frequency;
            this.length = 0;
            this.code = "";
        }
    }

    private static String toBinary(long value, int length) {
        char[] result = new char[length];
        Arrays.fill(result, '0');

        for (int i = length - 1; i >= 0; i--) {
            if ((value & 1L) != 0L) {
                result[i] = '1';
            }
            value >>= 1;
        }

        return new String(result);
    }

    private static boolean buildOptimalLengths(
            List<Event> events,
            int maxLength,
            long[] minimumCost
    ) {
        int n = events.size();
        int capacity = 1 << maxLength;
        long inf = Long.MAX_VALUE / 4;

        events.sort((a, b) -> {
            if (a.frequency != b.frequency) {
                return Long.compare(b.frequency, a.frequency);
            }
            return a.name.compareTo(b.name);
        });

        long[][] dp = new long[n + 1][capacity + 1];

        for (long[] row : dp) {
            Arrays.fill(row, inf);
        }

        dp[0][0] = 0;

        for (int i = 1; i <= n; i++) {
            for (int used = 0; used <= capacity; used++) {
                if (dp[i - 1][used] == inf) {
                    continue;
                }

                for (int length = 1; length <= maxLength; length++) {
                    int costUnits = 1 << (maxLength - length);

                    if (used + costUnits > capacity) {
                        continue;
                    }

                    long candidate =
                            dp[i - 1][used]
                                    + events.get(i - 1).frequency * length;

                    dp[i][used + costUnits] =
                            Math.min(dp[i][used + costUnits], candidate);
                }
            }
        }

        int bestUsed = -1;
        minimumCost[0] = inf;

        for (int used = 0; used <= capacity; used++) {
            long value = dp[n][used];

            if (value < minimumCost[0]) {
                minimumCost[0] = value;
                bestUsed = used;
            }
        }

        if (bestUsed == -1) {
            return false;
        }

        int used = bestUsed;

        for (int i = n; i >= 1; i--) {
            boolean found = false;

            for (int length = 1; length <= maxLength; length++) {
                int costUnits = 1 << (maxLength - length);

                if (used < costUnits) {
                    continue;
                }

                int previousUsed = used - costUnits;
                long previous = dp[i - 1][previousUsed];

                if (previous == inf) {
                    continue;
                }

                long candidate =
                        previous
                                + events.get(i - 1).frequency * length;

                if (candidate == dp[i][used]) {
                    events.get(i - 1).length = length;
                    used = previousUsed;
                    found = true;
                    break;
                }
            }

            if (!found) {
                return false;
            }
        }

        return true;
    }

    private static void buildCanonicalCodes(List<Event> events) {
        List<Event> ordered = new ArrayList<>(events);

        ordered.sort(Comparator
                .comparingInt((Event e) -> e.length)
                .thenComparing(e -> e.name));

        long code = 0;
        int previousLength = ordered.get(0).length;

        ordered.get(0).code = toBinary(code, previousLength);

        for (int i = 1; i < ordered.size(); i++) {
            code++;

            code <<= ordered.get(i).length - previousLength;

            previousLength = ordered.get(i).length;
            ordered.get(i).code = toBinary(code, previousLength);
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        if (!input.hasNextInt()) {
            System.out.println("Error: Invalid input format.");
            return;
        }

        int n = input.nextInt();

        if (!input.hasNextInt()) {
            System.out.println("Error: Invalid input format.");
            return;
        }

        int maxLength = input.nextInt();

        if (n < 1 || n > 100 || maxLength < 1 || maxLength > 10) {
            System.out.println(
                    "Error: N must be between 1 and 100, "
                            + "and L must be between 1 and 10."
            );
            return;
        }

        if (n > (1 << maxLength)) {
            System.out.println(
                    "No solution: Too many events for the "
                            + "specified maximum code length."
            );
            return;
        }

        List<Event> events = new ArrayList<>();
        Set<String> names = new HashSet<>();

        for (int i = 0; i < n; i++) {
            if (!input.hasNext()) {
                System.out.println("Error: Invalid event data.");
                return;
            }

            String name = input.next();

            if (!input.hasNextLong()) {
                System.out.println("Error: Invalid event data.");
                return;
            }

            long frequency = input.nextLong();

            if (frequency < 1 || frequency > 1_000_000_000L) {
                System.out.println(
                        "Error: Frequency must be between 1 and 1000000000."
                );
                return;
            }

            if (!names.add(name)) {
                System.out.println("Error: Event names must be unique.");
                return;
            }

            events.add(new Event(name, frequency));
        }

        long[] minimumCost = {0};

        if (!buildOptimalLengths(events, maxLength, minimumCost)) {
            System.out.println("No solution found.");
            return;
        }

        buildCanonicalCodes(events);

        events.sort(Comparator.comparing(e -> e.name));

        for (Event event : events) {
            System.out.println(
                    event.name + " "
                            + event.frequency + " "
                            + event.code + " "
                            + event.length
            );
        }

        System.out.println("Minimum total bits " + minimumCost[0]);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in =
                new ByteArrayInputStream(input.getBytes());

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

    @Test
    public void testExample1() throws Exception {
        String input = """
                4 3
                A 50
                B 25
                C 15
                D 10
                """;

        assertEquals("""
                A 50 0 1
                B 25 10 2
                C 15 110 3
                D 10 111 3
                Minimum total bits 175
                """.trim(), run(input));
    }

    @Test
    public void testExample2() throws Exception {
        String input = """
                1 1
                A 7
                """;

        assertEquals("""
                A 7 0 1
                Minimum total bits 7
                """.trim(), run(input));
    }

    @Test
    public void testExample3() throws Exception {
        String input = """
                2 1
                A 100
                B 1
                """;

        assertEquals("""
                A 100 0 1
                B 1 1 1
                Minimum total bits 101
                """.trim(), run(input));
    }

    @Test
    public void testExample4() throws Exception {
        String input = """
                3 2
                A 10
                B 5
                A 3
                """;

        assertEquals(
                "Error: Event names must be unique.",
                run(input)
        );
    }

    @Test
    public void testExample5() throws Exception {
        String input = """
                101 11
                """;

        assertEquals(
                "Error: N must be between 1 and 100, and L must be between 1 and 10.",
                run(input)
        );
    }

    @Test
    public void testExample6() throws Exception {
        String input = """
                2 2
                A 0
                B 5
                """;

        assertEquals(
                "Error: Frequency must be between 1 and 1000000000.",
                run(input)
        );
    }

    @Test
    public void testExample7() throws Exception {
        String input = """
                5 3
                A 40
                B 20
                C 10
                D 5
                E 1
                """;

        assertEquals("""
                A 40 0 1
                B 20 100 3
                C 10 101 3
                D 5 110 3
                E 1 111 3
                Minimum total bits 148
                """.trim(), run(input));
    }

    @Test
    public void testExample8() throws Exception {
        String input = """
                8 3
                A 5
                B 5
                C 5
                D 5
                E 5
                F 5
                G 5
                H 5
                """;

        assertEquals("""
                A 5 000 3
                B 5 001 3
                C 5 010 3
                D 5 011 3
                E 5 100 3
                F 5 101 3
                G 5 110 3
                H 5 111 3
                Minimum total bits 120
                """.trim(), run(input));
    }

    @Test
    public void testExample9() throws Exception {
        String input = """
                6 3
                A 1000000000
                B 500000000
                C 250000000
                D 125000000
                E 62500000
                F 31250000
                """;

        assertEquals("""
                A 1000000000 00 2
                B 500000000 01 2
                C 250000000 100 3
                D 125000000 101 3
                E 62500000 110 3
                F 31250000 111 3
                Minimum total bits 4406250000
                """.trim(), run(input));
    }

    @Test
    public void testExample10() throws Exception {
        String input = """
                5 2
                A 5
                B 4
                C 3
                D 2
                E 1
                """;

        assertEquals(
                "No solution: Too many events for the specified maximum code length.",
                run(input)
        );
    }
}
