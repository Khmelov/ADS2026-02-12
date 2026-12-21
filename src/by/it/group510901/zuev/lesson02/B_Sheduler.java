package by.it.group510901.zuev.lesson02;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

List<Event> calcStartTimes(Event[] events, int from, int to) {
    List<Event> result = new ArrayList<>();

    // 1. Отбираем события, полностью лежащие внутри интервала [from, to]
    List<Event> suitable = new ArrayList<>();
    for (Event e : events) {
        if (e.start >= from && e.stop <= to) {
            suitable.add(e);
        }
    }

    // 2. Сортируем подходящие события по времени окончания (stop)
    Collections.sort(suitable, Comparator.comparingInt(e -> e.stop));

    // 3. Жадный выбор: первое событие всегда берём, дальше только те,
    //    которые начинаются не раньше окончания предыдущего выбранного
    int lastStop = from;  // начальное значение – левая граница интервала
    for (Event e : suitable) {
        if (e.start >= lastStop) {
            result.add(e);
            lastStop = e.stop;
        }
    }

    List<Event> calcStartTimes(Event[] events, int from, int to) {
        List<Event> result = new ArrayList<>();

        // 1. Отбираем события, полностью лежащие внутри интервала [from, to]
        List<Event> suitable = new ArrayList<>();
        for (Event e : events) {
            if (e.start >= from && e.stop <= to) {
                suitable.add(e);
            }
        }

        // 2. Сортируем подходящие события по времени окончания (stop)
        Collections.sort(suitable, Comparator.comparingInt(e -> e.stop));

        // 3. Жадный выбор: первое событие всегда берём, дальше только те,
        //    которые начинаются не раньше окончания предыдущего выбранного
        int lastStop = from;  // начальное значение – левая граница интервала
        for (Event e : suitable) {
            if (e.start >= lastStop) {
                result.add(e);
                lastStop = e.stop;
            }
        }

        return result;
    }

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