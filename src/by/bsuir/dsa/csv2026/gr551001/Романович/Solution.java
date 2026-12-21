package by.bsuir.dsa.csv2026.gr551001.Романович;

import java.io.*;
import java.util.StringTokenizer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    private static final class Cache {
        final long[] size;
        final long capacity;
        final int[] prev, next;
        final boolean[] present;
        long used;

        Cache(long[] size, long capacity) {
            this.size = size;
            this.capacity = capacity;
            prev = new int[size.length];
            next = new int[size.length];
            present = new boolean[size.length];
        }

        void detach(int id) {
            next[prev[id]] = next[id];
            prev[next[id]] = prev[id];
        }

        void append(int id) {
            prev[id] = prev[0];
            next[id] = 0;
            next[prev[0]] = id;
            prev[0] = id;
        }

        long request(int id) {
            if (present[id]) {
                detach(id);
                append(id);
                return 0;
            }
            if (size[id] > capacity) return size[id];

            while (capacity - used < size[id]) {
                int oldest = next[0];
                detach(oldest);
                present[oldest] = false;
                used -= size[oldest];
            }
            append(id);
            present[id] = true;
            used += size[id];
            return size[id];
        }
    }

    static long solve(BufferedReader in) throws IOException {
        StringTokenizer header = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(header.nextToken());
        int q = Integer.parseInt(header.nextToken());
        int runs = Integer.parseInt(header.nextToken());
        long capacity = Long.parseLong(header.nextToken());

        long[] size = new long[n + 1];
        StringTokenizer sizes = new StringTokenizer(in.readLine());
        for (int i = 1; i <= n; i++) size[i] = Long.parseLong(sizes.nextToken());

        int[] log = new int[q];
        StringTokenizer ids = new StringTokenizer(in.readLine());
        for (int i = 0; i < q; i++) log[i] = Integer.parseInt(ids.nextToken());

        Cache cache = new Cache(size, capacity);
        long total = 0;
        for (int run = 0; run < runs; run++) {
            for (int id : log) total += cache.request(id);
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        System.out.println(solve(new BufferedReader(new InputStreamReader(System.in))));
    }

    private void check(String input, long expected) throws IOException {
        assertEquals(expected, solve(new BufferedReader(new StringReader(input))));
    }

    @Test public void test01() throws IOException {
        check("4 7 2 7\n4 3 2 9\n1 2 1 3 4 1 2\n", 35L);
    }

    @Test public void test02() throws IOException {
        check("1 1 1 0\n1\n1\n", 1L);
    }

    @Test public void test03() throws IOException {
        check("1 4 100 1000000000000\n1000000000000\n1 1 1 1\n", 1000000000000L);
    }

    @Test public void test04() throws IOException {
        check("3 5 1 4\n2 2 2\n1 2 1 3 1\n", 6L);
    }

    @Test public void test05() throws IOException {
        check("4 5 1 6\n2 3 1 6\n1 2 3 4 1\n", 14L);
    }

    @Test public void test06() throws IOException {
        check("3 6 3 5\n2 9 3\n1 3 2 2 1 3\n", 59L);
    }

    @Test public void test07() throws IOException {
        check("4 6 3 6\n8 1 5 6\n2 3 4 4 3 2\n", 42L);
    }

    @Test public void test08() throws IOException {
        check("3 5 2 9000000000\n3000000000 4000000000 5000000000\n1 2 3 2 1\n", 23000000000L);
    }

    @Test public void test09() throws IOException {
        check("1 3000 100 0\n1000000000000\n" + "1 ".repeat(2999) + "1\n", 300000000000000000L);
    }

    @Test public void test10() throws IOException {
        StringBuilder input = new StringBuilder("3000 3000 100 2999\n");
        input.append("1 ".repeat(2999)).append("1\n");
        for (int i = 1; i <= 3000; i++) input.append(i).append(i == 3000 ? '\n' : ' ');
        check(input.toString(), 300000L);
    }
}
