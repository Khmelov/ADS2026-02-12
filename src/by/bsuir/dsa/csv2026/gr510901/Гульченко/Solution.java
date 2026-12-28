package by.bsuir.dsa.csv2026.gr510901.Гульченко;

import java.io.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    private static long read(InputStream in) throws IOException {
        int c;
        do {
            c = in.read();
            if (c == -1) throw new EOFException();
        } while (c <= 32);
        long x = 0;
        while (c > 32) {
            x = x * 10 + (c - '0');
            c = in.read();
        }
        return x;
    }

    public static void main(String[] args) throws IOException {
        solve(new BufferedInputStream(System.in), new PrintWriter(System.out));
    }

    private static void solve(InputStream in, PrintWriter out) throws IOException {
        int n = (int) read(in), m = (int) read(in);
        int t = (int) read(in), q = (int) read(in);
        long[] size = new long[m + 1];
        int[][] layers = new int[n + 1][];
        int[] refs = new int[m + 1], tags = new int[n + 1], image = new int[t + 1];

        for (int j = 1; j <= m; j++) size[j] = read(in);
        for (int i = 1; i <= n; i++) {
            int k = (int) read(in);
            layers[i] = new int[k];
            for (int j = 0; j < k; j++) {
                int id = (int) read(in);
                layers[i][j] = id;
                refs[id]++;
            }
        }
        for (int j = 1; j <= t; j++) {
            image[j] = (int) read(in);
            tags[image[j]]++;
        }
        while (q-- > 0) {
            int tag = (int) read(in);
            int i = image[tag];
            image[tag] = 0;
            long freed = 0;
            if (i != 0 && --tags[i] == 0) {
                for (int id : layers[i]) {
                    if (--refs[id] == 0) freed += size[id];
                }
            }
            out.println(freed);
        }
        out.flush();
    }

    private String run(String input) throws IOException {
        StringWriter result = new StringWriter();
        solve(new ByteArrayInputStream(input.getBytes("UTF-8")), new PrintWriter(result));
        return result.toString().trim().replace("\r\n", "\n");
    }

    @Test public void test01() throws IOException {
        assertEquals("0\n70000000\n0\n450000000\n80000000",
            run("3 4 4 5\n80000000 400000000 50000000 70000000\n3 1 2 3\n3 1 2 4\n1 1\n1 1 2 3\n1 3 1 2 4"));
    }

    @Test public void test02() throws IOException {
        assertEquals("1",
            run("1 1 1 1\n1\n1 1\n1\n1"));
    }

    @Test public void test03() throws IOException {
        assertEquals("500\n0\n0\n0",
            run("1 2 1 4\n120 380\n2 1 2\n1\n1 1 1 1"));
    }

    @Test public void test04() throws IOException {
        assertEquals("0\n0\n0\n1200",
            run("1 2 3 4\n500 700\n2 1 2\n1 1 1\n2 2 1 3"));
    }

    @Test public void test05() throws IOException {
        assertEquals("0\n0\n350",
            run("3 2 3 3\n100 250\n2 1 2\n2 1 2\n2 1 2\n1 2 3\n3 1 2"));
    }

    @Test public void test06() throws IOException {
        assertEquals("90\n30\n30",
            run("3 5 3 3\n10 20 30 40 50\n2 1 2\n1 3\n2 4 5\n3 1 2\n1 3 2"));
    }

    @Test public void test07() throws IOException {
        assertEquals("0\n400\n0\n0",
            run("3 4 3 4\n100 200 300 400\n2 1 2\n3 1 2 3\n2 1 4\n1 2 3\n1 3 1 3"));
    }

    @Test public void test08() throws IOException {
        assertEquals("0\n64\n64\n0\n128",
            run("3 4 4 5\n64 64 64 64\n2 1 2\n2 1 3\n2 1 4\n2 1 3 2\n4 2 1 4 3"));
    }

    @Test public void test09() throws IOException {
        assertEquals("2147483648\n2000000000000",
            run("2 3 2 2\n1000000000000 1000000000000 2147483648\n2 1 2\n2 1 3\n1 2\n2 1"));
    }

    @Test public void test10() throws IOException {
        assertEquals("0\n0\n0\n70\n0\n80\n130\n80\n0",
            run("5 8 7 9\n10 20 30 40 50 60 70 80\n3 1 2 3\n4 1 2 3 4\n3 1 2 5\n3 1 6 7\n3 1 6 8\n4 2 1 3 5 2 4\n2 3 1 6 3 5 7 4 2"));
    }
}