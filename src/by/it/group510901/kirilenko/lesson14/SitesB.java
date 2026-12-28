package by.it.group510901.kirilenko.lesson14;

import java.util.*;

public class SitesB {

    static int[] parent;
    static int[] size;

    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);

        if (a == b) return;

        if (size[a] < size[b]) {
            int temp = a;
            a = b;
            b = temp;
        }

        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Map<String, Integer> sites = new HashMap<>();

        parent = new int[100000];
        size = new int[100000];

        int count = 0;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();

            if (line.equals("end")) {
                break;
            }

            if (line.isEmpty()) continue;

            String[] pair = line.split("\\+");

            String first = pair[0].trim();
            String second = pair[1].trim();

            if (!sites.containsKey(first)) {
                sites.put(first, count);
                parent[count] = count;
                size[count] = 1;
                count++;
            }

            if (!sites.containsKey(second)) {
                sites.put(second, count);
                parent[count] = count;
                size[count] = 1;
                count++;
            }

            union(sites.get(first), sites.get(second));
        }

        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            if (find(i) == i) {
                result.add(size[i]);
            }
        }

        Collections.sort(result, Collections.reverseOrder());

        for (int i = 0; i < result.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result.get(i));
        }
    }
}
