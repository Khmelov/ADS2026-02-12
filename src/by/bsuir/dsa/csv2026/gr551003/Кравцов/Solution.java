package by.bsuir.dsa.csv2026.gr551003.Кравцов;

import java.io.*;
import java.util.*;

public class Solution {
    static class Node {
        HashMap<String, Integer> lit = new HashMap<>();
        int par = -1;
        int wc = -1;
        boolean term = false;
        String best = null;
    }

    static List<Node> tr = new ArrayList<>();
    static int[] vis = new int[1];
    static int stamp = 0;

    static int newNode() {
        tr.add(new Node());
        return tr.size() - 1;
    }

    static List<String> splitPath(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '/') {
                if (cur.length() > 0) {
                    out.add(cur.toString());
                    cur.setLength(0);
                }
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    static void insertTpl(String tpl) {
        List<String> segs = splitPath(tpl);
        int v = 0;
        for (String s : segs) {
            if (s.length() >= 2 && s.charAt(0) == '{' && s.charAt(s.length() - 1) == '}') {
                if (tr.get(v).par == -1) tr.get(v).par = newNode();
                v = tr.get(v).par;
            } else if (s.equals("*")) {
                if (tr.get(v).wc == -1) tr.get(v).wc = newNode();
                v = tr.get(v).wc;
                tr.get(v).term = true;
            } else {
                Integer nxt = tr.get(v).lit.get(s);
                if (nxt == null) {
                    int nn = newNode();
                    tr.get(v).lit.put(s, nn);
                    v = nn;
                } else {
                    v = nxt;
                }
            }
        }
        tr.get(v).term = true;
        if (tr.get(v).best == null || tpl.compareTo(tr.get(v).best) < 0) {
            tr.get(v).best = tpl;
        }
    }

    static int dfs(int v, List<String> segs, int pos) {
        if (pos == segs.size()) {
            if (tr.get(v).term) return v;
            if (tr.get(v).wc != -1 && tr.get(tr.get(v).wc).term) return tr.get(v).wc;
            return -1;
        }

        String s = segs.get(pos);
        Integer litNxt = tr.get(v).lit.get(s);
        if (litNxt != null) {
            int r = dfs(litNxt, segs, pos + 1);
            if (r != -1) return r;
        }

        if (tr.get(v).par != -1) {
            int r = dfs(tr.get(v).par, segs, pos + 1);
            if (r != -1) return r;
        }

        if (tr.get(v).wc != -1 && tr.get(tr.get(v).wc).term) {
            return tr.get(v).wc;
        }
        return -1;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder out = new StringBuilder();

        String line = br.readLine();
        if (line == null) return;
        int N = Integer.parseInt(line.trim());

        tr.clear();   // <-- ОЧИСТКА
        stamp = 0;    // <-- СБРОС

        newNode(); // root

        for (int i = 0; i < N; i++) {
            String t = br.readLine();
            if (t != null && t.endsWith("\r")) t = t.substring(0, t.length() - 1);
            insertTpl(t);
        }

        int M = Integer.parseInt(br.readLine().trim());
        for (int i = 0; i < M; i++) {
            String q = br.readLine();
            if (q != null && q.endsWith("\r")) q = q.substring(0, q.length() - 1);
            List<String> segs = splitPath(q);
            stamp++;
            int r = dfs(0, segs, 0);
            if (r == -1) out.append("404\n");
            else out.append(tr.get(r).best).append('\n');
        }

        System.out.print(out);
    }
}