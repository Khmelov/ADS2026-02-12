package by.it.group551003.kardash.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerC {

    public static void main(String[] args) {
        String absoluteSrcDir = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcRoot = Paths.get(absoluteSrcDir);

        // Map для хранения: Путь файла -> Очищенный текст
        Map<String, String> fileContents = new LinkedHashMap<>();

        try (Stream<Path> paths = Files.walk(srcRoot)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            byte[] rawBytes = Files.readAllBytes(path);

                            // Настройка декодера для корректной обработки ошибок (MalformedInputException)
                            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(CodingErrorAction.REPLACE)
                                    .onUnmappableCharacter(CodingErrorAction.REPLACE);

                            String content = decoder.decode(ByteBuffer.wrap(rawBytes)).toString();

                            // Пропуск тестов
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            // Очистка текста
                            String cleaned = cleanCode(content);

                            if (!cleaned.isEmpty()) {
                                fileContents.put(path.toString(), cleaned);
                            }

                        } catch (IOException e) {
                            // Игнорируем ошибки чтения, так как требуется только чтение без падений
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // Получаем список путей и сортируем их лексикографически
        List<String> filePaths = new ArrayList<>(fileContents.keySet());
        Collections.sort(filePaths);

        // Множество для отслеживания уже выведенных файлов (чтобы не дублировать группы)
        Set<String> printedFiles = new HashSet<>();

        for (int i = 0; i < filePaths.size(); i++) {
            String path1 = filePaths.get(i);

            // Если файл уже был частью какой-то группы копий, пропускаем его как источник
            if (printedFiles.contains(path1)) {
                continue;
            }

            String text1 = fileContents.get(path1);
            List<String> copies = new ArrayList<>();

            for (int j = i + 1; j < filePaths.size(); j++) {
                String path2 = filePaths.get(j);

                // Если файл уже найден как копия другого, пропускаем
                if (printedFiles.contains(path2)) {
                    continue;
                }

                String text2 = fileContents.get(path2);

                // Оптимизация: если разница в длине >= 10, расстояние Левенштейна точно >= 10
                if (Math.abs(text1.length() - text2.length()) >= 10) {
                    continue;
                }

                int distance = levenshteinDistance(text1, text2);

                if (distance < 10) {
                    copies.add(path2);
                    printedFiles.add(path2);
                }
            }

            // Если найдены копии, выводим группу
            if (!copies.isEmpty()) {
                printedFiles.add(path1);
                System.out.println(path1);
                for (String copyPath : copies) {
                    System.out.println(copyPath);
                }
            }
        }
    }

    private static String cleanCode(String code) {
        StringBuilder sb = new StringBuilder(code.length());

        boolean inBlockComment = false;
        boolean inLineComment = false;
        boolean inString = false;
        boolean inChar = false;

        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            char next = (i + 1 < code.length()) ? code.charAt(i + 1) : '\0';

            // Обработка состояний внутри комментариев
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++; // пропускаем '/'
                }
                continue;
            }
            if (inLineComment) {
                if (c == '\n' || c == '\r') {
                    inLineComment = false;
                    // newline обрабатывается ниже как обычный символ (может стать пробелом)
                } else {
                    continue;
                }
            }

            // Обработка строковых и символьных литералов (чтобы не удалить комментарии внутри них)
            if (inString) {
                if (c == '\\' && next != '\0') {
                    sb.append(' '); // экранированная последовательность заменяется на пробел позже или сейчас
                    sb.append(' ');
                    i++;
                } else if (c == '"') {
                    inString = false;
                    sb.append(' ');
                } else {
                    sb.append(c);
                }
                continue;
            }
            if (inChar) {
                if (c == '\\' && next != '\0') {
                    sb.append(' ');
                    sb.append(' ');
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                    sb.append(' ');
                } else {
                    sb.append(c);
                }
                continue;
            }

            // Определение начала конструкций
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }
            if (c == '/' && next == '/') {
                inLineComment = true;
                i++;
                continue;
            }
            if (c == '"') {
                inString = true;
                sb.append(' ');
                continue;
            }
            if (c == '\'') {
                inChar = true;
                sb.append(' ');
                continue;
            }

            // Удаление package и import
            // Проверяем начало слова аккуратно
            if (c == 'p' && startsWithWord(code, i, "package")) {
                // Пропускаем до конца строки или точки с запятой
                while (i < code.length() && code.charAt(i) != ';' && code.charAt(i) != '\n') {
                    i++;
                }
                if (i < code.length() && code.charAt(i) == ';') i++;
                continue;
            }
            if (c == 'i' && startsWithWord(code, i, "import")) {
                while (i < code.length() && code.charAt(i) != ';' && code.charAt(i) != '\n') {
                    i++;
                }
                if (i < code.length() && code.charAt(i) == ';') i++;
                continue;
            }

            // Замена символов < 33 на пробел
            if (c < 33) {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }

        return sb.toString().trim();
    }

    private static boolean startsWithWord(String s, int index, String word) {
        if (index + word.length() > s.length()) return false;
        if (!s.substring(index, index + word.length()).equals(word)) return false;

        // Проверка границы слова после ключевого слова
        if (index + word.length() < s.length()) {
            char next = s.charAt(index + word.length());
            // Если следующий символ буква или цифра, то это не ключевое слово, а часть идентификатора
            if (Character.isLetterOrDigit(next) || next == '_') {
                return false;
            }
        }
        return true;
    }

    //Вычисляет расстояние Левенштейна между двумя строками.
    private static int levenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();

        // Оптимизация: используем одномерный массив
        int[] prev = new int[len2 + 1];
        int[] curr = new int[len2 + 1];

        for (int j = 0; j <= len2; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= len1; i++) {
            curr[0] = i;
            char c1 = s1.charAt(i - 1);

            // Флаг для ранней остановки, если минимум в строке уже >= 10
            int minInRow = Integer.MAX_VALUE;

            for (int j = 1; j <= len2; j++) {
                char c2 = s2.charAt(j - 1);
                int cost = (c1 == c2) ? 0 : 1;

                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);

                if (curr[j] < minInRow) minInRow = curr[j];
            }

            // Если минимальное возможное расстояние в этой строке уже >= 10,
            // итоговое расстояние точно будет >= 10. Можно прервать.
            if (minInRow >= 10) {
                return 10; // Возвращаем заведомо большое число
            }

            // Меняем местами массивы
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[len2];
    }
}