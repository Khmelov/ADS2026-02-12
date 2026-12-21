package lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {
    private static class Node {
        Node parent = this;
        int size = 1;
    }

    private static Node find(Node x) {
        if (x.parent != x) x.parent = find(x.parent);
        return x.parent;
    }

    private static void union(Node a, Node b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (a.size < b.size) {
            Node t = a; a = b; b = t;
        }
        b.parent = a;
        a.size += b.size;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, Node> sites = new HashMap<>();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) break;
            int sep = line.indexOf('+');
            if (sep < 0) continue;
            String first = line.substring(0, sep).trim();
            String second = line.substring(sep + 1).trim();
            Node a = sites.computeIfAbsent(first, k -> new Node());
            Node b = sites.computeIfAbsent(second, k -> new Node());
            union(a, b);
        }

        ArrayList<Integer> sizes = new ArrayList<>();
        for (Node node : sites.values()) {
            if (node.parent == node) sizes.add(node.size);
        }
        sizes.sort(Collections.reverseOrder());
        StringBuilder out = new StringBuilder();
        for (int size : sizes) {
            if (out.length() > 0) out.append(' ');
            out.append(size);
        }
        System.out.println(out);
    }
}
// объединяю связанные ссылками сайты в группы.