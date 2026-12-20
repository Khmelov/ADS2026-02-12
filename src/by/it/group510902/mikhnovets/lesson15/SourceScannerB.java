package by.it.group510902.mikhnovets.lesson15;

import java.io.IOException;

public class SourceScannerB {
    public static void main(String[] args) throws IOException {
        SourceScannerA.printSizes(true);
    }

    static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0;

        while (i < text.length()) {
            int start = i;
            boolean hasContent = false;

            while (i < text.length() && text.charAt(i) != '\r' && text.charAt(i) != '\n') { //идём по символам одной строки
                if (text.charAt(i) > ' ') hasContent = true;
                i++;
            }

            // Сохраняем исходный вид перевода строки, в том числе Windows CRLF.
            if (i < text.length() && text.charAt(i) == '\r') i++;
            if (i < text.length() && text.charAt(i) == '\n') i++;

            if (hasContent) result.append(text, start, i);
        }
        return result.toString();
    }
}