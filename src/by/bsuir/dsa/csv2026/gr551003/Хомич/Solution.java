package by.bsuir.dsa.csv2026.gr551003.Хомич;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.PriorityQueue;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }

        int n = scanner.nextInt();
        if (n <= 1) {
            System.out.println(0);
            scanner.close();
            return;
        }

        PriorityQueue<Long> minHeap = new PriorityQueue<>();
        for (int i = 0; i < n; i++) {
            if (scanner.hasNextLong()) {
                minHeap.add(scanner.nextLong());
            }
        }
        scanner.close();

        long totalLoad = 0L;
        while (minHeap.size() > 1) {
            Long first = minHeap.poll();
            Long second = minHeap.poll();
            if (first == null || second == null) {
                break;
            }
            long merged = first + second;
            totalLoad += merged;
            minHeap.add(merged);
        }

        System.out.println(totalLoad);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = "4\n10 20 30 40\n";
        assertEquals("190", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2SingleFile() throws Exception {
        String input = "1\n500\n";
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3TwoFiles() throws Exception {
        String input = "2\n15 25\n";
        assertEquals("40", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4EqualSizesEven() throws Exception {
        String input = "4\n10 10 10 10\n";
        assertEquals("80", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5EqualSizesOdd() throws Exception {
        String input = "5\n10 10 10 10 10\n";
        assertEquals("120", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6DescendingOrder() throws Exception {
        String input = "5\n50 40 30 20 10\n";
        assertEquals("330", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7OneLargeAndManySmall() throws Exception {
        String input = "6\n1000 1 1 1 1 1\n";
        assertEquals("1017", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8MixedSmallSizes() throws Exception {
        String input = "5\n3 8 2 6 4\n";
        assertEquals("51", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9ShuffledSizes() throws Exception {
        String input = "5\n7 2 12 5 9\n";
        assertEquals("77", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10TwoLargeAndSmallFiles() throws Exception {
        String input = "5\n100 10 10 100 20\n";
        assertEquals("440", run(input));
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

        return out.toString().trim().replace("\r\n", "\n");
    }
}