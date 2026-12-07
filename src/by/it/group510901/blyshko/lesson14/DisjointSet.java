package by.it.group510901.blyshko.lesson14;

/** Array-based DSU with path compression and union by size. */
final class DisjointSet {
    private int[] parent;
    private int[] size;
    private int count;

    DisjointSet(int count) {
        parent = new int[Math.max(1, count)];
        size = new int[parent.length];
        for (int i = 0; i < count; i++) add();
    }

    int add() {
        if (count == parent.length) {
            int[] newParent = new int[parent.length * 2];
            int[] newSize = new int[size.length * 2];
            System.arraycopy(parent, 0, newParent, 0, count);
            System.arraycopy(size, 0, newSize, 0, count);
            parent = newParent;
            size = newSize;
        }
        parent[count] = count;
        size[count] = 1;
        return count++;
    }

    int find(int element) {
        int root = element;
        while (parent[root] != root) root = parent[root];
        while (element != root) {
            int next = parent[element];
            parent[element] = root;
            element = next;
        }
        return root;
    }

    void union(int first, int second) {
        int a = find(first);
        int b = find(second);
        if (a == b) return;
        if (size[a] < size[b]) {
            int temporary = a;
            a = b;
            b = temporary;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    String sortedSizes(boolean ascending) {
        // A histogram avoids using collections or sorting the DSU itself.
        int[] frequency = new int[count + 1];
        for (int i = 0; i < count; i++) if (parent[i] == i) frequency[size[i]]++;
        StringBuilder result = new StringBuilder();
        for (int i = 1; i <= count; i++) {
            int componentSize = ascending ? i : count + 1 - i;
            for (int j = 0; j < frequency[componentSize]; j++) {
                if (result.length() > 0) result.append(' ');
                result.append(componentSize);
            }
        }
        return result.toString();
    }
}
