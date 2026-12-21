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
