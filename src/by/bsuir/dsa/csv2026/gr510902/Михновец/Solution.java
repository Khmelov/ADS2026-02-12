package by.bsuir.dsa.csv2026.gr510902.Михновец;

import java.io.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.StringTokenizer;
import org.junit.Test;
import org.junit.runner.JUnitCore;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static class Frame {
        final long time;
        final int camera;

        Frame(long time, int camera) {
            this.time = time;
            this.camera = camera;
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 1 && "--test".equals(args[0])) {
            JUnitCore.main(Solution.class.getName());
            return;
        }

        if (args.length == 2 && "--input".equals(args[0])) {
            System.out.print(testInput(Integer.parseInt(args[1])));
            return;
        }

        BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in)
        );

        System.out.println(solve(in));
    }

    static String solve(BufferedReader in) throws IOException {
        StringTokenizer header = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(header.nextToken());
        int k = Integer.parseInt(header.nextToken());

        Frame[] frames = new Frame[n];

        for (int i = 0; i < n; i++) {
            StringTokenizer row = new StringTokenizer(in.readLine());
            long time = Long.parseLong(row.nextToken());
            int camera = Integer.parseInt(row.nextToken());
            frames[i] = new Frame(time, camera);
        }

        // Сортировка кадров по времени съёмки.
        Arrays.sort(frames, Comparator.comparingLong(f -> f.time));

        int[] count = new int[k + 1];
        int covered = 0;
        int left = 0;

        long bestLeft = -1;
        long bestRight = -1;
        long bestWidth = Long.MAX_VALUE;

        // Поиск минимального интервала методом скользящего окна.
        for (int right = 0; right < n; right++) {
            int added = frames[right].camera;

            if (++count[added] == 1) {
                covered++;
            }

            while (covered == k) {
                long start = frames[left].time;
                long end = frames[right].time;
                long width = end - start;

                // При равной длине сохраняем более ранний интервал.
                if (width < bestWidth) {
                    bestWidth = width;
                    bestLeft = start;
                    bestRight = end;
                }

                int removed = frames[left].camera;

                if (--count[removed] == 0) {
                    covered--;
                }

                left++;
            }
        }

        return bestLeft == -1 ? "-1" : bestLeft + " " + bestRight;
    }

    private static String testInput(int number) {
        switch (number) {
            case 1:
                return "7 3\n20 2\n10 1\n18 1\n21 3\n12 2\n17 3\n30 1\n";

            case 2:
                return "0 2\n";

            case 3:
                return "2 2\n0 2\n0 1\n";

            case 4:
                return "5 4\n10 1\n10 2\n10 1\n18 4\n25 2\n";

            case 5:
                return "6 3\n3 1\n2 1\n4 2\n4 2\n1 1\n6 3\n";

            case 6:
                return "5 3\n50 1\n8 2\n50 2\n7 1\n50 3\n";

            case 7:
                return "6 3\n102 3\n100 1\n101 2\n10 2\n11 1\n12 3\n";

            case 8:
                return "4 3\n10000000000000 2\n0 1\n9999999999993 1\n9999999999999 3\n";

            case 9:
                return "2 2\n10000000000000 1\n0 2\n";

            case 10:
                StringBuilder input = new StringBuilder(
                        "120 120\n199999 120\n"
                );

                for (int t = 199998; t >= 199880; t--) {
                    input.append(t)
                            .append(' ')
                            .append(1 + t % 119)
                            .append('\n');
                }

                return input.toString();

            default:
                throw new IllegalArgumentException("Invalid test number");
        }
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PrintStream captured = new PrintStream(out, true, "UTF-8")) {
            try {
                System.setIn(
                        new ByteArrayInputStream(input.getBytes("UTF-8"))
                );
                System.setOut(captured);

                main(new String[0]);
            } finally {
                System.setIn(oldIn);
                System.setOut(oldOut);
            }
        }

        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        assertEquals("17 20", run(testInput(1)));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        assertEquals("-1", run(testInput(2)));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        assertEquals("0 0", run(testInput(3)));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        assertEquals("-1", run(testInput(4)));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        assertEquals("3 6", run(testInput(5)));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        assertEquals("50 50", run(testInput(6)));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        assertEquals("10 12", run(testInput(7)));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        assertEquals(
                "9999999999993 10000000000000",
                run(testInput(8))
        );
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        assertEquals("0 10000000000000", run(testInput(9)));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        assertEquals("199880 199999", run(testInput(10)));
    }
}