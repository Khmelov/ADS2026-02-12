package by.it.group510902.kovalenko.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    //идея такая, собираем все файлы java из src, каждый файл чистим от package и import
    //потом считаем размер в байтах и выводим список отсортированный по размеру и по пути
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
                //этот декодер при ошибке просто выбрасывает битый байт, поэтому исключения нет и мы его игнорируем
                //декодер хранит состояние и не потокобезопасный, поэтому у каждого файла свой
                CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.IGNORE)
                        .onUnmappableCharacter(CodingErrorAction.IGNORE);

                //читаем файл как байты и декодируем в строку
                String text = dec.decode(ByteBuffer.wrap(Files.readAllBytes(p))).toString();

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

                //шаг 2 trim как раз убирает все символы с кодом меньше 33 в начале и в конце
                text = sb.toString().trim();

                //размер считаем именно в байтах utf8, а не в символах, потому что русские буквы занимают 2 байта
                //путь кладем относительный от src, это и нужно вывести
                m.put(root.relativize(p).toString(), text.getBytes(StandardCharsets.UTF_8).length);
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
}