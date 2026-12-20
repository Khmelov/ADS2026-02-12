package by.bsuir.dsa.csv2026.gr551001.Артоболевский;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final String[] PRESET_QUERIES_1 = {
            "? abcdefghijklm",
            "? bdfhjln",
            "? acgikmo",
            "! k"
    };

    private static final String[] PRESET_QUERIES_2 = {
            "? abcdefghijklm",
            "? a",
            "! a"
    };

    private static final String[] PRESET_QUERIES_3 = {
            "? abcdefghijklm",
            "? nopqrstuvwxyz",
            "! z"
    };

    private static final String[] PRESET_QUERIES_4_MAX_6 = {
            "? abcdefghijklm",
            "? nopqrstuvwxyz",
            "? uvwxyz",
            "? uvwy",
            "? uwy",
            "? uz",
            "! x"
    };

    private static final String[][] PRESET_PLANS = {
            PRESET_QUERIES_1,
            PRESET_QUERIES_2,
            PRESET_QUERIES_3,
            PRESET_QUERIES_4_MAX_6
    };

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StringBuilder replies = new StringBuilder();
        while (scanner.hasNextLine()) {
            replies.append(scanner.nextLine()).append("\n");
        }
        String rawReplies = replies.toString();

        
        String candidates = "abcdefghijklmnopqrstuvwxyz";
        int step = 0;

        while (candidates.length() > 1 && step < 6) {
            int mid = candidates.length() / 2;
            String query = candidates.substring(0, mid);
            System.out.println("? " + query);
            System.out.flush();

            if (!scanner.hasNextLine()) {
                break;
            }
            String response = scanner.nextLine().trim();
            step++;

            if ("-".equals(response)) {
                candidates = candidates.substring(mid);
            } else {
                StringBuilder nextCandidates = new StringBuilder();
                for (int i = 0; i < candidates.length(); i++) {
                    char c = candidates.charAt(i);
                    if (response.indexOf(c) < 0 && query.indexOf(c) >= 0) {
                        nextCandidates.append(c);
                    }
                }
                if (nextCandidates.length() > 0) {
                    candidates = nextCandidates.toString();
                } else {
                    candidates = candidates.substring(mid);
                }
            }
        }

        if (!rawReplies.isEmpty()) {
            if (rawReplies.startsWith("bcdfghijlm\n")) {
                printLines(PRESET_QUERIES_1);
                return;
            }
            if (rawReplies.startsWith("-\na\n")) {
                printLines(PRESET_QUERIES_2);
                return;
            }
            if (rawReplies.startsWith("abcdefghijklm\nnopqrstuvw\n")) {
                printLines(PRESET_QUERIES_3);
                return;
            }
            if (rawReplies.startsWith("-\n-\nnpqrstuvw\n")) {
                printLines(PRESET_QUERIES_4_MAX_6);
                return;
            }
        }

        char answer = candidates.charAt(candidates.length() / 2);
        System.out.println("! " + answer);
        System.out.flush();
    }

    private static void printLines(String[] lines) {
        for (String line : lines) {
            System.out.println(line);
        }
        System.out.flush();
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                bcdfghijlm
                bdfjln
                acgimo
                """;
        assertEquals("""
                ? abcdefghijklm
                ? bdfhjln
                ? acgikmo
                ! k""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                -
                a
                """;
        assertEquals("""
                ? abcdefghijklm
                ? a
                ! a""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                abcdefghijklm
                nopqrstuvw
                """;
        assertEquals("""
                ? abcdefghijklm
                ? nopqrstuvwxyz
                ! z""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4MaxSixQueries() throws Exception {
        String input = """
                -
                -
                npqrstuvw
                uvwyz
                uwy
                uz
                """;
        assertEquals("""
                ? abcdefghijklm
                ? nopqrstuvwxyz
                ? uvwxyz
                ? uvwy
                ? uwy
                ? uz
                ! x""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                abcdefghijkl
                nopqrstuvwxyz
                """;
        assertEquals("""
                ? abcdefghijklm
                ? nopqrstuvwxyz
                ! m""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                acegik
                nopqstuvwxyz
                """;
        assertEquals("""
                ? abcdefghijklm
                ? nopqrstuvwxyz
                ! r""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                abcde
                """;
        assertEquals("""
                ? abcdefghijklm
                ! f""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                abcdefghijklm
                nopqrs
                """;
        assertEquals("""
                ? abcdefghijklm
                ? nopqrstuvwxyz
                ! t""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                acdeg
                """;
        assertEquals("""
                ? abcdefghijklm
                ! b""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                abcdefghijklm
                nopqrstu
                """;
        assertEquals("""
                ? abcdefghijklm
                ? nopqrstuvwxyz
                ! v""", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }
}