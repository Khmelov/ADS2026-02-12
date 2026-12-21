package by.bsuir.dsa.csv2026.gr551004.Булавин;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringTokenizer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static final int ABOVE_ALL_SCORES = 1_000_000_001;

    private record Prediction(int score, int label) {}

    private record Threshold(int value, int truePositives, int falsePositives) {}

    public static void main(String[] args) {
        try {
            solve();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void solve() throws IOException {
        FastInput input = new FastInput();
        int n = input.nextInt();
        int budget = input.nextInt();
        List<Prediction> firstLine = new ArrayList<>();
        List<Prediction> secondLine = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            int line = input.nextInt();
            Prediction prediction = new Prediction(input.nextInt(), input.nextInt());
            (line == 1 ? firstLine : secondLine).add(prediction);
        }

        List<Threshold> first = buildProfile(firstLine);
        List<Threshold> second = buildProfile(secondLine);
        int totalFirst = first.get(first.size() - 1).truePositives();
        int totalSecond = second.get(second.size() - 1).truePositives();

        long best = 0;
        int right = second.size() - 1;
        for (Threshold left : first) {
            if (left.falsePositives() > budget) {
                break;
            }
            while (left.falsePositives() + second.get(right).falsePositives() > budget) {
                right--;
            }
            long firstRecall = (long) left.truePositives() * totalSecond;
            long secondRecall = (long) second.get(right).truePositives() * totalFirst;
            best = Math.max(best, Math.min(firstRecall, secondRecall));
        }

        int firstThreshold = highestThreshold(first, totalSecond, best);
        int secondThreshold = highestThreshold(second, totalFirst, best);
        System.out.println(firstThreshold + " " + secondThreshold);
    }

    private static List<Threshold> buildProfile(List<Prediction> predictions) {
        predictions.sort(Comparator.comparingInt(Prediction::score).reversed());
        List<Threshold> profile = new ArrayList<>(predictions.size() + 1);
        profile.add(new Threshold(ABOVE_ALL_SCORES, 0, 0));

        int truePositives = 0;
        int falsePositives = 0;
        for (int i = 0; i < predictions.size(); ) {
            int score = predictions.get(i).score();
            do {
                int label = predictions.get(i).label();
                truePositives += label;
                falsePositives += 1 - label;
                i++;
            } while (i < predictions.size() && predictions.get(i).score() == score);
            profile.add(new Threshold(score, truePositives, falsePositives));
        }
        return profile;
    }

    private static int highestThreshold(List<Threshold> profile, int scale, long target) {
        for (Threshold threshold : profile) {
            if ((long) threshold.truePositives() * scale >= target) {
                return threshold.value();
            }
        }
        throw new IllegalStateException("The optimal recall must be attainable on both lines");
    }

    private static class FastInput {
        private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer tokens = new StringTokenizer("");

        int nextInt() throws IOException {
            while (!tokens.hasMoreTokens()) {
                tokens = new StringTokenizer(reader.readLine());
            }
            return Integer.parseInt(tokens.nextToken());
        }
    }

    @Test(timeout = 5000)
    public void testCase0() {
        String input = """
                8 1
                2 82 0
                1 90 1
                2 95 1
                1 20 1
                2 70 1
                1 85 0
                1 80 1
                2 88 1
                """;
        String expected = "80 88\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase1() {
        String input = """
                2 0
                1 0 1
                2 1000000000 1
                """;
        String expected = "0 1000000000\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() {
        String input = """
                5 1
                1 7 1
                1 7 0
                2 23 1
                1 7 0
                1 3 1
                """;
        String expected = "1000000001 1000000001\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() {
        String input = """
                4 2
                2 9 1
                1 900 1
                1 900 0
                2 9 0
                """;
        String expected = "900 9\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() {
        String input = """
                9 1
                2 99 1
                2 90 0
                1 94 0
                2 70 1
                1 100 1
                2 95 1
                2 80 1
                1 50 1
                2 60 1
                """;
        String expected = "100 80\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() {
        String input = """
                7 7
                1 11 1
                2 8 1
                1 4 0
                2 0 0
                1 9 1
                2 8 1
                1 6 0
                """;
        String expected = "9 8\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() {
        String input = """
                6 1
                1 99 1
                2 100 1
                1 80 0
                2 70 0
                1 20 1
                2 30 1
                """;
        String expected = "99 100\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() {
        String input = """
                8 1
                1 60 0
                2 50 1
                1 50 1
                2 60 1
                1 50 1
                2 55 0
                2 50 0
                1 10 1
                """;
        String expected = "50 60\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() {
        String input = """
                14 3
                2 2 0
                1 12 1
                2 12 1
                1 5 0
                2 8 0
                1 8 0
                2 7 1
                1 7 1
                2 10 1
                2 6 1
                1 4 1
                1 7 1
                2 11 0
                2 6 1
                """;
        String expected = "7 6\n";
        assertEquals(expected, run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() {
        String input = """
                11 2
                1 9 1
                2 9 1
                1 8 0
                1 8 1
                2 8 0
                2 7 1
                1 6 0
                1 5 1
                2 6 1
                2 7 0
                1 0 1
                """;
        String expected = "8 9\n";
        assertEquals(expected, run(input));
    }

    private static String run(String input) {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        InputStream previousIn = System.in;
        PrintStream previousOut = System.out;
        try (PrintStream capturedOut = new PrintStream(result, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capturedOut);
            main(new String[0]);
        } finally {
            System.setIn(previousIn);
            System.setOut(previousOut);
        }
        return result.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
