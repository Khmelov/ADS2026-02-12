package by.it.group510901.kostykovich.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SourceScannerB {
    public static void main(String[] args) throws IOException {
        List<SourceScannerA.FileSize> sizes = new ArrayList<>();
        SourceScannerA.scanSources((path, source) -> {
            String withoutComments = SourceScannerA.clean(source, true);
            String text = removeBlankLines(withoutComments.trim());
            int bytes = text.getBytes(StandardCharsets.UTF_8).length;
            sizes.add(new SourceScannerA.FileSize(path, bytes));
        });
        SourceScannerA.printSizes(sizes);
    }

    private static String removeBlankLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            boolean hasContent = false;
            int end = start;
            while (end < text.length() && !SourceScannerA.isLineBreak(text.charAt(end))) {
                if (text.charAt(end) >= 33) {
                    hasContent = true;
                }
                end++;
            }
            int next = SourceScannerA.afterLineBreak(text, end);
            if (hasContent) {
                result.append(text, start, next);
            }
            start = next;
        }
        return result.toString();
    }
}
