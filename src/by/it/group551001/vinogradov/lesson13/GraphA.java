package by.it.group551001.vinogradov.lesson13;

import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String graphDescription = scanner.nextLine();
        TreeMap<Character, TreeSet<Character>> incoming = new TreeMap<>();

        for (int i = 0; i < graphDescription.length(); i += 8) {
            char v1 = graphDescription.charAt(i);
            char v2 = graphDescription.charAt(i + 5);

            incoming.computeIfAbsent(v2, k -> new TreeSet<>());
            incoming.computeIfAbsent(v1, k -> new TreeSet<>());
            incoming.get(v2).add(v1);
        }

        String res = "";
        while (!incoming.isEmpty()) {
            for (Map.Entry<Character, TreeSet<Character>> entry : incoming.entrySet()) {
                if (entry.getValue().isEmpty()) {
                    Character key = entry.getKey();
                    if (!res.isEmpty()) {
                        res += " ";
                    }
                    res += key;
                    for (Map.Entry<Character, TreeSet<Character>> check : incoming.entrySet()) {
                        check.getValue().remove(key);
                    }
                    incoming.remove(key);
                    break;
                }
            }
        }
        System.out.println(res);
    }
}