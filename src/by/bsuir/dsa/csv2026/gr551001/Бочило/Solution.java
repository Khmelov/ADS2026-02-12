package by.bsuir.dsa.csv2026.gr551001.Бочило;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static final class Input {
        private final BufferedInputStream stream;

        Input(InputStream stream) {
            this.stream = new BufferedInputStream(stream);
        }

        long nextLong() throws IOException {
            int character;
            do {
                character = stream.read();
                if (character == -1) {
                    throw new IOException("Unexpected end of input");
                }
            } while (character <= ' ');

            long value = 0;
            while (character > ' ') {
                value = value * 10 + (character - '0');
                character = stream.read();
            }
            return value;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    private static final class DiskTree {
        private final int leafStart;
        private final long[] maximum;

        DiskTree(int diskCount, Input input) throws IOException {
            int leafCount = 1;
            while (leafCount < diskCount) {
                leafCount *= 2;
            }
            leafStart = leafCount;
            maximum = new long[2 * leafStart];

            for (int i = 0; i < diskCount; i++) {
                maximum[leafStart + i] = input.nextLong();
            }
            for (int node = leafStart - 1; node > 0; node--) {
                maximum[node] = Math.max(maximum[2 * node], maximum[2 * node + 1]);
            }
        }

        int firstWithSpace(long bytes) {
            if (maximum[1] < bytes) {
                return 0;
            }

            int node = 1;
            while (node < leafStart) {
                int left = 2 * node;
                node = maximum[left] >= bytes ? left : left + 1;
            }
            return node - leafStart + 1;
        }

        void changeSpace(int disk, long delta) {
            int node = leafStart + disk - 1;
            maximum[node] += delta;
            for (node /= 2; node > 0; node /= 2) {
                maximum[node] = Math.max(maximum[2 * node], maximum[2 * node + 1]);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.print(solve(System.in));
    }

    private static String solve(InputStream stream) throws IOException {
        Input input = new Input(stream);
        int diskCount = input.nextInt();
        int operationCount = input.nextInt();
        DiskTree disks = new DiskTree(diskCount, input);
        int[] reservedDisk = new int[operationCount + 1];
        long[] reservedBytes = new long[operationCount + 1];
        StringBuilder output = new StringBuilder();

        for (int operation = 1; operation <= operationCount; operation++) {
            int type = input.nextInt();
            if (type == 1) {
                long bytes = input.nextLong();
                int disk = disks.firstWithSpace(bytes);
                output.append(disk).append('\n');
                if (disk != 0) {
                    disks.changeSpace(disk, -bytes);
                    reservedDisk[operation] = disk;
                    reservedBytes[operation] = bytes;
                }
            } else {
                int reservation = input.nextInt();
                disks.changeSpace(reservedDisk[reservation], reservedBytes[reservation]);
            }
        }

        return output.toString();
    }

    @Test(timeout = 5000)
    public void testCase01() throws IOException {
        String input = """
                3 8
                5 7 4
                1 4
                1 5
                1 4
                1 3
                2 1
                1 3
                2 3
                1 4
                """;
        String expected = """
                1
                2
                3
                0
                1
                3
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase02() throws IOException {
        String input = """
                1 1
                1
                1 1
                """;
        String expected = """
                1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase03() throws IOException {
        String input = """
                1 1
                0
                1 1
                """;
        String expected = """
                0
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase04() throws IOException {
        String input = """
                1 6
                3
                1 3
                1 1
                2 1
                1 4
                1 3
                2 5
                """;
        String expected = """
                1
                0
                0
                1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase05() throws IOException {
        String input = """
                4 8
                4 4 4 4
                1 4
                1 4
                1 4
                2 2
                1 4
                1 4
                2 1
                1 4
                """;
        String expected = """
                1
                2
                3
                2
                4
                1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase06() throws IOException {
        String input = """
                3 3
                3 3 3
                1 4
                1 9
                1 3
                """;
        String expected = """
                0
                0
                1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase07() throws IOException {
        String input = """
                2 8
                10 7
                1 6
                1 4
                1 5
                2 2
                1 5
                2 1
                1 8
                1 2
                """;
        String expected = """
                1
                1
                2
                0
                1
                1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase08() throws IOException {
        String input = """
                2 8
                1000000000000 1000000000000
                1 1000000000000
                1 999999999999
                1 1
                1 1
                2 2
                1 1000000000000
                2 1
                1 1000000000000
                """;
        String expected = """
                1
                2
                2
                0
                0
                1
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase09() throws IOException {
        String input = """
                5 7
                0 0 0 0 1000000000000
                1 1000000000000
                2 1
                1 1000000000000
                2 3
                1 1000000000000
                2 5
                1 1000000000000
                """;
        String expected = """
                5
                5
                5
                5
                """;
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase10() throws IOException {
        String input = """
                5 5
                8 8 8 8 8
                1 8
                1 8
                1 8
                1 8
                1 8
                """;
        String expected = """
                1
                2
                3
                4
                5
                """;
        assertEquals(expected, run(input));
    }

    private static String run(String input) throws IOException {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output, false, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capturedOut);
            main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}
