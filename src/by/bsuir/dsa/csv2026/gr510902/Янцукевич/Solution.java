package by.bsuir.dsa.csv2026.gr510902.Янцукевич;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import static org.junit.Assert.assertEquals;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Solution {
    private static final long MOD = 2_147_483_647L;

    public static void main(String[] args) throws IOException {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        solve(System.in, System.out, random.nextLong(256, MOD), random.nextLong(256, MOD));
    }

    static void solve(InputStream input, OutputStream output, long baseA, long baseB)
            throws IOException {
        IntReader reader = new IntReader(input);
        int oldSize = reader.nextInt();
        int newSize = reader.nextInt();
        int blockSize = reader.nextInt();
        int[] oldFile = readBytes(reader, oldSize);
        int[] newFile = readBytes(reader, newSize);

        int reusedBytes = countReusedBytes(oldFile, newFile, blockSize, baseA, baseB);
        output.write((newSize - reusedBytes + "\n").getBytes(StandardCharsets.US_ASCII));
    }

    private static int[] readBytes(IntReader reader, int size) throws IOException {
        int[] bytes = new int[size];
        for (int i = 0; i < size; i++) {
            bytes[i] = reader.nextInt();
        }
        return bytes;
    }

    private static int countReusedBytes(int[] oldFile, int[] newFile, int blockSize,
                                        long baseA, long baseB) {
        int blockCount = oldFile.length / blockSize;
        int lastStart = newFile.length - blockSize;
        if (blockCount == 0 || lastStart < 0) {
            return 0;
        }

        PolynomialHash hashA = new PolynomialHash(baseA, blockSize);
        PolynomialHash hashB = new PolynomialHash(baseB, blockSize);
        Map<Long, Integer> firstBlock = new HashMap<>();
        int[] nextBlock = new int[blockCount + 1];

        for (int block = 1; block <= blockCount; block++) {
            int start = (block - 1) * blockSize;
            long key = pack(hashA.at(oldFile, start), hashB.at(oldFile, start));
            Integer previous = firstBlock.put(key, block);
            if (previous != null) {
                nextBlock[block] = previous;
            }
        }

        long a = hashA.at(newFile, 0);
        long b = hashB.at(newFile, 0);
        int reusedBytes = 0;
        int start = 0;
        while (start <= lastStart) {
            int block = firstBlock.getOrDefault(pack(a, b), 0);
            while (block != 0) {
                int oldStart = (block - 1) * blockSize;
                if (Arrays.equals(oldFile, oldStart, oldStart + blockSize,
                                  newFile, start, start + blockSize)) {
                    break;
                }
                block = nextBlock[block];
            }

            if (block != 0) {
                reusedBytes += blockSize;
                start += blockSize;
                if (start <= lastStart) {
                    a = hashA.at(newFile, start);
                    b = hashB.at(newFile, start);
                }
            } else if (start < lastStart) {
                a = hashA.slide(a, newFile[start], newFile[start + blockSize]);
                b = hashB.slide(b, newFile[start], newFile[start + blockSize]);
                start++;
            } else {
                break;
            }
        }
        return reusedBytes;
    }

    private static long pack(long a, long b) {
        return (a << 31) | b;
    }

    private static final class PolynomialHash {
        private final long base;
        private final int length;
        private final long firstByteWeight;

        PolynomialHash(long base, int length) {
            this.base = base;
            this.length = length;
            long weight = 1;
            for (int i = 1; i < length; i++) {
                weight = append(weight, 0);
            }
            firstByteWeight = weight;
        }

        long at(int[] bytes, int start) {
            long value = 0;
            for (int i = start; i < start + length; i++) {
                value = append(value, bytes[i]);
            }
            return value;
        }

        long slide(long value, int outgoing, int incoming) {
            long remaining = value - outgoing * firstByteWeight % MOD;
            if (remaining < 0) {
                remaining += MOD;
            }
            return append(remaining, incoming);
        }

        private long append(long value, int nextByte) {
            return (value * base + nextByte) % MOD;
        }
    }

    private static final class IntReader {
        private final InputStream input;
        private final byte[] buffer = new byte[1 << 16];
        private int size;
        private int cursor;

        IntReader(InputStream input) {
            this.input = input;
        }

        int nextInt() throws IOException {
            int ch;
            do {
                ch = read();
                if (ch == -1) {
                    throw new EOFException("Expected another integer");
                }
            } while (ch <= ' ');

            int value = 0;
            while (ch > ' ') {
                value = value * 10 + ch - '0';
                ch = read();
            }
            return value;
        }

        private int read() throws IOException {
            if (size == -1) {
                return -1;
            }
            if (cursor == size) {
                size = input.read(buffer);
                cursor = 0;
                if (size == -1) {
                    return -1;
                }
            }
            return buffer[cursor++] & 0xFF;
        }
    }

    @Test(timeout = 50)
    public void test01_findsBlocksShiftedByAnInsertion() throws IOException {
        check("""
                8 11 4
                10 20 30 40 50 60 70 80
                255 0 10 20 30 40 50 60 70 80 7
                """, 3);
    }

    @Test(timeout = 10)
    public void test02_acceptsTwoEmptyFiles() throws IOException {
        check("0 0 1\n", 0);
    }

    @Test(timeout = 10)
    public void test03_sendsAllBytesWhenOldFileIsEmpty() throws IOException {
        check("""
                0 4 2
                0 255 255 0
                """, 4);
    }

    @Test(timeout = 10)
    public void test04_sendsNothingWhenNewFileIsEmpty() throws IOException {
        check("""
                3 0 1
                3 2 1
                """, 0);
    }

    @Test(timeout = 10)
    public void test05_acceptsBlockLongerThanBothFiles() throws IOException {
        check("""
                2 2 3
                4 8
                4 8
                """, 2);
    }

    @Test(timeout = 10)
    public void test06_ignoresIncompleteOldBlock() throws IOException {
        check("""
                5 5 3
                10 20 30 10 20
                10 20 99 10 20
                """, 5);
    }

    @Test(timeout = 10)
    public void test07_reusesReorderedAndRepeatedBlocks() throws IOException {
        check("""
                9 9 3
                0 255 0 9 8 7 0 255 0
                9 8 7 0 255 0 0 255 0
                """, 0);
    }

    @Test(timeout = 10)
    public void test08_skipsOverlappingWindowAfterCopy() throws IOException {
        check("""
                8 9 4
                1 2 3 4 3 4 5 6
                1 2 3 4 5 6 3 4 5
                """, 5);
    }

    @Test(timeout = 10)
    public void test09_acceptsSingleByteBlocksAndBoundaryByteValues() throws IOException {
        check("""
                4 7 1
                7 0 255 7
                255 31 32 0 255 7 31
                """, 3);
    }

    @Test(timeout = 100)
    public void test10_findsTheLastWindowDespiteSimilarBlocks() throws IOException {
        check("""
                96 96 12
                0 0 0 0 0 0 0 0 0 0 0 1
                0 0 0 0 0 0 0 0 0 0 0 2
                0 0 0 0 0 0 0 0 0 0 0 3
                0 0 0 0 0 0 0 0 0 0 0 4
                0 0 0 0 0 0 0 0 0 0 0 5
                0 0 0 0 0 0 0 0 0 0 0 6
                0 0 0 0 0 0 0 0 0 0 0 7
                0 0 0 0 0 0 0 0 0 0 0 8
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 0
                0 0 0 0 0 0 0 0 0 0 0 8
                """, 84);
    }

    private static void check(String input, int expected) throws IOException {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, false, StandardCharsets.US_ASCII)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.US_ASCII)));
            System.setOut(captured);
            Solution.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        assertEquals(expected + "\n", output.toString(StandardCharsets.US_ASCII));
    }
}