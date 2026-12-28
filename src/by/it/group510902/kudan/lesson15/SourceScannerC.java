package by.it.group510902.kudan.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    //суть задания найти похожие джава файлы с расстоянием левенштейна меньше 10 и вывести пары копий,
    //отличие от уровней а и б в приведении текста к одной строке заменой групп пробельных символов на 1 пробел и
    //в поиске копий вместо подсчета размера в байтах

    public static void main(String[] args) throws IOException {
        //строим путь к папке исходников и корень для получения относительных путей
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Path.of(src);

        //собираем пути всех обычных джава файлов за один обход каталогов
        List<Path> files;
        try (Stream<Path> w = Files.find(root, Integer.MAX_VALUE,
                (p, a) -> a.isRegularFile() && p.toString().endsWith(".java"))) {
            files = w.collect(Collectors.toList());
        }

        //потокобезопасная карта хранит путь файла и его очищенную строку
        Map<String, String> r = new ConcurrentHashMap<>();

        //параллельно читаем и чистим файлы
        files.parallelStream().forEach(p -> {
            try {
                //при ошибке неверной кодировки перечитываем файл в виндоус 1251
                String text;
                try {
                    text = Files.readString(p);
                } catch (MalformedInputException e) {
                    text = new String(Files.readAllBytes(p), Charset.forName("windows-1251"));
                }

                //тесты не обрабатываем
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    return;
                }

                //шаг 1, удаляем строки пакета и импортов пока есть разбиение на строки
                StringBuilder sb = new StringBuilder();
                for (String line : text.split("\n")) {
                    String t = line.trim();
                    if (!t.startsWith("package ") && !t.startsWith("import ")) {
                        sb.append(line).append("\n");
                    }
                }

                //шаг 2, убираем комментарии за линейное время
                text = cut(sb.toString());

                //шаг 3, заменяем любую серию символов с кодом меньше 33 на 1 пробел, сводя текст в одну строку
                sb = new StringBuilder();
                for (int i = 0; i < text.length(); i++) {
                    char c = text.charAt(i);
                    if (c > 32) {
                        sb.append(c);
                    } else if (i == 0 || text.charAt(i - 1) > 32) {
                        sb.append(' ');
                    }
                }

                //шаг 4, убираем возможный пробел по краям и сохраняем результат
                r.put(root.relativize(p).toString(), sb.toString().trim());
            } catch (IOException e) {
                //прочие ошибки чтения диска пробрасываем наружу
                throw new UncheckedIOException(e);
            }
        });

        //сортируем тексты по длине, если разница длин не меньше 10, то и правок не меньше 10, такие пары сразу отсекаем
        List<String> names = new ArrayList<>(r.keySet());
        names.sort((a, b) -> r.get(a).length() - r.get(b).length());

        //складываем тексты в массив в том же порядке для быстрого доступа по индексу
        int n = names.size();
        String[] texts = new String[n];
        for (int i = 0; i < n; i++) {
            texts[i] = r.get(names.get(i));
        }

        //сортированная карта и сортированное множество сразу держат пути файлов и их копий в лексикографическом порядке
        Map<String, TreeSet<String>> m = new TreeMap<>();

        //параллельно сравниваем каждый текст только с более длинными, пока разница длин меньше 10
        IntStream.range(0, n).parallel().forEach(i -> {
            for (int j = i + 1; j < n && texts[j].length() - texts[i].length() < 10; j++) {
                if (dist(texts[i], texts[j]) < 10) {
                    //синхронизируем только редкую запись найденных копий в непотокобезопасную карту
                    synchronized (m) {
                        m.computeIfAbsent(names.get(i), k -> new TreeSet<>()).add(names.get(j));
                        m.computeIfAbsent(names.get(j), k -> new TreeSet<>()).add(names.get(i));
                    }
                }
            }
        });

        //выводим только файлы с копиями через один общий буфер
        StringBuilder o = new StringBuilder();
        for (String x : m.keySet()) {
            o.append(x).append("\n");
            for (String y : m.get(x)) {
                o.append(y).append("\n");
            }
        }
        System.out.print(o);
    }

    //однопроходное удаление комментариев с учетом кавычек и экранирования
    private static String cut(String s) {
        StringBuilder sb = new StringBuilder();
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                //пропускаем однострочный комментарий до конца строки
                while (i < n && s.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                //пропускаем блочный комментарий до закрывающих символов
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else if (c == '"' || c == '\'') {
                //сохраняем строковые и символьные литералы вместе с экранированными символами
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
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    //расстояние левенштейна с порогом 10, считаем только полосу вдоль диагонали за линейное время
    private static int dist(String a, String b) {
        int k = 10;

        //пропускаем общие начало и конец без создания новых строк, они не влияют на расстояние
        int s = 0;
        while (s < a.length() && s < b.length() && a.charAt(s) == b.charAt(s)) {
            s++;
        }

        int e = 0;
        while (e < a.length() - s && e < b.length() - s
                && a.charAt(a.length() - 1 - e) == b.charAt(b.length() - 1 - e)) {
            e++;
        }

        int n = a.length() - s - e;
        int m = b.length() - s - e;

        //если оставшиеся длины отличаются на 10 и больше, порог уже достигнут
        if (Math.abs(n - m) >= k) {
            return k;
        }

        //вместо всей таблицы храним только прошлую и текущую строки, ограничивая значения порогом
        int[] p = new int[m + 1];
        int[] c = new int[m + 1];
        for (int j = 0; j <= m; j++) {
            p[j] = Math.min(j, k);
        }

        for (int i = 1; i <= n; i++) {
            //вычисляем только полосу вокруг диагонали шириной до 9 в обе стороны, дальше правок точно не меньше 10
            int lo = Math.max(1, i - k + 1);
            int hi = Math.min(m, i + k - 1);

            //задаем границы полосы значением порога, чтобы не брать мусор из прошлых шагов
            c[0] = Math.min(i, k);
            if (lo > 1) {
                c[lo - 1] = k;
            }
            if (hi < m) {
                c[hi + 1] = k;
            }

            int min = lo == 1 ? c[0] : k;
            for (int j = lo; j <= hi; j++) {
                //выбираем минимум из замены, удаления и вставки, и сразу ограничиваем порогом
                int x = p[j - 1] + (a.charAt(s + i - 1) == b.charAt(s + j - 1) ? 0 : 1);
                x = Math.min(x, Math.min(p[j] + 1, c[j - 1] + 1));
                c[j] = Math.min(x, k);
                min = Math.min(min, c[j]);
            }

            //если вся строка не меньше 10, то и ответ не опустится ниже, выходим досрочно
            if (min >= k) {
                return k;
            }

            //меняем ссылки массивов местами без лишнего выделения памяти
            int[] t = p;
            p = c;
            c = t;
        }

        return p[m];
    }
}