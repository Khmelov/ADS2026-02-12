package by.bsuir.dsa.csv2026.gr510902.Терешкин;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    private static class Node {
        int key;
        Node prev, next;
        Node(int key) { this.key = key; }
    }
    private static long solveLru(int[] a, int cap) {
        Node head = new Node(-1), tail = new Node(-1);
        head.next = tail;
        tail.prev = head;
        Map<Integer, Node> map = new HashMap<>();
        long misses = 0;
        for (int k : a) {
            Node n = map.get(k);
            if (n != null) {
                n.prev.next = n.next;
                n.next.prev = n.prev;
            } else {
                misses++;
                if (map.size() == cap) {
                    Node v = tail.prev;
                    map.remove(v.key);
                    v.prev.next = tail;
                    tail.prev = v.prev;
                }
                n = new Node(k);
                map.put(k, n);
            }
            n.prev = head;
            n.next = head.next;
            head.next.prev = n;
            head.next = n;
        }
        return misses;
    }
    private static class HeapItem implements Comparable<HeapItem> {
        int prio, key;
        HeapItem(int p, int k) { prio = p; key = k; }
        public int compareTo(HeapItem o) {
            if (prio != o.prio) return Integer.compare(o.prio, prio);
            return Integer.compare(o.key, key);
        }
    }
    private static long solveOpt(int[] a, int cap, int[] nxt) {
        Set<Integer> cache = new HashSet<>();
        Map<Integer, Integer> curNext = new HashMap<>();
        PriorityQueue<HeapItem> pq = new PriorityQueue<>();
        long misses = 0;
        for (int i = 0; i < a.length; i++) {
            int k = a[i];
            if (cache.contains(k)) {
                curNext.put(k, nxt[i]);
                pq.add(new HeapItem(nxt[i], k));
            } else {
                misses++;
                if (cache.size() == cap) {
                    while (true) {
                        HeapItem t = pq.peek();
                        if (!cache.contains(t.key) || curNext.get(t.key) != t.prio) pq.poll();
                        else {
                            pq.poll();
                            cache.remove(t.key);
                            curNext.remove(t.key);
                            break;
                        }
                    }
                }
                cache.add(k);
                curNext.put(k, nxt[i]);
                pq.add(new HeapItem(nxt[i], k));
            }
        }
        return misses;
    }
    private static String solve(String input) {
        StringTokenizer st = new StringTokenizer(input);
        if (!st.hasMoreTokens()) return "";
        int n = Integer.parseInt(st.nextToken());
        long c = Long.parseLong(st.nextToken());
        int[] a = new int[n];
        Set<Integer> distinct = new HashSet<>();
        for (int i = 0; i < n; i++) {
            a[i] = Integer.parseInt(st.nextToken());
            distinct.add(a[i]);
        }
        int d = distinct.size();
        if (c >= d) return d + " " + d;
        int cap = (int) c;
        int[] nxt = new int[n];
        Map<Integer, Integer> lastPos = new HashMap<>();
        for (int i = n - 1; i >= 0; i--) {
            nxt[i] = lastPos.getOrDefault(a[i], n);
            lastPos.put(a[i], i);
        }
        return solveLru(a, cap) + " " + solveOpt(a, cap, nxt);
    }
    public static void main(String[] args) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int ch;
        while ((ch = br.read()) != -1) {
            if (ch == '\n') sb.append(' ');
            else if (ch != '\r') sb.append((char) ch);
        }
        System.out.println(solve(sb.toString()));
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
    @Test(timeout = 5000)
    public void testSingleElement() throws Exception {
        String input = """
                1 1
                1
                """;
        assertEquals("1 1", run(input));
    }
    @Test(timeout = 5000)
    public void testCapacityOne() throws Exception {
        String input = """
                5 1
                1 2 3 4 5
                """;
        assertEquals("5 5", run(input));
    }
    @Test(timeout = 5000)
    public void testAllElementsIdentical() throws Exception {
        String input = """
                5 2
                7 7 7 7 7
                """;
        assertEquals("1 1", run(input));
    }
    @Test(timeout = 5000)
    public void testRepeatedElements() throws Exception {
        String input = """
                5 1
                1 1 2 2 1
                """;
        assertEquals("3 3", run(input));
    }
    @Test(timeout = 5000)
    public void testLargeCapacity() throws Exception {
        String input = """
                3 1000000000
                1000000000 1 999999999
                """;
        assertEquals("3 3", run(input));
    }
    @Test(timeout = 5000)
    public void testRepeatedBlocks() throws Exception {
        String input = """
                8 3
                1 2 3 4 1 2 3 4
                """;
        assertEquals("8 5", run(input));
    }
    @Test(timeout = 5000)
    public void testLargeValues() throws Exception {
        String input = """
                7 3
                1000000000 2 3 4 1000000000 2 3
                """;
        assertEquals("7 5", run(input));
    }
    @Test(timeout = 5000)
    public void testComplexSequence() throws Exception {
        String input = """
                13 3
                9 2 2 7 3 4 10 7 3 10 4 4 7
                """;
        assertEquals("10 7", run(input));
    }
    @Test(timeout = 5000)
    public void testCapacityEqualsDistinctElements() throws Exception {
        String input = """
                6 3
                1 2 3 1 2 3
                """;
        assertEquals("3 3", run(input));
    }
    @Test(timeout = 5000)
    public void testAlternatingElements() throws Exception {
        String input = """
                6 2
                1 2 1 2 1 2
                """;
        assertEquals("2 2", run(input));
    }
}
