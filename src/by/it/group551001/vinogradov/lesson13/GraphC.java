package by.it.group551001.vinogradov.lesson13;

import java.util.*;

public class GraphC {

    static void dfs(Character v, TreeMap<Character, TreeSet<Character>> outgoing, HashSet<Character> visit, ArrayList<Character> order) {
        visit.add(v);
        for (Character next : outgoing.get(v)) {
            if (!visit.contains(next)) {
                dfs(next, outgoing, visit, order);
            }
        }
        order.add(v);
    }

    static void dfs_back(Character v, TreeMap<Character, TreeSet<Character>> incoming, HashSet<Character> visit, TreeSet<Character> comp) {
        visit.add(v);
        comp.add(v);
        for (Character next : incoming.get(v)) {
            if (!visit.contains(next)) {
                dfs_back(next, incoming, visit, comp);
            }
        }
    }

    public static void main(String[] args) {
        HashSet<Character> visit = new HashSet<>();
        ArrayList<Character> order = new ArrayList<>();
        TreeMap<Character, TreeSet<Character>> incoming = new TreeMap<>();
        TreeMap<Character, TreeSet<Character>> outgoing = new TreeMap<>();

        Scanner scanner = new Scanner(System.in);
        String graphDescription = scanner.nextLine();

        for (int i = 0; i < graphDescription.length(); i += 6) {
            char from = graphDescription.charAt(i);
            char to = graphDescription.charAt(i + 3);
            incoming.computeIfAbsent(from, key -> new TreeSet<>());
            incoming.computeIfAbsent(to, key -> new TreeSet<>());
            outgoing.computeIfAbsent(from, key -> new TreeSet<>());
            outgoing.computeIfAbsent(to, key -> new TreeSet<>());
            incoming.get(to).add(from);
            outgoing.get(from).add(to);
        }

        for (Character v : outgoing.keySet()) {
            if (!visit.contains(v)) {
                dfs(v, outgoing, visit, order);
            }
        }
        visit.clear();

        TreeSet<Character> comp = new TreeSet<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            Character v = order.get(i);
            if (!visit.contains(v)) {
                comp.clear();
                dfs_back(v, incoming, visit, comp);
                for (Character c : comp) {
                    System.out.print(c);
                }
                System.out.println();
            }
        }
    }
}
