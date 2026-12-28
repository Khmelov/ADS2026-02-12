package lesson15;

import java.io.IOException;
import java.util.*;

public class SourceScannerB {
    static String removeComments(String text) {
        StringBuilder result = new StringBuilder();
        int i = 0, n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') i++;
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                i = Math.min(i + 2, n);
            } else if (c == '"' || c == '\'') {
                char quote = c;
                boolean block = c == '"' && text.startsWith("\"\"\"", i);
                int width = block ? 3 : 1;
                result.append(text, i, i + width);
                i += width;
                while (i < n) {
                    char current = text.charAt(i);
                    if (current == '\\' && i + 1 < n) {
                        result.append(text, i, i + 2);
                        i += 2;
                    } else if (block && text.startsWith("\"\"\"", i)) {
                        result.append("\"\"\"");
                        i += 3;
                        break;
                    } else {
                        result.append(current);
                        i++;
                        if (!block && current == quote) break;
                    }
                }
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder();
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].isBlank()) {
                result.append(lines[i]);
                if (i < lines.length - 1) result.append('\n');
            }
        }
        return SourceScannerA.trimEdges(result.toString());
    }

    public static void main(String[] args) throws IOException {
        List<SourceScannerA.Source> result = new ArrayList<>();
        for (SourceScannerA.Source file : SourceScannerA.readSources()) {
            String text = SourceScannerA.removeImports(file.text);
            text = removeComments(text);
            text = SourceScannerA.trimEdges(text);
            text = removeEmptyLines(text);
            result.add(new SourceScannerA.Source(file.path, text));
        }
        SourceScannerA.printSizes(result);
    }
}
//дополнительно удаляю комментарии и пустые строки.