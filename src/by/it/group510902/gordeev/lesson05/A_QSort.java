package by.it.group510902.gordeev.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Видеорегистраторы и площадь.
На площади установлена одна или несколько камер.
Известны данные о том, когда каждая из них включалась и выключалась (отрезки работы)
Известен список событий на площади (время начала каждого события).
Вам необходимо определить для каждого события сколько камер его записали.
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
        // подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        // !!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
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

        // Формируем массив событий:
        // для каждого отрезка: начало (+1) и конец (-1) -> 2 * n событий
        // для каждой точки: запрос (0) с сохранением исходного индекса -> m событий
        Event[] events = new Event[2 * n + m];
        int idx = 0;
        for (int i = 0; i < n; i++) {
            events[idx++] = new Event(segments[i].start, 1, -1);
            events[idx++] = new Event(segments[i].stop, -1, -1);
        }
        for (int i = 0; i < m; i++) {
            events[idx++] = new Event(points[i], 0, i);
        }

        // Быстрая сортировка событий
        quickSort(events, 0, events.length - 1);

        // Сканирующая прямая: подсчёт активных камер в каждой точке
        int activeSegments = 0;
        for (Event event : events) {
            if (event.type == 1) {
                activeSegments++;
            } else if (event.type == -1) {
                activeSegments--;
            } else {
                result[event.index] = activeSegments;
            }
        }

        // !!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    private void quickSort(Event[] arr, int low, int high) {
        if (low >= high) {
            return;
        }
        int mid = low + (high - low) / 2;
        Event pivot = arr[mid];
        int i = low;
        int j = high;

        while (i <= j) {
            while (arr[i].compareTo(pivot) < 0) {
                i++;
            }
            while (arr[j].compareTo(pivot) > 0) {
                j--;
            }
            if (i <= j) {
                Event temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                i++;
                j--;
            }
        }

        if (low < j) {
            quickSort(arr, low, j);
        }
        if (i < high) {
            quickSort(arr, i, high);
        }
    }

    // событие на координатной прямой
    private static class Event implements Comparable<Event> {
        int coord;
        int type;  // +1: начало отрезка, 0: точка, -1: конец отрезка
        int index; // индекс точки в исходном массиве (для type == 0)

        Event(int coord, int type, int index) {
            this.coord = coord;
            this.type = type;
            this.index = index;
        }

        @Override
        public int compareTo(Event o) {
            if (this.coord != o.coord) {
                return Integer.compare(this.coord, o.coord);
            }
            // При одинаковой координате: сначала начало отрезка (+1), потом точка (0), затем конец (-1)
            return Integer.compare(o.type, this.type);
        }
    }

    // отрезок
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
            if (this.start != o.start) {
                return Integer.compare(this.start, o.start);
            }
            return Integer.compare(this.stop, o.stop);
        }
    }
}