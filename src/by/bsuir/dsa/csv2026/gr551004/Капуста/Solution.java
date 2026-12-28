package by.bsuir.dsa.csv2026.gr551004.Капуста;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        BufferedWriter output = new BufferedWriter(
                new OutputStreamWriter(System.out, StandardCharsets.UTF_8));
        solve(input, output);
    }

    private static void solve(BufferedReader input, BufferedWriter output) throws IOException {
        StringTokenizer header = new StringTokenizer(input.readLine());
        int n = Integer.parseInt(header.nextToken());
        int q = Integer.parseInt(header.nextToken());
        char[] slots = new char[n];
        input.readLine().getChars(0, n, slots, 0);

        ContactWindows windows = new ContactWindows(slots);
        for (int i = 0; i < q; i++) {
            StringTokenizer update = new StringTokenizer(input.readLine());
            int position = Integer.parseInt(update.nextToken()) - 1;
            char relay = update.nextToken().charAt(0);
            windows.update(position, relay);

            int length = windows.bestLength[1];
            if (length < 2) {
                output.write("0 0\n");
            } else {
                int start = windows.bestStart[1];
                output.write(Integer.toString(start + 1));
                output.write(' ');
                output.write(Integer.toString(start + length));
                output.write('\n');
            }
        }
        output.flush();
    }

    private static final class ContactWindows {
        private final char[] slots;
        private final int[] prefixLength;
        private final int[] suffixLength;
        private final int[] bestLength;
        private final int[] bestStart;

        ContactWindows(char[] slots) {
            this.slots = slots;
            int capacity = 4 * slots.length;
            prefixLength = new int[capacity];
            suffixLength = new int[capacity];
            bestLength = new int[capacity];
            bestStart = new int[capacity];
            build(1, 0, slots.length - 1);
        }

        private void build(int node, int left, int right) {
            if (left == right) {
                setLeaf(node, left);
                return;
            }
            int middle = (left + right) / 2;
            build(2 * node, left, middle);
            build(2 * node + 1, middle + 1, right);
            merge(node, left, middle, right);
        }

        void update(int position, char relay) {
            slots[position] = relay;
            update(1, 0, slots.length - 1, position);
        }

        private void update(int node, int left, int right, int position) {
            if (left == right) {
                setLeaf(node, position);
                return;
            }
            int middle = (left + right) / 2;
            if (position <= middle) {
                update(2 * node, left, middle, position);
            } else {
                update(2 * node + 1, middle + 1, right, position);
            }
            merge(node, left, middle, right);
        }

        private void setLeaf(int node, int position) {
            int length = slots[position] == 'X' ? 0 : 1;
            prefixLength[node] = length;
            suffixLength[node] = length;
            bestLength[node] = length;
            bestStart[node] = position;
        }

        private void merge(int node, int left, int middle, int right) {
            int leftChild = 2 * node;
            int rightChild = leftChild + 1;
            prefixLength[node] = prefixLength[leftChild];
            suffixLength[node] = suffixLength[rightChild];

            // At equal lengths, a segment in the left child starts earlier.
            int bestChild = leftChild;
            if (bestLength[rightChild] > bestLength[leftChild]) {
                bestChild = rightChild;
            }
            bestLength[node] = bestLength[bestChild];
            bestStart[node] = bestStart[bestChild];

            char leftRelay = slots[middle];
            char rightRelay = slots[middle + 1];
            if (leftRelay == 'X' || rightRelay == 'X' || leftRelay == rightRelay) {
                return;
            }

            if (prefixLength[leftChild] == middle - left + 1) {
                prefixLength[node] += prefixLength[rightChild];
            }
            if (suffixLength[rightChild] == right - middle) {
                suffixLength[node] += suffixLength[leftChild];
            }

            int crossingLength = suffixLength[leftChild] + prefixLength[rightChild];
            int crossingStart = middle - suffixLength[leftChild] + 1;
            if (crossingLength > bestLength[node]
                    || (crossingLength == bestLength[node] && crossingStart < bestStart[node])) {
                bestLength[node] = crossingLength;
                bestStart[node] = crossingStart;
            }
        }
    }

    // Each test uses the same data as the inN.txt / outN.txt pair with that number.


    @Test(timeout = 5000)
    public void testCase0() throws IOException {
        String input = """
                8 5
                ABXABBAA
                3 A
                3 B
                6 A
                4 X
                7 B
                """;
        String expected = """
                1 3
                3 5
                3 6
                1 2
                5 8
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase1() throws IOException {
        String input = """
                1 4
                X
                1 A
                1 B
                1 X
                1 X
                """;
        String expected = """
                0 0
                0 0
                0 0
                0 0
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase2() throws IOException {
        String input = """
                6 7
                XXXXXX
                1 X
                6 B
                4 A
                5 B
                6 A
                5 X
                5 B
                """;
        String expected = """
                0 0
                0 0
                0 0
                4 5
                4 6
                0 0
                4 6
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase3() throws IOException {
        String input = """
                6 6
                AAAAAA
                3 B
                5 B
                2 B
                3 A
                1 B
                4 A
                """;
        String expected = """
                2 4
                2 6
                3 6
                1 3
                4 6
                4 6
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase4() throws IOException {
        String input = """
                6 6
                ABABAB
                1 X
                6 X
                3 X
                3 A
                1 A
                6 B
                """;
        String expected = """
                2 6
                2 5
                4 5
                2 5
                1 5
                1 6
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase5() throws IOException {
        String input = """
                9 7
                BBBABXAAB
                6 A
                7 B
                8 A
                9 B
                3 A
                2 B
                8 X
                """;
        String expected = """
                3 6
                3 9
                3 9
                3 9
                4 9
                4 9
                4 7
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase6() throws IOException {
        String input = """
                11 6
                XABAXBABXAB
                11 B
                3 X
                5 B
                3 B
                2 X
                1 A
                """;
        String expected = """
                2 4
                6 8
                6 8
                2 5
                3 5
                3 5
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase7() throws IOException {
        String input = """
                2 5
                AX
                2 A
                2 B
                1 X
                1 B
                2 A
                """;
        String expected = """
                0 0
                1 2
                0 0
                0 0
                1 2
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase8() throws IOException {
        String input = """
                10 7
                BABAXABABA
                5 B
                5 X
                5 A
                6 B
                4 X
                6 X
                5 X
                """;
        String expected = """
                1 10
                6 10
                6 10
                1 4
                7 10
                7 10
                7 10
                """;
        assertEquals(expected, run(input));
    }


    @Test(timeout = 5000)
    public void testCase9() throws IOException {
        String input = """
                24 12
                AXABBABXBAABABXXBBABABXA
                8 A
                11 A
                11 B
                15 A
                16 B
                17 A
                18 X
                23 B
                1 B
                2 A
                18 B
                12 X
                """;
        String expected = """
                5 10
                5 10
                5 11
                5 11
                5 11
                12 22
                5 11
                5 11
                5 11
                5 11
                12 22
                13 22
                """;
        assertEquals(expected, run(input));
    }


    private static String run(String testInput) throws IOException {
        BufferedReader input = new BufferedReader(new StringReader(testInput));
        StringWriter result = new StringWriter();
        solve(input, new BufferedWriter(result));
        return result.toString();
    }
}
