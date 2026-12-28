package by.it.group510901.blyshko.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class SitesB {
    private String[] sites = new String[16];
    private int count;
    private final DisjointSet dsu = new DisjointSet(0);

    private int indexOf(String site) {
        for (int i = 0; i < count; i++) if (sites[i].equals(site)) return i;
        if (count == sites.length) {
            String[] expanded = new String[sites.length * 2];
            System.arraycopy(sites, 0, expanded, 0, count);
            sites = expanded;
        }
        sites[count++] = site;
        return dsu.add();
    }

    public static void main(String[] args) throws IOException {
        SitesB clusters = new SitesB();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = reader.readLine()) != null && !line.trim().equals("end")) {
            if (line.isBlank()) continue;
            String[] pair = line.trim().split("\\s*\\+\\s*");
            if (pair.length != 2) throw new IllegalArgumentException("Invalid pair: " + line);
            clusters.dsu.union(clusters.indexOf(pair[0]), clusters.indexOf(pair[1]));
        }
        System.out.println(clusters.dsu.sortedSizes(false));
    }
}
