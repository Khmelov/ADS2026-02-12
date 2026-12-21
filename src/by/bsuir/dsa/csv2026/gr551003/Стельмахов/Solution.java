package by.bsuir.dsa.csv2026.gr551003.Стельмахов;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.TreeMap;

public class Solution {

    private static long ringSize;
    private static final TreeMap<Long, String> tokens = new TreeMap<>();
    private static final Map<String, Long> load = new HashMap<>();

    private static long arc(long from, long to) {
        long length = ((to - from) % ringSize + ringSize) % ringSize;
        return length == 0 ? ringSize : length;
    }

    private static long predecessor(long position) {
        Long lower = tokens.lowerKey(position);
        return lower != null ? lower : tokens.lastKey();
    }

    private static long successor(long position) {
        Long higher = tokens.higherKey(position);
        return higher != null ? higher : tokens.firstKey();
    }

    private static void addLoad(String node, long delta) {
        load.merge(node, delta, Long::sum);
    }

    private static void add(String node, long position) {
        if (tokens.isEmpty()) {
            tokens.put(position, node);
            addLoad(node, ringSize);
            return;
        }
        long before = predecessor(position);
        long after = successor(position);

        addLoad(tokens.get(after), -arc(before, after));
        tokens.put(position, node);
        addLoad(tokens.get(after), arc(position, after));
        addLoad(node, arc(before, position));
    }

    private static void remove(long position) {
        String node = tokens.get(position);
        if (tokens.size() == 1) {
            addLoad(node, -ringSize);
            tokens.remove(position);
            return;
        }
        long before = predecessor(position);
        long after = successor(position);
        addLoad(node, -arc(before, position));
        addLoad(tokens.get(after), -arc(position, after));
        tokens.remove(position);
        addLoad(tokens.get(after), arc(before, after)); // преемник забирает всю дугу
    }

    private static String owner(long key) {
        if (tokens.isEmpty()) {
            return "NONE";
        }
        Long ceiling = tokens.ceilingKey(key);
        return tokens.get(ceiling != null ? ceiling : tokens.firstKey());
    }

    public static void main(String[] args) throws IOException {
        tokens.clear();
        load.clear();

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer header = new StringTokenizer(reader.readLine());
        ringSize = Long.parseLong(header.nextToken());
        int queries = Integer.parseInt(header.nextToken());

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < queries; i++) {
            StringTokenizer line = new StringTokenizer(reader.readLine());
            String command = line.nextToken();
            switch (command) {
                case "ADD": {
                    String node = line.nextToken();
                    add(node, Long.parseLong(line.nextToken()));
                    break;
                }
                case "DEL":
                    remove(Long.parseLong(line.nextToken()));
                    break;
                case "OWNER":
                    out.append(owner(Long.parseLong(line.nextToken()))).append('\n');
                    break;
                default:
                    out.append(load.getOrDefault(line.nextToken(), 0L)).append('\n');
            }
        }
        System.out.print(out);
    }
}

