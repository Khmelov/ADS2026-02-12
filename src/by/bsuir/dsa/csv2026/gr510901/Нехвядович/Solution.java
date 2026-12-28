package by.bsuir.dsa.csv2026.gr510901.Нехвядович;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import org.junit.Test;

public class Solution {
    private static final class Node {
        long key;
        Node prev;
        Node next;

        Node(long key) {
            this.key = key;
        }
    }

    private static final Node head = new Node(0);
    private static final Node tail = new Node(0);

    private static void unlink(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private static void append(Node node) {
        node.prev = tail.prev;
        node.next = tail;
        tail.prev.next = node;
        tail.prev = node;
    }

    public static void main(String[] args) throws IOException {
        length = 0;
        position = 0;
        DataInputStream in = new DataInputStream(System.in);
        int n = (int) readLong(in);
        int k = (int) readLong(in);

        head.next = tail;
        tail.prev = head;
        HashMap<Long, Node> cache = new HashMap<>();
        int misses = 0;
        int evictions = 0;

        for (int i = 0; i < n; i++) {
            long key = readLong(in);
            Node node = cache.get(key);

            if (node != null) {
                unlink(node);
            } else {
                misses++;
                if (cache.size() == k) {
                    Node oldest = head.next;
                    unlink(oldest);
                    cache.remove(oldest.key);
                    evictions++;
                }
                node = new Node(key);
                cache.put(key, node);
            }
            append(node);
        }

        System.out.println(misses + " " + evictions);
    }

    private static final byte[] buffer = new byte[1 << 16];
    private static int length = 0;
    private static int position = 0;

    private static int readByte(DataInputStream in) throws IOException {
        if (position == length) {
            length = in.read(buffer);
            position = 0;
            if (length <= 0) {
                return -1;
            }
        }
        return buffer[position++];
    }

    private static long readLong(DataInputStream in) throws IOException {
        int c = readByte(in);
        while (c <= ' ') {
            c = readByte(in);
        }
        long value = 0;
        while (c > ' ') {
            value = value * 10 + (c - '0');
            c = readByte(in);
        }
        return value;
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                6 2
                10 20 10 30 40 30
                """;

        assertEquals("4 2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 1
                1
                """;

        assertEquals("1 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                10 3
                1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000 1000000000000000000
                """;

        assertEquals("1 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                6 1
                5 5 7 5 7 7
                """;

        assertEquals("4 3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                8 200000
                1 4294967297 1000000000000000000 1 4294967297 2 8589934594 2
                """;

        assertEquals("5 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                7 3
                1 2 3 1 4 1 2
                """;

        assertEquals("5 2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                30 5
                1 2 3 4 5 6 1 2 3 4 5 6 1 2 3 4 5 6 1 2 3 4 5 6 1 2 3 4 5 6
                """;

        assertEquals("30 25", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                50 200000
                1000000000000000000 999999999999999999 999999999999999998 999999999999999997 999999999999999996 999999999999999995 999999999999999994 999999999999999993 999999999999999992 999999999999999991 999999999999999990 999999999999999989 999999999999999988 999999999999999987 999999999999999986 999999999999999985 999999999999999984 999999999999999983 999999999999999982 999999999999999981 999999999999999980 999999999999999979 999999999999999978 999999999999999977 999999999999999976 999999999999999975 999999999999999974 999999999999999973 999999999999999972 999999999999999971 999999999999999970 999999999999999969 999999999999999968 999999999999999967 999999999999999966 999999999999999965 999999999999999964 999999999999999963 999999999999999962 999999999999999961 999999999999999960 999999999999999959 999999999999999958 999999999999999957 999999999999999956 999999999999999955 999999999999999954 999999999999999953 999999999999999952 999999999999999951
                """;

        assertEquals("50 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                60 20
                1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20
                """;

        assertEquals("20 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                60 10
                4294967297 8589934594 12884901891 17179869188 21474836485 25769803782 30064771079 34359738376 38654705673 42949672970 47244640267 51539607564 55834574861 60129542158 64424509455 68719476752 73014444049 77309411346 81604378643 85899345940 4294967297 8589934594 12884901891 17179869188 21474836485 25769803782 30064771079 34359738376 38654705673 42949672970 47244640267 51539607564 55834574861 60129542158 64424509455 68719476752 73014444049 77309411346 81604378643 85899345940 4294967297 8589934594 12884901891 17179869188 21474836485 25769803782 30064771079 34359738376 38654705673 42949672970 47244640267 51539607564 55834574861 60129542158 64424509455 68719476752 73014444049 77309411346 81604378643 85899345940
                """;

        assertEquals("60 50", run(input));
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