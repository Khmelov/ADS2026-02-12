package by.bsuir.dsa.csv2026.gr510901.Пархоменко;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.util.Arrays;
import java.util.StringTokenizer;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import static org.junit.Assert.assertEquals;

@RunWith(Suite.class)
@Suite.SuiteClasses(Solution.Tests.class)
public class Solution {
    private static final class PrefixTree {
        private final int leafCount;
        private final int[] sum;
        private final int[] prefixMax;

        PrefixTree(int coordinateCount) {
            int capacity = 1;
            while (capacity < coordinateCount) {
                capacity *= 2;
            }
            leafCount = capacity;
            sum = new int[2 * leafCount];
            prefixMax = new int[2 * leafCount];
        }

        void add(int coordinate, int change) {
            int node = leafCount + coordinate;
            sum[node] += change;
            prefixMax[node] = Math.max(0, sum[node]);

            for (node /= 2; node > 0; node /= 2) {
                int left = 2 * node;
                int right = left + 1;
                sum[node] = sum[left] + sum[right];
                prefixMax[node] = Math.max(prefixMax[left], sum[left] + prefixMax[right]);
            }
        }

        int peak() {
            return prefixMax[1];
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.print(solve(new BufferedReader(new InputStreamReader(System.in))));
    }

    private static String solve(BufferedReader reader) throws IOException {
        int operationCount = Integer.parseInt(reader.readLine().trim());

        char[] operation = new char[operationCount + 1];
        long[] start = new long[operationCount + 1];
        long[] end = new long[operationCount + 1];
        int[] canceledId = new int[operationCount + 1];
        long[] coordinates = new long[2 * operationCount];
        int coordinateCount = 0;

        for (int id = 1; id <= operationCount; id++) {
            StringTokenizer tokens = new StringTokenizer(reader.readLine());
            operation[id] = tokens.nextToken().charAt(0);
            switch (operation[id]) {
                case 'A':
                    start[id] = Long.parseLong(tokens.nextToken());
                    end[id] = Long.parseLong(tokens.nextToken());
                    coordinates[coordinateCount++] = start[id];
                    coordinates[coordinateCount++] = end[id];
                    break;
                case 'C':
                    canceledId[id] = Integer.parseInt(tokens.nextToken());
                    break;
                case 'P':
                    break;
                default:
                    throw new IllegalArgumentException("Unknown operation");
            }
        }

        Arrays.sort(coordinates, 0, coordinateCount);
        int distinctCount = 0;
        for (int index = 0; index < coordinateCount; index++) {
            if (distinctCount == 0 || coordinates[index] != coordinates[distinctCount - 1]) {
                coordinates[distinctCount++] = coordinates[index];
            }
        }

        PrefixTree tree = new PrefixTree(distinctCount);
        int[] startIndex = new int[operationCount + 1];
        int[] endIndex = new int[operationCount + 1];
        StringBuilder output = new StringBuilder();

        for (int id = 1; id <= operationCount; id++) {
            switch (operation[id]) {
                case 'A':
                    startIndex[id] = Arrays.binarySearch(coordinates, 0, distinctCount, start[id]);
                    endIndex[id] = Arrays.binarySearch(coordinates, 0, distinctCount, end[id]);
                    tree.add(startIndex[id], 1);
                    tree.add(endIndex[id], -1);
                    break;
                case 'C':
                    int removed = canceledId[id];
                    tree.add(startIndex[removed], -1);
                    tree.add(endIndex[removed], 1);
                    break;
                case 'P':
                    output.append(tree.peak()).append('\n');
                    break;
                default:
                    throw new IllegalStateException("Unknown operation");
            }
        }

        return output.toString();
    }

    public static class Tests {
        private void check(String input, String expected) throws IOException {
            assertEquals(expected, solve(new BufferedReader(new StringReader(input))));
        }

        @Test(timeout = 5000)
        public void example() throws IOException {
            check("9\nPEAK\nADD 10 20\nADD 15 25\nPEAK\nCANCEL 3\nADD 20 30\nPEAK\nCANCEL 2\nPEAK\n", "0\n2\n1\n1\n");
        }

        @Test(timeout = 5000)
        public void empty() throws IOException {
            check("1\nPEAK\n", "0\n");
        }

        @Test(timeout = 5000)
        public void timestamps() throws IOException {
            check("7\nADD 999999999999 1000000000000\nADD 0 1\nPEAK\nADD 0 1000000000000\nPEAK\nCANCEL 4\nPEAK\n", "1\n2\n1\n");
        }

        @Test(timeout = 5000)
        public void adjacent() throws IOException {
            check("8\nADD 20 30\nADD 0 10\nADD 10 20\nPEAK\nADD 30 40\nPEAK\nCANCEL 1\nPEAK\n", "1\n1\n1\n");
        }

        @Test(timeout = 5000)
        public void duplicates() throws IOException {
            check("10\nADD 4 9\nADD 4 9\nADD 4 9\nPEAK\nCANCEL 2\nPEAK\nCANCEL 1\nPEAK\nCANCEL 3\nPEAK\n", "3\n2\n1\n0\n");
        }

        @Test(timeout = 5000)
        public void nested() throws IOException {
            check("11\nADD 2 12\nADD 3 10\nADD 4 8\nADD 5 7\nPEAK\nCANCEL 2\nPEAK\nADD 0 15\nPEAK\nCANCEL 4\nPEAK\n", "4\n3\n4\n3\n");
        }

        @Test(timeout = 5000)
        public void movingPeak() throws IOException {
            check("11\nADD 1 4\nADD 2 5\nADD 10 14\nADD 11 15\nPEAK\nADD 12 16\nPEAK\nCANCEL 4\nPEAK\nCANCEL 6\nPEAK\n", "2\n3\n2\n2\n");
        }

        @Test(timeout = 5000)
        public void operationIds() throws IOException {
            check("12\nPEAK\nADD 5 10\nPEAK\nCANCEL 2\nPEAK\nADD 5 10\nADD 6 9\nPEAK\nCANCEL 6\nPEAK\nCANCEL 7\nPEAK\n", "0\n1\n0\n2\n1\n0\n");
        }

        @Test(timeout = 5000)
        public void sharedBoundary() throws IOException {
            check("13\nADD 0 5\nADD 1 5\nADD 5 10\nADD 5 7\nADD 5 6\nPEAK\nCANCEL 5\nPEAK\nCANCEL 1\nCANCEL 2\nPEAK\nCANCEL 4\nPEAK\n", "3\n2\n2\n1\n");
        }

        @Test(timeout = 5000)
        public void compactBoundary() throws IOException {
            check("15\nADD 999999999997 1000000000000\nADD 999999999997 999999999998\nADD 999999999998 1000000000000\nADD 0 999999999997\nPEAK\nADD 999999999999 1000000000000\nPEAK\nCANCEL 1\nPEAK\nCANCEL 6\nPEAK\nCANCEL 2\nCANCEL 3\nCANCEL 4\nPEAK\n", "2\n3\n2\n1\n0\n");
        }
    }
}
