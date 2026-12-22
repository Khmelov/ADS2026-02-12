package by.it.group551004.khalyavkina.lesson02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/*
Даны события events
реализуйте метод calcStartTimes, так, чтобы число включений регистратора на
заданный период времени (1) было минимальным, а все события events
были зарегистрированы.
Алгоритм жадный. Для реализации обдумайте надежный шаг.
*/

public class A_VideoRegistrator {

    public static void main(String[] args) {
        A_VideoRegistrator instance = new A_VideoRegistrator();
        double[] events = new double[]{1, 1.1, 1.6, 2.2, 2.4, 2.7, 3.9, 8.1, 9.1, 5.5, 3.7};
        List<Double> starts = instance.calcStartTimes(events, 1); //рассчитаем моменты старта, с длинной сеанса 1
        System.out.println(starts);                            //покажем моменты старта
    }

    //модификаторы доступа опущены для возможности тестирования
    List<Double> calcStartTimes(double[] events, double workDuration) {
        List<Double> result = new ArrayList<>();
        double[] sortedEvents = events.clone();
        Arrays.sort(sortedEvents);

        int i = 0;
        while (i < sortedEvents.length) {
            double start = sortedEvents[i];
            result.add(start);
            double end = start + workDuration;

            // Пропускаем все события, которые попадут в текущую запись.
            i++;
            while (i < sortedEvents.length && sortedEvents[i] <= end) {
                i++;
            }
        }

        return result;
    }
}
