package by.bsuir.dsa.csv2026.gr551004.Якушев;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.StringTokenizer;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;

public class Solution {

    /**
     * A server together with its current number of active requests.
     */
    private static final class Server {
        final long active;
        final long capacity;
        final int id;

        Server(long active, long capacity, int id) {
            this.active = active;
            this.capacity = capacity;
            this.id = id;
        }
    }

    /**
     * Orders servers by active / capacity without floating point,
     * breaking ties by server identifier.
     */
    private static final class ServerComparator implements Comparator<Server> {
        @Override
        public int compare(Server a, Server b) {
            long left = a.active * b.capacity;
            long right = b.active * a.capacity;

            if (left != right) {
                return Long.compare(left, right);
            }

            return Integer.compare(a.id, b.id);
        }
    }

    /**
     * Request completion event.
     */
    private static final class Event implements Comparable<Event> {
        final long finishTime;
        final int serverId;

        Event(long finishTime, int serverId) {
            this.finishTime = finishTime;
            this.serverId = serverId;
        }

        @Override
        public int compareTo(Event other) {
            int byTime = Long.compare(finishTime, other.finishTime);
            return byTime != 0 ? byTime : Integer.compare(serverId, other.serverId);
        }
    }

    /**
     * Fast token-by-token input reader.
     */
    private static final class FastScanner {
        private final BufferedReader reader;
        private StringTokenizer tokens;

        FastScanner(InputStream input) {
            this.reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8)
            );
        }

        String next() throws IOException {
            while (tokens == null || !tokens.hasMoreTokens()) {
                String line = reader.readLine();
                if (line == null) {
                    return null;
                }
                tokens = new StringTokenizer(line);
            }
            return tokens.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner in = new FastScanner(System.in);

        int serverCount = in.nextInt();
        int requestCount = in.nextInt();

        long[] capacity = new long[serverCount];
        long[] active = new long[serverCount];

        TreeSet<Server> servers = new TreeSet<>(new ServerComparator());

        for (int i = 0; i < serverCount; i++) {
            capacity[i] = in.nextLong();
            servers.add(new Server(0, capacity[i], i));
        }

        PriorityQueue<Event> completionEvents = new PriorityQueue<>();
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < requestCount; i++) {
            long arrivalTime = in.nextLong();
            long duration = in.nextLong();

            // Complete every request that has finished by arrivalTime.
            while (!completionEvents.isEmpty()
                    && completionEvents.peek().finishTime <= arrivalTime) {
                Event event = completionEvents.poll();
                int serverId = event.serverId;

                servers.remove(new Server(active[serverId], capacity[serverId], serverId));
                active[serverId]--;
                servers.add(new Server(active[serverId], capacity[serverId], serverId));
            }

            // Pick the server with the smallest relative load.
            Server selected = servers.first();
            int serverId = selected.id;

            servers.remove(selected);
            active[serverId]++;
            servers.add(new Server(active[serverId], capacity[serverId], serverId));

            completionEvents.add(new Event(arrivalTime + duration, serverId));
            output.append(serverId + 1).append('\n');
        }

        System.out.print(output);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(
            input.getBytes(StandardCharsets.UTF_8)
        );
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        try {
            System.setIn(in);
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                1 5
                5
                0 3
                1 2
                2 1
                3 4
                4 1
                """;

        assertEquals("""
                1
                1
                1
                1
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 6
                1 1 1
                0 5
                0 5
                0 5
                1 2
                5 3
                5 1
                """;

        assertEquals("""
                1
                2
                3
                1
                1
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                3 7
                1 2 4
                0 10
                0 10
                0 10
                0 10
                0 10
                1 2
                2 2
                """;

        assertEquals("""
                1
                2
                3
                3
                2
                3
                3
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                2 5
                2 1
                0 4
                1 4
                4 3
                4 1
                5 2
                """;

        assertEquals("""
                1
                2
                1
                1
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                3 6
                3 2 1
                0 2
                0 2
                0 2
                0 2
                2 5
                2 1
                """;

        assertEquals("""
                1
                2
                3
                1
                1
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                2 6
                2 3
                0 5
                0 5
                1 1
                2 1
                5 2
                5 2
                """;

        assertEquals("""
                1
                2
                2
                2
                1
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                3 6
                1 3 2
                0 100
                0 1
                0 1
                1 10
                2 10
                100 1
                """;

        assertEquals("""
                1
                2
                3
                2
                3
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                3 7
                5 2 1
                0 3
                0 3
                0 3
                0 3
                3 3
                3 3
                6 2
                """;

        assertEquals("""
                1
                2
                3
                1
                1
                2
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                3 7
                2 4 3
                0 7
                0 7
                0 7
                2 2
                2 2
                7 3
                7 3
                """;

        assertEquals("""
                1
                2
                3
                2
                3
                1
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                4 9
                1 2 3 4
                0 8
                0 8
                0 8
                0 8
                0 8
                1 1
                1 1
                8 2
                8 2
                """;

        assertEquals("""
                1
                2
                3
                4
                4
                3
                2
                1
                2
                """.trim(), run(input));
    }
}
