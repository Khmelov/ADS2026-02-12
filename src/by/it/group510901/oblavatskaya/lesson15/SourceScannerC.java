package by.it.group510901.oblavatskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    // Порог: если расстояние Левенштейна < 10 — считаем файлы копиями.
    private static final int COPY_LIMIT = 10;

    // Обёртка над файлом: путь + нормализованный текст в виде char[].
    static class FileEntry {
        final String path;    // путь относительно src
        final char[] chars;   // нормализованный текст

        FileEntry(String path, char[] chars) {
            this.path = path;
            this.chars = chars;
        }
    }

    public static void main(String[] args) {
        // Путь к каталогу src.
        String srcStr = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path src = Path.of(srcStr);
        // Если src нет — выходим.
        if (!Files.isDirectory(src)) {
            return;
        }

        // Список всех обработанных файлов.
        List<FileEntry> files = new ArrayList<>();

        // Рекурсивный обход src; try-with-resources закрывает поток.
        try (Stream<Path> walk = Files.walk(src)) {
            walk
                    // Только обычные .java-файлы.
                    .filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        // битые UTF-8 игнорируются
                        String raw = readUtf8Safe(p);
                        // Пропускаем нечитаемые и тестовые файлы.
                        if (raw == null || raw.contains("@Test") || raw.contains("org.junit.Test")) {
                            return;
                        }

                        String noPkgImp = removePackageAndImports(raw);
                        String noComments = removeComments(noPkgImp);
                        String normalized = collapseBelow33ToSpace(noComments).trim();

                        // Сохраняем путь + char[] нормализованного текста.
                        files.add(new FileEntry(src.relativize(p).toString(), normalized.toCharArray()));
                    });
        } catch (IOException ignored) {
            // Если обход упал — просто продолжаем с тем, что успели собрать.
        }

        // Сортируем файлы лексикографически по пути
        files.sort(Comparator.comparing(f -> f.path));

        int n = files.size();
        StringBuilder out = new StringBuilder();

        // Для каждого файла ищем копии среди всех остальных.
        for (int i = 0; i < n; i++) {
            FileEntry current = files.get(i);
            List<String> copies = null; // список копий

            for (int j = 0; j < n; j++) {
                if (i == j) {
                    continue;  // файл не копия сам себе
                }
                FileEntry other = files.get(j);
                // Проверяем «похожесть»: если расстояние < COPY_LIMIT — это копия.
                if (isCopy(current.chars, other.chars)) {
                    if (copies == null) {
                        copies = new ArrayList<>();
                    }
                    copies.add(other.path);
                }
            }

            // Если копии есть — выводим путь файла и затем пути копий.
            if (copies != null) {
                out.append(current.path).append('\n');
                for (String copyPath : copies) {
                    out.append(copyPath).append('\n');
                }
            }
        }

        // Печатаем только если что-то накопили.
        if (out.length() > 0) {
            System.out.print(out);
        }
    }

    // Читает файл как UTF-8, игнорируя некорректные байты (не падаем на MalformedInputException).
    private static String readUtf8Safe(Path path) {
        try {
            // Читаем все байты файла.
            byte[] bytes = Files.readAllBytes(path);
            // Декодер с игнор
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            // Декодируем и возвращаем строку.
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            // Файл не читается — null.
            return null;
        }
    }

    // Удаляет строки package и import за O(n).
    private static String removePackageAndImports(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int pos = 0;

        while (pos < len) {
            // Конец текущей строки.
            int lineEnd = text.indexOf('\n', pos);
            if (lineEnd == -1) {
                lineEnd = len;
            }

            // Пропускаем ведущие пробелы/табы, чтобы найти первое «значимое» слово строки.
            int i = pos;
            while (i < lineEnd && text.charAt(i) <= ' ') {
                i++;
            }

            // Проверяем, начинается ли строка со слова
            boolean isPkg = startsWithWord(text, i, lineEnd, "package");
            boolean isImp = startsWithWord(text, i, lineEnd, "import");

            // Если нет — копируем строку в результат.
            if (!isPkg && !isImp) {
                sb.append(text, pos, lineEnd);
                // '\n' добавляем, только если это не последняя строка.
                if (lineEnd < len) {
                    sb.append('\n');
                }
            }
            // Переходим к началу следующей строки.
            pos = (lineEnd < len) ? lineEnd + 1 : len;
        }
        return sb.toString();
    }

    // Проверяет, что в s[start, end) стоит слово word как отдельный токен.
    private static boolean startsWithWord(String s, int start, int end, String word) {
        int wLen = word.length();
        // Если слово не помещается в строку — не подходит.
        if (start + wLen > end) {
            return false;
        }
        // Сравниваем подстроку с word без выделения памяти.
        if (!s.regionMatches(start, word, 0, wLen)) {
            return false;
        }
        // Если слово занимает строку целиком — это директива.
        if (start + wLen == end) {
            return true;
        }
        // Если следующий символ — не часть Java-идентификатора, значит word отдельный.
        return !Character.isJavaIdentifierPart(s.charAt(start + wLen));
    }

    // Удаляет однострочные и многострочные комментарии за O(n).
    // Конечный автомат: код / строка / символ / //-комментарий / /*-комментарий.
    private static String removeComments(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        while (i < len) {
            char c = text.charAt(i);
            // Следующий символ или '\0' на границе — для проверки "//", "/*", "*/", escape.
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            if (inLineComment) {
                // Внутри //-комментария: ждём '\n'.
                if (c == '\n') {
                    inLineComment = false;
                    sb.append(c);  // '\n' сохраняем, чтобы строки не склеились
                }
                i++;
            } else if (inBlockComment) {
                // Внутри /* ... */: ищем "*/".
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    i++;
                }
            } else if (inString) {
                // Внутри строкового литерала: копируем всё как есть.
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    // Escape: копируем и следующий символ (\" не закрывает строку).
                    sb.append(next);
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = false;
                    }
                    i++;
                }
            } else if (inChar) {
                // Внутри символьного литерала — аналогично строке.
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    sb.append(next);
                    i += 2;
                } else {
                    if (c == '\'') {
                        inChar = false;
                    }
                    i++;
                }
            } else {
                // Обычный код: проверяем начало комментария.
                if (c == '/' && next == '/') {
                    inLineComment = true;
                    i += 2;
                } else if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i += 2;
                } else {
                    // Кавычки переводят в состояние строки/символа.
                    if (c == '"') {
                        inString = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                    sb.append(c);
                    i++;
                }
            }
        }
        return sb.toString();
    }

    // Заменяет все последовательности символов с кодом < 33 на один пробел.
    private static String collapseBelow33ToSpace(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        boolean lastWasSpace = false;  // флаг: предыдущий символ уже был заменён на пробел

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                // Символ «управляющий»: заменяем на пробел, но только если предыдущий не был пробелом.
                if (!lastWasSpace) {
                    sb.append(' ');
                    lastWasSpace = true;
                }
            } else {
                // Обычный символ — копируем как есть, сбрасываем флаг.
                sb.append(c);
                lastWasSpace = false;
            }
        }
        return sb.toString();
    }

    // Быстрая проверка «являются ли a и b копиями» (расстояние < COPY_LIMIT).
    private static boolean isCopy(char[] a, char[] b) {
        // Отсев по длине: каждая правка меняет длину максимум на 1,
        if (Math.abs(a.length - b.length) >= COPY_LIMIT) {
            return false;
        }
        return levenshteinBounded(a, b, COPY_LIMIT) < COPY_LIMIT;
    }

    // Bounded Levenshtein с отсечением общего префикса/суффикса и диагональной полосой.
    // Возвращает min(реальное_расстояние, limit).
    private static int levenshteinBounded(char[] a, char[] b, int limit) {
        int n = a.length;
        int m = b.length;

        // 1. Отсекаем общий префикс — эти символы не дают правок.
        int start = 0;
        int minLen = Math.min(n, m);
        while (start < minLen && a[start] == b[start]) {
            start++;
        }

        // 2. Отсекаем общий суффикс (двигаясь с конца до start).
        int endA = n - 1;
        int endB = m - 1;
        while (endA >= start && endB >= start && a[endA] == b[endB]) {
            endA--;
            endB--;
        }

        // Длины «середин», которые реально надо сравнивать.
        int lenA = endA - start + 1;
        int lenB = endB - start + 1;

        // Если разница длин середин >= limit — расстояние заведомо >= limit.
        if (Math.abs(lenA - lenB) >= limit) {
            return limit;
        }
        // Если одна середина пустая — расстояние = длина другой (обрезаем по limit).
        if (lenA == 0) {
            return Math.min(lenB, limit);
        }
        if (lenB == 0) {
            return Math.min(lenA, limit);
        }

        // 3. Для экономии памяти делаем lenA <= lenB:
        // тогда во внутреннем массиве будет длина lenB+1, а внешний цикл — короче.
        if (lenA > lenB) {
            char[] tmpArr = a;
            a = b;
            b = tmpArr;

            int tmpLen = lenA;
            lenA = lenB;
            lenB = tmpLen;

            int tmpEndB = endB;
            endB = endA;
            endA = tmpEndB;
            // start остаётся тем же — общий префикс одинаков для a и b.
        }

        // Два массива для динамики: prev (строка i-1) и curr (строка i).
        int[] prev = new int[lenB + 1];
        int[] curr = new int[lenB + 1];

        // Базовая строка: расстояние от пустой строки до b[0..j) = j.
        for (int j = 0; j <= lenB; j++) {
            prev[j] = j;
        }

        // Проходим по строкам «a».
        for (int i = 1; i <= lenA; i++) {
            curr[0] = i;
            int minInRow = i;  // минимум в текущей строке — для раннего выхода
            char ca = a[start + i - 1];

            // Диагональная полоса: считаем только j в [i-limit, i+limit].
            // Всё вне полосы заведомо >= limit (каждая правка сдвигает на 1).
            int from = Math.max(1, i - limit);
            int to = Math.min(lenB, i + limit);

            // Ячейки левее полосы помечаем как limit (они «бесполезны»).
            if (from > 1) {
                curr[from - 1] = limit;
            }

            for (int j = from; j <= to; j++) {
                // Стоимость замены: 0 если символы равны, иначе 1.
                int cost = (ca == b[start + j - 1]) ? 0 : 1;
                int del = prev[j] + 1;          // удаление
                int ins = curr[j - 1] + 1;      // вставка
                int sub = prev[j - 1] + cost;   // замена
                int val = del < ins ? del : ins;
                if (sub < val) {
                    val = sub;
                }
                curr[j] = val;
                if (val < minInRow) {
                    minInRow = val;
                }
            }

            // Ячейки правее полосы — тоже limit.
            if (to < lenB) {
                curr[to + 1] = limit;
            }

            // Ранний выход: если вся строка >= limit, финальное расстояние тоже >= limit.
            if (minInRow >= limit) {
                return limit;
            }

            // Меняем prev и curr местами (без копирования).
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        // Ответ — правый нижний угол.
        return prev[lenB];
    }
}