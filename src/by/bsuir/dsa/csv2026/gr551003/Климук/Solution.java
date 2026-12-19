package by.bsuir.dsa.csv2026.gr551003.Климук;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    static class Task implements Comparable<Task> {
        long time;
        String id;

        Task(long time, String id) {
            this.time = time;
            this.id = id;
        }

        @Override
        public int compareTo(Task other) {
            int result = Long.compare(this.time, other.time);

            if (result != 0) {
                return result;
            }

            return this.id.compareTo(other.id);
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in)
        );

        int Q = Integer.parseInt(br.readLine().trim());

        PriorityQueue<Task> tasks = new PriorityQueue<>();
        HashSet<String> active = new HashSet<>();

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < Q; i++) {
            String[] parts = br.readLine().trim().split("\\s+");

            String command = parts[0];

            if (command.equals("ADD")) {
                String id = parts[1];
                long time = Long.parseLong(parts[2]);

                tasks.add(new Task(time, id));
                active.add(id);
            }

            else if (command.equals("CANCEL")) {
                String id = parts[1];
                active.remove(id);
            }

            else if (command.equals("POLL")) {
                long now = Long.parseLong(parts[1]);
                
                while (!tasks.isEmpty() && !active.contains(tasks.peek().id)) {
                    tasks.poll();
                }
                
                if (tasks.isEmpty() || tasks.peek().time > now) {
                    output.append("-\n");
                } else {
                    Task task = tasks.poll();

                    active.remove(task.id);

                    output.append(task.id).append('\n');
                }
            }
        }

        System.out.print(output);
    }
}


class MainTest {

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(
                input.getBytes("UTF-8")
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        System.setIn(in);
        System.setOut(new PrintStream(out, true, "UTF-8"));

        try {
            Solution.main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }
    
    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                7
                ADD pay_2 30
                ADD pay_1 20
                ADD mail_1 20
                POLL 19
                POLL 20
                POLL 20
                POLL 30
                """;

        assertEquals("""
                -
                mail_1
                pay_1
                pay_2
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testEmptyQueue() throws Exception {
        String input = """
                4
                POLL 0
                POLL 100
                CANCEL missing
                POLL 100
                """;

        assertEquals("""
                -
                -
                -
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testCancelSingleTask() throws Exception {
        String input = """
                5
                ADD a 5
                CANCEL a
                POLL 5
                ADD b 7
                POLL 7
                """;

        assertEquals("""
                -
                b
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testFutureTasks() throws Exception {
        String input = """
                5
                ADD task 100
                POLL 99
                POLL 99
                POLL 100
                POLL 100
                """;

        assertEquals("""
                -
                -
                task
                -
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testSameTime() throws Exception {
        String input = """
                7
                ADD z 10
                ADD b 10
                ADD a 10
                CANCEL x
                POLL 10
                POLL 10
                POLL 10
                """;

        assertEquals("""
                a
                b
                z
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testCancelMinimumTask() throws Exception {
        String input = """
                8
                ADD a 50
                ADD b 20
                ADD c 30
                CANCEL b
                POLL 25
                POLL 30
                POLL 50
                POLL 60
                """;

        assertEquals("""
                -
                c
                a
                -
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testRepeatedPoll() throws Exception {
        String input = """
                6
                ADD x 1
                ADD y 2
                POLL 1
                POLL 1
                POLL 2
                POLL 2
                """;

        assertEquals("""
                x
                -
                y
                -
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testMaximumTime() throws Exception {
        String input = """
                4
                ADD max 1000000000000000000
                POLL 999999999999999999
                POLL 1000000000000000000
                POLL 1000000000000000000
                """;

        assertEquals("""
                -
                max
                -
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testLongIdentifiers() throws Exception {
        String input = """
                5
                ADD webhook_payment_refund_00000000000000001 42
                ADD webhook_payment_refund_00000000000000000 42
                POLL 42
                POLL 42
                POLL 42
                """;

        assertEquals("""
                webhook_payment_refund_00000000000000000
                webhook_payment_refund_00000000000000001
                -
                """.trim(), run(input));
    }
    
    @Test(timeout = 5000)
    public void testMixedOperations() throws Exception {
        String input = """
                12
                ADD a 8
                ADD b 3
                ADD c 5
                CANCEL b
                ADD d 3
                POLL 2
                POLL 3
                CANCEL a
                POLL 5
                POLL 100
                POLL 100
                CANCEL c
                """;

        assertEquals("""
                -
                d
                c
                -
                -
                """.trim(), run(input));
    }
}
