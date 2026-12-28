package by.bsuir.dsa.csv2026.gr551002.Потягов;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append(' ');
        }
        StringTokenizer st = new StringTokenizer(sb.toString());
        int n = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        HashSet<String> valid = new HashSet<>();
        for (int i = 0; i < m; i++) {
            valid.add(st.nextToken());
        }
        int[] src = new int[n + 1];
        String[] hash = new String[n + 1];
        for (int i = 0; i < k; i++) {
            int pid = Integer.parseInt(st.nextToken());
            src[pid] = Integer.parseInt(st.nextToken());
            hash[pid] = st.nextToken();
        }
        HashMap<String, ArrayList<Integer>> byHash = new HashMap<>();
        for (int p = 1; p <= n; p++) {
            if (hash[p] != null && valid.contains(hash[p])) {
                byHash.computeIfAbsent(hash[p], x -> new ArrayList<>()).add(p);
            }
        }
        int kept = 0;
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        for (ArrayList<Integer> persons : byHash.values()) {
            HashMap<Integer, ArrayList<Integer>> children = new HashMap<>();
            ArrayList<Integer> roots = new ArrayList<>();
            for (int x : persons) {
                int s = src[x];
                if (s == 0) {
                    roots.add(x);
                } else if (hash[s] != null && hash[s].equals(hash[x])) {
                    children.computeIfAbsent(s, q -> new ArrayList<>()).add(x);
                }
            }
            int best = 0;
            for (int r : roots) {
                stack.push(r);
                int cnt = 0;
                while (!stack.isEmpty()) {
                    int u = stack.pop();
                    cnt++;
                    ArrayList<Integer> ch = children.get(u);
                    if (ch != null) {
                        for (int c : ch) {
                            stack.push(c);
                        }
                    }
                }
                if (cnt > best) {
                    best = cnt;
                }
            }
            kept += best;
        }
        System.out.println(k - kept);
    }
}