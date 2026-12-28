package by.it.group510901.nekhviadovich.lesson15;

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

    // класс для хранения размера обработанного файла и его относительного пути
    private static class FileInfo {
        final long size;
        final String relativePath;

        FileInfo(long size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        // формируем путь до папки src
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        // проверяем что папка вообще существует
        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<FileInfo> results = new ArrayList<>();

        // рекурсивно идем по всем файлам внутри src
        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        // читаем файл игнорируя ошибки кодировки
                        String content = readFileIgnoringErrors(path);
                        // пропускаем тесты и нечитаемые файлы
                        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                            return;
                        }

                        // чистим код от комментариев заголовков и пустых строк
                        String cleaned = processContent(content);
                        // считаем вес полученной строки в байтах
                        long byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                        String relPath = srcPath.relativize(path).toString();

                        results.add(new FileInfo(byteSize, relPath));
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // сортируем по размеру а при равенстве по пути в алфавитном порядке
        results.sort(Comparator.comparingLong((FileInfo f) -> f.size)
                .thenComparing(f -> f.relativePath));

        // выводим итоговый список в консоль
        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.relativePath);
        }
    }

    private static String readFileIgnoringErrors(Path path) {
        try {
            // считываем сырые байты файла
            byte[] bytes = Files.readAllBytes(path);
            // настраиваем декодер чтобы он пропускал битые символы вместо выброса исключения
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String processContent(String content) {
        // сначала вырезаем все комментарии за один линейный проход
        String noComments = removeComments(content);

        int len = noComments.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        // идем по тексту построчно чтобы убрать package import и пустые строки
        while (i < len) {
            int lineEnd = noComments.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = len;
            } else {
                lineEnd++;
            }

            // проверяем есть ли в строке хоть один видимый символ
            boolean isEmptyLine = true;
            int trimmedStart = -1;

            for (int k = i; k < lineEnd; k++) {
                if (noComments.charAt(k) > ' ') {
                    isEmptyLine = false;
                    trimmedStart = k;
                    break;
                }
            }

            // пустые строки сразу пропускаем
            if (!isEmptyLine) {
                // проверяем начинается ли строка с package или import
                boolean isPackage = noComments.startsWith("package", trimmedStart)
                        && (trimmedStart + 7 < lineEnd && Character.isWhitespace(noComments.charAt(trimmedStart + 7)));
                boolean isImport = noComments.startsWith("import", trimmedStart)
                        && (trimmedStart + 6 < lineEnd && Character.isWhitespace(noComments.charAt(trimmedStart + 6)));

                // добавляем строку в результат если это обычный код
                if (!isPackage && !isImport) {
                    sb.append(noComments, i, lineEnd);
                }
            }

            i = lineEnd;
        }

        // обрезаем управляющие символы и пробелы в начале и конце текста
        int start = 0;
        int end = sb.length();

        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);

        // состояния автомата 0 код 1 строка 2 символ 3 однострочный коммент 4 многострочный коммент
        int state = 0;

        // проходим по всем символам текста за один раз
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case 0:
                    // в обычном коде следим за началом строк символов или комментариев
                    if (c == '"') {
                        state = 1;
                        out.append(c);
                    } else if (c == '\'') {
                        state = 2;
                        out.append(c);
                    } else if (c == '/' && next == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 4;
                        i++;
                    } else {
                        out.append(c);
                    }
                    break;

                case 1:
                    // внутри двойных кавычек ничего не удаляем и учитываем экранирование
                    out.append(c);
                    if (c == '\\' && next != '\0') {
                        out.append(next);
                        i++;
                    } else if (c == '"') {
                        state = 0;
                    }
                    break;

                case 2:
                    // внутри одинарных кавычек тоже сохраняем все символы как есть
                    out.append(c);
                    if (c == '\\' && next != '\0') {
                        out.append(next);
                        i++;
                    } else if (c == '\'') {
                        state = 0;
                    }
                    break;

                case 3:
                    // пропускаем символы однострочного комментария до переноса строки
                    if (c == '\n') {
                        state = 0;
                        // сам перенос оставляем чтобы соседние строки не слиплись в одну
                        out.append(c);
                    }
                    break;

                case 4:
                    // пропускаем все внутри многострочного комментария пока не встретим звездочку со слешем
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    }
                    break;
            }
        }
        return out.toString();
    }
}
