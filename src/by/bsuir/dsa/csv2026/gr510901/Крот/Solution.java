package by.bsuir.dsa.csv2026.gr510901.Крот;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(reader.readLine());

        int n = Integer.parseInt(st.nextToken());
        long capacity = Long.parseLong(st.nextToken());

        LinkedHashMap<Integer, Integer> cache =
                new LinkedHashMap<>(16, 0.75f, true);

        long used = 0, traffic = 0;
        int misses = 0, evictions = 0;

        for (int i = 0; i < n; i++) {
            st = new StringTokenizer(reader.readLine());
            int id = Integer.parseInt(st.nextToken());
            int size = Integer.parseInt(st.nextToken());

            if (cache.get(id) != null) continue;

            misses++;
            traffic += size;

            if (size > capacity) continue;

            while (used + size > capacity) {
                Iterator<Map.Entry<Integer, Integer>> iterator =
                        cache.entrySet().iterator();

                used -= iterator.next().getValue();
                iterator.remove();
                evictions++;
            }

            cache.put(id, size);
            used += size;
        }

        System.out.println(misses + " " + traffic + " " + evictions);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                7 100
                1 40
                2 30
                1 40
                3 50
                2 30
                4 120
                1 40
                """;

        assertEquals("6 310 3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                0 0
                """;

        assertEquals("0 0 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                3 0
                1 10
                1 10
                2 20
                """;

        assertEquals("3 40 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                1 1
                1 1
                """;

        assertEquals("1 1 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                5 50
                1 50
                1 50
                1 50
                1 50
                1 50
                """;

        assertEquals("1 50 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                4 50
                1 20
                2 60
                1 20
                2 60
                """;

        assertEquals("3 140 0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                4 100
                1 20
                2 30
                3 40
                4 90
                """;

        assertEquals("4 180 3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                6 60
                1 30
                2 30
                1 30
                3 30
                1 30
                2 30
                """;

        assertEquals("4 120 2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                5 3000000000
                1 1000000000
                2 1000000000
                3 1000000000
                4 1000000000
                1 1000000000
                """;

        assertEquals("5 5000000000 2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                20 3000000000
                1 1000000000
                2 1000000000
                3 1000000000
                4 1000000000
                5 1000000000
                6 1000000000
                7 1000000000
                8 1000000000
                9 1000000000
                10 1000000000
                11 1000000000
                12 1000000000
                13 1000000000
                14 1000000000
                15 1000000000
                16 1000000000
                17 1000000000
                18 1000000000
                19 1000000000
                20 1000000000
                """;

        assertEquals("20 20000000000 17", run(input));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in =
                new ByteArrayInputStream(input.getBytes());

        ByteArrayOutputStream out =
                new ByteArrayOutputStream();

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

        return out.toString().trim().replace("\r\n", "\n");
    }
}