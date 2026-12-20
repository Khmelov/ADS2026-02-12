package by.it.group551001.vinogradov.lesson13;

import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String graphDescription = scanner.nextLine();

        TreeMap<Character, TreeSet<Character>> incoming = new TreeMap<>();
        TreeMap<Character, TreeSet<Character>> outgoing = new TreeMap<>();

        for (int i = 0; i < graphDescription.length(); i += 8) {
            char from = graphDescription.charAt(i);
            char to = graphDescription.charAt(i + 5);
            incoming.computeIfAbsent(from, key -> new TreeSet<>());
            incoming.computeIfAbsent(to, key -> new TreeSet<>());
            outgoing.computeIfAbsent(from, key -> new TreeSet<>());
            outgoing.computeIfAbsent(to, key -> new TreeSet<>());
            incoming.get(to).add(from);
            outgoing.get(from).add(to);
        }

        TreeSet<Character> ready = new TreeSet<>();
        for (Map.Entry<Character, TreeSet<Character>> entry : incoming.entrySet()) {
            if (entry.getValue().isEmpty()) ready.add(entry.getKey());
        }

        int cnt = 0;
        while (!ready.isEmpty()) {
            Character v = ready.pollFirst();
            cnt++;

            for (Character next : outgoing.get(v)) {
                TreeSet<Character> pred = incoming.get(next);
                pred.remove(v);
                if (pred.isEmpty()) ready.add(next);
            }
        }

        System.out.println(cnt == incoming.size() ? "no" : "yes");
    }
}
