package by.bsuir.dsa.csv2026.gr510901.Костюкович;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;

public class Solution {
    public static void main(String[] args) throws IOException {
        StreamTokenizer input = new StreamTokenizer(
                new BufferedReader(new InputStreamReader(System.in)));
        int n = nextInt(input);
        int limit = nextInt(input);
        int[] requests = new int[n];
        for (int i = 0; i < n; i++) {
            requests[i] = nextInt(input);
        }
        System.out.println(minimumCapacity(requests, limit));
    }

    public static int minimumCapacity(int[] requests, int limit) {
        int left = 0;
        int right = requests.length;
        int answer = -1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (countMisses(requests, mid) <= limit) {
                answer = mid;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        return answer;
    }

    public static int countMisses(int[] requests, int capacity) {
        if (capacity == 0) {
            return requests.length;
        }

        LinkedHashMap<Integer, Boolean> cache = new LinkedHashMap<>(16, 0.75f, true);
        int misses = 0;

        for (int id : requests) {
            if (cache.get(id) != null) {
                continue;
            }

            misses++;
            if (cache.size() == capacity) {
                int oldest = cache.keySet().iterator().next();
                cache.remove(oldest);
            }
            cache.put(id, Boolean.TRUE);
        }
        return misses;
    }

    private static int nextInt(StreamTokenizer input) throws IOException {
        input.nextToken();
        return (int) input.nval;
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream stream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(stream);
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return output.toString(StandardCharsets.UTF_8).trim();
    }

    @Test(timeout = 5000)
    public void test01() throws IOException {
        assertEquals("2", run("6 4\n1 2 1 3 1 2\n"));
    }

    @Test(timeout = 5000)
    public void test02() throws IOException {
        assertEquals("-1", run("1 0\n1\n"));
    }

    @Test(timeout = 5000)
    public void test03() throws IOException {
        assertEquals("0", run("4 4\n4 4 7 4\n"));
    }

    @Test(timeout = 5000)
    public void test04() throws IOException {
        assertEquals("1", run("5 1\n1000000000 1000000000 1000000000 1000000000 1000000000\n"));
    }

    @Test(timeout = 5000)
    public void test05() throws IOException {
        assertEquals("-1", run("6 2\n3 2 1 3 2 1\n"));
    }

    @Test(timeout = 5000)
    public void test06() throws IOException {
        assertEquals("2", run("5 3\n1 2 1 3 1\n"));
    }

    @Test(timeout = 5000)
    public void test07() throws IOException {
        assertEquals("4", run("8 4\n1 2 3 4 1 2 3 4\n"));
    }

    @Test(timeout = 5000)
    public void test08() throws IOException {
        assertEquals("2", run("9 7\n1 2 1 3 1 2 4 2 3\n"));
    }

    @Test(timeout = 5000)
    public void test09() throws IOException {
        assertEquals("-1", run("200 199\n1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29 30 31 32 33 34 35 36 37 38 39 40 41 42 43 44 45 46 47 48 49 50 51 52 53 54 55 56 57 58 59 60 61 62 63 64 65 66 67 68 69 70 71 72 73 74 75 76 77 78 79 80 81 82 83 84 85 86 87 88 89 90 91 92 93 94 95 96 97 98 99 100 101 102 103 104 105 106 107 108 109 110 111 112 113 114 115 116 117 118 119 120 121 122 123 124 125 126 127 128 129 130 131 132 133 134 135 136 137 138 139 140 141 142 143 144 145 146 147 148 149 150 151 152 153 154 155 156 157 158 159 160 161 162 163 164 165 166 167 168 169 170 171 172 173 174 175 176 177 178 179 180 181 182 183 184 185 186 187 188 189 190 191 192 193 194 195 196 197 198 199 200\n"));
    }

    @Test(timeout = 5000)
    public void test10() throws IOException {
        assertEquals("50", run("200 150\n1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29 30 31 32 33 34 35 36 37 38 39 40 41 42 43 44 45 46 47 48 49 50 51 52 53 54 55 56 57 58 59 60 61 62 63 64 65 66 67 68 69 70 71 72 73 74 75 76 77 78 79 80 81 82 83 84 85 86 87 88 89 90 91 92 93 94 95 96 97 98 99 100 100 99 98 97 96 95 94 93 92 91 90 89 88 87 86 85 84 83 82 81 80 79 78 77 76 75 74 73 72 71 70 69 68 67 66 65 64 63 62 61 60 59 58 57 56 55 54 53 52 51 50 49 48 47 46 45 44 43 42 41 40 39 38 37 36 35 34 33 32 31 30 29 28 27 26 25 24 23 22 21 20 19 18 17 16 15 14 13 12 11 10 9 8 7 6 5 4 3 2 1\n"));
    }
}
