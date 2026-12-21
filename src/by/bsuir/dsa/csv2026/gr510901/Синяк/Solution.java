package by.bsuir.dsa.csv2026.gr510901.Синяк;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedOutputStream;
import java.util.PriorityQueue;

public class Solution {

    static class FastScanner {
        private final DataInputStream din;
        private final byte[] buffer = new byte[1 << 16];
        private int bufferPointer = 0;
        private int bytesRead = 0;

        public FastScanner() {
            din = new DataInputStream(System.in);
        }

        public FastScanner(String fileName) throws IOException {
            din = new DataInputStream(new FileInputStream(fileName));
        }

        public int nextInt() throws IOException {
            int ret = 0;
            byte c = read();
            while (c <= ' ') {
                c = read();
            }
            boolean neg = (c == '-');
            if (neg) {
                c = read();
            }
            do {
                ret = ret * 10 + c - '0';
            } while ((c = read()) >= '0' && c <= '9');
            if (neg) {
                return -ret;
            }
            return ret;
        }

        private void fillBuffer() throws IOException {
            bytesRead = din.read(buffer, bufferPointer = 0, buffer.length);
            if (bytesRead == -1) {
                buffer[0] = -1;
            }
        }

        private byte read() throws IOException {
            if (bufferPointer == bytesRead) {
                fillBuffer();
            }
            return buffer[bufferPointer++];
        }

        public void close() throws IOException {
            din.close();
        }
    }

    static int[] head;
    static int[] to;
    static int[] next;
    static int edgeCount = 0;

    static void addEdge(int u, int v) {
        to[edgeCount] = v;
        next[edgeCount] = head[u];
        head[u] = edgeCount++;
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner();
        int n, m;
        try {
            n = scanner.nextInt();
            m = scanner.nextInt();
        } catch (Exception e) {
            return;
        }

        head = new int[n + 1];
        java.util.Arrays.fill(head, -1);
        to = new int[m + 1];
        next = new int[m + 1];
        edgeCount = 0;

        int[] originalU = new int[m];
        int[] originalV = new int[m];
        for (int i = 0; i < m; i++) {
            originalU[i] = scanner.nextInt();
            originalV[i] = scanner.nextInt();
            addEdge(originalU[i], originalV[i]);
        }

        boolean[] reachable = new boolean[n + 1];
        int[] stack = new int[n + 1];
        int stackSize = 0;

        stack[stackSize++] = 1;
        reachable[1] = true;

        int[] currEdgePointer = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            currEdgePointer[i] = head[i];
        }

        int reachableCount = 1;

        while (stackSize > 0) {
            int u = stack[stackSize - 1];
            int edge = currEdgePointer[u];
            if (edge != -1) {
                currEdgePointer[u] = next[edge];
                int v = to[edge];
                if (!reachable[v]) {
                    reachable[v] = true;
                    reachableCount++;
                    stack[stackSize++] = v;
                }
            } else {
                stackSize--;
            }
        }

        long[] packedEdges = new long[m];
        int packedCount = 0;
        for (int i = 0; i < m; i++) {
            int u = originalU[i];
            int v = originalV[i];
            if (reachable[u] && reachable[v]) {
                if (u == v) {
                    System.out.println("-1");
                    return;
                }
                packedEdges[packedCount++] = ((long) u << 32) | v;
            }
        }

        java.util.Arrays.sort(packedEdges, 0, packedCount);
        int uniqueEdgeCount = 0;
        for (int i = 0; i < packedCount; i++) {
            if (i == 0 || packedEdges[i] != packedEdges[i - 1]) {
                packedEdges[uniqueEdgeCount++] = packedEdges[i];
            }
        }

        head = new int[n + 1];
        java.util.Arrays.fill(head, -1);
        to = new int[uniqueEdgeCount + 1];
        next = new int[uniqueEdgeCount + 1];
        edgeCount = 0;

        int[] inDegree = new int[n + 1];

        for (int i = 0; i < uniqueEdgeCount; i++) {
            long edge = packedEdges[i];
            int u = (int) (edge >> 32);
            int v = (int) (edge & 0xFFFFFFFFL);
            addEdge(v, u);
            inDegree[u]++;
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int i = 1; i <= n; i++) {
            if (reachable[i] && inDegree[i] == 0) {
                pq.add(i);
            }
        }

        int[] order = new int[reachableCount];
        int processedCount = 0;

        int[] dp = new int[n + 1];
        java.util.Arrays.fill(dp, 1);

        while (!pq.isEmpty()) {
            int v = pq.poll();
            order[processedCount++] = v;

            int edge = head[v];
            while (edge != -1) {
                int u = to[edge];
                if (dp[v] + 1 > dp[u]) {
                    dp[u] = dp[v] + 1;
                }
                inDegree[u]--;
                if (inDegree[u] == 0) {
                    pq.add(u);
                }
                edge = next[edge];
            }
        }

        if (processedCount < reachableCount) {
            System.out.println("-1");
            return;
        }
        
        PrintWriter out = new PrintWriter(new BufferedOutputStream(System.out));
        out.println(reachableCount + " " + dp[1]);
        for (int i = 0; i < reachableCount; i++) {
            out.print(order[i]);
            if (i < reachableCount - 1) {
                out.print(" ");
            }
        }
        out.println();
        out.flush();
    }
}