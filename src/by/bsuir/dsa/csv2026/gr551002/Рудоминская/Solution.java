package by.bsuir.dsa.csv2026.gr551002.Рудоминская;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.StringTokenizer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(System.out);

        String line = br.readLine();
        if (line == null) {
            return;
        }
        StringTokenizer st = new StringTokenizer(line);
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());

        String[] names = new String[n];
        long[] duration = new long[n];
        Map<String, Integer> nameToId = new HashMap<>(n * 2);

        for (int i = 0; i < n; i++) {
            while (!st.hasMoreTokens()) {
                st = new StringTokenizer(br.readLine());
            }
            String name = st.nextToken();
            long time = Long.parseLong(st.nextToken());
            names[i] = name;
            duration[i] = time;
            nameToId.put(name, i);
        }

        List<List<Integer>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        int[] inDegree = new int[n];

        for (int i = 0; i < m; i++) {
            while (!st.hasMoreTokens()) {
                st = new StringTokenizer(br.readLine());
            }
            String uName = st.nextToken();
            st.nextToken(); // "->"
            String vName = st.nextToken();

            int u = nameToId.get(uName);
            int v = nameToId.get(vName);
            adj.get(u).add(v);
            inDegree[v]++;
        }

        PriorityQueue<Integer> readyQueue = new PriorityQueue<>(
                (a, b) -> names[a].compareTo(names[b])
        );
        long[] finishTime = new long[n];

        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                readyQueue.add(i);
                finishTime[i] = duration[i];
            }
        }

        List<String> startupOrder = new ArrayList<>(n);
        long maxTotalTime = 0;

        while (!readyQueue.isEmpty()) {
            int u = readyQueue.poll();
            startupOrder.add(names[u]);
            if (finishTime[u] > maxTotalTime) {
                maxTotalTime = finishTime[u];
            }

            for (int v : adj.get(u)) {
                if (finishTime[u] + duration[v] > finishTime[v]) {
                    finishTime[v] = finishTime[u] + duration[v];
                }
                inDegree[v]--;
                if (inDegree[v] == 0) {
                    readyQueue.add(v);
                }
            }
        }

        if (startupOrder.size() < n) {
            out.println("CYCLE_DETECTED");
        } else {
            out.println(maxTotalTime);
            for (int i = 0; i < n; i++) {
                if (i > 0) {
                    out.print(' ');
                }
                out.print(startupOrder.get(i));
            }
            out.println();
        }

        out.flush();
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input =
                "5 5\n" +
                "api-gateway 150\n" +
                "auth-service 200\n" +
                "billing-service 300\n" +
                "postgres-db 500\n" +
                "redis-cache 100\n" +
                "postgres-db -> auth-service\n" +
                "postgres-db -> billing-service\n" +
                "redis-cache -> auth-service\n" +
                "auth-service -> api-gateway\n" +
                "billing-service -> api-gateway\n";

        assertEquals(
                "950\npostgres-db redis-cache auth-service billing-service api-gateway",
                run(input)
        );
    }

    @Test(timeout = 5000)
    public void testExample2Cycle() throws Exception {
        String input =
                "3 3\n" +
                "service-a 100\n" +
                "service-b 200\n" +
                "service-c 150\n" +
                "service-a -> service-b\n" +
                "service-b -> service-c\n" +
                "service-c -> service-a\n";

        assertEquals("CYCLE_DETECTED", run(input));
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
