package by.bsuir.dsa.csv2026.gr551004.Пичкин;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    static final long P = 31;
    static final long M = 1_000_000_007;

    static long calculateHash(String s) {
        long hash = 0;
        long power = 1;

        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i);
            hash = (hash + c * power) % M;
            power = (power * P) % M;
        }

        return hash;
    }

    static String solve(String input) {
        Scanner scanner = new Scanner(input);

        int n = scanner.nextInt();

        Map<Long, Set<String>> groups = new HashMap<>();
        LinkedHashSet<String> duplicates = new LinkedHashSet<>();

        for (int i = 0; i < n; i++) {
            String s = scanner.next();
            long hash = calculateHash(s);

            Set<String> group = groups.computeIfAbsent(
                    hash, key -> new HashSet<>()
            );

            if (!group.add(s)) {
                duplicates.add(s);
            }
        }

        scanner.close();

        if (duplicates.isEmpty()) {
            return "-1";
        }

        StringBuilder result = new StringBuilder();

        for (String s : duplicates) {
            if (result.length() > 0) {
                result.append('\n');
            }

            result.append(s);
        }

        return result.toString();
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in)
        );

        StringBuilder input = new StringBuilder();
        String line;

        while ((line = in.readLine()) != null) {
            input.append(line).append('\n');
        }

        System.out.print(solve(input.toString()));
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            System.setIn(
                    new ByteArrayInputStream(input.getBytes("UTF-8"))
            );

            System.setOut(
                    new PrintStream(out, true, "UTF-8")
            );

            main(new String[0]);

        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString("UTF-8").trim()
                .replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test1() throws IOException {
        assertEquals(
                "apple\nbanana",
                run("8\n" +
                    "apple\n" +
                    "banana\n" +
                    "orange\n" +
                    "apple\n" +
                    "grape\n" +
                    "banana\n" +
                    "apple\n" +
                    "banana")
        );
    }

    @Test(timeout = 5000)
    public void test2() throws IOException {
        assertEquals(
                "-1",
                run("5\n" +
                    "cat\n" +
                    "dog\n" +
                    "bird\n" +
                    "fish\n" +
                    "horse")
        );
    }

    @Test(timeout = 5000)
    public void test3() throws IOException {
        assertEquals(
                "hello\nworld\ntest",
                run("10\n" +
                    "hello\n" +
                    "world\n" +
                    "hello\n" +
                    "test\n" +
                    "world\n" +
                    "hello\n" +
                    "test\n" +
                    "hello\n" +
                    "world\n" +
                    "test")
        );
    }

    @Test(timeout = 5000)
    public void test4() throws IOException {
        assertEquals(
                "apple\nbanana",
                run("5\n" +
                    "apple\n" +
                    "apple\n" +
                    "banana\n" +
                    "banana\n" +
                    "orange")
        );
    }

    @Test(timeout = 5000)
    public void test5() throws IOException {
        assertEquals(
                "computer",
                run("6\n" +
                    "computer\n" +
                    "keyboard\n" +
                    "computer\n" +
                    "mouse\n" +
                    "computer\n" +
                    "monitor")
        );
    }

    @Test(timeout = 5000)
    public void test6() throws IOException {
        assertEquals(
                "green\nblue",
                run("6\n" +
                    "red\n" +
                    "green\n" +
                    "blue\n" +
                    "yellow\n" +
                    "green\n" +
                    "blue")
        );
    }

    @Test(timeout = 5000)
    public void test7() throws IOException {
        assertEquals(
                "hello",
                run("4\n" +
                    "hello\n" +
                    "hello\n" +
                    "hello\n" +
                    "hello")
        );
    }

    @Test(timeout = 5000)
    public void test8() throws IOException {
        assertEquals(
                "a\nab",
                run("7\n" +
                    "a\n" +
                    "ab\n" +
                    "abc\n" +
                    "a\n" +
                    "abcd\n" +
                    "ab\n" +
                    "abcde")
        );
    }

    @Test(timeout = 5000)
    public void test9() throws IOException {
        assertEquals(
                "-1",
                run("8\n" +
                    "sun\n" +
                    "moon\n" +
                    "star\n" +
                    "planet\n" +
                    "comet\n" +
                    "galaxy\n" +
                    "space\n" +
                    "earth")
        );
    }

    @Test(timeout = 5000)
    public void test10() throws IOException {
        assertEquals(
                "python\njava\nc++",
                run("10\n" +
                    "python\n" +
                    "java\n" +
                    "c++\n" +
                    "javascript\n" +
                    "python\n" +
                    "ruby\n" +
                    "java\n" +
                    "swift\n" +
                    "c++\n" +
                    "go")
        );
    }
}
