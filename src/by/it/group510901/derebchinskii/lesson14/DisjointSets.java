package by.it.group510901.derebchinskii.lesson14;

import java.util.Arrays;

final class DisjointSets {
    // At a root, a negative link stores the size of its group.
    private final int[] links;

    DisjointSets(int count) {
        links = new int[count];
        Arrays.fill(links, -1);
    }

    private int root(int index) {
        int root = index;
        while (links[root] >= 0) root = links[root];
        while (index != root) {
            int parent = links[index];
            links[index] = root;
            index = parent;
        }
        return root;
    }

    void union(int first, int second) {
        first = root(first);
        second = root(second);
        if (first == second) return;
        if (links[first] > links[second]) {
            int temp = first;
            first = second;
            second = temp;
        }
        links[first] += links[second];
        links[second] = first;
    }

    String sortedSizes(boolean ascending) {
        int roots = 0;
        for (int link : links) if (link < 0) roots++;
        int[] sizes = new int[roots];
        int index = 0;
        for (int link : links) if (link < 0) sizes[index++] = -link;
        Arrays.sort(sizes);

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < roots; i++) {
            if (i > 0) text.append(' ');
            text.append(sizes[ascending ? i : roots - 1 - i]);
        }
        return text.toString();
    }
}
