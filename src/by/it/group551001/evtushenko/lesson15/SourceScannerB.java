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
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

  private static class FileInfo {
    final int size;
    final String relativePath;

    FileInfo(int size, String relativePath) {
      this.size = size;
      this.relativePath = relativePath;
    }
  }

  public static void main(String[] args) {
    String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
    Path srcPath = Paths.get(src);

    if (!Files.exists(srcPath)) {
      return;
    }

    List<FileInfo> results = new ArrayList<>();

    CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.IGNORE)
        .onUnmappableCharacter(CodingErrorAction.IGNORE);

    try (Stream<Path> walk = Files.walk(srcPath)) {
      walk.filter(Files::isRegularFile)
          .filter(p -> p.toString().endsWith(".java"))
          .forEach(p -> processFile(p, srcPath, decoder, results));
    } catch (IOException e) {
      e.printStackTrace();
    }

    results.sort(Comparator.comparingInt((FileInfo f) -> f.size)
        .thenComparing(f -> f.relativePath));

    for (FileInfo info : results) {
      System.out.println(info.size + " " + info.relativePath);
    }
  }

  private static void processFile(Path file, Path srcPath, CharsetDecoder decoder, List<FileInfo> results) {
    try {
      byte[] bytes = Files.readAllBytes(file);
      decoder.reset();
      CharBuffer charBuffer = decoder.decode(ByteBuffer.wrap(bytes));
      String content = charBuffer.toString();

      if (content.contains("@Test") || content.contains("org.junit.Test")) {
        return;
      }

      String cleaned = removeCommentsPackageAndImports(content);

      cleaned = trimControlChars(cleaned);

      cleaned = removeEmptyLines(cleaned);

      int sizeInBytes = cleaned.getBytes(StandardCharsets.UTF_8).length;
      String relativePath = srcPath.relativize(file).toString();

      results.add(new FileInfo(sizeInBytes, relativePath));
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

  private static String trimControlChars(String text) {
    int start = 0;
    int end = text.length();

    while (start < end && text.charAt(start) < 33) {
      start++;
    }
    while (end > start && text.charAt(end - 1) < 33) {
      end--;
    }

    return text.substring(start, end);
  }

  private static String removeEmptyLines(String text) {
    if (text.isEmpty()) {
      return text;
    }
    StringBuilder sb = new StringBuilder(text.length());
    int len = text.length();
    int i = 0;

    while (i < len) {
      int lineEnd = text.indexOf('\n', i);
      int nextLineStart = (lineEnd == -1) ? len : lineEnd + 1;

      boolean hasContent = false;
      for (int j = i; j < nextLineStart; j++) {
        if (text.charAt(j) >= 33) {
          hasContent = true;
          break;
        }
      }

      if (hasContent) {
        sb.append(text, i, nextLineStart);
      }

      i = nextLineStart;
    }

    return trimControlChars(sb.toString());
  }
}