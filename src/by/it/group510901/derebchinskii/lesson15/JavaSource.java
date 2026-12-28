package by.it.group510901.derebchinskii.lesson15;

final class JavaSource {
    private static final String TEXT_BLOCK = "\"\"\"";

    static String clean(String source, boolean removeComments) {
        StringBuilder output = new StringBuilder(source.length());
        boolean declaration = false;
        int lineStart = 0;
        for (int i = 0; i < source.length();) {
            char character = source.charAt(i);
            if (source.startsWith("//", i) || source.startsWith("/*", i)) {
                boolean block = source.charAt(i + 1) == '*';
                int end = block ? source.indexOf("*/", i + 2) : lineEnd(source, i + 2);
                end = end < 0 ? source.length() : block ? end + 2 : end;
                if (!declaration) {
                    if (removeComments) {
                        if (output.length() > 0 && output.charAt(output.length() - 1) > ' '
                                && end < source.length() && source.charAt(end) > ' ') output.append(' ');
                        for (int j = i; j < end; j++) {
                            char part = source.charAt(j);
                            if (part == '\r' || part == '\n') {
                                output.append(part);
                                lineStart = output.length();
                            }
                        }
                    } else {
                        output.append(source, i, end);
                        for (int j = end - 1; j >= i; j--) {
                            if (source.charAt(j) == '\n' || source.charAt(j) == '\r') {
                                lineStart = output.length() - (end - j - 1);
                                break;
                            }
                        }
                    }
                }
                i = end;
            } else if (declaration) {
                i++;
                if (character == ';') {
                    declaration = false;
                    int end = i;
                    while (end < source.length()
                            && (source.charAt(end) == ' ' || source.charAt(end) == '\t')) end++;
                    if (end < source.length() && source.charAt(end) == '\r') end++;
                    if (end < source.length() && source.charAt(end) == '\n') end++;
                    i = end;
                }
            } else if (character == '"' || character == '\'') {
                boolean textBlock = source.startsWith(TEXT_BLOCK, i);
                int end = quotedEnd(source, i, textBlock, character);
                output.append(source, i, end);
                i = end;
            } else if (Character.isJavaIdentifierStart(character)) {
                int end = i + 1;
                while (end < source.length() && Character.isJavaIdentifierPart(source.charAt(end))) end++;
                if ((end - i == 7 && source.startsWith("package", i))
                        || (end - i == 6 && source.startsWith("import", i))) {
                    if (isBlank(output, lineStart, output.length())) output.setLength(lineStart);
                    declaration = true;
                } else {
                    output.append(source, i, end);
                }
                i = end;
            } else {
                output.append(character);
                if (character == '\r' || character == '\n') lineStart = output.length();
                i++;
            }
        }
        return trim(output.toString());
    }

    private static int lineEnd(String source, int index) {
        while (index < source.length() && source.charAt(index) != '\r' && source.charAt(index) != '\n') index++;
        return index;
    }

    private static int quotedEnd(String source, int index, boolean textBlock, char quote) {
        index += textBlock ? 3 : 1;
        while (index < source.length()) {
            if (source.charAt(index) == '\\') index = Math.min(source.length(), index + 2);
            else if (textBlock && source.startsWith(TEXT_BLOCK, index)) return index + 3;
            else if (!textBlock && source.charAt(index) == quote) return index + 1;
            else index++;
        }
        return index;
    }

    static String trim(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }

    static String removeBlankLines(String text) {
        StringBuilder compact = new StringBuilder(text.length());
        for (int start = 0; start < text.length();) {
            int end = lineEnd(text, start);
            int next = end;
            if (next < text.length() && text.charAt(next) == '\r') next++;
            if (next < text.length() && text.charAt(next) == '\n') next++;
            if (!isBlank(text, start, end)) compact.append(text, start, next);
            start = next;
        }
        return compact.toString();
    }

    private static boolean isBlank(CharSequence text, int start, int end) {
        for (int i = start; i < end; i++) if (text.charAt(i) >= 33) return false;
        return true;
    }

    static String collapseWhitespace(String text) {
        StringBuilder compact = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character < 33) {
                space = compact.length() > 0;
            } else {
                if (space) compact.append(' ');
                compact.append(character);
                space = false;
            }
        }
        return compact.toString();
    }
}
