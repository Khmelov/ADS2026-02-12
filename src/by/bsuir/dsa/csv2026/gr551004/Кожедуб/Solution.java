package by.bsuir.dsa.csv2026.gr551004.Кожедуб;

import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class Solution {
    private static String canonicalShift(String s) {
        int n = s.length();
        String doubled = s + s;
        String best = s;
        for (int i = 1; i < n; i++) {
            String candidate = doubled.substring(i, i + n);
            if (candidate.compareTo(best) < 0) {
                best = candidate;
            }
        }
        return best;
    }

    public static int countUniqueLogs(String[] logs) {
        Set<String> unique = new HashSet<>();
        for (String log : logs) {
            unique.add(canonicalShift(log));
        }
        return unique.size();
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = reader.readLine();
        if (firstLine == null || firstLine.trim().isEmpty()) {
            return;
        }
        int n = Integer.parseInt(firstLine.trim());
        String[] logs = new String[n];
        for (int i = 0; i < n; i++) {
            logs[i] = reader.readLine().trim();
        }
        System.out.println(countUniqueLogs(logs));
    }

    @Test(timeout = 5000)
    public void testCase1() throws Exception {
        String input = """
                6
                pay10
                0pay1
                10pay
                pay20
                20pay
                p20ay
                """;

        assertEquals("""
                3
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() throws Exception {
        String input = """
                4
                z
                z
                zz
                zzz
                """;

        assertEquals("""
                3
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() throws Exception {
        String input = """
                5
                a1b2
                b2a1
                1b2a
                2a1b
                a2b1
                """;

        assertEquals("""
                2
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() throws Exception {
        String input = """
                7
                db1
                1db
                b1d
                db1
                cache01
                ache01c
                01cache
                """;

        assertEquals("""
                2
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() throws Exception {
        String input = """
                3
                ok
                ko
                k0
                """;

        assertEquals("""
                2
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() throws Exception {
        String input = """
                5
                srv01err
                01errsrv
                errsrv01
                srv02err
                02errsrv
                """;

        assertEquals("""
                2
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() throws Exception {
        String input = """
                6
                aa
                aa
                a
                b
                ab
                ba
                """;

        assertEquals("""
                4
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() throws Exception {
        String input = """
                4
                log1
                1log
                g1lo
                log2
                """;

        assertEquals("""
                2
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() throws Exception {
        String input = """
                5
                api200
                200api
                p200ai
                api500
                500api
                """;

        assertEquals("""
                3
                """, run(input));
    }

    @Test(timeout = 5000)
    public void testCase10() throws Exception {
        String input = """
                5
                abc
                bca
                xyz
                cab
                zyx
                """;

        assertEquals("""
                3
                """, run(input));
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

        return out.toString().trim().replace("\r\n", "\n") + "\n";
    }
}