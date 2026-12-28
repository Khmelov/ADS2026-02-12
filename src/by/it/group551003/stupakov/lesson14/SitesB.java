package by.it.group551003.stupakov.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    static List<Integer> parent = new ArrayList<>();
    static List<Integer> size = new ArrayList<>();
    static Map<String, Integer> ids = new HashMap<>();

    static int getId(String site) {
        if (!ids.containsKey(site)) {
            int id = parent.size();
            ids.put(site, id);
            parent.add(id);
            size.add(1);
        }
        return ids.get(site);
    }

    static int find(int x) {
        if (parent.get(x) != x)
                parent.set(x, find(parent.get(x)));
        return parent.get(x);
    }

    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb)
            return;
        if (size.get(ra) < size.get(rb)) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent.set(rb, ra);
        size.set(ra, size.get(ra) + size.get(rb));
    }

    public static void main(String[] args) {
        parent.clear();
        size.clear();
        ids.clear();

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end"))
                break;
            if (line.isEmpty())
                continue;
            String[] v = line.split("\\+");
            union(getId(v[0].trim()), getId(v[1].trim()));
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < parent.size(); i++)
            if (find(i) == i)
                sizes.add(size.get(i));
        Collections.sort(sizes, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int s : sizes)
            sb.append(s).append(" ");
        System.out.println(sb.toString().trim());
    }
}