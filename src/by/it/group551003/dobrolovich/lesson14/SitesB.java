package by.it.group551003.dobrolovich.lesson14;
import java.util.*;
import java.util.*;

public class SitesB {
    static int[] parent;
    static int[] size;
    static int cnt;
    static Map<String, Integer> ids;

    static int id(String s) {
        Integer v = ids.get(s);
        if (v != null) {
            return v;
        }
        if (cnt == parent.length) {
            parent = Arrays.copyOf(parent, cnt * 2);
            size = Arrays.copyOf(size, cnt * 2);
        }
        parent[cnt] = cnt;
        size[cnt] = 1;
        ids.put(s, cnt);
        return cnt++;
    }

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        parent = new int[1000];
        size = new int[1000];
        cnt = 0;
        ids = new HashMap<>();
        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split("\\+");
            union(id(p[0].trim()), id(p[1].trim()));
        }
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < cnt; i++) {
            if (find(i) == i) {
                res.add(size[i]);
            }
        }
        res.sort(Collections.reverseOrder());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < res.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(res.get(i));
        }
        System.out.println(sb);
    }
}