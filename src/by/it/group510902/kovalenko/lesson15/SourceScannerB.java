package by.it.group510902.kovalenko.lesson15;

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

    //идея такая, собираем все файлы java из src и в каждом тексте делаем 4 чистки по порядку из задания
    //package с import, комментарии, пробелы по краям, пустые строки
    //потом считаем размер в байтах и выводим отсортированный список
    //чтение тысяч файлов самая медленная часть, поэтому файлы обрабатываем параллельно
    public static void main(String[] args) throws IOException {
        //строим путь к каталогу src от текущей папки проекта
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        //path нужен чтобы потом через relativize получать пути относительно src
        Path root = Path.of(src);

        //сначала только собираем список путей, find берет атрибуты прямо из обхода
        //поэтому отдельно проверять что это файл и не каталог уже не нужно
        List<Path> files;
        try (Stream<Path> w = Files.find(root, Integer.MAX_VALUE,
                (p, a) -> a.isRegularFile() && p.toString().endsWith(".java"))) {
            files = w.collect(Collectors.toList());
        }

        //в карте ключ это путь файла, значение это размер его обработанного текста в байтах
        //карта потокобезопасная потому что в нее пишут сразу несколько потоков
        Map<String, Integer> m = new ConcurrentHashMap<>();

        //параллельный поток раздает файлы по ядрам процессора, пока один файл ждет диск другие уже читаются
        files.parallelStream().forEach(p -> {
            try {
                //malformed ошибка возникает когда в файле байты не по правилам utf8, например старая кодировка
                //правильно обработать значит не потерять буквы, поэтому ловим ошибку и читаем файл заново
                //в windows1251, в ней обычно и сохранены файлы с русскими комментариями
                //в такой кодировке любой байт это какой то символ, поэтому второе чтение уже не упадет
                String text;
                try {
                    text = Files.readString(p);
                } catch (MalformedInputException e) {
                    text = new String(Files.readAllBytes(p), Charset.forName("windows-1251"));
                }

                //тесты не обрабатываем, проверяем по исходному тексту до всех чисток
                //внутри лямбды вместо continue используем return
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    return;
                }

                //шаг 1 удаляем package и import за o(n)
                //делим текст на строки и каждую смотрим один раз, поэтому время растет линейно
                //подходящую строку просто не копируем в результат
                StringBuilder sb = new StringBuilder();
                for (String line : text.split("\n")) {
                    //trim нужен потому что перед словом import могут стоять пробелы или табы
                    String t = line.trim();
                    if (!t.startsWith("package ") && !t.startsWith("import ")) {
                        sb.append(line).append("\n");
                    }
                }

                //шаг 2 удаляем комментарии за o(n), вся работа в методе cut ниже
                text = cut(sb.toString());

                //шаг 3 trim убирает все символы с кодом меньше 33 в начале и в конце текста
                text = text.trim();

                //шаг 4 удаляем пустые строки
                //строка из одних пробелов тоже считается пустой, поэтому смотрим на нее после trim
                //перевод строки ставим только между строками, чтобы в конце текста не появился лишний
                sb = new StringBuilder();
                for (String line : text.split("\n")) {
                    if (!line.trim().isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append("\n");
                        }
                        sb.append(line);
                    }
                }

                //размер считаем именно в байтах utf8, а не в символах, потому что русские буквы занимают 2 байта
                //путь кладем относительный от src, это и нужно вывести
                m.put(root.relativize(p).toString(), sb.toString().getBytes(StandardCharsets.UTF_8).length);
            } catch (IOException e) {
                //настоящая ошибка диска не прячем, а пробрасываем наружу
                throw new UncheckedIOException(e);
            }
        });

        //переписываем пути в список чтобы его можно было отсортировать
        List<String> list = new ArrayList<>(m.keySet());

        //компаратор сначала сравнивает размеры, а если они равны то сами пути как строки
        //compareTo для строк и есть лексикографическое сравнение
        list.sort((a, b) -> {
            int c = Integer.compare(m.get(a), m.get(b));
            return c != 0 ? c : a.compareTo(b);
        });

        //весь вывод собираем в один builder и печатаем разом
        //печать по одной строке с автосбросом в консоль очень медленная
        StringBuilder o = new StringBuilder();
        for (String s : list) {
            o.append(m.get(s)).append(" ").append(s).append("\n");
        }
        System.out.print(o);
    }

    //убирает комментарии за один проход по тексту
    //индекс i только растет и назад не возвращается, поэтому время o(n)
    //регулярку не берем потому что она плохо отличает комментарий от кавычек
    private static String cut(String s) {
        StringBuilder sb = new StringBuilder();
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                //два слэша подряд это однострочный комментарий, он идет до конца строки
                //сам перевод строки не трогаем, он нужен чтобы строки кода не склеились
                while (i < n && s.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                //слэш звездочка это блочный комментарий, он может занимать много строк
                //пропускаем два символа начала и идем до пары звездочка слэш
                //потом еще два прыжка, чтобы перешагнуть сами символы конца
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else if (c == '"' || c == '\'') {
                //кавычка значит начало строки или символа, например в строке может лежать адрес сайта с двумя слэшами
                //это не комментарий, поэтому всё до закрывающей кавычки копируем как есть
                sb.append(c);
                i++;
                while (i < n && s.charAt(i) != c && s.charAt(i) != '\n') {
                    //обратный слэш экранирует следующий символ, например кавычку внутри строки
                    //такую кавычку нельзя считать концом строки, поэтому копируем сразу два символа
                    if (s.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(s.charAt(i));
                        i++;
                    }
                    sb.append(s.charAt(i));
                    i++;
                }
                //если строка закрылась, копируем и закрывающую кавычку
                if (i < n && s.charAt(i) == c) {
                    sb.append(c);
                    i++;
                }
            } else {
                //обычный символ кода просто копируем
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }
}