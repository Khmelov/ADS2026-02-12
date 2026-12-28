package by.it.group510901.hammoudi.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;

/*
Видеорегистраторы и площадь.
На площади установлена одна или несколько камер.
Известны данные о том, когда каждая из них включалась и выключалась (отрезки работы)
Известен список событий на площади (время начала каждого события).
Вам необходимо определить для каждого события сколько камер его записали.

В первой строке задано два целых числа:
    число включений камер (отрезки) 1<=n<=50000
    число событий (точки) 1<=m<=50000.

Следующие n строк содержат по два целых числа ai и bi (ai<=bi) -
координаты концов отрезков (время работы одной какой-то камеры).
Последняя строка содержит m целых чисел - координаты точек.
Все координаты не превышают 10E8 по модулю (!).

Точка считается принадлежащей отрезку, если она находится внутри него или на границе.

Для каждой точки в порядке их появления во вводе выведите,
скольким отрезкам она принадлежит.
    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

*/

public class A_QSort {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_QSort.class.getResourceAsStream("dataA.txt");
        A_QSort instance = new A_QSort();
        int[] result = instance.getAccessory(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getAccessory(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        //число отрезков отсортированного массива
        int n = scanner.nextInt();
        Segment[] segments = new Segment[n];
        //число точек
        int m = scanner.nextInt();
        int[] points = new int[m];
        int[] result = new int[m];

        //читаем сами отрезки
        //Программа читает n отрезков и m точек
        for (int i = 0; i < n; i++) {
            //читаем начало и конец каждого отрезка
            segments[i] = new Segment(scanner.nextInt(), scanner.nextInt());
        }
        //читаем точки
        //Чтобы для каждой точки быстро узнать, скольким отрезкам она принадлежит, используется подход с сортировкой:
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи с применением быстрой сортировки
        //в классе отрезка Segment реализуйте нужный для этой задачи компаратор
        // Гарантируем, что начало отрезка не больше конца (исправляем возможный обратный порядок)
        for (int i = 0; i < n; i++) {
            if (segments[i].start > segments[i].stop) {
                int tmp = segments[i].start;
                segments[i].start = segments[i].stop;
                segments[i].stop = tmp;
            }
        }

        // Создаём отдельные массивы для начал и концов отрезков
        //создаются два отдельных массива — из начал отрезков (starts) и из концов отрезков (ends).
        int[] starts = new int[n];
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) {
            starts[i] = segments[i].start;
            ends[i] = segments[i].stop;
        }

        // Сортируем начала и концы по возрастанию
        Arrays.sort(starts);
        Arrays.sort(ends);

        // Для каждой точки находим количество покрывающих её отрезков
        // Оба массива сортируются по возрастанию.
        for (int i = 0; i < m; i++) {
            int point = points[i];
            // Бинарный поиск: сколько начал отрезков <= point (количество отрезков, начавшихся не позже точки)
            int left = 0;
            int lo = 0, hi = n;
            while (lo < hi) {
                int mid = (lo + hi) / 2;
                if (starts[mid] <= point) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            // left = количество starts <= point
            left = lo;
            // Бинарный поиск: сколько концов отрезков < point (количество отрезков, закончившихся до точки)
            lo = 0; hi = n;
            while (lo < hi) {
                int mid = (lo + hi) / 2;
                if (ends[mid] < point) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            // right = количество ends < point
            int right = lo;
            // Отрезок покрывает точку, если он начался не позже точки и закончился не раньше точки.
            // Количество таких отрезков = (число начал <= point) - (число концов < point)
            result[i] = left - right;
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //отрезок
    private class Segment implements Comparable<Segment> {
        int start;
        int stop;

        Segment(int start, int stop) {
            this.start = start;
            this.stop = stop;
            //тут вообще-то лучше доделать конструктор на случай если
            //концы отрезков придут в обратном порядке
        }

        @Override
        public int compareTo(Segment o) {
            //подумайте, что должен возвращать компаратор отрезков

            return 0;
        }
    }

}
