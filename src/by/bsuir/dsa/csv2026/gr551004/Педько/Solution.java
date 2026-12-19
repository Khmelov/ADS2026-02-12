package by.bsuir.dsa.csv2026.gr551004.Педько;

import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Scanner;
import java.util.TreeMap;

/**
 * Диспетчер лифта: сумма времён ожидания заявок на остановку (политика SCAN).
 *
 * Модель: заявка = (время появления t, этаж f, направление up/down).
 * Этаж высадки не моделируется; заявка обслужена в момент остановки лифта
 * на её этаже в её направлении. Ожидание = момент обслуживания - t.
 * Все заявки корректны, включая down на этаже 1 и up на этаже N.
 * Остановка на этаже занимает 1 единицу времени, переезд на 1 этаж — 1.
 *
 * Ответ — сумма времён ожидания всех обслуженных заявок (long).
 */
public class Solution {

    public static void main(String[] args) throws Exception {
        InputStream stream = Solution.class.getResourceAsStream("dataElevator.txt");
        if (stream == null) {
            throw new IllegalStateException("dataElevator.txt not found next to ElevatorDispatcher.class");
        }
        System.out.println(new Solution().totalWaitingTime(stream));
    }

    /** Обёртка: читает данные и передаёт их в основной метод. */
    long totalWaitingTime(InputStream stream) {
        ElevatorInput in = ElevatorInput.read(stream);
        return totalWaitingTime(in.N, in.Q, in.startFloor, in.startIsUp, in.t, in.f, in.isUp);
    }

    /** Основной метод на явных данных — его и вызывают тесты. */
    long totalWaitingTime(int N, int Q, int startFloor, boolean startIsUp,
            long[] t, int[] f, boolean[] isUp) {
        if (Q == 0)
            return 0L;

        TreeMap<Integer, ArrayDeque<Long>> upFloors = new TreeMap<>();
        TreeMap<Integer, ArrayDeque<Long>> downFloors = new TreeMap<>();

        long now = 0L;
        int floor = startFloor;
        boolean dirUp = startIsUp;

        int next = 0;
        long servedWaitSum = 0L;
        int servedCount = 0;

        while (servedCount < Q) {
            while (next < Q && t[next] <= now) {
                int fl = f[next];
                boolean up = isUp[next];
                TreeMap<Integer, ArrayDeque<Long>> map = up ? upFloors : downFloors;
                map.computeIfAbsent(fl, k -> new ArrayDeque<>()).addLast(t[next]);
                next++;
            }

            TreeMap<Integer, ArrayDeque<Long>> curMap = dirUp ? upFloors : downFloors;
            Integer target = dirUp ? curMap.ceilingKey(floor) : curMap.floorKey(floor);

            if (target != null) {
                long dist = Math.abs((long) target - floor);
                long arrival = now + dist;
                long limit = (next < Q) ? t[next] : Long.MAX_VALUE;

                if (arrival > limit) {
                    long step = limit - now;
                    if (step > 0) {
                        floor += dirUp ? (int) step : -(int) step;
                        now = limit;
                    } else {
                        floor += dirUp ? 1 : -1;
                        now += 1;
                    }
                    continue;
                }

                floor = target;
                now = arrival;

                ArrayDeque<Long> q = curMap.get(target);
                if (q != null) {
                    while (!q.isEmpty()) {
                        servedWaitSum += (now - q.pollFirst());
                        servedCount++;
                    }
                    curMap.remove(target);
                }
                now += 1;
            } else {
                TreeMap<Integer, ArrayDeque<Long>> otherMap = dirUp ? downFloors : upFloors;
                if (!otherMap.isEmpty()) {
                    dirUp = !dirUp;
                } else if (next < Q) {
                    now = Math.max(now, t[next]);
                } else {
                    break;
                }
            }
        }
        return servedWaitSum;
    }

    /**
     * Разбор входных данных задачи "Диспетчер лифта".
     * Вложенный класс: лежит в том же файле, что и ElevatorDispatcher.
     */
    public static final class ElevatorInput {
        public final int N;
        public final int Q;
        public final int startFloor;
        public final boolean startIsUp;
        public final long[] t;
        public final int[] f;
        public final boolean[] isUp;

        private ElevatorInput(int N, int Q, int startFloor, boolean startIsUp,
                long[] t, int[] f, boolean[] isUp) {
            this.N = N;
            this.Q = Q;
            this.startFloor = startFloor;
            this.startIsUp = startIsUp;
            this.t = t;
            this.f = f;
            this.isUp = isUp;
        }

        public static ElevatorInput read(InputStream stream) {
            Scanner scanner = new Scanner(stream);
            int N = scanner.nextInt();
            int Q = scanner.nextInt();
            int startFloor = scanner.nextInt();
            boolean startIsUp = scanner.next().equals("up");

            long[] t = new long[Q];
            int[] f = new int[Q];
            boolean[] isUp = new boolean[Q];

            for (int i = 0; i < Q; i++) {
                t[i] = scanner.nextLong();
                f[i] = scanner.nextInt();
                isUp[i] = scanner.next().equals("up");
            }
            return new ElevatorInput(N, Q, startFloor, startIsUp, t, f, isUp);
        }
    }
}