package by.bsuir.dsa.csv2026.gr551004.Шаркевич;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer tokenizer = new StringTokenizer(reader.readLine());

        int n = Integer.parseInt(tokenizer.nextToken());
        int k = Integer.parseInt(tokenizer.nextToken());
        long t = Long.parseLong(tokenizer.nextToken());

        Map<Integer, ArrayDeque<Long>> requests = new HashMap<>();
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < n; i++) {
            tokenizer = new StringTokenizer(reader.readLine());

            int id = Integer.parseInt(tokenizer.nextToken());
            long time = Long.parseLong(tokenizer.nextToken());

            ArrayDeque<Long> queue = requests.computeIfAbsent(id, key -> new ArrayDeque<>());

            while (!queue.isEmpty() && queue.peekFirst() <= time - t) {
                queue.removeFirst();
            }
            if (queue.size() < k) {
                result.append("ACCEPT\n");
                queue.addLast(time);
            } else {
                result.append("REJECT\n");
            }
        }
        System.out.print(result);
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        System.setIn(in);
        System.setOut(new PrintStream(out));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return new String(out.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
    }

    private void check(String input, String expected) throws Exception {
        assertEquals(expected.trim().replace("\r\n", "\n"), run(input));
    }

    @Test(timeout = 5000)
    public void test01_basic() throws Exception {
        check(
                """
                8 2 10
                1 0
                1 1
                1 2
                2 2
                1 10
                1 11
                1 12
                2 12
                """,
                """
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT"""
        );
    }

    @Test(timeout = 5000)
    public void test02_minimum() throws Exception {
        check(
                """
                1 1 1
                1 0
                """,
                """
                ACCEPT"""
        );
    }

    @Test(timeout = 5000)
    public void test03_limit_one_duplicates() throws Exception {
        check(
                """
                6 1 5
                7 10
                7 10
                7 11
                7 15
                7 15
                7 16
                """,
                """
                ACCEPT
                REJECT
                REJECT
                ACCEPT
                REJECT
                REJECT"""
        );
    }

    @Test(timeout = 5000)
    public void test04_exact_window_boundary() throws Exception {
        check(
                """
                7 3 10
                1 0
                1 1
                1 2
                1 10
                1 11
                1 12
                1 13
                """,
                """
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                REJECT"""
        );
    }

    @Test(timeout = 5000)
    public void test05_rejected_not_counted() throws Exception {
        check(
                """
                8 2 100
                5 0
                5 1
                5 2
                5 3
                5 4
                5 99
                5 100
                5 101
                """,
                """
                ACCEPT
                ACCEPT
                REJECT
                REJECT
                REJECT
                REJECT
                ACCEPT
                ACCEPT"""
        );
    }

    @Test(timeout = 5000)
    public void test06_client_isolation() throws Exception {
        check(
                """
                9 2 20
                1 0
                2 0
                3 0
                1 1
                2 1
                3 1
                1 2
                2 2
                3 2
                """,
                """
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                REJECT
                REJECT
                REJECT"""
        );
    }

    @Test(timeout = 5000)
    public void test07_many_equal_timestamps() throws Exception {
        check(
                """
                10 3 1
                1 5
                1 5
                1 5
                1 5
                2 5
                2 5
                2 5
                2 5
                1 6
                2 6
                """,
                """
                ACCEPT
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT
                ACCEPT"""
        );
    }

    @Test(timeout = 5000)
    public void test08_large_numbers() throws Exception {
        check(
                """
                8 2 1000000000000000000
                1000000000 0
                1000000000 1
                1000000000 2
                999999999 999999999999999998
                999999999 999999999999999999
                1000000000 1000000000000000000
                999999999 1000000000000000000
                1000000000 1000000000000000000
                """,
                """
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT
                ACCEPT
                ACCEPT
                REJECT
                REJECT"""
        );
    }

    @Test(timeout = 5000)
    public void test09_large_K() throws Exception {
        check(
                """
                6 1000000000 1
                1 0
                1 0
                1 0
                2 0
                2 1
                1 1
                """,
                """
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT
                ACCEPT"""
        );
    }

    @Test(timeout = 5000)
    public void test10_max_T() throws Exception {
        check(
                """
                8 2 1000000000000000000
                1 0
                1 1
                1 2
                2 2
                2 3
                1 100
                1 1000000000000000000
                2 1000000000000000000
                """,
                """
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT
                ACCEPT
                REJECT
                ACCEPT
                REJECT"""
        );
    }
}