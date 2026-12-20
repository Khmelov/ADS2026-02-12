package by.bsuir.dsa.csv2026.gr510901.Дежинская;

import java.io.*;
import java.util.*;

/**
 * Постмортем сетевого инцидента: оффлайн-динамическая связность.
 * Дерево отрезков по времени (номерам записей журнала) + СНМ с откатами.
 * Время: O((M + Q) log Q log N), память: O(N + Q log Q).
 */
public class Solution {
    static int[] parent, size;
    static int[] histChild;   // стек откатов: какую вершину подвесили
    static int histTop = 0;

    static int[] head, nxt, eid;   // списки рёбер в узлах дерева отрезков
    static int listLen = 0;
    static int[] eu, ev;           // концы рёбер по их номеру
    static int[] qType, qVertex;   // тип записи и вершина запроса
    static int[] answer;

    static int find(int x) {       // без сжатия путей, чтобы откат был возможен
        while (parent[x] != x) x = parent[x];
        return x;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;             // подвешиваем меньшее дерево к большему
        size[a] += size[b];
        histChild[histTop++] = b;
    }

    static void rollback(int targetTop) {
        while (histTop > targetTop) {
            int b = histChild[--histTop];
            int a = parent[b];
            size[a] -= size[b];
            parent[b] = b;
        }
    }

    static void pushEdge(int node, int id) {
        if (listLen == nxt.length) {
            nxt = Arrays.copyOf(nxt, listLen * 2);
            eid = Arrays.copyOf(eid, listLen * 2);
        }
        eid[listLen] = id;
        nxt[listLen] = head[node];
        head[node] = listLen++;
    }

    static void addInterval(int node, int l, int r, int ql, int qr, int id) {
        if (ql > r || qr < l) return;
        if (ql <= l && r <= qr) { pushEdge(node, id); return; }
        int m = (l + r) >>> 1;
        addInterval(node * 2, l, m, ql, qr, id);
        addInterval(node * 2 + 1, m + 1, r, ql, qr, id);
    }

    static void dfs(int node, int l, int r) {
        int saved = histTop;
        for (int p = head[node]; p != -1; p = nxt[p]) {
            int id = eid[p];
            union(eu[id], ev[id]);
        }
        if (l == r) {
            if (qType[l] == 2) answer[l] = size[find(qVertex[l])];
        } else {
            int m = (l + r) >>> 1;
            dfs(node * 2, l, m);
            dfs(node * 2 + 1, m + 1, r);
        }
        rollback(saved);
    }

    // ---- быстрый ввод ----
    static DataInputStream in;
    static byte[] buf = new byte[1 << 16];
    static int bufLen = 0, bufPtr = 0;

    static int readByte() throws IOException {
        if (bufPtr == bufLen) {
            bufLen = in.read(buf, 0, buf.length);
            bufPtr = 0;
            if (bufLen <= 0) return -1;
        }
        return buf[bufPtr++];
    }

    static int readInt() throws IOException {
        int c = readByte();
        while (c <= ' ') c = readByte();
        int res = 0;
        while (c > ' ') { res = res * 10 + (c - '0'); c = readByte(); }
        return res;
    }

    static int readOp() throws IOException {
        int c = readByte();
        while (c <= ' ') c = readByte();
        return c;
    }

    public static void main(String[] args) throws IOException {
        // Состояние сбрасывается, чтобы main можно было вызывать несколько раз в одном процессе (JUnit).
        histTop = 0;
        listLen = 0;
        bufLen = 0;
        bufPtr = 0;
        in = new DataInputStream(new BufferedInputStream(System.in, 1 << 16));
        int n = readInt();
        int q = readInt();

        parent = new int[n + 1];
        size = new int[n + 1];
        for (int i = 1; i <= n; i++) { parent[i] = i; size[i] = 1; }
        histChild = new int[n + 1];

        qType = new int[q];
        qVertex = new int[q];
        answer = new int[q];
        eu = new int[q];
        ev = new int[q];
        int[] edgeStart = new int[q];
        int[] edgeEnd = new int[q];
        int edgeCnt = 0;

        // пара (min, max) -> номер ребра, которое сейчас включено
        HashMap<Long, Integer> active = new HashMap<>();

        for (int i = 0; i < q; i++) {
            int op = readOp();
            if (op == '?') {
                qType[i] = 2;
                qVertex[i] = readInt();
            } else {
                int a = readInt(), b = readInt();
                long key = (long) Math.min(a, b) * (n + 1) + Math.max(a, b);
                if (op == '+') {
                    qType[i] = 1;
                    eu[edgeCnt] = a; ev[edgeCnt] = b;
                    edgeStart[edgeCnt] = i;
                    edgeEnd[edgeCnt] = q;            // по умолчанию живёт до конца журнала
                    active.put(key, edgeCnt++);
                } else {
                    qType[i] = 3;
                    int id = active.remove(key);
                    edgeEnd[id] = i;                 // ребро живёт на записях [start, end)
                }
            }
        }

        int treeSize = 4 * q + 4;
        head = new int[treeSize];
        Arrays.fill(head, -1);
        nxt = new int[1 << 12];
        eid = new int[1 << 12];
        for (int id = 0; id < edgeCnt; id++) {
            addInterval(1, 0, q - 1, edgeStart[id], edgeEnd[id] - 1, id);
        }

        dfs(1, 0, q - 1);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < q; i++) if (qType[i] == 2) sb.append(answer[i]).append('\n');
        System.out.print(sb);
    }
}
