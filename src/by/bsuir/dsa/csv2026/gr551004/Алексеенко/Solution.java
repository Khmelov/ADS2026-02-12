package by.bsuir.dsa.csv2026.gr551004.Алексеенко;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.StringTokenizer;

public class Solution {
    static class Input {
        private final BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        private StringTokenizer tokens = new StringTokenizer("");

        int nextInt() throws IOException {
            while (!tokens.hasMoreTokens()) {
                String line = reader.readLine();
                if (line == null) throw new EOFException();
                // пропускаем пробелы, табуляцию и метку BOM в начале файла
                tokens = new StringTokenizer(line, " \t\f\uFEFF");
            }
            return Integer.parseInt(tokens.nextToken());
        }
    }

    public static void main(String[] args) throws IOException {
        Input in = new Input();
        int n = in.nextInt();

        int[] artist = new int[2 * n + 1];
        int[] low = new int[2 * n + 1];
        int[] high = new int[2 * n + 1];

        // вторая копия нужна для перехода с последнего трека на первый
        for (int i = 1; i <= n; i++) {
            artist[i] = artist[i + n] = in.nextInt();
            low[i] = low[i + n] = in.nextInt();
            high[i] = high[i + n] = in.nextInt();
        }

        int[] last = new int[n + 1];
        ArrayDeque<Integer> maxLow = new ArrayDeque<>();
        ArrayDeque<Integer> minHigh = new ArrayDeque<>();

        int left = 1;
        int bestStart = 1;
        int bestLength = 0;

        for (int right = 1; right < 2 * n; right++) {
            int id = artist[right];

            // в очередях храним позиции треков
            while (!maxLow.isEmpty() && low[maxLow.getLast()] <= low[right]) {
                maxLow.removeLast();
            }
            maxLow.addLast(right);

            while (!minHigh.isEmpty() && high[minHigh.getLast()] >= high[right]) {
                minHigh.removeLast();
            }
            minHigh.addLast(right);

            // сдвигаем начало, пока есть повтор или нет общего темпа
            while (last[id] >= left || low[maxLow.getFirst()] > high[minHigh.getFirst()]) {
                if (maxLow.getFirst() == left) maxLow.removeFirst();
                if (minHigh.getFirst() == left) minHigh.removeFirst();
                left++;
            }
            last[id] = right;

            if (left > n) break;

            int length = right - left + 1;
            if (length > bestLength) {
                bestStart = left;
                bestLength = length;
            }
        }

        System.out.println(bestStart + " " + bestLength);
    }
}