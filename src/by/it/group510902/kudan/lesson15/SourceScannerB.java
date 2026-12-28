package by.it.group510902.kudan.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerB {

    //суть задания очистить джава файлы кроме тестов и вывести их отсортированный размер в байтах,
    //отличие от уровня а в корректной обработке неверной кодировки, а также в дополнительном удалении комментариев
    //за линейное время и пустых строк, в отличие от уровня ц сравнение на копии здесь не делается

    public static void main(String[] args) throws IOException {
        //строим путь к папке исходников и корень для получения относительных путей
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Path.of(src);

        //обход сразу фильтрует обычные джава файлы без лишних проверок
        List<Path> files;
        try (Stream<Path> w = Files.find(root, Integer.MAX_VALUE,
                (p, a) -> a.isRegularFile() && p.toString().endsWith(".java"))) {
            files = w.collect(Collectors.toList());
        }

        //потокобезопасная карта для записи результатов из разных потоков
        Map<String, Integer> m = new ConcurrentHashMap<>();

        //читаем и обрабатываем файлы параллельно, так как чтение с диска самая медленная операция
        files.parallelStream().forEach(p -> {
            try {
                //при ошибке неверной кодировки перечитываем файл в кодировке виндоус 1251, в ней любой байт допустим и русские буквы сохраняются
                String text;
                try {
                    text = Files.readString(p);
                } catch (MalformedInputException e) {
                    text = new String(Files.readAllBytes(p), Charset.forName("windows-1251"));
                }

                //тесты пропускаем по исходному тексту до начала чисток
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    return;
                }

                //шаг 1, удаляем строки пакета и импортов за линейное время, обрезка краев учитывает отступы
                StringBuilder sb = new StringBuilder();
                for (String line : text.split("\n")) {
                    String t = line.trim();
                    if (!t.startsWith("package ") && !t.startsWith("import ")) {
                        sb.append(line).append("\n");
                    }
                }

                //шаг 2, удаляем однострочные и блочные комментарии за один проход
                text = cut(sb.toString());

                //шаг 3, убираем символы с кодом меньше 33 по краям текста
                text = text.trim();

                //шаг 4, убираем пустые строки, перевод строки ставим только между строками без лишнего в конце
                sb = new StringBuilder();
                for (String line : text.split("\n")) {
                    if (!line.trim().isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append("\n");
                        }
                        sb.append(line);
                    }
                }

                //считаем длину именно в байтах ютф 8 и сохраняем относительный путь
                m.put(root.relativize(p).toString(), sb.toString().getBytes(StandardCharsets.UTF_8).length);
            } catch (IOException e) {
                //прочие ошибки чтения диска пробрасываем наружу
                throw new UncheckedIOException(e);
            }
        });

        List<String> list = new ArrayList<>(m.keySet());

        //сортируем по размеру, а при совпадении лексикографически по пути
        list.sort((a, b) -> {
            int c = Integer.compare(m.get(a), m.get(b));
            return c != 0 ? c : a.compareTo(b);
        });

        //печатаем весь результат одним вызовом для ускорения вывода
        StringBuilder o = new StringBuilder();
        for (String s : list) {
            o.append(m.get(s)).append(" ").append(s).append("\n");
        }
        System.out.print(o);
    }

    //удаляем комментарии за линейное время, регулярные выражения не используем, чтобы не сломать кавычки
    private static String cut(String s) {
        StringBuilder sb = new StringBuilder();
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                //однострочный комментарий пропускаем до конца строки, перевод строки оставляем, чтобы строки кода не склеились
                while (i < n && s.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                //блочный комментарий пропускаем до закрывающей пары символов
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else if (c == '"' || c == '\'') {
                //строковые и символьные литералы копируем целиком, чтобы не принять слэши внутри текста за комментарий, учитываем экранирование
                sb.append(c);
                i++;
                while (i < n && s.charAt(i) != c && s.charAt(i) != '\n') {
                    if (s.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(s.charAt(i));
                        i++;
                    }
                    sb.append(s.charAt(i));
                    i++;
                }
                if (i < n && s.charAt(i) == c) {
                    sb.append(c);
                    i++;
                }
            } else {
                //обычный символ кода копируем без изменений
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }
}