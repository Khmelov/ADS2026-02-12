package by.it.group551001.belozorchik.lesson15;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    // для хранения пути и уже обработанного текста
    private static class FileText {
        // путь файла
        String path;
        // текст файла после всех преобразований
        String text;

        FileText(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) {
        // кат срц берем от тек кат проги
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        // превращаем строку кат в путь
        Path srcPath = Paths.get(src);
        // сюда все подходящие файлы
        List<Path> files = new ArrayList<>();
        // рекурсивно собираем файлы в кат и во всех подкат
        collectJavaFiles(srcPath, files);

        // сюда пути и уже обработанные тексты
        List<FileText> items = new ArrayList<>();

        // каждый найденный файл
        for (Path file : files) {
            String text = readText(file);
            if (text == null) {
                continue;
            }
            // файлы с тестами не участвуют в обработке
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }
            // удаляем строки пакета и все импорты одним проходом по строкам
            text = removePackageAndImports(text);
            //удаляем все комы одним проходом по символам
            text = removeComments(text);
            // заменяем каждую серию мелких символов одним пробелом
            text = replaceLessThan33Sequences(text);
            // убираем пробелы по краям полученной строки
            text = text.trim();
            String relativePath = srcPath.relativize(file).toString();
            items.add(new FileText(relativePath, text));
        }

        // сортируем файлы по пути - вывод в лексикографическом порядке
        items.sort(Comparator.comparing(item -> item.path));

        // одинаковые тексты объединяем чтобы не сравнивать их повторно
        Map<String, List<Integer>> groupsByText = new HashMap<>();
        for (int i = 0; i < items.size(); i++) {
            groupsByText.computeIfAbsent(items.get(i).text, key -> new ArrayList<>()).add(i);
        }
        // группы сортируем по длине чтобы пропускать неподходящие пары
        List<List<Integer>> groups = new ArrayList<>(groupsByText.values());
        groups.sort(Comparator.comparingInt(group -> items.get(group.get(0)).text.length()));

        // для каждого файла отдельно храним пути его копий
        List<List<String>> copiesByFile = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            copiesByFile.add(new ArrayList<>());
        }

        // файлы внутри каждой группы уже являются точными копиями
        for (List<Integer> group : groups) {
            for (int i : group) {
                for (int j : group) {
                    if (i != j) {
                        copiesByFile.get(i).add(items.get(j).path);
                    }
                }
            }
        }

        // используем одни и те же небольшие массивы для всех сравнений
        int[] previous = new int[21];
        int[] current = new int[21];
        // сравниваем только группы с близкими длинами
        for (int i = 0; i < groups.size(); i++) {
            List<Integer> first = groups.get(i);
            String firstText = items.get(first.get(0)).text;
            for (int j = i + 1; j < groups.size(); j++) {
                List<Integer> second = groups.get(j);
                String secondText = items.get(second.get(0)).text;
                // остальные группы еще длиннее и тоже не подойдут
                if (secondText.length() - firstText.length() >= 10) {
                    break;
                }
                // сравниваем тексты групп только один раз
                if (levenshtein(firstText, secondText, previous, current) < 10) {
                    // все файлы одной группы являются копиями файлов другой
                    for (int firstIndex : first) {
                        for (int secondIndex : second) {
                            copiesByFile.get(firstIndex).add(items.get(secondIndex).path);
                            copiesByFile.get(secondIndex).add(items.get(firstIndex).path);
                        }
                    }
                }
            }
        }

        // печатаем файлы в лексикографическом порядке путей
        for (int i = 0; i < items.size(); i++) {
            // копии текущего файла
            List<String> copies = copiesByFile.get(i);
            // если копий нет то этот файл в вывод не попадает
            if (copies.isEmpty()) {
                continue;
            }
            // сортируем пути копий перед выводом
            copies.sort(String::compareTo);
            // печатаем путь текущего файла
            System.out.println(items.get(i).path);
            // печатаем пути всех его копий по одному в строке
            for (String copy : copies) {
                System.out.println(copy);
            }
        }
    }

    // 1 раз обходит каталог и добавляет только файлы java
    private static void collectJavaFiles(Path dir, List<Path> files) {
        // каталога нет
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            // файлы с нужным расширением добавляем в список
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .forEach(files::add);
        } catch (IOException e) {
            // при ошибке чтения каталога просто пропускаем
        }
    }

    // читает файл как текст
    private static String readText(Path file) {
        try {
            // читаем все байты в массив
            byte[] bytes = Files.readAllBytes(file);
            // декодер для кодировки ютф8
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder();
            // сломанные байты пропускаем
            decoder.onMalformedInput(CodingErrorAction.IGNORE);
            // неподдерживаемые символы тоже
            decoder.onUnmappableCharacter(CodingErrorAction.IGNORE);
            // декодируем байты в обычную строку
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            // если что возвращаем особое пустое значение
            return null;
        }
    }

    // удаляем строки пакета и импортов за один проход
    private static String removePackageAndImports(String text) {
        // сюда - нужные строки
        StringBuilder result = new StringBuilder(text.length());
        // читаем текст построчно
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                // строки пакета и импортов полностью пропускаем
                if (trimmed.startsWith("package ") || trimmed.startsWith("package\t")
                        || trimmed.startsWith("import ") || trimmed.startsWith("import\t")) {
                    continue;
                }
                result.append(line).append('\n');
            }
        } catch (IOException e) {
            // компилятор требует обработку
        }
        // возвращаем собранный текст
        return result.toString();
    }

    // удаляет все комы за один проход по символам текста
    private static String removeComments(String text) {
        // сюда текст уже без комментариев
        StringBuilder result = new StringBuilder(text.length());
        // строка в кавычках
        boolean inString = false;
        // символьный литерал в одинарных кавычках
        boolean inChar = false;
        // строчный ком до конца строки
        boolean inLineComment = false;
        // блочный ком до закрывающих символов
        boolean inBlockComment = false;
        // текстовый блок в тройных кавычках
        boolean inTextBlock = false;

        // идем по всем символам текста один раз
        for (int i = 0; i < text.length(); i++) {
            // текущий символ
            char c = text.charAt(i);
            // следующий символ или ноль если символа уже нет
            char next = i + 1 < text.length() ? text.charAt(i + 1) : '\0';

            // для строчного кома
            if (inLineComment) {
                // перевод строки уже не ком поэтому сохраняем его и выходим
                if (c == '\n') {
                    inLineComment = false;
                    result.append(c);
                }
                // все остальные символы пропускаем
                continue;
            }

            // для блочного кома
            if (inBlockComment) {
                // переводы строк внутри сохраняем
                if (c == '\n') {
                    result.append(c);
                    continue;
                }
                // если увидели закрытие кома то заканчиваем его и пропускаем оба символа
                if (c == '*' && next == '/') {
                    i++;
                    inBlockComment = false;
                }
                // символы внутри не добавляем в результат
                continue;
            }

            // для текстового блока где комы не работают
            if (inTextBlock) {
                // символы копируем в результат
                result.append(c);
                // если встретились три кавычки подряд то текстовый блок закончился
                if (c == '"' && i + 2 < text.length() && text.charAt(i + 1) == '"' && text.charAt(i + 2) == '"') {
                    result.append("\"\"");
                    i += 2;
                    inTextBlock = false;
                }
                continue;
            }

            // для обычной строки в кавычках
            if (inString) {
                // символ строки копируем в результат
                result.append(c);
                // экранированный символ копируем сразу вместе с обратным слэшем
                if (c == '\\' && i + 1 < text.length()) {
                    result.append(next);
                    i++;
                    continue;
                }
                // закрывающая кавычка или перевод строки заканчивают строку
                if (c == '"' || c == '\n') {
                    inString = false;
                }
                continue;
            }

            // для символьного литерала
            if (inChar) {
                // символ литерала копируем в результат
                result.append(c);
                // экранированный символ копируем сразу вместе с обратным слэшем
                if (c == '\\' && i + 1 < text.length()) {
                    result.append(next);
                    i++;
                    continue;
                }
                // закрывающая кавычка или перевод строки заканчивают литерал
                if (c == '\'' || c == '\n') {
                    inChar = false;
                }
                continue;
            }

            // обычная часть кода вне строк и комментариев
            // начало строчного кома переключает режим и сами символы пропускаем
            if (c == '/' && next == '/') {
                inLineComment = true;
                i++;
                continue;
            }
            // начало блочного кома переключает режим и сами символы пропускаем
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }
            // три кавычки подряд начинают текстовый блок
            if (c == '"' && i + 2 < text.length() && text.charAt(i + 1) == '"' && text.charAt(i + 2) == '"') {
                inTextBlock = true;
                result.append("\"\"\"");
                i += 2;
                continue;
            }
            // одна кавычка начинает обычную строку
            if (c == '"') {
                inString = true;
                result.append(c);
                continue;
            }
            // одинарная кавычка начинает символьный литерал
            if (c == '\'') {
                inChar = true;
                result.append(c);
                continue;
            }
            // любой другой символ обычного кода просто копируем
            result.append(c);
        }
        // возвращаем текст уже без комов
        return result.toString();
    }

    // заменяем каждую серию мелких символов одним пробелом
    private static String replaceLessThan33Sequences(String text) {
        // сюда уже измененный текст
        StringBuilder result = new StringBuilder(text.length());
        // флаг показывает что предыдущий символ уже был мелким
        boolean previousWasSmall = false;
        // идем по всем символам текста один раз
        for (int i = 0; i < text.length(); i++) {
            // текущий символ текста
            char c = text.charAt(i);
            // ветка для символов с кодом меньше 33
            if (c < 33) {
                // пробел добавляем только для первого символа серии
                if (!previousWasSmall) {
                    result.append(' ');
                }
                // запоминаем что серия уже началась
                previousWasSmall = true;
            } else {
                // обычный символ копируем в результат как есть
                result.append(c);
                // серия мелких символов закончилась
                previousWasSmall = false;
            }
        }
        return result.toString();
    }

    // проверка расстояние до 10 не вычисляя всю таблицу
    private static int levenshtein(String a, String b, int[] previous, int[] current) {
        if (Math.abs(a.length() - b.length()) >= 10) {
            return 10;
        }

        // одинаковое начало не влияет на расстояние
        int start = 0;
        int endA = a.length();
        int endB = b.length();
        while (start < endA && start < endB && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        // одинаковый конец тоже можно не сравнивать
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        int lengthA = endA - start;
        int lengthB = endB - start;
        if (lengthA == 0 || lengthB == 0) {
            return Math.min(10, Math.max(lengthA, lengthB));
        }

        // в таблице достаточно полосы шириной 19 вокруг диагонали
        // индекс массива это разница между столбцом и строкой +9
        Arrays.fill(previous, 10);
        for (int j = 0; j <= Math.min(9, lengthB); j++) {
            previous[j + 10] = j;
        }
        for (int i = 1; i <= lengthA; i++) {
            Arrays.fill(current, 10);
            int rowMin = 10;
            int from = Math.max(0, i - 9);
            int to = Math.min(lengthB, i + 9);
            for (int j = from; j <= to; j++) {
                int index = j - i + 10;
                if (j == 0) {
                    current[index] = i;
                } else {
                    int cost = a.charAt(start + i - 1) == b.charAt(start + j - 1) ? 0 : 1;
                    // удаление вставка и замена в пределах выбранной полосы
                    current[index] = Math.min(previous[index + 1] + 1,
                            Math.min(current[index - 1] + 1, previous[index] + cost));
                }
                rowMin = Math.min(rowMin, current[index]);
            }
            // если ни один путь не укладывается в порог то продолжать не нужно
            if (rowMin >= 10) {
                return 10;
            }
            int[] temp = previous;
            previous = current;
            current = temp;
        }
        return Math.min(10, previous[lengthB - lengthA + 10]);
    }
}
