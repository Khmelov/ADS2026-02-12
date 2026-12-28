package by.bsuir.dsa.csv2026.gr510902.Устинов;

import java.io.*;
import java.util.*;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append(' ');
        }
        StringTokenizer st = new StringTokenizer(sb.toString());
        if (!st.hasMoreTokens()) return;

        int n = Integer.parseInt(st.nextToken());
        Set<Integer> seen = new HashSet<>();
        int answer = 0;
        for (int i = 0; i < n; i++) {
            int x = Integer.parseInt(st.nextToken());
            if (!seen.add(x)) {
                answer++;
            }
        }
        System.out.println(answer);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        assertEquals("3", run("7 5 3 5 7 3 3 1"));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        assertEquals("0", run("1 42"));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        assertEquals("0", run("5 1 2 3 4 5"));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        assertEquals("3", run("4 7 7 7 7"));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        assertEquals("3", run("5 0 1000000000 0 1000000000 0"));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        assertEquals("3", run("6 10 20 30 10 20 10"));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        assertEquals("4", run("8 1 2 3 4 1 2 3 4"));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        assertEquals("2", run("6 999999999 1000000000 0 1000000000 999999999 500000000"));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        assertEquals("5", run("10 5 4 3 2 1 5 4 3 2 1"));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = ("3000 " + "0 1 2 3 4 5 6 7 8 9 ".repeat(300)).trim();
        assertEquals("2990", run(input));
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(out, true);

        System.setIn(in);
        System.setOut(ps);

        try {
            main(new String[0]);
            ps.flush();
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString().trim().replace("\r\n", "\n");
    }
}