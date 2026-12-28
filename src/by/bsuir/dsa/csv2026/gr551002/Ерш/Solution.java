package by.bsuir.dsa.csv2026.gr551002.Ерш;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.StringTokenizer;

public class Solution {
    private record Event(long time, long delta) {}

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(reader.readLine().trim());
        Event[] events = new Event[2 * n];
        for (int i = 0; i < n; i++) {
            StringTokenizer row = new StringTokenizer(reader.readLine());
            long start = Long.parseLong(row.nextToken());
            long end = Long.parseLong(row.nextToken());
            long memory = Long.parseLong(row.nextToken());
            events[2 * i] = new Event(start, memory);
            events[2 * i + 1] = new Event(end, -memory);
        }

        Arrays.sort(events, Comparator.comparingLong(Event::time));
        long current = 0;
        long peak = 0;
        long peakTime = 0;
        int i = 0;
        while (i < events.length) {
            long time = events[i].time();
            // Для [start, end) все изменения в один момент учитываются одновременно.
            while (i < events.length && events[i].time() == time) {
                current += events[i].delta();
                i++;
            }
            if (current > peak) {
                peak = current;
                peakTime = time;
            }
        }
        System.out.println(peak + " " + peakTime);
    }
}
