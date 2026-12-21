package by.bsuir.dsa.csv2026.gr551001.Чалей;

import org.junit.Assert;
import org.junit.Assume;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Универсальный тест для задач с файлами {@code inN.txt}/{@code outN.txt} (N = 0..9).
 *
 * <p>Для каждого существующего {@code inN.txt} содержимое подставляется в {@code System.in},
 * вызывается {@code Solution#main(String[])}, а напечатанное сравнивается с {@code outN.txt}.
 * Файлы ищутся рядом с тестом (в каталоге пакета), поэтому тест работает и в IDE, и из корня
 * проекта: путь к пакету вычисляется из самого класса.
 */
public class Solution_gr551001_Чалей_Test {

    @Test(timeout = 5000)
    public void case0() throws Exception {
        check(0);
    }

    @Test(timeout = 5000)
    public void case1() throws Exception {
        check(1);
    }

    @Test(timeout = 5000)
    public void case2() throws Exception {
        check(2);
    }

    @Test(timeout = 5000)
    public void case3() throws Exception {
        check(3);
    }

    @Test(timeout = 5000)
    public void case4() throws Exception {
        check(4);
    }

    @Test(timeout = 5000)
    public void case5() throws Exception {
        check(5);
    }

    @Test(timeout = 5000)
    public void case6() throws Exception {
        check(6);
    }

    @Test(timeout = 5000)
    public void case7() throws Exception {
        check(7);
    }

    @Test(timeout = 5000)
    public void case8() throws Exception {
        check(8);
    }

    @Test(timeout = 5000)
    public void case9() throws Exception {
        check(9);
    }

    private void check(int index) throws Exception {
        Path input = findFile("in" + index + ".txt");
        Path expected = findFile("out" + index + ".txt");
        Assume.assumeTrue("Нет файла in" + index + ".txt — пример пропущен", input != null);
        Assert.assertNotNull("Нет файла out" + index + ".txt", expected);

        String actual = run(input);
        Assert.assertEquals("Вывод не совпал с out" + index + ".txt",
                normalize(read(expected)), actual);
    }

    private String run(Path input) throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(Files.readAllBytes(input)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            String packageName = this.getClass().getPackage().getName();
            String solution = packageName + ".Solution";
            Class<?> aClass = Class.forName(solution);
            Method main = aClass.getMethod("main", String[].class);
            main.invoke(null, (Object) new String[]{});
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return normalize(buffer.toString(StandardCharsets.UTF_8));
    }

    private String read(Path file) throws Exception {
        return Files.readString(file);
    }

    private Path findFile(String fileName) {
        String packagePath = this.getClass().getPackage().getName().replace('.', '/');
        Path[] candidates = {
                Paths.get("src", packagePath, fileName),
                Paths.get("src", "main", "java", packagePath, fileName),
                Paths.get(packagePath, fileName),
                Paths.get(fileName)
        };
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        URL resource = this.getClass().getResource(fileName);
        if (resource != null && "file".equals(resource.getProtocol())) {
            try {
                Path path = Paths.get(resource.toURI());
                if (Files.isRegularFile(path)) {
                    return path;
                }
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    private String normalize(String text) {
        StringBuilder result = new StringBuilder();
        int start = 0;
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == '\n' || text.charAt(i) == '\r') {
                result.append(trimRight(text.substring(start, i))).append('\n');
                if (i + 1 < text.length()
                        && text.charAt(i) == '\r' && text.charAt(i + 1) == '\n') {
                    i++;
                }
                start = i + 1;
            }
        }
        return trimRight(result.toString());
    }

    private String trimRight(String value) {
        int end = value.length();
        while (end > 0 && Character.isWhitespace(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(0, end);
    }
}

class Solution {

    static class Node {
        long baseTime;
        long stepGain;
        long maxSteps;
        long penaltyWeight;
    }

    static long maxStepsForPenalty(Node node, long penaltyCap) {
        if (node.maxSteps == 0 || node.penaltyWeight == 0 || penaltyCap <= 0) {
            return 0;
        }
        long low = 0;
        long high = node.maxSteps;
        long best = 0;
        while (low <= high) {
            long mid = low + (high - low) / 2;
            boolean ok;
            if (mid == 0) {
                ok = true;
            } else {
                long sq = mid * mid;
                ok = node.penaltyWeight <= penaltyCap / sq;
            }
            if (ok) {
                best = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return best;
    }

    static long nodeTimeAtSteps(Node node, long steps) {
        long reduction = steps * node.stepGain;
        long res = node.baseTime - reduction;
        return Math.max(1L, res);
    }

    static boolean canMeetBudget(int n, Node[] nodes,
                                 List<List<Integer>> adj, int[] inDegree,
                                 long budget, long penaltyLimit) {
        long[] nodeTime = new long[n];
        for (int i = 0; i < n; i++) {
            long steps = maxStepsForPenalty(nodes[i], penaltyLimit);
            nodeTime[i] = nodeTimeAtSteps(nodes[i], steps);
        }

        int[] deg = inDegree.clone();
        long[] dp = new long[n];
        ArrayDeque<Integer> q = new ArrayDeque<>();

        for (int i = 0; i < n; i++) {
            dp[i] = nodeTime[i];
            if (deg[i] == 0) {
                q.add(i);
            }
        }

        long criticalPath = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            if (dp[u] > criticalPath) {
                criticalPath = dp[u];
            }
            for (int v : adj.get(u)) {
                if (dp[u] + nodeTime[v] > dp[v]) {
                    dp[v] = dp[u] + nodeTime[v];
                }
                if (--deg[v] == 0) {
                    q.add(v);
                }
            }
        }

        return criticalPath <= budget;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) {
            return;
        }

        int n = sc.nextInt();
        int m = sc.nextInt();
        long budget = sc.nextLong();

        Node[] nodes = new Node[n];
        long maxPossiblePenalty = 0;
        for (int i = 0; i < n; i++) {
            Node nd = new Node();
            nd.baseTime = sc.nextLong();
            nd.stepGain = sc.nextLong();
            nd.maxSteps = sc.nextLong();
            nd.penaltyWeight = sc.nextLong();
            nodes[i] = nd;

            long k = nd.maxSteps;
            long s = nd.penaltyWeight;
            if (k > 0 && s > 0) {
                long p = s * k * k;
                if (p > maxPossiblePenalty) {
                    maxPossiblePenalty = p;
                }
            }
        }

        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        int[] inDegree = new int[n];

        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            adj.get(u).add(v);
            inDegree[v]++;
        }

        long low = 0;
        long high = maxPossiblePenalty;
        long ans = high;

        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (canMeetBudget(n, nodes, adj, inDegree, budget, mid)) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        System.out.println(ans);
    }
}