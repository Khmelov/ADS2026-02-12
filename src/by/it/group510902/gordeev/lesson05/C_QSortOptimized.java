package by.it.group510902.gordeev.lesson05;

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
        // подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        // !!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!
        // число отрезков отсортированного массива
        int n = scanner.nextInt();
        Segment[] segments = new Segment[n];
        // число точек
        int m = scanner.nextInt();
        int[] points = new int[m];
        int[] result = new int[m];

        // читаем сами отрезки
        for (int i = 0; i < n; i++) {
            // читаем начало и конец каждого отрезка
            segments[i] = new Segment(scanner.nextInt(), scanner.nextInt());
        }
        // читаем точки
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }

        if (n > 0) {
            quickSort3Way(segments, 0, n - 1);
        }

        // Максимум правого конца среди отрезков [0..i] после сортировки по start
        int[] prefixMaxStop = new int[n];
        if (n > 0) {
            prefixMaxStop[0] = segments[0].stop;
            for (int i = 1; i < n; i++) {
                prefixMaxStop[i] = Math.max(prefixMaxStop[i - 1], segments[i].stop);
            }
        }

        // Для каждой точки находим первый кандидат бинарным поиском и собираем остальные
        for (int i = 0; i < m; i++) {
            int p = points[i];
            if (n == 0) {
                result[i] = 0;
                continue;
            }

            // Первый индекс, где start > p; все элементы левее имеют start <= p
            int firstGreaterIdx = findFirstSegmentAfterPoint(segments, p);
            int count = 0;

            for (int idx = firstGreaterIdx - 1; idx >= 0; idx--) {
                // Если даже максимальный stop на префиксе [0..idx] меньше p, дальше идти нет смысла
                if (prefixMaxStop[idx] < p) {
                    break;
                }
                if (segments[idx].stop >= p) {
                    count++;
                }
            }
            result[i] = count;
        }

        // !!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    // Бинарный поиск: возвращает наименьший индекс idx в [0..n], для которого segments[idx].start > point
    private int findFirstSegmentAfterPoint(Segment[] segments, int point) {
        int left = 0;
        int right = segments.length;
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (segments[mid].start <= point) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        return left;
    }

    // Быстрая сортировка на месте с 3-разбиением и элиминацией хвостовой рекурсии
    private void quickSort3Way(Segment[] arr, int lo, int hi) {
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            Segment pivot = arr[mid];

            int lt = lo;      // элементы < pivot на [lo .. lt - 1]
            int gt = hi;      // элементы > pivot на [gt + 1 .. hi]
            int i = lo;       // текущий элемент; равные pivot на [lt .. i - 1]

            while (i <= gt) {
                int cmp = arr[i].compareTo(pivot);
                if (cmp < 0) {
                    swap(arr, lt++, i++);
                } else if (cmp > 0) {
                    swap(arr, i, gt--);
                } else {
                    i++;
                }
            }

            // Левая часть: [lo, lt - 1], правая часть: [gt + 1, hi]
            // Меньшую часть сортируем рекурсивно, большую обрабатываем в цикле (элиминация хвостовой рекурсии)
            int leftSize = lt - 1 - lo;
            int rightSize = hi - (gt + 1);

            if (leftSize < rightSize) {
                if (lo < lt - 1) {
                    quickSort3Way(arr, lo, lt - 1);
                }
                lo = gt + 1;
            } else {
                if (gt + 1 < hi) {
                    quickSort3Way(arr, gt + 1, hi);
                }
                hi = lt - 1;
            }
        }
    }

    private void swap(Segment[] arr, int i, int j) {
        if (i != j) {
            Segment tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    // отрезок
    private class Segment implements Comparable {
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
        public int compareTo(Object o) {
            Segment other = (Segment) o;
            if (this.start != other.start) {
                return Integer.compare(this.start, other.start);
            }
            return Integer.compare(this.stop, other.stop);
        }
    }
}