package by.it.group510902.kudan.lesson15;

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

    //суть задания прочитать все джава файлы кроме тестов, удалить объявление пакета и импорты за линейное время,
    //убрать символы с кодом меньше 33 по краям и вывести размер в байтах с сортировкой, в отличие от уровней б и ц здесь
    //ошибки кодировки просто игнорируются, а комментарии и пустые строки не удаляются

    public static void main(String[] args) throws IOException {
        //строим путь к папке исходников и запоминаем корень для получения относительных путей
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Path.of(src);

        //поиск сразу проверяет атрибуты при обходе каталогов, отбирает только обычные джава файлы
        List<Path> files;
        try (Stream<Path> w = Files.find(root, Integer.MAX_VALUE,
                (p, a) -> a.isRegularFile() && p.toString().endsWith(".java"))) {
            files = w.collect(Collectors.toList());
        }

        //потокобезопасная карта хранит пару из относительного пути и размера текста в байтах
        Map<String, Integer> m = new ConcurrentHashMap<>();

        //параллельный поток ускоряет чтение множества файлов с диска за счет работы на нескольких ядрах
        files.parallelStream().forEach(p -> {
            try {
                //игнорируем ошибку неверной кодировки через декодер со сбросом битых байтов, он не потокобезопасен, поэтому создаем новый на каждый файл
                CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.IGNORE)
                        .onUnmappableCharacter(CodingErrorAction.IGNORE);

                String text = dec.decode(ByteBuffer.wrap(Files.readAllBytes(p))).toString();

                //тесты исключаем по исходному тексту до любых чисток, внутри лямбды выходим через возврат
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    return;
                }

                //шаг 1, удаляем строки пакета и импортов за линейное время, предварительная обрезка учитывает отступы перед словом
                StringBuilder sb = new StringBuilder();
                for (String line : text.split("\n")) {
                    String t = line.trim();
                    if (!t.startsWith("package ") && !t.startsWith("import ")) {
                        sb.append(line).append("\n");
                    }
                }

                //шаг 2, метод обрезки удаляет в начале и в конце все символы с кодом меньше 33
                text = sb.toString().trim();

                //размер считаем именно в байтах кодировки ютф 8, так как кириллица занимает 2 байта
                m.put(root.relativize(p).toString(), text.getBytes(StandardCharsets.UTF_8).length);
            } catch (IOException e) {
                //прочие ошибки чтения диска пробрасываем наружу
                throw new UncheckedIOException(e);
            }
        });

        List<String> list = new ArrayList<>(m.keySet());

        //сортируем сначала по размеру, а при равенстве лексикографически по пути
        list.sort((a, b) -> {
            int c = Integer.compare(m.get(a), m.get(b));
            return c != 0 ? c : a.compareTo(b);
        });

        //собираем весь вывод в один буфер, чтобы не тратить время на частый вывод в консоль
        StringBuilder o = new StringBuilder();
        for (String s : list) {
            o.append(m.get(s)).append(" ").append(s).append("\n");
        }
        System.out.print(o);
    }
}