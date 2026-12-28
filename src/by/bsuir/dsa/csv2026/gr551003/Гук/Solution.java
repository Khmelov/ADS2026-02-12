package by.bsuir.dsa.csv2026.gr551003.Гук;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final class Entry implements Comparable<Entry> {
        final long id;
        final long size;
        final long priority;
        final long arrivalOrder;

        Entry(long id, long size, long priority, long arrivalOrder) {
            this.id = id;
            this.size = size;
            this.priority = priority;
            this.arrivalOrder = arrivalOrder;
        }

        @Override
        public int compareTo(Entry other) {
            int cmpPrio = Long.compare(this.priority, other.priority);
            if (cmpPrio != 0) {
                return cmpPrio;
            }
            int cmpOrder = Long.compare(this.arrivalOrder, other.arrivalOrder);
            if (cmpOrder != 0) {
                return cmpOrder;
            }
            return Long.compare(this.id, other.id);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.ROOT);
        if (!scanner.hasNextLong()) {
            return;
        }

        long maxDescriptors = scanner.nextLong();
        long maxBytes = scanner.nextLong();
        long queryCount = scanner.nextLong();

        TreeSet<Entry> activeByPriority = new TreeSet<>();
        Map<Long, Entry> activeById = new HashMap<>();

        long usedDescriptors = 0;
        long usedBytes = 0;
        long arrivalCounter = 0;

        StringBuilder output = new StringBuilder();

        for (long q = 0; q < queryCount; q++) {
            if (!scanner.hasNext()) {
                break;
            }
            String op = scanner.next();
            if ("ADD".equals(op)) {
                long id = scanner.nextLong();
                long size = scanner.nextLong();
                long priority = scanner.nextLong();

                long freeDescriptorsAfterAdd = maxDescriptors - usedDescriptors - 1;
                long neededBytesToFree = (usedBytes + size) - maxBytes;

                if (freeDescriptorsAfterAdd >= 0 && neededBytesToFree <= 0) {
                    Entry entry = new Entry(id, size, priority, ++arrivalCounter);
                    activeByPriority.add(entry);
                    activeById.put(id, entry);
                    usedDescriptors++;
                    usedBytes += size;
                    output.append("ACCEPT 0\n");
                    continue;
                }

                long potentialFreedDescriptors = 0;
                long potentialFreedBytes = 0;
                for (Entry candidate : activeByPriority) {
                    if (candidate.priority >= priority) {
                        break;
                    }
                    potentialFreedDescriptors++;
                    potentialFreedBytes += candidate.size;
                    if (freeDescriptorsAfterAdd + potentialFreedDescriptors >= 0
                            && potentialFreedBytes >= neededBytesToFree) {
                        break;
                    }
                }

                boolean canFit = (freeDescriptorsAfterAdd + potentialFreedDescriptors >= 0)
                        && (potentialFreedBytes >= Math.max(0L, neededBytesToFree));

                if (!canFit) {
                    output.append("REJECT\n");
                    continue;
                }

                List<Long> evictedIds = new ArrayList<>();
                while ((maxDescriptors - usedDescriptors < 1) || (usedBytes + size > maxBytes)) {
                    Entry victim = activeByPriority.pollFirst();
                    if (victim == null || victim.priority >= priority) {
                        break;
                    }
                    activeById.remove(victim.id);
                    usedDescriptors--;
                    usedBytes -= victim.size;
                    evictedIds.add(victim.id);
                }

                Entry entry = new Entry(id, size, priority, ++arrivalCounter);
                activeByPriority.add(entry);
                activeById.put(id, entry);
                usedDescriptors++;
                usedBytes += size;

                output.append("ACCEPT ").append(evictedIds.size());
                for (long evictedId : evictedIds) {
                    output.append(' ').append(evictedId);
                }
                output.append('\n');
            } else if ("FREE".equals(op)) {
                long id = scanner.nextLong();
                Entry removed = activeById.remove(id);
                if (removed != null) {
                    activeByPriority.remove(removed);
                    usedDescriptors--;
                    usedBytes -= removed.size;
                }
            }
        }

        System.out.print(output.toString());
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                2 100 6
                ADD 1 60 10
                ADD 2 50 5
                ADD 3 50 20
                ADD 4 40 30
                FREE 3
                ADD 5 80 15
                """;

        assertEquals("""
                ACCEPT 0
                REJECT
                ACCEPT 1 1
                ACCEPT 0
                REJECT
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 1000 6
                ADD 10 10 5
                ADD 20 10 5
                ADD 30 10 5
                ADD 40 10 5
                ADD 50 20 10
                FREE 999
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                REJECT
                ACCEPT 1 10
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                4 100 7
                ADD 1 30 -100
                ADD 2 30 -50
                ADD 3 30 0
                ADD 4 20 10
                ADD 5 10 5
                FREE 1
                FREE 3
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 1 1
                ACCEPT 0
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                3 1000000000000 5
                ADD 101 400000000000 1
                ADD 102 400000000000 2
                ADD 103 700000000000 5
                ADD 104 950000000000 100
                ADD 105 900000000000 50
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 2 101 102
                ACCEPT 1 103
                REJECT
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                4 200 7
                ADD 1 20 10
                ADD 2 20 10
                ADD 3 20 10
                ADD 4 20 20
                ADD 5 20 15
                ADD 6 20 15
                ADD 7 20 15
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 1 1
                ACCEPT 1 2
                ACCEPT 1 3
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                1 50 6
                ADD 1 50 0
                ADD 2 50 0
                ADD 3 60 10
                ADD 4 50 10
                FREE 4
                ADD 5 25 1
                """;

        assertEquals("""
                ACCEPT 0
                REJECT
                REJECT
                ACCEPT 1 1
                ACCEPT 0
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                5 100 5
                ADD 1 40 20
                ADD 2 40 30
                ADD 3 10 5
                ADD 4 50 25
                ADD 5 15 10
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                REJECT
                ACCEPT 1 3
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                3 100 6
                ADD 1 30 1
                ADD 2 30 1
                ADD 3 30 1
                FREE 2
                ADD 4 40 2
                ADD 5 50 3
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 2 1 3
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                4 200 8
                ADD 1 50 10
                ADD 2 50 20
                FREE 1
                FREE 2
                ADD 3 100 5
                ADD 4 100 6
                ADD 5 100 7
                ADD 6 100 8
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                ACCEPT 1 3
                ACCEPT 1 4
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                3 90 7
                ADD 1 30 100
                ADD 2 30 200
                ADD 3 30 300
                ADD 4 10 50
                ADD 5 10 100
                ADD 6 30 150
                ADD 7 30 250
                """;

        assertEquals("""
                ACCEPT 0
                ACCEPT 0
                ACCEPT 0
                REJECT
                REJECT
                ACCEPT 1 1
                ACCEPT 1 6
                """, run(input));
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