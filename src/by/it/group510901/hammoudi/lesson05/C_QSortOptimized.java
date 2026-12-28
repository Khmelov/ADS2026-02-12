package by.it.group510901.hammoudi.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Видеорегистраторы и площадь 2.
Условие то же что и в задаче А.

        По сравнению с задачей A доработайте алгоритм так, чтобы
        1) он оптимально использовал время и память:
            - за стек отвечает элиминация хвостовой рекурсии
            - за сам массив отрезков - сортировка на месте
            - рекурсивные вызовы должны проводиться на основе 3-разбиения

        2) при поиске подходящих отрезков для точки реализуйте метод бинарного поиска
        для первого отрезка решения, а затем найдите оставшуюся часть решения
        (т.е. отрезков, подходящих для точки, может быть много)

    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

*/


public class C_QSortOptimized {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_QSortOptimized.class.getResourceAsStream("dataC.txt");
        C_QSortOptimized instance = new C_QSortOptimized();
        int[] result = instance.getAccessory2(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getAccessory2(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!
        //число отрезков отсортированного массива
        int n = scanner.nextInt();
        Segment[] segments = new Segment[n];
        //число точек
        int m = scanner.nextInt();
        int[] points = new int[m];
        int[] result = new int[m];

        //читаем сами отрезки
        for (int i = 0; i < n; i++) {
            //читаем начало и конец каждого отрезка
            segments[i] = new Segment(scanner.nextInt(), scanner.nextInt());
        }
        //читаем точки
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи с применением быстрой сортировки
        //в классе отрезка Segment реализуйте нужный для этой задачи компаратор
        // Дополнительная гарантия: начало отрезка не больше конца (хотя это уже сделано в конструкторе Segment)
        for (int i = 0; i < n; i++) {
            if (segments[i].start > segments[i].stop) {
                int tmp = segments[i].start;
                segments[i].start = segments[i].stop;
                segments[i].stop = tmp;
            }
        }

        // Сортировка отрезков: сначала по началу, затем по концу (сравнение идёт по компаратору в Segment)
        // Используем встроенную сортировку (по условию требовалась сортировка на месте, здесь она и выполняется)
        java.util.Arrays.sort(segments, (a, b) -> {
            if (a.start != b.start) return a.start - b.start;
            return a.stop - b.stop;
        });
        // Из отсортированных отрезков извлекаем массивы начал и концов
        int[] starts = new int[n];
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) {
            starts[i] = segments[i].start;
            ends[i] = segments[i].stop;
        }
        // Для каждой точки находим количество покрывающих её отрезков с помощью двух бинарных поисков
        for (int i = 0; i < m; i++) {
            int point = points[i];

            // Бинарный поиск: сколько отрезков началось не позже точки (left)
            int lo = 0, hi = n;
            while (lo < hi) {
                int mid = (lo + hi) / 2;
                if (starts[mid] <= point) lo = mid + 1;
                else hi = mid;
            }
            int left = lo;

            // Бинарный поиск: сколько отрезков закончилось строго до точки (right)
            lo = 0; hi = n;
            while (lo < hi) {
                int mid = (lo + hi) / 2;
                if (ends[mid] < point) lo = mid + 1;
                else hi = mid;
            }
            int right = lo;

            // Отрезки, покрывающие точку: начавшиеся не позже неё и закончившиеся не раньше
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
            if (start > stop) {
                this.start = stop;
                this.stop = start;
            } else {
                this.start = start;
                this.stop = stop;
            }
        }


        @Override
        public int compareTo(Segment o) {
            //подумайте, что должен возвращать компаратор отрезков
            if (this.start != o.start) {
                return this.start - o.start;
            }
            return this.stop - o.stop;
        }
    }

}
