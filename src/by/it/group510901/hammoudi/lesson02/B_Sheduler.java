package by.it.group510901.hammoudi.lesson02;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
Даны интервальные события events
реализуйте метод calcStartTimes, так, чтобы число принятых к выполнению
непересекающихся событий было максимально.
Алгоритм жадный. Для реализации обдумайте надежный шаг.
*/

public class B_Sheduler {
    public static void main(String[] args) {
        // Создаём экземпляр класса для вызова нестатического метода
        B_Sheduler instance = new B_Sheduler();
        // Массив интервальных событий (каждое задаётся началом и концом)
        Event[] events = {new Event(0, 3), new Event(0, 1), new Event(1, 2), new Event(3, 5),
                new Event(1, 3), new Event(1, 3), new Event(1, 3), new Event(3, 6),
                new Event(2, 7), new Event(2, 3), new Event(2, 7), new Event(7, 9),
                new Event(3, 5), new Event(2, 4), new Event(2, 3), new Event(3, 7),
                new Event(4, 5), new Event(6, 7), new Event(6, 9), new Event(7, 9),
                new Event(8, 9), new Event(4, 6), new Event(8, 10), new Event(7, 10)
        };
        // Вызываем метод, который выберет максимальное количество непересекающихся событий
        // в интервале от 0 до 10 (включительно)
        List<Event> starts = instance.calcStartTimes(events, 0, 10);  //рассчитаем оптимальное заполнение аудитории
        System.out.println(starts);                                 //покажем рассчитанный график занятий
    }

    List<Event> calcStartTimes(Event[] events, int from, int to) {
        //Events - события которые нужно распределить в аудитории
        //в период [from, int] (включительно).
        //оптимизация проводится по наибольшему числу непересекающихся событий.
        //Начало и конец событий могут совпадать.
        // Результат — список отобранных событий
        List<Event> result;
        result = new ArrayList<>();
        //ваше решение.
        // Если входной массив пуст или null, возвращаем пустой список
        if (events == null || events.length == 0) return result;
        // Отбираем только те события, которые целиком лежат внутри [from, to]
        List<Event> validEvents = new ArrayList<>();
        for (Event e : events) {
            if (e.start >= from && e.stop <= to) {
                validEvents.add(e);
            }
        }
        // 2. Сортируем отобранные события по времени окончания (stop),
        //    а при равном stop — по времени начала (start).
        //    Это ключевой шаг жадного алгоритма: первым выбираем событие,
        //    которое заканчивается раньше всего.
        validEvents.sort(Comparator.comparingInt((Event e) -> e.stop)
                .thenComparingInt(e -> e.start));
        // 3. Жадный проход: выбираем события, не пересекающиеся с последним выбранным
        int lastEnd = from; // or -infinity, but we start from 'from' boundary
        for (Event e : validEvents) {
            // Если начало текущего события не раньше, чем конец последнего выбранного,
            // то они не пересекаются (допускается стыковка: конец одного = начало следующего)
            if (e.start >= lastEnd) {
                result.add(e);  // добавляем событие в результат
                lastEnd = e.stop;  // обновляем конец последнего выбранного события
            }
        }
        return result;          //вернем итог
    }

    //событие у аудитории(два поля: начало и конец)
    // Вспомогательный класс, описывающий событие (интервал) с началом и концом
    static class Event {
        int start;
        int stop;

        Event(int start, int stop) {
            this.start = start;
            this.stop = stop;
        }

        @Override
        public String toString() {
            return "(" + start + ":" + stop + ")";
        }
    }
}