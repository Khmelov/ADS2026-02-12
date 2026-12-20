package by.bsuir.dsa.csv2026.gr510901.Филимонова;

import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.HashMap;

import org.junit.Test;

public class Solution {

    static class Node {
        long key;
        Node prev;
        Node next;

        Node(long key) {
            this.key = key;
        }
    }

    static class LruCache {
        int capacity;
        int evictions = 0;
        HashMap<Long, Node> map = new HashMap<>();
        // head.next is the newest key, head.prev is the oldest one
        Node head = new Node(0);

        LruCache(int capacity) {
            this.capacity = capacity;
            head.prev = head;
            head.next = head;
        }

        boolean get(long key) {
            Node node = map.get(key);
            if (node != null) {
                remove(node);
                addFirst(node);
                return true;
            }
            if (map.size() == capacity) {
                Node oldest = head.prev;
                remove(oldest);
                map.remove(oldest.key);
                evictions++;
            }
            node = new Node(key);
            map.put(key, node);
            addFirst(node);
            return false;
        }

        void delete(long key) {
            Node node = map.remove(key);
            if (node != null) {
                remove(node);
            }
        }

        void remove(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }

        void addFirst(Node node) {
            node.prev = head;
            node.next = head.next;
            head.next.prev = node;
            head.next = node;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String[] first = reader.readLine().trim().split(" ");
        int n = Integer.parseInt(first[0]);
        int capacity = Integer.parseInt(first[1]);

        LruCache cache = new LruCache(capacity);
        int hits = 0;
        int misses = 0;

        for (int i = 0; i < n; i++) {
            String[] parts = reader.readLine().trim().split(" ");
            long key = Long.parseLong(parts[1]);
            if (parts[0].equals("DEL")) {
                cache.delete(key);
            } else if (cache.get(key)) {
                hits++;
            } else {
                misses++;
            }
        }

        System.out.println(hits);
        System.out.println(misses);
        System.out.println(cache.evictions);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                9 2
                GET 10
                GET 20
                GET 10
                GET 30
                GET 10
                GET 20
                DEL 10
                GET 40
                GET 10
                """;

        assertEquals("""
                2
                6
                3
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 1
                GET 1
                """;

        assertEquals("""
                0
                1
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                8 1
                GET 5
                GET 5
                GET 7
                GET 5
                GET 5
                GET 5
                GET 7
                GET 7
                """;

        assertEquals("""
                4
                4
                3
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                9 200000
                GET 3
                GET 1
                GET 2
                GET 3
                GET 3
                GET 2
                GET 1
                GET 4
                GET 1
                """;

        assertEquals("""
                5
                4
                0
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                9 3
                GET 1
                GET 2
                GET 3
                GET 1
                GET 4
                GET 1
                GET 5
                GET 1
                GET 2
                """;

        assertEquals("""
                3
                6
                3
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                9 2
                DEL 1
                GET 1
                GET 2
                DEL 1
                DEL 1
                GET 3
                GET 1
                DEL 9
                GET 3
                """;

        assertEquals("""
                1
                4
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                9 4
                GET 1
                GET 4294967297
                GET 1
                GET 4294967297
                GET 2147483648
                GET 1000000000000000000
                GET 1000000000000000000
                GET 999999999999999999
                GET 1
                """;

        assertEquals("""
                3
                6
                2
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                9 3
                GET 101
                GET 102
                GET 103
                GET 104
                GET 105
                GET 106
                GET 107
                DEL 107
                DEL 101
                """;

        assertEquals("""
                0
                7
                4
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                9 2
                GET 1
                GET 2
                GET 1
                GET 2
                GET 3
                GET 1
                GET 2
                GET 3
                GET 1
                """;

        assertEquals("""
                2
                7
                5
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                9 3
                GET 7
                GET 8
                GET 9
                GET 7
                DEL 8
                GET 5
                GET 6
                GET 9
                GET 7
                """;

        assertEquals("""
                1
                7
                3
                """.trim(), run(input));
    }

    // max n, all keys are different
    @Test(timeout = 5000)
    public void testBigInput() throws Exception {
        int n = 200000;
        int capacity = 100000;
        StringBuilder input = new StringBuilder();
        input.append(n).append(" ").append(capacity).append("\n");
        for (int i = 0; i < n; i++) {
            input.append("GET ").append(1000000000000000000L - i).append("\n");
        }

        assertEquals("0\n200000\n100000", run(input.toString()));
    }

    private static String run(String input) throws Exception {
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