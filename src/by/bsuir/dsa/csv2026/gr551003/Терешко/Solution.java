package by.bsuir.dsa.csv2026.gr551003.Терешко;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Arrays;

public class Solution {
    private static final DataInputStream IN = new DataInputStream(System.in);
    private static final byte[] BUFFER = new byte[1 << 16];
    private static int length = 0;
    private static int position = 0;

    public static void main(String[] args) throws IOException {
        int n = (int) nextLong();
        int q = (int) nextLong();
        long[] trace = new long[n];
        for (int i = 0; i < n; i++) trace[i] = nextLong();
        long[] queries = new long[q];
        for (int i = 0; i < q; i++) queries[i] = nextLong();

        StringBuilder out = new StringBuilder();
        for (int answer : solve(trace, queries)) out.append(answer).append('\n');
        System.out.print(out);
    }

    private static int[] solve(long[] trace, long[] queries) {
        int n = trace.length;

        long[] ids = trace.clone();
        Arrays.sort(ids);
        int unique = 1;
        for (int i = 1; i < n; i++)
            if (ids[i] != ids[unique - 1]) ids[unique++] = ids[i];

        int[] last = new int[unique];
        int[] hits = new int[n + 1];
        int[] marks = new int[n + 1];

        for (int i = 1; i <= n; i++) {
            int page = Arrays.binarySearch(ids, 0, unique, trace[i - 1]);
            int prev = last[page];
            if (prev != 0) {
                hits[sum(marks, i - 1) - sum(marks, prev - 1)]++;
                add(marks, prev, -1);
            }
            add(marks, i, 1);
            last[page] = i;
        }

        for (int c = 1; c <= n; c++) hits[c] += hits[c - 1];

        int[] answers = new int[queries.length];
        for (int j = 0; j < queries.length; j++) {
            long required = (queries[j] * n + 9999) / 10000;
            int c = lowerBound(hits, required);
            answers[j] = c == hits.length ? -1 : c;
        }
        return answers;
    }

    private static void add(int[] tree, int pos, int delta) {
        for (; pos < tree.length; pos += pos & -pos) tree[pos] += delta;
    }

    private static int sum(int[] tree, int pos) {
        int result = 0;
        for (; pos > 0; pos -= pos & -pos) result += tree[pos];
        return result;
    }

    private static int lowerBound(int[] values, long target) {
        int low = 0;
        int high = values.length;
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (values[mid] < target) low = mid + 1;
            else high = mid;
        }
        return low;
    }

    private static int read() throws IOException {
        if (position >= length) {
            length = IN.read(BUFFER);
            position = 0;
            if (length <= 0) return -1;
        }
        return BUFFER[position++];
    }

    private static long nextLong() throws IOException {
        int c = read();
        while (c < '0') {
            if (c == -1) throw new IOException("Input ended early: it is truncated or incomplete");
            c = read();
        }
        long value = 0;
        while (c >= '0') {
            value = value * 10 + (c - '0');
            c = read();
        }
        return value;
    }
}