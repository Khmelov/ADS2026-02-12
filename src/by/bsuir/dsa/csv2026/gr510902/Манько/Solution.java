package by.bsuir.dsa.csv2026.gr510902.Манько;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final long M1 = 1_000_000_007L;
    private static final long M2 = 1_000_000_009L;
    private static final long P1 = 31L;
    private static final long P2 = 37L;
    private static final int MAX_LEN = 100;

    static class Trie {
        int[][] next;
        int[] cnt;
        long[] h1;
        long[] h2;
        int nodes = 1;

        Trie(int initialCap) {
            next = new int[initialCap][26];
            for (int[] row : next) {
                Arrays.fill(row, -1);
            }
            cnt = new int[initialCap];
            h1 = new long[initialCap];
            h2 = new long[initialCap];
        }

        private void ensureCapacity() {
            if (nodes < next.length) {
                return;
            }
            int newCap = next.length * 2;
            int[][] newNext = new int[newCap][26];
            for (int i = 0; i < next.length; i++) {
                newNext[i] = next[i];
            }
            for (int i = next.length; i < newCap; i++) {
                newNext[i] = new int[26];
                Arrays.fill(newNext[i], -1);
            }
            next = newNext;
            cnt = Arrays.copyOf(cnt, newCap);
            h1 = Arrays.copyOf(h1, newCap);
            h2 = Arrays.copyOf(h2, newCap);
        }

        void insert(String word) {
            int cur = 0;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (next[cur][c] == -1) {
                    ensureCapacity();
                    int nxt = nodes++;
                    next[cur][c] = nxt;
                    int code = c + 1;
                    h1[nxt] = (h1[cur] * P1 + code) % M1;
                    h2[nxt] = (h2[cur] * P2 + code) % M2;
                }
                cur = next[cur][c];
                cnt[cur]++;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());

        Trie trie = new Trie(1024);
        for (int i = 0; i < n; i++) {
            String word = br.readLine().trim();
            trie.insert(word);
        }

        HashMap<Long, Integer> prefixCount = new HashMap<>(trie.nodes * 2);
        for (int v = 1; v < trie.nodes; v++) {
            long key = (trie.h1[v] << 32) | (trie.h2[v] & 0xFFFFFFFFL);
            prefixCount.put(key, trie.cnt[v]);
        }

        long[] pow1 = new long[MAX_LEN + 1];
        long[] pow2 = new long[MAX_LEN + 1];
        pow1[0] = 1;
        pow2[0] = 1;
        for (int i = 1; i <= MAX_LEN; i++) {
            pow1[i] = (pow1[i - 1] * P1) % M1;
            pow2[i] = (pow2[i - 1] * P2) % M2;
        }

        char[] t = new char[MAX_LEN + 5];
        int len = 0;
        long curH1 = 0;
        long curH2 = 0;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < q; i++) {
            String line = br.readLine();
            while (line != null && line.trim().isEmpty()) {
                line = br.readLine();
            }
            st = new StringTokenizer(line);
            int type = Integer.parseInt(st.nextToken());
            int pos = Integer.parseInt(st.nextToken());

            if (type == 1) {
                char c = st.nextToken().charAt(0);
                for (int j = len; j > pos; j--) {
                    t[j] = t[j - 1];
                }
                t[pos] = c;
                len++;

                curH1 = 0;
                curH2 = 0;
                for (int j = 0; j < len; j++) {
                    int code = t[j] - 'a' + 1;
                    curH1 = (curH1 * P1 + code) % M1;
                    curH2 = (curH2 * P2 + code) % M2;
                }
            } else if (type == 2) {
                if (pos < len) {
                    for (int j = pos; j < len - 1; j++) {
                        t[j] = t[j + 1];
                    }
                    len--;

                    curH1 = 0;
                    curH2 = 0;
                    for (int j = 0; j < len; j++) {
                        int code = t[j] - 'a' + 1;
                        curH1 = (curH1 * P1 + code) % M1;
                        curH2 = (curH2 * P2 + code) % M2;
                    }
                }
            } else if (type == 3) {
                char c = st.nextToken().charAt(0);
                if (pos < len) {
                    long oldCode = t[pos] - 'a' + 1;
                    long newCode = c - 'a' + 1;
                    long diff = newCode - oldCode;
                    curH1 = (curH1 + diff * pow1[len - 1 - pos] % M1 + M1) % M1;
                    curH2 = (curH2 + diff * pow2[len - 1 - pos] % M2 + M2) % M2;
                    t[pos] = c;
                }
            }

            if (len == 0) {
                sb.append(n).append('\n');
            } else {
                long key = (curH1 << 32) | (curH2 & 0xFFFFFFFFL);
                sb.append(prefixCount.getOrDefault(key, 0)).append('\n');
            }
        }

        System.out.print(sb);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                5 11
                apple
                app
                application
                banana
                band
                1 0 a
                1 1 p
                1 2 p
                1 3 l
                3 1 b
                2 1
                1 1 p
                2 0
                2 0
                2 0
                2 0
                """;

        assertEquals("""
                3
                3
                3
                2
                0
                0
                2
                0
                0
                0
                5
                """.trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                4 8
                ab
                ab
                abc
                ba
                2 0
                3 0 a
                1 0 b
                1 0 a
                1 2 c
                3 5 x
                2 2
                3 1 a
                """;

        assertEquals("""
                4
                4
                1
                3
                1
                1
                3
                0
                """.trim(), run(input));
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
}