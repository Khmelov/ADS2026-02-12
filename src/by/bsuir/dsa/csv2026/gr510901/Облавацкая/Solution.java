package by.bsuir.dsa.csv2026.gr510901.Облавацкая;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Эталонное решение для задачи «Потоковая детекция дробления платежей с учётом Watermark».
 *
 * <p>Этапы конвейера (моделируют топологию Apache Flink KeyedProcessFunction):
 * <ol>
 *   <li>Глобальная фильтрация по Watermark (с допустимым опозданием L) в порядке поступления событий.</li>
 *   <li>Детерминированное упорядочивание по времени события: (eventTime по возрастанию, arrivalIdx по возрастанию).</li>
 *   <li>Независимое скользящее окно [t - W, t] для каждой карты на базе дека (ArrayDeque) и счётчика мерчантов.</li>
 * </ol>
 *
 * <p>Сложность: O(N log N) по времени, O(N) по памяти.
 */
public final class Solution {

    private static final class Event {
        final int txId;
        final long eventTime;
        final int cardId;
        final int merchantId;
        final long amount;
        final int arrivalIdx;

        Event(int txId, long eventTime, int cardId, int merchantId, long amount, int arrivalIdx) {
            this.txId = txId;
            this.eventTime = eventTime;
            this.cardId = cardId;
            this.merchantId = merchantId;
            this.amount = amount;
            this.arrivalIdx = arrivalIdx;
        }
    }

    private static final class CardWindow {
        final ArrayDeque<Event> window = new ArrayDeque<>();
        final HashMap<Integer, Integer> merchantCounts = new HashMap<>();
        long windowSum = 0L;

        void add(Event event) {
            window.addLast(event);
            windowSum += event.amount;
            merchantCounts.merge(event.merchantId, 1, Integer::sum);
        }

        void evictExpired(long minAllowedTime) {
            while (!window.isEmpty() && window.peekFirst().eventTime < minAllowedTime) {
                Event expired = window.removeFirst();
                windowSum -= expired.amount;
                int updatedCount = merchantCounts.get(expired.merchantId) - 1;
                if (updatedCount == 0) {
                    merchantCounts.remove(expired.merchantId);
                } else {
                    merchantCounts.put(expired.merchantId, updatedCount);
                }
            }
        }

        int distinctMerchants() {
            return merchantCounts.size();
        }
    }

    private static final class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = new BufferedInputStream(in, 1 << 16);
        }

        private int readByte() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }

        long nextLong() throws IOException {
            int c = readByte();
            while (c >= 0 && c <= 32) {
                c = readByte();
            }
            if (c < 0) {
                throw new IOException("Unexpected end of input");
            }
            boolean negative = false;
            if (c == '-') {
                negative = true;
                c = readByte();
            }
            long value = 0L;
            while (c > 32) {
                value = value * 10L + (c - '0');
                c = readByte();
            }
            return negative ? -value : value;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(System.in);

        int n = scanner.nextInt();
        long windowWidth = scanner.nextLong();
        long allowedLateness = scanner.nextLong();
        long sumThreshold = scanner.nextLong();
        int minMerchants = scanner.nextInt();

        // Этап 1: глобальная фильтрация по Event-Time Watermark в порядке поступления.
        ArrayList<Event> acceptedList = new ArrayList<>(n);
        long maxSeenTime = 0L;
        int lateCount = 0;

        for (int i = 0; i < n; i++) {
            int txId = scanner.nextInt();
            long eventTime = scanner.nextLong();
            int cardId = scanner.nextInt();
            int merchantId = scanner.nextInt();
            long amount = scanner.nextLong();

            if (i == 0) {
                maxSeenTime = eventTime;
                acceptedList.add(new Event(txId, eventTime, cardId, merchantId, amount, i));
            } else if (eventTime < maxSeenTime - allowedLateness) {
                // Время события строго меньше порога Watermark: отправляем в side output и отбрасываем.
                lateCount++;
            } else {
                if (eventTime > maxSeenTime) {
                    maxSeenTime = eventTime;
                }
                acceptedList.add(new Event(txId, eventTime, cardId, merchantId, amount, i));
            }
        }

        // Этап 2: сортируем принятые события детерминированно по (eventTime ASC, arrivalIdx ASC).
        // TimSort на массиве объектов гарантирует O(N log N) в худшем случае.
        Event[] accepted = acceptedList.toArray(new Event[0]);
        Arrays.sort(accepted, (a, b) -> {
            int cmp = Long.compare(a.eventTime, b.eventTime);
            return cmp != 0 ? cmp : Integer.compare(a.arrivalIdx, b.arrivalIdx);
        });

        // Этап 3: независимый расчёт скользящего окна по каждой карте (аналог keyBy(cardId)).
        HashMap<Integer, CardWindow> windowsByCard = new HashMap<>();
        ArrayList<Integer> alertedTxIds = new ArrayList<>();

        for (Event event : accepted) {
            CardWindow state = windowsByCard.computeIfAbsent(event.cardId, k -> new CardWindow());
            state.add(event);
            state.evictExpired(event.eventTime - windowWidth);

            if (state.windowSum >= sumThreshold && state.distinctMerchants() >= minMerchants) {
                alertedTxIds.add(event.txId);
            }
        }

        StringBuilder out = new StringBuilder();
        out.append(lateCount).append(' ').append(alertedTxIds.size()).append('\n');
        if (alertedTxIds.isEmpty()) {
            out.append("NONE\n");
        } else {
            for (int i = 0; i < alertedTxIds.size(); i++) {
                if (i > 0) {
                    out.append(' ');
                }
                out.append(alertedTxIds.get(i));
            }
            out.append('\n');
        }
        System.out.print(out.toString());
    }
}
