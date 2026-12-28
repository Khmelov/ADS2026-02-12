package by.bsuir.dsa.csv2026.gr551003.Добролович;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    record Block(int pos, int id, int tier, long time) {}

    private static DataInputStream in;

    private static long readLong() throws IOException {
        int c = in.read();
        while (c <= ' ') c = in.read();
        long result = 0;
        while (c >= '0') {
            result = result * 10 + (c - '0');
            c = in.read();
        }
        return result;
    }

    public static void main(String[] args) throws IOException {
        in = new DataInputStream(new BufferedInputStream(System.in));
        int n = (int) readLong();
        Block[] blocks = new Block[n];
        for (int i = 0; i < n; i++) {
            int id = (int) readLong();
            int tier = (int) readLong();
            long time = readLong();
            blocks[i] = new Block(i, id, tier, time);
        }

        Arrays.sort(blocks, Comparator
                .comparingInt(Block::tier)
                .thenComparing(Block::time, Comparator.reverseOrder())
                .thenComparingInt(Block::id));

        boolean[] visited = new boolean[n];
        int cycles = 0;
        for (int i = 0; i < n; i++) {
            if (visited[i]) continue;
            cycles++;
            for (int j = i; !visited[j]; j = blocks[j].pos()) {
                visited[j] = true;
            }
        }
        System.out.println(n - cycles);
    }

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
            5
            101 2 50
            102 1 10
            103 3 70
            104 1 90
            105 2 50
            """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
            1
            1000000000 3 0
            """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
            5
            1 1 90
            2 1 80
            3 2 100
            4 2 100
            5 3 5
            """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
            6
            6 3 1
            5 3 2
            4 2 3
            3 2 4
            2 1 5
            1 1 6
            """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
            6
            2 1 9
            3 1 9
            4 1 9
            5 1 9
            6 1 9
            1 1 9
            """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
            5
            1000000000 1 999999999999999999
            7 1 1000000000000000000
            3 1 0
            999999999 1 1000000000000000000
            1 1 1
            """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
            6
            1 3 1000000000000000000
            2 2 500
            3 1 0
            4 2 1000000000000000000
            5 3 0
            6 1 0
            """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
            8
            8 2 4
            3 2 4
            5 1 4
            1 1 4
            9 3 4
            2 3 4
            7 2 8
            4 1 2
            """;
        assertEquals("6", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
            10
            586 2 669
            34 1 35
            440 3 501
            495 2 77
            592 1 975
            16 3 369
            212 1 430
            474 1 617
            833 2 390
            504 2 290
            """;
        assertEquals("7", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
            10
            2 1 98
            3 1 97
            4 1 96
            5 1 95
            6 1 94
            7 1 93
            8 1 92
            9 1 91
            10 1 90
            1 1 99
            """;
        assertEquals("9", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(new ByteArrayInputStream(input.getBytes()));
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