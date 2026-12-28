package by.bsuir.dsa.csv2026.gr551002.Лойко;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

    private static final int ALPHABET_SIZE = 27;

    private static class Entry implements Comparable<Entry> {
        final String word;
        final long weight;

        Entry(String word, long weight) {
            this.word = word;
            this.weight = weight;
        }

        @Override
        public int compareTo(Entry other) {
            if (this.weight != other.weight) {
                return Long.compare(other.weight, this.weight);
            }
            return this.word.compareTo(other.word);
        }
    }

    private static int charToIndex(char c) {
        return (c == '_') ? 26 : (c - 'a');
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner();
        PrintWriter out = new PrintWriter(new BufferedOutputStream(System.out));

        String firstToken = scanner.next();
        if (firstToken == null) {
            return;
        }
        int n = Integer.parseInt(firstToken);
        int q = scanner.nextInt();

        Entry[] entries = new Entry[n];
        int totalChars = 0;

        for (int i = 0; i < n; i++) {
            String word = scanner.next();
            long weight = scanner.nextLong();
            entries[i] = new Entry(word, weight);
            totalChars += word.length();
        }

        Arrays.sort(entries);

        int maxNodes = totalChars + 1;
        int[][] next = new int[maxNodes][ALPHABET_SIZE];
        int[] bestIdx = new int[maxNodes];
        Arrays.fill(bestIdx, -1);

        int nodesCount = 1;

        for (int idx = 0; idx < n; idx++) {
            String word = entries[idx].word;
            int curr = 0;
            for (int j = 0; j < word.length(); j++) {
                int c = charToIndex(word.charAt(j));
                if (next[curr][c] == 0) {
                    next[curr][c] = nodesCount++;
                }
                curr = next[curr][c];
                if (bestIdx[curr] == -1) {
                    bestIdx[curr] = idx;
                }
            }
        }

        for (int j = 0; j < q; j++) {
            String prefix = scanner.next();
            int curr = 0;
            boolean found = true;

            for (int k = 0; k < prefix.length(); k++) {
                int c = charToIndex(prefix.charAt(k));
                if (next[curr][c] == 0) {
                    found = false;
                    break;
                }
                curr = next[curr][c];
            }

            if (!found  bestIdx[curr] == -1) {
                out.println("-1");
            } else {
                out.println(entries[bestIdx[curr]].word);
            }
        }

        out.flush();
    }

    private static class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;

        FastScanner() {
            br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        }

        String next() throws IOException {
            while (st == null  !st.hasMoreElements()) {
                String line = br.readLine();
                if (line == null) {
                    return null;
                }
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8.name()));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8.name()).trim().replace("\r\n", "\n");
    }

    @Test
    public void testExample1() throws Exception {
        String input = "6 6\nnotebook 150\nnotepad 200\nnote 200\nnotification 80\nnotice 120\nkeyboard 300\nnot\nnote\nnoti\nk\nmouse\nnotebook";
        String expected = "note\nnote\nnotice\nkeyboard\n-1\nnotebook";
        assertEquals(expected, run(input));
    }

    @Test
    public void testExample2_TieAndOverflow() throws Exception {
        String input = "4 5\nserver 2147483647\nservice 2147483648\nservlet 5000000000\nserial 5000000000\ns\nser\nserv\nservi\nservl";
        String expected = "serial\nserial\nservlet\nservice\nservlet";
        assertEquals(expected, run(input));
    }
}