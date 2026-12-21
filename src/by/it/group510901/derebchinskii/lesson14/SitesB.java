package by.it.group510901.derebchinskii.lesson14;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {
    private record Link(int first, int second) {}

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Map<String, Integer> sites = new HashMap<>();
        List<Link> links = new ArrayList<>();
        while (input.hasNextLine()) {
            String pair = input.nextLine().trim();
            if (pair.equals("end")) break;
            if (pair.isEmpty()) continue;
            int separator = pair.indexOf('+');
            String first = pair.substring(0, separator).trim();
            String second = pair.substring(separator + 1).trim();
            links.add(new Link(sites.computeIfAbsent(first, ignored -> sites.size()),
                    sites.computeIfAbsent(second, ignored -> sites.size())));
        }
        DisjointSets groups = new DisjointSets(sites.size());
        for (Link link : links) groups.union(link.first(), link.second());
        System.out.println(groups.sortedSizes(false));
    }
}
