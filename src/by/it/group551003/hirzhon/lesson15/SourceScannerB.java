package by.it.group551003.hirzhon.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerB {

    private static final ThreadLocal<CharsetDecoder> DECODER = ThreadLocal.withInitial(() ->
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
    );

    private static final class EntryInfo {
        final String relPath;
        final int sizeBytes;

        EntryInfo(String relPath, int sizeBytes) {
            this.relPath = relPath;
            this.sizeBytes = sizeBytes;
        }
    }

    private static String readSafely(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = DECODER.get();
        decoder.reset();
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean inString = false;
        boolean inChar = false;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : 0;

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    sb.append(c);
                }
            } else if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
            } else {
                if (c == '/' && next == '/') {
                    inLineComment = true;
                    i++;
                } else if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i++;
                } else if (c == '"') {
                    inString = true;
                    sb.append(c);
                } else if (c == '\'') {
                    inChar = true;
                    sb.append(c);
                } else {
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    private static boolean hasPrefix(String s, int pos, int end, String pref) {
        return pos + pref.length() <= end && s.regionMatches(pos, pref, 0, pref.length());
    }

    private static String cleanSource(String raw) {
        String noComments = removeComments(raw);
        int n = noComments.length();
        StringBuilder lines = new StringBuilder(n);
        int start = 0;

        for (int i = 0; i <= n; i++) {
            if (i == n || noComments.charAt(i) == '\n') {
                int end = i;
                if (end > start && noComments.charAt(end - 1) == '\r') end--;
                int firstNonSpace = start;
                while (firstNonSpace < end && noComments.charAt(firstNonSpace) <= ' ') {
                    firstNonSpace++;
                }
                boolean isBlank = (firstNonSpace == end);
                boolean isPkgOrImp = !isBlank && (
                        hasPrefix(noComments, firstNonSpace, end, "package ")
                                || hasPrefix(noComments, firstNonSpace, end, "package\t")
                                || hasPrefix(noComments, firstNonSpace, end, "import ")
                                || hasPrefix(noComments, firstNonSpace, end, "import\t")
                );
                if (!isBlank && !isPkgOrImp) {
                    if (lines.length() > 0) lines.append('\n');
                    lines.append(noComments, start, end);
                }
                start = i + 1;
            }
        }

        int lo = 0;
        int hi = lines.length();
        while (lo < hi && lines.charAt(lo) < 33) {
            lo++;
        }
        while (hi > lo && lines.charAt(hi - 1) < 33) {
            hi--;
        }
        return lines.substring(lo, hi);
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Path> javaFiles;

        try (Stream<Path> walk = Files.walk(root)) {
            javaFiles = walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p))
                    .collect(Collectors.toList());
        } catch (IOException ignored) {
            return;
        }

        List<EntryInfo> results = javaFiles.parallelStream()
                .map(p -> {
                    try {
                        String raw = readSafely(p);
                        if (raw.contains("@Test") || raw.contains("org.junit.Test")) return null;
                        String cleaned = cleanSource(raw);
                        int byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                        return new EntryInfo(root.relativize(p).toString(), byteSize);
                    } catch (IOException ignored) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt((EntryInfo e) -> e.sizeBytes)
                        .thenComparing(e -> e.relPath))
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder(results.size() * 64);
        for (EntryInfo e : results) {
            sb.append(e.sizeBytes).append(' ').append(e.relPath).append('\n');
        }
        System.out.print(sb);
    }
}
