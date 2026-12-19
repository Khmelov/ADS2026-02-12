package by.bsuir.dsa.csv2026.gr551003.Кравченко;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    static class CacheEntry {
        String value;
        long expire;
        long version;

        CacheEntry(String value, long expire, long version) {
            this.value = value;
            this.expire = expire;
            this.version = version;
        }
    }

    static class ExpirationRecord {
        String key;
        long expire;
        long version;

        ExpirationRecord(String key, long expire, long version) {
            this.key = key;
            this.expire = expire;
            this.version = version;
        }
    }

    static Map<String, CacheEntry> cache = new HashMap<>();

    static PriorityQueue<ExpirationRecord> expirationQueue =
            new PriorityQueue<>(
                    Comparator.comparingLong(
                            (ExpirationRecord r) -> r.expire
                    ).thenComparingLong(r -> r.version)
            );

    static long nextVersion = 0;

    static void reset() {
        cache.clear();
        expirationQueue.clear();
        nextVersion = 0;
    }

    static void put(long time, String key, String value, long ttl) {
        long expire = time + ttl;
        long version = ++nextVersion;
        cache.put(key, new CacheEntry(value, expire, version));

        expirationQueue.add(
                new ExpirationRecord(key, expire, version)
        );
    }

    static String get(long time, String key) {
        CacheEntry entry = cache.get(key);

        if (entry == null || entry.expire <= time) {
            return "MISS";
        }
        return "HIT " + entry.value;
    }

    static int clean(long time) {
        int removed = 0;
        while (!expirationQueue.isEmpty()
                && expirationQueue.peek().expire <= time) {

            ExpirationRecord record = expirationQueue.poll();
            CacheEntry current = cache.get(record.key);

            if (current != null
                    && current.version == record.version) {

                cache.remove(record.key);
                removed++;
            }
        }
        return removed;
    }

    static class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;

                if (len <= 0) 
                    return -1;
            }
            return buffer[ptr++];
        }

        String next() throws IOException {
            StringBuilder sb = new StringBuilder();
            int c;

            do {
                c = read();
            } while (c <= 32 && c != -1);

            while (c > 32 && c != -1) {
                sb.append((char) c);
                c = read();
            }

            return sb.toString();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

    public static void main(String[] args) throws Exception {
        reset();

        FastScanner scanner = new FastScanner(System.in);
        int q = scanner.nextInt();

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < q; i++) {
            String operation = scanner.next();

            switch (operation) {
                case "PUT": {
                    long time = scanner.nextLong();
                    String key = scanner.next();
                    String value = scanner.next();
                    long ttl = scanner.nextLong();

                    put(time, key, value, ttl);
                    break;
                }

                case "GET": {
                    long time = scanner.nextLong();
                    String key = scanner.next();

                    output.append(get(time, key)).append('\n');
                    break;
                }

                case "CLEAN": {
                    long time = scanner.nextLong();

                    output.append(clean(time)).append('\n');
                    break;
                }

                default:
                    throw new IllegalArgumentException(
                            "Unknown operation: " + operation
                    );
            }
        }

        System.out.print(output);
    }
}

class MainTest {

    private String run(String input) throws Exception {
        ByteArrayInputStream in =
                new ByteArrayInputStream(input.getBytes("UTF-8"));

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        try {
            System.setIn(in);
            System.setOut(new PrintStream(out, true, "UTF-8"));

            Solution.main(new String[0]);

        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString("UTF-8")
                .trim()
                .replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                9
                PUT 1 pageA dataA 5
                PUT 2 pageB dataB 3
                GET 3 pageA
                CLEAN 5
                GET 5 pageA
                GET 5 pageB
                PUT 6 pageA newData 10
                CLEAN 7
                GET 7 pageA
                """;

        assertEquals("""
                HIT dataA
                1
                HIT dataA
                MISS
                0
                HIT newData
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testMissingKeyAndEmptyCache() throws Exception {
        String input = """
                4
                GET 1 unknown
                CLEAN 1
                PUT 2 item value 5
                CLEAN 7
                """;

        assertEquals("""
                MISS
                0
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExpirationBoundary() throws Exception {
        String input = """
                5
                PUT 10 session active 5
                GET 14 session
                GET 15 session
                CLEAN 15
                GET 15 session
                """;

        assertEquals("""
                HIT active
                MISS
                1
                MISS
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testUpdateExistingKey() throws Exception {
        String input = """
                6
                PUT 1 page old 5
                PUT 3 page new 10
                GET 4 page
                CLEAN 6
                GET 6 page
                CLEAN 13
                """;

        assertEquals("""
                HIT new
                0
                HIT new
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testSameExpirationTime() throws Exception {
        String input = """
                7
                PUT 1 a first 5
                PUT 1 b second 5
                PUT 1 c third 5
                CLEAN 5
                GET 5 a
                GET 5 b
                GET 5 c
                """;

        assertEquals("""
                3
                MISS
                MISS
                MISS
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testReinsertAfterExpiration() throws Exception {
        String input = """
                7
                PUT 1 x old 1
                GET 2 x
                PUT 2 x fresh 5
                CLEAN 2
                GET 2 x
                CLEAN 7
                GET 7 x
                """;

        assertEquals("""
                MISS
                0
                HIT fresh
                1
                MISS
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testLazyDeletionAfterUpdate() throws Exception {
        String input = """
                7
                PUT 1 cache old 2
                GET 3 cache
                PUT 3 cache new 10
                CLEAN 3
                GET 3 cache
                CLEAN 13
                GET 13 cache
                """;

        assertEquals("""
                MISS
                0
                HIT new
                1
                MISS
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testLargeTimestamp() throws Exception {
        String input = """
                5
                PUT 999999999999999990 item data 5
                GET 999999999999999994 item
                GET 999999999999999995 item
                CLEAN 999999999999999995
                GET 999999999999999995 item
                """;

        assertEquals("""
                HIT data
                MISS
                1
                MISS
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testMaximumTTL() throws Exception {
        String input = """
                4
                PUT 0 a x 1000000000000000000
                GET 999999999999999999 a
                CLEAN 999999999999999999
                CLEAN 1000000000000000000
                """;

        assertEquals("""
                HIT x
                0
                1
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testMultipleUpdatesAndCleanup() throws Exception {
        String input = """
                10
                PUT 1 user1 Alice 5
                PUT 2 user2 Bob 4
                PUT 3 user3 Carol 10
                PUT 4 user1 Anna 10
                GET 5 user1
                GET 5 user2
                CLEAN 6
                GET 6 user2
                GET 6 user3
                CLEAN 14
                """;

        assertEquals("""
                HIT Anna
                HIT Bob
                1
                MISS
                HIT Carol
                2
                """.trim(), run(input));
    }
}
