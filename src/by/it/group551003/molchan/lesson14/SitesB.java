package by.it.group551003.molchan.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;

public class SitesB {

    private final Map<String, String> parent = new HashMap<>();
    private final Map<String, Integer> size = new HashMap<>();

    public static void main(String[] args) {
        new SitesB().solve();
    }

    private void solve() {
        Scanner scanner = new Scanner(System.in);
        boolean isEnd = false;
        while (!isEnd && scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                isEnd = true;
            } else if (!line.isEmpty()) {
                String[] sites = line.split("\\+");
                String first = sites[0].trim();
                String second = sites[1].trim();
                addSite(first);
                addSite(second);
                union(first, second);
            }
        }

        List<Integer> sizes = new ArrayList<>();
        for (String site : new ArrayList<>(parent.keySet())) {
            if (find(site).equals(site)) {
                sizes.add(size.get(site));
            }
        }
        sizes.sort(Collections.reverseOrder());

        StringJoiner result = new StringJoiner(" ");
        for (int clusterSize : sizes) {
            result.add(String.valueOf(clusterSize));
        }
        System.out.println(result);
    }

    private void addSite(String site) {
        if (!parent.containsKey(site)) {
            parent.put(site, site);
            size.put(site, 1);
        }
    }

    private String find(String site) {
        if (!parent.get(site).equals(site)) {
            parent.put(site, find(parent.get(site)));
        }
        return parent.get(site);
    }

    private void union(String first, String second) {
        String firstRoot = find(first);
        String secondRoot = find(second);
        if (!firstRoot.equals(secondRoot)) {
            if (size.get(firstRoot) < size.get(secondRoot)) {
                String temp = firstRoot;
                firstRoot = secondRoot;
                secondRoot = temp;
            }
            parent.put(secondRoot, firstRoot);
            size.put(firstRoot, size.get(firstRoot) + size.get(secondRoot));
        }
    }
}
