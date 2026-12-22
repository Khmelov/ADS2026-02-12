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

public class SourceScannerA {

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

      String cleaned = removePackageAndImports(content);

      cleaned = trimControlChars(cleaned);

      int sizeInBytes = cleaned.getBytes(StandardCharsets.UTF_8).length;
      String relativePath = srcPath.relativize(file).toString();

      results.add(new FileInfo(sizeInBytes, relativePath));
    } catch (IOException e) {
    }
  }

  private static String removePackageAndImports(String text) {
    StringBuilder sb = new StringBuilder(text.length());
    int n = text.length();
    int i = 0;

    while (i < n) {
      int lineEnd = text.indexOf('\n', i);
      int nextLineStart = (lineEnd == -1) ? n : lineEnd + 1;

      int trimmedStart = i;
      while (trimmedStart < nextLineStart && text.charAt(trimmedStart) <= ' ') {
        trimmedStart++;
      }

      boolean isPackage = text.startsWith("package", trimmedStart) &&
          (trimmedStart + 7 < n && text.charAt(trimmedStart + 7) <= ' ');
      boolean isImport = text.startsWith("import", trimmedStart) &&
          (trimmedStart + 6 < n && text.charAt(trimmedStart + 6) <= ' ');

      if (!isPackage && !isImport) {
        sb.append(text, i, nextLineStart);
      }

      i = nextLineStart;
    }
    return sb.toString();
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
}