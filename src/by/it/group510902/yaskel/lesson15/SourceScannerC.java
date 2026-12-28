package by.it.group510902.yaskel.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public class SourceScannerC {

    private static final int LIMIT = 9; // копия: число правок < 10, т.е. <= 9
    private static final int INF = 1 << 20;

    private static class Doc {
        final String path;
        final char[] text;

        Doc(String path, char[] text) {
            this.path = path;
            this.text = text;
        }
    }

    // чтение в UTF-8 с заменой битых байтов, без MalformedInputException
    private static String readFile(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
        CharBuffer chars = decoder.decode(ByteBuffer.wrap(bytes));
        return chars.toString();
    }

    // удаление комментариев за один проход, O(n); литералы копируются как есть
    private static String removeComments(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = t.charAt(i);
            if (c == '/' && i + 1 < n && t.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && t.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && t.charAt(i + 1) == '*') {
                i += 2;
                while (i < n && !(t.charAt(i) == '*' && i + 1 < n && t.charAt(i + 1) == '/')) {
                    i++;
                }
                i = Math.min(n, i + 2);
                sb.append(' '); // комментарий не должен склеивать соседние токены
            } else if (c == '"' && t.startsWith("\"\"\"", i)) {
                sb.append("\"\"\"");
                i += 3;
                while (i < n && !t.startsWith("\"\"\"", i)) {
                    if (t.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(t.charAt(i++));
                    }
                    sb.append(t.charAt(i++));
                }
                if (i < n) {
                    sb.append("\"\"\"");
                    i += 3;
                }
            } else if (c == '"' || c == '\'') {
                sb.append(c);
                i++;
                while (i < n && t.charAt(i) != c && t.charAt(i) != '\n') {
                    if (t.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(t.charAt(i++));
                    }
                    sb.append(t.charAt(i++));
                }
                if (i < n && t.charAt(i) == c) {
                    sb.append(c);
                    i++;
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // удаление строк package и import, один проход
    private static String removePackageAndImports(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int end = t.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1;
            int s = pos;
            while (s < next && t.charAt(s) < 33) {
                s++;
            }
            if (!(t.startsWith("package ", s) || t.startsWith("import ", s))) {
                sb.append(t, pos, next);
            }
            pos = next;
        }
        return sb.toString();
    }

    // последовательности символов с кодом < 33 -> один пробел, затем trim
    private static char[] normalize(String t) {
        StringBuilder sb = new StringBuilder(t.length());
        boolean space = false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space && sb.length() > 0) {
                    sb.append(' ');
                }
                space = false;
                sb.append(c);
            }
        }
        char[] res = new char[sb.length()];
        sb.getChars(0, res.length, res, 0);
        return res;
    }

    // true, если расстояние Левенштейна <= LIMIT.
    // Считается только полоса шириной 2*LIMIT+1 вокруг диагонали, O(n * LIMIT),
    // с досрочным выходом, когда минимум в строке уже больше LIMIT.
    private static boolean isCopy(char[] a, char[] b) {
        if (a.length > b.length) {
            char[] tmp = a;
            a = b;
            b = tmp;
        }
        int n = a.length;
        int m = b.length;
        if (m - n > LIMIT) {
            return false;
        }
        int[] prev = new int[m + 2];
        int[] cur = new int[m + 2];
        for (int j = 0; j <= Math.min(m, LIMIT); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - LIMIT);
            int hi = Math.min(m, i + LIMIT);
            if (i + LIMIT <= m) {
                prev[i + LIMIT] = INF; // вне полосы предыдущей строки
            }
            cur[lo - 1] = (lo == 1) ? i : INF;
            int rowMin = cur[lo - 1];
            char ca = a[i - 1];
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b[j - 1] ? 0 : 1);
                int del = prev[j] + 1;
                int ins = cur[j - 1] + 1;
                if (del < v) {
                    v = del;
                }
                if (ins < v) {
                    v = ins;
                }
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (rowMin > LIMIT) {
                return false;
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[m] <= LIMIT;
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Doc> docList = new ArrayList<>();

        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (!file.toString().endsWith(".java")) {
                    return FileVisitResult.CONTINUE;
                }
                try {
                    String text = readFile(file);
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        return FileVisitResult.CONTINUE;
                    }
                    text = removeComments(text);
                    text = removePackageAndImports(text);
                    docList.add(new Doc(root.relativize(file).toString(), normalize(text)));
                } catch (IOException e) {
                    // нечитаемые файлы пропускаем
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        // сортировка по длине: сравнивать нужно только тексты с разницей длин <= LIMIT
        docList.sort((x, y) -> Integer.compare(x.text.length, y.text.length));
        Doc[] docs = docList.toArray(new Doc[0]);
        int n = docs.length;

        @SuppressWarnings("unchecked")
        List<Integer>[] forward = new List[n];

        // для каждого i сравниваем с более длинными j в окне по длине (параллельно)
        IntStream.range(0, n).parallel().forEach(i -> {
            List<Integer> found = new ArrayList<>();
            char[] a = docs[i].text;
            for (int j = i + 1; j < n; j++) {
                char[] b = docs[j].text;
                if (b.length - a.length > LIMIT) {
                    break;
                }
                if (a.length == b.length && Arrays.equals(a, b) || isCopy(a, b)) {
                    found.add(j);
                }
            }
            forward[i] = found;
        });

        List<List<Integer>> copies = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            copies.add(new ArrayList<>());
        }
        for (int i = 0; i < n; i++) {
            for (int j : forward[i]) {
                copies.get(i).add(j);
                copies.get(j).add(i);
            }
        }

        // вывод: файлы с копиями по пути лексикографически, копии тоже по пути
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        Arrays.sort(order, (x, y) -> docs[x].path.compareTo(docs[y].path));

        StringBuilder out = new StringBuilder();
        for (int idx : order) {
            List<Integer> list = copies.get(idx);
            if (list.isEmpty()) {
                continue;
            }
            list.sort((x, y) -> docs[x].path.compareTo(docs[y].path));
            out.append(docs[idx].path).append('\n');
            for (int c : list) {
                out.append(docs[c].path).append('\n');
            }
        }
        System.out.print(out);
    }
}