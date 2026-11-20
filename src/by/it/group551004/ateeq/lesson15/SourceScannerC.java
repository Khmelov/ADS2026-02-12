package by.it.group551004.ateeq.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SourceScannerC {
    static class Item {
        final String path;
        final String fileName;
        final String content;

        Item(String path, String fileName, String content) {
            this.path = path;
            this.fileName = fileName;
            this.content = content;
        }
    }

    public static Path getRootSrc() {
        Path cur = Path.of(System.getProperty("user.dir"));
        Path found = null;
        boolean searching = true;
        while (cur != null && searching) {
            if (cur.getFileName() != null && cur.getFileName().toString().equals("src")) {
                found = cur;
                searching = false;
            } else if (Files.isDirectory(cur.resolve("src"))) {
                found = cur.resolve("src");
                searching = false;
            } else {
                cur = cur.getParent();
            }
        }
        if (found == null) {
            found = Path.of(System.getProperty("user.dir"), "src");
        }
        return found;
    }

    public static void main(String[] args) {
        Path root = getRootSrc();
        List<Path> javaFiles = new ArrayList<>();
        try (var walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(javaFiles::add);
        } catch (IOException e) {
            // Handled
        }

        List<Item> items = javaFiles.parallelStream().map(p -> {
            Item result = null;
            try {
                byte[] raw = Files.readAllBytes(p);
                String rawStr = new String(raw, StandardCharsets.UTF_8);
                if (!rawStr.contains("@Test") && !rawStr.contains("org.junit.Test")) {
                    // 1. Remove package and imports
                    StringBuilder sb = new StringBuilder(rawStr.length());
                    String[] lines = rawStr.split("\r?\n");
                    int lineIdx = 0;
                    while (lineIdx < lines.length) {
                        String line = lines[lineIdx];
                        String trimmed = line.trim();
                        if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                            sb.append(line).append("\n");
                        }
                        lineIdx++;
                    }

                    // 2. Remove comments
                    String withoutComments = removeComments(sb.toString());

                    // 3. Replace sequences of characters < 33 with a single space
                    StringBuilder singleLine = new StringBuilder(withoutComments.length());
                    boolean prevSpace = false;
                    int charIdx = 0;
                    while (charIdx < withoutComments.length()) {
                        char c = withoutComments.charAt(charIdx);
                        if (c < 33) {
                            if (!prevSpace) {
                                singleLine.append(' ');
                                prevSpace = true;
                            }
                        } else {
                            singleLine.append(c);
                            prevSpace = false;
                        }
                        charIdx++;
                    }

                    // 4. trim()
                    String text = singleLine.toString().trim();
                    String relPath = root.relativize(p).toString();
                    result = new Item(relPath, p.getFileName().toString(), text);
                }
            } catch (Exception e) {
                result = null;
            }
            return result;
        }).filter(Objects::nonNull).toList();

        Map<String, List<Item>> byName = new HashMap<>();
        int itemIdx = 0;
        while (itemIdx < items.size()) {
            Item item = items.get(itemIdx);
            byName.computeIfAbsent(item.fileName, k -> new ArrayList<>()).add(item);
            itemIdx++;
        }

        Map<String, Set<String>> copies = new HashMap<>();

        byName.values().parallelStream().forEach(group -> {
            if (group.size() >= 2) {
                List<Item> sorted = new ArrayList<>(group);
                sorted.sort(Comparator.comparingInt(a -> a.content.length()));

                int i = 0;
                while (i < sorted.size()) {
                    Item a = sorted.get(i);
                    int lenA = a.content.length();
                    int j = i + 1;
                    boolean isWithinLengthDiff = true;
                    while (j < sorted.size() && isWithinLengthDiff) {
                        Item b = sorted.get(j);
                        if (b.content.length() - lenA >= 10) {
                            isWithinLengthDiff = false;
                        } else {
                            if (isCopy(a.content, b.content, 9)) {
                                synchronized (copies) {
                                    copies.computeIfAbsent(a.path, k -> new TreeSet<>()).add(b.path);
                                    copies.computeIfAbsent(b.path, k -> new TreeSet<>()).add(a.path);
                                }
                            }
                            j++;
                        }
                    }
                    i++;
                }
            }
        });

        List<String> sortedFiles = new ArrayList<>(copies.keySet());
        Collections.sort(sortedFiles);

        int fileIdx = 0;
        while (fileIdx < sortedFiles.size()) {
            String file = sortedFiles.get(fileIdx);
            System.out.println(file);
            for (String copy : copies.get(file)) {
                System.out.println(copy);
            }
            fileIdx++;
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
                    if (c == '"') {
                        inStr = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                }
            }
            i++;
        }
        return sb.toString();
    }

    private static boolean isCopy(String s1, String s2, int limit) {
        int n = s1.length();
        int m = s2.length();
        boolean isSimilar = true;
        if (Math.abs(n - m) > limit) {
            isSimilar = false;
        } else {
            if (n > m) {
                String t = s1;
                s1 = s2;
                s2 = t;
                n = s1.length();
                m = s2.length();
            }
            int[] prev = new int[2 * limit + 1];
            int[] curr = new int[2 * limit + 1];
            int kInit = -limit;
            while (kInit <= limit) {
                if (kInit < 0) {
                    prev[kInit + limit] = limit + 1;
                } else {
                    prev[kInit + limit] = kInit;
                }
                kInit++;
            }
            int i = 1;
            while (i <= n && isSimilar) {
                char c1 = s1.charAt(i - 1);
                boolean anyValid = false;
                int k = -limit;
                while (k <= limit) {
                    int j = i + k;
                    if (j < 0 || j > m) {
                        curr[k + limit] = limit + 1;
                    } else {
                        int res = limit + 1;
                        if (j > 0) {
                            char c2 = s2.charAt(j - 1);
                            int cost = 1;
                            if (c1 == c2) {
                                cost = 0;
                            }
                            res = Math.min(res, prev[k + limit] + cost);
                        }
                        if (k + 1 <= limit) {
                            res = Math.min(res, prev[k + 1 + limit] + 1);
                        }
                        if (k - 1 >= -limit) {
                            res = Math.min(res, curr[k - 1 + limit] + 1);
                        }
                        curr[k + limit] = res;
                        if (res <= limit) {
                            anyValid = true;
                        }
                    }
                    k++;
                }
                if (!anyValid) {
                    isSimilar = false;
                }
                int[] tmp = prev;
                prev = curr;
                curr = tmp;
                i++;
            }
            if (isSimilar) {
                int diff = m - n;
                int d = limit + 1;
                if (diff >= -limit && diff <= limit) {
                    d = prev[diff + limit];
                }
                isSimilar = (d <= limit);
            }
        }
        return isSimilar;
    }
}
