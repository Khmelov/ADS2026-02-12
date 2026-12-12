package by.it.group551004.sharkevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class SourceScannerC {

    private record Item(String path, String fileName, String content) {}

    private static final int SIMILARITY_LIMIT = 9;
    private static final int LENGTH_WINDOW = 10;

    public static void main(String[] args) {
        String srcDir = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(srcDir);

        List<Path> javaFiles = collectJavaFiles(root);
        if (javaFiles == null) {
            return;
        }

        List<Item> items = javaFiles.parallelStream()
                .map(p -> loadItem(p, root))
                .filter(Objects::nonNull)
                .toList();

        Map<String, List<Item>> byName = groupByFileName(items);
        Map<String, Set<String>> copies = detectCopies(byName);
        printCopies(copies);
    }

    private static List<Path> collectJavaFiles(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            return walk
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();
        } catch (IOException ex) {
            return null;
        }
    }

    private static Item loadItem(Path path, Path root) {
        try {
            byte[] rawBytes = Files.readAllBytes(path);
            String rawText = new String(rawBytes, StandardCharsets.UTF_8);
            if (rawText.contains("@Test") || rawText.contains("org.junit.Test")) {
                return null;
            }

            String noDecls = stripPackageAndImports(rawText);

            String noComments = removeComments(noDecls);

            String collapsed = collapseLowChars(noComments);

            String text = collapsed.trim();

            String relativePath = root.relativize(path).toString();
            String fileName = path.getFileName().toString();
            return new Item(relativePath, fileName, text);
        } catch (Exception e) {
            return null;
        }
    }

    private static String stripPackageAndImports(String content) {
        StringBuilder sb = new StringBuilder(content.length());
        for (String line : content.split("\r?\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private static String collapseLowChars(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean prevWasSpace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                if (!prevWasSpace) {
                    sb.append(' ');
                    prevWasSpace = true;
                }
            } else {
                sb.append(c);
                prevWasSpace = false;
            }
        }
        return sb.toString();
    }

    private static Map<String, List<Item>> groupByFileName(List<Item> items) {
        Map<String, List<Item>> byName = new HashMap<>();
        for (Item item : items) {
            byName.computeIfAbsent(item.fileName(), key -> new ArrayList<>()).add(item);
        }
        return byName;
    }

    private static Map<String, Set<String>> detectCopies(Map<String, List<Item>> byName) {
        Map<String, Set<String>> copies = new HashMap<>();

        byName.values().parallelStream().forEach(group -> {
            if (group.size() < 2) {
                return;
            }
            List<Item> sorted = new ArrayList<>(group);
            sorted.sort(Comparator.comparingInt(a -> a.content().length()));

            for (int i = 0; i < sorted.size(); i++) {
                Item a = sorted.get(i);
                int lenA = a.content().length();
                for (int j = i + 1; j < sorted.size(); j++) {
                    Item b = sorted.get(j);
                    if (b.content().length() - lenA >= LENGTH_WINDOW) {
                        break;
                    }
                    if (isCopy(a.content(), b.content(), SIMILARITY_LIMIT)) {
                        synchronized (copies) {
                            copies.computeIfAbsent(a.path(), k -> new TreeSet<>()).add(b.path());
                            copies.computeIfAbsent(b.path(), k -> new TreeSet<>()).add(a.path());
                        }
                    }
                }
            }
        });

        return copies;
    }

    private static void printCopies(Map<String, Set<String>> copies) {
        List<String> sortedFiles = new ArrayList<>(copies.keySet());
        Collections.sort(sortedFiles);

        for (String file : sortedFiles) {
            System.out.println(file);
            for (String copy : copies.get(file)) {
                System.out.println(copy);
            }
        }
    }

    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length();
        int i = 0;
        boolean inBlock = false;
        boolean inLine = false;
        boolean inStr = false;
        boolean inChar = false;

        while (i < n) {
            char c = s.charAt(i);
            if (inLine) {
                if (c == '\n') {
                    inLine = false;
                    sb.append(c);
                }
            } else if (inBlock) {
                if (c == '*' && i + 1 < n && s.charAt(i + 1) == '/') {
                    inBlock = false;
                    i++;
                }
            } else if (inStr) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(s.charAt(i + 1));
                    i++;
                } else if (c == '"') {
                    inStr = false;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(s.charAt(i + 1));
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
            } else {
                if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                    inLine = true;
                    i++;
                } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                    inBlock = true;
                    i++;
                } else {
                    sb.append(c);
                    if (c == '"') inStr = true;
                    else if (c == '\'') inChar = true;
                }
            }
            i++;
        }
        return sb.toString();
    }

    private static boolean isCopy(String s1, String s2, int limit) {
        int n = s1.length();
        int m = s2.length();
        if (Math.abs(n - m) > limit) {
            return false;
        }
        if (n > m) {
            String tmp = s1;
            s1 = s2;
            s2 = tmp;
            n = s1.length();
            m = s2.length();
        }
        int band = 2 * limit + 1;
        int[] prev = new int[band];
        int[] curr = new int[band];
        for (int k = -limit; k <= limit; k++) {
            prev[k + limit] = (k < 0) ? limit + 1 : k;
        }
        for (int i = 1; i <= n; i++) {
            char c1 = s1.charAt(i - 1);
            boolean anyValid = false;
            for (int k = -limit; k <= limit; k++) {
                int j = i + k;
                if (j < 0 || j > m) {
                    curr[k + limit] = limit + 1;
                    continue;
                }
                int best = limit + 1;
                if (j > 0) {
                    char c2 = s2.charAt(j - 1);
                    int cost = (c1 == c2) ? 0 : 1;
                    best = Math.min(best, prev[k + limit] + cost);
                }
                if (k + 1 <= limit) {
                    best = Math.min(best, prev[k + 1 + limit] + 1);
                }
                if (k - 1 >= -limit) {
                    best = Math.min(best, curr[k - 1 + limit] + 1);
                }
                curr[k + limit] = best;
                if (best <= limit) {
                    anyValid = true;
                }
            }
            if (!anyValid) {
                return false;
            }
            int[] swap = prev;
            prev = curr;
            curr = swap;
        }
        int diff = m - n;
        int distance = (diff >= -limit && diff <= limit) ? prev[diff + limit] : limit + 1;
        return distance <= limit;
    }
}