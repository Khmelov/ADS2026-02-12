package by.bsuir.dsa.csv2026.gr551001.Мухин;

import java.io.*;
import java.util.StringTokenizer;
import java.util.concurrent.ThreadLocalRandom;
import static java.nio.charset.StandardCharsets.UTF_8;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    // Два дерева Фенвика для одного модуля.
    private static final class Hash {
        final int n, mod;
        final long[] power, forward, reverse;

        Hash(char[] s, int mod) {
            this.mod = mod;
            n = s.length;
            power = new long[n + 1];
            forward = new long[n + 1];
            reverse = new long[n + 1];
            int base = ThreadLocalRandom.current().nextInt(27, mod - 1);
            power[0] = 1;
            for (int i = 1; i <= n; i++) {
                power[i] = power[i - 1] * base % mod;
            }
            for (int i = 1; i <= n; i++) {
                update(i, s[i - 1] - 'a' + 1);
            }
        }

        void update(int i, int delta) {
            long f = delta * power[i - 1] % mod;
            long r = delta * power[n - i] % mod;
            for (int j = i; j <= n; j += j & -j) {
                forward[j] += f;
                reverse[j] += r;
            }
        }

        long prefix(long[] tree, int i) {
            long sum = 0;
            for (; i > 0; i -= i & -i) {
                sum += tree[i];
            }
            return sum;
        }

        long range(long[] tree, int l, int r) {
            return Math.floorMod(prefix(tree, r) - prefix(tree, l - 1), (long) mod);
        }

        boolean palindrome(int l, int r) {
            // Выравниваем минимальные степени основания.
            return range(forward, l, r) * power[n - r] % mod
                == range(reverse, l, r) * power[l - 1] % mod;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, UTF_8));
        StringTokenizer header = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(header.nextToken());
        int q = Integer.parseInt(header.nextToken());
        char[] s = in.readLine().trim().toCharArray();
        if (s.length != n) throw new IOException("Invalid string length");

        Hash first = new Hash(s, 1_000_000_007);
        Hash second = new Hash(s, 1_000_000_009);
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(System.out, UTF_8));
        for (int k = 0; k < q; k++) {
            StringTokenizer query = new StringTokenizer(in.readLine());
            int type = Integer.parseInt(query.nextToken());
            int i = Integer.parseInt(query.nextToken());
            if (type == 1) {
                char c = query.nextToken().charAt(0);
                int delta = c - s[i - 1];
                first.update(i, delta);
                second.update(i, delta);
                s[i - 1] = c;
            } else {
                int r = Integer.parseInt(query.nextToken());
                boolean ok = first.palindrome(i, r) && second.palindrome(i, r);
                out.write(ok ? "YES\n" : "NO\n");
            }
        }
        out.flush();
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(out, true, UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(UTF_8)));
            System.setOut(capture);
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString(UTF_8).replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
            7 7
            abacaba
            2 1 7
            2 1 4
            1 2 c
            2 1 3
            2 2 6
            1 6 c
            2 1 7
            """;
        assertEquals("""
            YES
            NO
            YES
            NO
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
            1 5
            a
            2 1 1
            1 1 z
            2 1 1
            1 1 b
            2 1 1
            """;
        assertEquals("""
            YES
            YES
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
            6 8
            abccba
            2 1 6
            2 2 5
            2 1 3
            1 3 d
            2 1 6
            1 4 d
            2 1 6
            2 3 4
            """;
        assertEquals("""
            YES
            YES
            NO
            NO
            YES
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
            8 10
            aaaaaaaa
            2 1 8
            2 2 7
            1 1 b
            2 1 8
            2 2 8
            1 8 b
            2 1 8
            1 4 c
            2 1 8
            2 3 5
            """;
        assertEquals("""
            YES
            YES
            NO
            YES
            YES
            NO
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
            5 9
            abcde
            2 1 5
            2 2 4
            1 5 a
            2 1 5
            1 4 b
            2 1 5
            2 2 4
            1 3 z
            2 1 5
            """;
        assertEquals("""
            NO
            NO
            NO
            YES
            YES
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
            10 12
            ababababab
            2 1 10
            2 1 9
            2 2 10
            2 3 6
            1 5 b
            2 1 9
            2 3 7
            2 4 6
            1 5 a
            2 1 9
            2 2 8
            2 1 2
            """;
        assertEquals("""
            NO
            YES
            YES
            NO
            YES
            YES
            YES
            YES
            YES
            NO
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
            9 12
            racecarxy
            2 1 7
            2 2 6
            2 1 9
            1 8 r
            2 7 8
            1 9 a
            2 6 9
            1 4 z
            2 1 7
            1 1 b
            2 1 7
            2 2 6
            """;
        assertEquals("""
            YES
            YES
            NO
            YES
            YES
            YES
            NO
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
            12 14
            abcddcbaabba
            2 1 8
            2 9 12
            2 1 12
            2 4 5
            1 4 z
            2 1 8
            1 5 z
            2 1 8
            2 3 6
            1 12 c
            2 9 12
            1 9 c
            2 9 12
            2 1 12
            """;
        assertEquals("""
            YES
            YES
            NO
            YES
            NO
            YES
            YES
            NO
            YES
            NO
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
            15 16
            abcdedcbaxyzyxw
            2 1 9
            2 10 14
            2 1 15
            2 3 7
            1 5 z
            2 1 9
            1 2 x
            2 1 9
            1 8 x
            2 1 9
            2 2 8
            1 15 x
            2 14 15
            2 10 15
            1 12 a
            2 10 14
            """;
        assertEquals("""
            YES
            YES
            NO
            YES
            YES
            NO
            YES
            YES
            YES
            NO
            YES
            """, run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
            20 20
            abcdefghijjihgfedcba
            2 1 20
            2 2 19
            2 5 16
            2 1 10
            1 1 z
            2 1 20
            1 20 z
            2 1 20
            1 10 a
            2 9 12
            1 11 a
            2 9 12
            2 1 20
            1 5 x
            2 1 20
            2 6 15
            1 16 x
            2 1 20
            2 5 16
            2 10 11
            """;
        assertEquals("""
            YES
            YES
            YES
            NO
            NO
            YES
            NO
            YES
            YES
            NO
            YES
            YES
            YES
            YES
            """, run(input));
    }
}
