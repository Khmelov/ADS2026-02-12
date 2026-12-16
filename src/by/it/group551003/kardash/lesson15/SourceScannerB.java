package by.it.group551003.kardash.lesson15;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    private static class FileInfo {
        String relativePath;
        int sizeInBytes;

        FileInfo(String relativePath, int sizeInBytes) {
            this.relativePath = relativePath;
            this.sizeInBytes = sizeInBytes;
        }
    }

    public static void main(String[] args) {
        String absoluteSrcDir = System.getProperty("user.dir")
                + java.io.File.separator + "src" + java.io.File.separator;
        Path srcRoot = Paths.get(absoluteSrcDir);

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcRoot)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            byte[] rawBytes = Files.readAllBytes(path);
                            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(CodingErrorAction.REPORT)
                                    .onUnmappableCharacter(CodingErrorAction.REPORT);

                            String content = decoder.decode(ByteBuffer.wrap(rawBytes)).toString();

                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            // Удаляем package, imports и комментарии за O(n) одним проходом
                            StringBuilder cleaned = new StringBuilder(content.length());
                            boolean inBlockComment = false;
                            boolean inLineComment = false;
                            boolean inString = false;
                            boolean inChar = false;

                            for (int i = 0; i < content.length(); i++) {
                                char c = content.charAt(i);
                                char next = (i + 1 < content.length()) ? content.charAt(i + 1) : '\0';

                                if (inBlockComment) {
                                    if (c == '*' && next == '/') {
                                        inBlockComment = false;
                                        i++;
                                    }
                                } else if (inLineComment) {
                                    if (c == '\n' || c == '\r') {
                                        inLineComment = false;
                                        cleaned.append(c);
                                    }
                                } else if (inString) {
                                    if (c == '\\' && next != '\0') {
                                        cleaned.append(c);
                                        cleaned.append(next);
                                        i++;
                                    } else if (c == '"') {
                                        inString = false;
                                        cleaned.append(c);
                                    } else {
                                        cleaned.append(c);
                                    }
                                } else if (inChar) {
                                    if (c == '\\' && next != '\0') {
                                        cleaned.append(c);
                                        cleaned.append(next);
                                        i++;
                                    } else if (c == '\'') {
                                        inChar = false;
                                        cleaned.append(c);
                                    } else {
                                        cleaned.append(c);
                                    }
                                } else {
                                    if (c == '/' && next == '*') {
                                        inBlockComment = true;
                                        i++;
                                    } else if (c == '/' && next == '/') {
                                        inLineComment = true;
                                        i++;
                                    } else if (c == '"') {
                                        inString = true;
                                        cleaned.append(c);
                                    } else if (c == '\'') {
                                        inChar = true;
                                        cleaned.append(c);
                                    } else {
                                        // Проверяем на package и import
                                        if (c == 'p' && content.startsWith("package ", i)) {
                                            while (i < content.length() && content.charAt(i) != ';' && content.charAt(i) != '\n') i++;
                                            if (i < content.length() && content.charAt(i) == ';') i++;
                                            continue;
                                        }
                                        if (c == 'i' && content.startsWith("import ", i)) {
                                            while (i < content.length() && content.charAt(i) != ';' && content.charAt(i) != '\n') i++;
                                            if (i < content.length() && content.charAt(i) == ';') i++;
                                            continue;
                                        }
                                        cleaned.append(c);
                                    }
                                }
                            }

                            String processedText = cleaned.toString();

                            // Удаляем символы с кодом < 33 в начале и конце
                            int start = 0;
                            while (start < processedText.length() && processedText.charAt(start) < 33) start++;

                            int end = processedText.length();
                            while (end > start && processedText.charAt(end - 1) < 33) end--;

                            processedText = processedText.substring(start, end);

                            // Удаляем пустые строки
                            String[] lines = processedText.split("\n", -1);
                            StringBuilder noEmptyLines = new StringBuilder();
                            for (String line : lines) {
                                if (!line.trim().isEmpty()) {
                                    if (noEmptyLines.length() > 0) {
                                        noEmptyLines.append("\n");
                                    }
                                    noEmptyLines.append(line);
                                }
                            }
                            processedText = noEmptyLines.toString();

                            int size = processedText.getBytes(StandardCharsets.UTF_8).length;
                            String relativePath = srcRoot.relativize(path).toString();

                            results.add(new FileInfo(relativePath, size));

                        } catch (CharacterCodingException e) {
                            // Игнорируем MalformedInputException
                        } catch (IOException e) {
                            // Игнорируем ошибки чтения
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort((a, b) -> {
            if (a.sizeInBytes != b.sizeInBytes) {
                return Integer.compare(a.sizeInBytes, b.sizeInBytes);
            }
            return a.relativePath.compareTo(b.relativePath);
        });

        for (FileInfo info : results) {
            System.out.println(info.sizeInBytes + " " + info.relativePath);
        }
    }
}




