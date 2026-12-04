package by.it.group551001.evtushenko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

  private static final int MAX_DISTANCE = 30;

  private static class FileData {
    final String relativePath;
    final String content;

    FileData(String relativePath, String content) {
      this.relativePath = relativePath;
      this.content = content;
    }
  }

  public static void main(String[] args) {
    String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
    Path srcPath = Paths.get(src);

    if (!Files.exists(srcPath)) {
      return;
    }

    List<FileData> files = new ArrayList<>();

    CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.IGNORE)
        .onUnmappableCharacter(CodingErrorAction.IGNORE);

    try (Stream<Path> walk = Files.walk(srcPath)) {
      walk.filter(Files::isRegularFile)
          .filter(p -> p.toString().endsWith(".java"))
          .forEach(p -> processFile(p, srcPath, decoder, files));
    } catch (IOException e) {
      e.printStackTrace();
    }

    files.sort(Comparator.comparing(f -> f.relativePath));

    int n = files.size();
    boolean[][] isCopy = new boolean[n][n];

    java.util.stream.IntStream.range(0, n).parallel().forEach(i -> {
      String s1 = files.get(i).content;
      int len1 = s1.length();

      for (int j = i + 1; j < n; j++) {
        String s2 = files.get(j).content;
        int len2 = s2.length();

        if (Math.abs(len1 - len2) > MAX_DISTANCE) {
          continue;
        }

        if (len1 == len2 && s1.equals(s2)) {
          isCopy[i][j] = true;
          isCopy[j][i] = true;
          continue;
        }

        if (isWithinLevenshteinThreshold(s1, s2, MAX_DISTANCE)) {
          isCopy[i][j] = true;
          isCopy[j][i] = true;
        }
      }
    });

    StringBuilder output = new StringBuilder();
    for (int i = 0; i < n; i++) {
      boolean hasCopies = false;
      for (int j = 0; j < n; j++) {
        if (isCopy[i][j]) {
          if (!hasCopies) {
            output.append(files.get(i).relativePath).append('\n');
            hasCopies = true;
          }
          output.append(files.get(j).relativePath).append('\n');
        }
      }
    }
    System.out.print(output);
  }

  private static void processFile(Path file, Path srcPath, CharsetDecoder decoder, List<FileData> files) {
    try {
      byte[] bytes = Files.readAllBytes(file);
      decoder.reset();
      CharBuffer charBuffer = decoder.decode(ByteBuffer.wrap(bytes));
      String content = charBuffer.toString();

      if (content.contains("@Test") || content.contains("org.junit.Test")) {
        return;
      }

      String cleaned = removeCommentsPackageAndImports(content);

      cleaned = normalizeWhitespace(cleaned);

      String relativePath = srcPath.relativize(file).toString();
      files.add(new FileData(relativePath, cleaned));
    } catch (IOException e) {
    }
  }

  private static String removeCommentsPackageAndImports(String text) {
    int n = text.length();
    StringBuilder noComments = new StringBuilder(n);

    int state = 0;
    int i = 0;

    while (i < n) {
      char c = text.charAt(i);
      char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

      if (state == 0) {
        if (c == '"') {
          state = 1;
          noComments.append(c);
        } else if (c == '\'') {
          state = 2;
          noComments.append(c);
        } else if (c == '/' && next == '/') {
          state = 3;
          i++;
        } else if (c == '/' && next == '*') {
          state = 4;
          i++;
        } else {
          noComments.append(c);
        }
      } else if (state == 1) {
        noComments.append(c);
        if (c == '\\' && i + 1 < n) {
          noComments.append(next);
          i++;
        } else if (c == '"') {
          state = 0;
        }
      } else if (state == 2) {
        noComments.append(c);
        if (c == '\\' && i + 1 < n) {
          noComments.append(next);
          i++;
        } else if (c == '\'') {
          state = 0;
        }
      } else if (state == 3) {
        if (c == '\n') {
          state = 0;
          noComments.append(c);
        }
      } else if (state == 4) {
        if (c == '*' && next == '/') {
          state = 0;
          i++;
        }
      }
      i++;
    }

    String cleanText = noComments.toString();
    StringBuilder result = new StringBuilder(cleanText.length());
    int len = cleanText.length();
    int idx = 0;

    while (idx < len) {
      int lineEnd = cleanText.indexOf('\n', idx);
      int nextLineStart = (lineEnd == -1) ? len : lineEnd + 1;

      int trimmedStart = idx;
      while (trimmedStart < nextLineStart && cleanText.charAt(trimmedStart) <= ' ') {
        trimmedStart++;
      }

      boolean isPackage = cleanText.startsWith("package", trimmedStart) &&
          (trimmedStart + 7 < len && cleanText.charAt(trimmedStart + 7) <= ' ');
      boolean isImport = cleanText.startsWith("import", trimmedStart) &&
          (trimmedStart + 6 < len && cleanText.charAt(trimmedStart + 6) <= ' ');

      if (!isPackage && !isImport) {
        result.append(cleanText, idx, nextLineStart);
      }

      idx = nextLineStart;
    }

    return result.toString();
  }

  private static String normalizeWhitespace(String text) {
    int n = text.length();
    StringBuilder sb = new StringBuilder(n);
    boolean inWhitespace = true;

    for (int i = 0; i < n; i++) {
      char c = text.charAt(i);
      if (c < 33) {
        if (!inWhitespace) {
          sb.append(' ');
          inWhitespace = true;
        }
      } else {
        sb.append(c);
        inWhitespace = false;
      }
    }

    if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') {
      sb.setLength(sb.length() - 1);
    }

    return sb.toString();
  }

  private static boolean isWithinLevenshteinThreshold(String s1, String s2, int threshold) {
    int n = s1.length();
    int m = s2.length();

    if (Math.abs(n - m) > threshold) {
      return false;
    }

    if (n > m) {
      String tmpStr = s1; s1 = s2; s2 = tmpStr;
      int tmpLen = n; n = m; m = tmpLen;
    }

    int[] prev = new int[n + 1];
    int[] curr = new int[n + 1];

    int boundary = Math.min(n, threshold) + 1;
    for (int i = 0; i < boundary; i++) {
      prev[i] = i;
    }
    Arrays.fill(prev, boundary, prev.length, Integer.MAX_VALUE);
    Arrays.fill(curr, Integer.MAX_VALUE);

    for (int j = 1; j <= m; j++) {
      char rightJ = s2.charAt(j - 1);
      curr[0] = j;

      int min = Math.max(1, j - threshold);
      int max = (j > Integer.MAX_VALUE - threshold) ? n : Math.min(n, j + threshold);

      if (min > max) {
        return false;
      }

      if (min > 1) {
        curr[min - 1] = Integer.MAX_VALUE;
      }
      int minRowCost = Integer.MAX_VALUE;
      for (int i = min; i <= max; i++) {
        int cost = (s1.charAt(i - 1) == rightJ) ? 0 : 1;
        int del = (prev[i] == Integer.MAX_VALUE) ? Integer.MAX_VALUE : prev[i] + 1;
        int ins = (curr[i - 1] == Integer.MAX_VALUE) ? Integer.MAX_VALUE : curr[i - 1] + 1;
        int sub = (prev[i - 1] == Integer.MAX_VALUE) ? Integer.MAX_VALUE : prev[i - 1] + cost;
        int cell = Math.min(Math.min(del, ins), sub);
        curr[i] = cell;
        if (cell < minRowCost) {
          minRowCost = cell;
        }
      }
      if (minRowCost > threshold) {
        return false;
      }
      int[] swap = prev;
      prev = curr;
      curr = swap;
    }
    return prev[n] <= threshold;
  }
}