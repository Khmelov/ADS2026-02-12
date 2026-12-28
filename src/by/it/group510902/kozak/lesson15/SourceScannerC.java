package by.it.group510902.kozak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    // Тексты считаем копиями, если правок меньше 10
    static final int LIMIT = 10;

    // Массивы для расстояния Левенштейна. Создаём один раз и переиспользуем,
    // чтобы не создавать новые массивы для каждой пары файлов
    static int[] prev = new int[0];
    static int[] cur = new int[0];

    // Один файл: путь, обработанный текст и список его копий
    static class Item {
        String path;
        String text;
        List<Item> copies = new ArrayList<>();

        Item(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        // Находим все .java файлы (только чтение)
        List<Path> files = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(srcPath)) {
            stream.filter(p -> p.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .forEach(files::add);
        }

        List<Item> items = new ArrayList<>();
        for (Path file : files) {
            String text = readText(file);

            // Тесты пропускаем
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            text = removePackageAndImports(text);
            text = removeComments(text);
            text = collapseSpaces(text);
            text = text.trim();

            String relative = srcPath.relativize(file).toString();
            items.add(new Item(relative, text));
        }

        // Оптимизация 1: сортируем по длине текста.
        // Одна правка меняет длину не больше чем на 1, значит, если длины
        // отличаются на 10 и больше, то это точно не копии
        List<Item> byLength = new ArrayList<>(items);
        byLength.sort((a, b) -> Integer.compare(a.text.length(), b.text.length()));

        for (int i = 0; i < byLength.size(); i++) {
            Item a = byLength.get(i);
            for (int j = i + 1; j < byLength.size(); j++) {
                Item b = byLength.get(j);
                if (b.text.length() - a.text.length() >= LIMIT) {
                    break; // дальше тексты только длиннее, можно не смотреть
                }
                // Оптимизация 2: каждую пару проверяем один раз,
                // а результат записываем сразу обоим файлам
                if (isCopy(a.text, b.text)) {
                    a.copies.add(b);
                    b.copies.add(a);
                }
            }
        }

        // Вывод: файлы по пути, копии тоже по пути
        items.sort((a, b) -> a.path.compareTo(b.path));
        StringBuilder out = new StringBuilder();
        for (Item item : items) {
            if (item.copies.isEmpty()) {
                continue;
            }
            item.copies.sort((a, b) -> a.path.compareTo(b.path));
            out.append(item.path).append('\n');
            for (Item copy : item.copies) {
                out.append(copy.path).append('\n');
            }
            out.append('\n'); // пустая строка между группами
        }
        System.out.print(out);
    }

    // Читает файл и корректно обрабатывает MalformedInputException:
    // пробуем кодировки по очереди, плохие байты не заменяем, а ловим ошибку
    static String readText(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);

        Charset[] charsets = {
                StandardCharsets.UTF_8,
                Charset.forName("windows-1251"),
                StandardCharsets.ISO_8859_1   // принимает любые байты
        };

        for (Charset cs : charsets) {
            try {
                return cs.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
            } catch (CharacterCodingException e) {
                // MalformedInputException - наследник этого исключения,
                // кодировка не подошла, пробуем следующую
            }
        }
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    // Удаляет строки package и import за один проход
    static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder();
        int start = 0;
        int n = text.length();

        while (start < n) {
            int end = text.indexOf('\n', start);
            if (end == -1) {
                end = n - 1;
            }
            String line = text.substring(start, end + 1);
            if (!isPackageOrImport(line)) {
                result.append(line);
            }
            start = end + 1;
        }
        return result.toString();
    }

    static boolean isPackageOrImport(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) < 33) {
            i++;
        }
        return startsWithWord(line, i, "package") || startsWithWord(line, i, "import");
    }

    static boolean startsWithWord(String line, int pos, String word) {
        if (!line.startsWith(word, pos)) {
            return false;
        }
        int next = pos + word.length();
        return next < line.length() && line.charAt(next) < 33;
    }

    // Удаляет комментарии за один проход: O(n).
    // Строки, символы и текстовые блоки копируем целиком,
    // чтобы "//" внутри строки не считался комментарием
    static String removeComments(String text) {
        StringBuilder result = new StringBuilder();
        int n = text.length();
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (text.startsWith("\"\"\"", i)) {
                // текстовый блок """ ... """
                int j = i + 3;
                while (j < n && !text.startsWith("\"\"\"", j)) {
                    if (text.charAt(j) == '\\') {
                        j++;
                    }
                    j++;
                }
                j = Math.min(n, j + 3);
                result.append(text, i, j);
                i = j;

            } else if (c == '"' || c == '\'') {
                // строка или символ
                int j = i + 1;
                while (j < n && text.charAt(j) != c && text.charAt(j) != '\n') {
                    if (text.charAt(j) == '\\') {
                        j++;
                    }
                    j++;
                }
                j = Math.min(n, j + 1);
                result.append(text, i, j);
                i = j;

            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                // однострочный комментарий: до конца строки
                i += 2;
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }

            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                // многострочный комментарий: до */
                i += 2;
                while (i < n && !(text.charAt(i) == '*' && i + 1 < n && text.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;

            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    // Заменяет каждую последовательность символов с кодом < 33 на один пробел
    static String collapseSpaces(String text) {
        StringBuilder result = new StringBuilder();
        boolean inSpaces = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inSpaces) {
                    result.append(' ');
                    inSpaces = true;
                }
            } else {
                result.append(c);
                inSpaces = false;
            }
        }
        return result.toString();
    }

    // Проверяет, что расстояние Левенштейна между a и b меньше LIMIT.
    // Полное расстояние не считаем - нам нужно знать только "меньше 10 или нет"
    static boolean isCopy(String a, String b) {
        int k = LIMIT - 1; // максимально допустимое число правок
        int la = a.length();
        int lb = b.length();

        if (Math.abs(la - lb) > k) {
            return false;
        }

        // Оптимизация 3: отрезаем общее начало и общий конец.
        // Для похожих файлов от текста остаётся совсем маленький кусок
        int start = 0;
        while (start < la && start < lb && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        int endA = la;
        int endB = lb;
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }

        int n = endA - start; // длина оставшегося куска a
        int m = endB - start; // длина оставшегося куска b

        if (n == 0 || m == 0) {
            return n + m <= k; // осталась только вставка или удаление
        }

        if (prev.length < m + 1) {
            prev = new int[m + 1];
            cur = new int[m + 1];
        }

        // Оптимизация 4: считаем не всю таблицу, а только полосу шириной
        // 2*k+1 около диагонали: клетки дальше k от диагонали
        // всё равно дадут расстояние больше k. Это O(n*k) вместо O(n*m).
        // Значения, которые >= LIMIT, заменяем на LIMIT (это "слишком далеко")
        int tooFar = LIMIT;

        // нулевая строка таблицы: расстояние от пустой строки
        int init = Math.min(m, k + 1);
        for (int j = 0; j <= init; j++) {
            prev[j] = Math.min(j, tooFar);
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - k);
            int to = Math.min(m, i + k);

            // клетка слева от полосы
            if (from == 1) {
                cur[0] = Math.min(i, tooFar);
            } else {
                cur[from - 1] = tooFar;
            }

            char ca = a.charAt(start + i - 1);
            int rowMin = tooFar;

            for (int j = from; j <= to; j++) {
                int cost = (ca == b.charAt(start + j - 1)) ? 0 : 1;
                int v = prev[j - 1] + cost;      // замена
                int del = prev[j] + 1;           // удаление
                int ins = cur[j - 1] + 1;        // вставка
                if (del < v) {
                    v = del;
                }
                if (ins < v) {
                    v = ins;
                }
                if (v > tooFar) {
                    v = tooFar;
                }
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }

            // Оптимизация 5: если во всей строке уже >= 10 правок,
            // то и в конце будет не меньше, можно остановиться
            if (rowMin >= tooFar) {
                return false;
            }

            // клетка справа от полосы, её прочитает следующая строка
            if (to < m) {
                cur[to + 1] = tooFar;
            }

            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }

        return prev[m] < LIMIT;
    }
}