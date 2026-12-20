package by.it.group510902.mikhnovets.lesson15;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

public class SourceScannerC {
    private static final int LIMIT = 9;
    private static final Pattern SPACES = Pattern.compile("[\\x00-\\x20]+"); //0 - 32

    private static class Source { //для хранения данных одного файла
        final String path;
        final String text;

        Source(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    private static boolean areCopies(String a, String b) { //можно ли а в б за 9 правок?
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) > LIMIT) return false;

        // Общие начало и конец не влияют на расстояние.
        int start = 0;
        while (start < n && start < m && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        while (n > start && m > start && a.charAt(n - 1) == b.charAt(m - 1)) { //теперь с конца
            n--;
            m--;
        }
        n -= start; //сколько осталось
        m -= start;
        if (n == 0 || m == 0) return Math.max(n, m) <= LIMIT;
//алогритм расст Левейнштейна

        // При расстоянии до 9 достаточно полосы шириной 19 вокруг диагонали.
        // Индекс k соответствует ячейке (i, j), где k = j - i + offset.
        int offset = LIMIT + 1; //сдвиг для работы с отриц числами
        int[] previous = new int[2 * LIMIT + 3]; //полоса вокруг диагонали; два массива строки матрицы
        int[] current = new int[previous.length];
        int infinity = LIMIT + 1;

        Arrays.fill(previous, infinity);
        for (int j = 0; j <= Math.min(m, LIMIT); j++) {
            previous[offset + j] = j;
        }


        for (int i = 1; i <= n; i++) {
            Arrays.fill(current, infinity); //очищаем текущую строку
            int best = infinity; //мининум по всей чтроке
            int first = Math.max(0, i - LIMIT); //начало полосы
            int last = Math.min(m, i + LIMIT);

            for (int j = first; j <= last; j++) {
                int k = j - i + offset; //индекс в массиве поллосе для (i, j)
                if (j == 0) { //краевой случай - только кдаления
                    current[k] = i;
                } else { //при ж = 1
                    int cost = a.charAt(start + i - 1) == b.charAt(start + j - 1) ? 0 : 1; //если разные то 1
                    int replace = previous[k] + cost;
                    int delete = previous[k + 1] + 1; //сдвиг по матрице или цена операция
                    int insert = current[k - 1] + 1;
                    current[k] = Math.min(replace, Math.min(delete, insert));
                }
                best = Math.min(best, current[k]);
            }

            if (best > LIMIT) return false;
            int[] temp = previous;
            previous = current;
            current = temp;
        }
        return previous[m - n + offset] <= LIMIT;
    }

    public static void main(String[] args) throws IOException {
        List<Source> files = new ArrayList<>();
        SourceScannerA.scan((path, source) -> {
            String cleaned = SourceScannerA.clean(source, true);
            files.add(new Source(path, SPACES.matcher(cleaned).replaceAll(" ")));
        });

        files.sort(Comparator.comparingInt(f -> f.text.length())); //сортировка по длина
        Map<String, List<String>> copies = new TreeMap<>(); //отсортированно по ключу

        for (int i = 0; i < files.size(); i++) {
            Source a = files.get(i);
            for (int j = i + 1; j < files.size(); j++) {
                Source b = files.get(j);
                if (b.text.length() - a.text.length() > LIMIT) break;

                if (areCopies(a.text, b.text)) {
                    copies.computeIfAbsent(a.path, key -> new ArrayList<>()).add(b.path); //копии
                    copies.computeIfAbsent(b.path, key -> new ArrayList<>()).add(a.path);
                }
            }
        }

        for (Map.Entry<String, List<String>> entry : copies.entrySet()) {
            System.out.println(entry.getKey());
            entry.getValue().sort(String::compareTo);
            for (String path : entry.getValue()) {
                System.out.println(path);
            }
            System.out.println();
        }
    }
}