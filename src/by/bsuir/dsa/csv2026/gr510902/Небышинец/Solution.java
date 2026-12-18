package by.bsuir.dsa.csv2026.gr510902.Небышинец;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        System.out.println(solve(input));
    }

    static int solve(BufferedReader input) throws IOException {
        StringTokenizer header = new StringTokenizer(input.readLine());
        int n = Integer.parseInt(header.nextToken());
        int m = Integer.parseInt(header.nextToken());

        // Номера фотографий начинаются с 1.
        boolean[] isTraining = new boolean[n + 1];
        StringTokenizer labels = new StringTokenizer(input.readLine());
        for (int i = 1; i <= n; i++) {
            isTraining[i] = labels.nextToken().equals("0");
        }

        List<List<Integer>> graph = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            graph.add(new ArrayList<>());
        }
        for (int i = 0; i < m; i++) {
            StringTokenizer pair = new StringTokenizer(input.readLine());
            int u = Integer.parseInt(pair.nextToken());
            int v = Integer.parseInt(pair.nextToken());
            graph.get(u).add(v);
            graph.get(v).add(u);
        }
        return countLeakedPhotos(graph, isTraining);
    }

    private static int countLeakedPhotos(List<List<Integer>> graph, boolean[] isTraining) {
        boolean[] visited = new boolean[graph.size()];
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        int answer = 0;

        for (int start = 1; start < graph.size(); start++) {
            if (visited[start]) {
                continue;
            }

            // Обходим одну компоненту связности без рекурсии.
            boolean hasTraining = false;
            int testCount = 0;
            visited[start] = true;
            stack.push(start);

            while (!stack.isEmpty()) {
                int photo = stack.pop();
                if (isTraining[photo]) {
                    hasTraining = true;
                } else {
                    testCount++;
                }

                for (int neighbor : graph.get(photo)) {
                    if (!visited[neighbor]) {
                        // Отмечаем сразу, чтобы не положить снимок в стек дважды.
                        visited[neighbor] = true;
                        stack.push(neighbor);
                    }
                }
            }

            // Обучающий снимок мог встретиться последним в группе.
            if (hasTraining) {
                answer += testCount;
            }
        }
        return answer;
    }

    // Каждая проверка запускает main со своим вводом и сравнивает текст ответа.
    @Test(timeout = 5000)
    public void test01IndirectCopy() throws IOException {
        String input = """
                4 2
                0 1 1 1
                1 2
                2 3
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test02SeparateSplits() throws IOException {
        String input = """
                5 3
                0 0 1 1 1
                1 2
                3 4
                4 5
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test03SinglePhoto() throws IOException {
        String input = """
                1 0
                1
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test04ReverseOrder() throws IOException {
        String input = """
                2 1
                1 0
                2 1
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test05RepeatedPairs() throws IOException {
        String input = """
                3 4
                0 1 1
                1 2
                2 1
                1 2
                2 1
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test06OnlyTraining() throws IOException {
        String input = """
                4 3
                0 0 0 0
                1 2
                2 3
                3 4
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test07Cycle() throws IOException {
        String input = """
                6 6
                0 1 0 1 1 1
                1 2
                2 3
                3 4
                4 1
                4 5
                5 1
                """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void test08SeveralGroups() throws IOException {
        String input = """
                10 6
                1 0 1 0 1 1 1 1 0 1
                1 2
                3 2
                4 5
                6 5
                6 7
                8 10
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void test09Star() throws IOException {
        String input = """
                8 7
                1 1 1 1 1 1 1 0
                1 8
                1 2
                1 3
                1 4
                1 5
                1 6
                1 7
                """;
        assertEquals("7", run(input));
    }

    @Test(timeout = 5000)
    public void test10Chain() throws IOException {
        String input = """
                8 8
                1 1 1 1 1 1 1 0
                1 2
                2 3
                3 4
                4 5
                5 6
                6 7
                7 8
                2 1
                """;
        assertEquals("7", run(input));
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            main(new String[0]);
        } finally {
            // Восстанавливаем консоль даже при ошибке в main.
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return output.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }
}