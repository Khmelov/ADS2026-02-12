package by.it.group551002.kubarko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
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

    private static class FileData {
        final int size;
        final String relativePath;

        FileData(int size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            System.err.println("Каталог src не найден: " + src);
            return;
        }

        List<FileData> results = new ArrayList<>();

        // Декодер с заменой/игнорированием битых байтов для защиты от MalformedInputException
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            byte[] rawBytes = Files.readAllBytes(path);
                            String content = decoder.decode(ByteBuffer.wrap(rawBytes)).toString();

                            // Исключаем файлы с тестами
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            // Очистка текста за O(n)
                            String processedText = processContent(content);

                            int byteSize = processedText.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(path).toString();

                            results.add(new FileData(byteSize, relPath));
                        } catch (IOException e) {
                            // Игнорируем ошибки чтения отдельных файлов
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Сортировка по размеру, затем лексикографически по пути
        results.sort(Comparator.comparingInt((FileData f) -> f.size)
                .thenComparing(f -> f.relativePath));

        for (FileData data : results) {
            System.out.println(data.size + " " + data.relativePath);
        }
    }

    /**
     * Выполняет все 4 этапа очистки за линейное время O(n):
     * 1. Удаление комментариев (с учётом строк и экранирования).
     * 2. Удаление package и import.
     * 3. Удаление пустых строк.
     * 4. Обрезка символов с кодом < 33 в начале и конце.
     */
    private static String processContent(String text) {
        int len = text.length();
        StringBuilder noComments = new StringBuilder(len);

        // Состояния конечного автомата для удаления комментариев за O(n)
        final int CODE = 0;
        final int LINE_COMMENT = 1;
        final int BLOCK_COMMENT = 2;
        final int STRING_LITERAL = 3;
        final int CHAR_LITERAL = 4;

        int state = CODE;

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case CODE:
                    if (c == '/' && next == '/') {
                        state = LINE_COMMENT;
                        i++; // Пропускаем второй '/'
                    } else if (c == '/' && next == '*') {
                        state = BLOCK_COMMENT;
                        i++; // Пропускаем '*'
                    } else if (c == '"') {
                        state = STRING_LITERAL;
                        noComments.append(c);
                    } else if (c == '\'') {
                        state = CHAR_LITERAL;
                        noComments.append(c);
                    } else {
                        noComments.append(c);
                    }
                    break;

                case LINE_COMMENT:
                    // Однострочный комментарий заканчивается при переводе строки
                    if (c == '\n') {
                        state = CODE;
                        noComments.append(c);
                    }
                    break;

                case BLOCK_COMMENT:
                    if (c == '*' && next == '/') {
                        state = CODE;
                        i++; // Пропускаем '/'
                    } else if (c == '\n') {
                        // Сохраняем переводы строк, чтобы не склеивать соседние строки кода
                        noComments.append(c);
                    }
                    break;

                case STRING_LITERAL:
                    noComments.append(c);
                    if (c == '\\' && next != '\0') {
                        noComments.append(next);
                        i++; // Пропускаем экранированный символ (например, \")
                    } else if (c == '"') {
                        state = CODE;
                    }
                    break;

                case CHAR_LITERAL:
                    noComments.append(c);
                    if (c == '\\' && next != '\0') {
                        noComments.append(next);
                        i++; // Пропускаем экранированный символ (например, \')
                    } else if (c == '\'') {
                        state = CODE;
                    }
                    break;
            }
        }

        // Проход 2 (также за O(n)): убираем package, import и пустые строки
        StringBuilder filtered = new StringBuilder(noComments.length());
        int ncLen = noComments.length();
        int lineStart = 0;

        for (int i = 0; i <= ncLen; i++) {
            if (i == ncLen || noComments.charAt(i) == '\n') {
                // Ищем первый непробельный символ (код > 32) в текущей строке
                int firstNonSpace = lineStart;
                while (firstNonSpace < i && noComments.charAt(firstNonSpace) < 33) {
                    firstNonSpace++;
                }

                // Если firstNonSpace == i, строка пустая (состоит только из символов < 33) -> пропускаем
                if (firstNonSpace < i) {
                    boolean isPackage = startsWith(noComments, firstNonSpace, i, "package");
                    boolean isImport = startsWith(noComments, firstNonSpace, i, "import");

                    if (!isPackage && !isImport) {
                        int lineEnd = (i < ncLen) ? i + 1 : i;
                        filtered.append(noComments, lineStart, lineEnd);
                    }
                }
                lineStart = i + 1;
            }
        }

        // Удаляем символы с кодом < 33 в начале и конце итогового текста
        int start = 0;
        int end = filtered.length();

        while (start < end && filtered.charAt(start) < 33) {
            start++;
        }
        while (end > start && filtered.charAt(end - 1) < 33) {
            end--;
        }

        return filtered.substring(start, end);
    }

    /**
     * Проверяет за O(1), начинается ли срез [offset, limit) с ключевого слова,
     * после которого идёт разделитель (символ <= 32 или конец строки).
     */
    private static boolean startsWith(StringBuilder sb, int offset, int limit, String keyword) {
        int kwLen = keyword.length();
        if (limit - offset < kwLen) {
            return false;
        }
        for (int j = 0; j < kwLen; j++) {
            if (sb.charAt(offset + j) != keyword.charAt(j)) {
                return false;
            }
        }
        // После ключевого слова должен идти пробел/таб/перенос (или конец строки),
        // чтобы случайно не удалить класс с именем, например, PackageHelper
        return (offset + kwLen == limit) || (sb.charAt(offset + kwLen) < 33);
    }
}
