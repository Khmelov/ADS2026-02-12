package by.bsuir.dsa.csv2026.gr510901.Блышко;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Solution {
    private static final class Runner {
        final int id;
        long finishTime;

        Runner(int id) {
            this.id = id;
        }
    }

    private static final class Input {
        private final BufferedInputStream stream = new BufferedInputStream(System.in);

        long nextLong() throws IOException {
            int c;
            do {
                c = stream.read();
                if (c == -1) {
                    throw new java.io.EOFException("Expected an integer");
                }
            } while (c <= ' ');

            long value = 0;
            while (c >= '0' && c <= '9') {
                value = value * 10 + c - '0';
                c = stream.read();
            }
            return value;
        }
    }

    public static void main(String[] args) throws IOException {
        Input input = new Input();
        int buildCount = (int) input.nextLong();
        int runnerCount = (int) input.nextLong();

        if (buildCount == 0) {
            System.out.println("-1 -1 0");
            return;
        }

        PriorityQueue<Runner> available = new PriorityQueue<>(
                runnerCount,
                Comparator.comparingLong((Runner runner) -> runner.finishTime)
                        .thenComparingInt(runner -> runner.id));
        for (int id = 1; id <= runnerCount; id++) {
            available.add(new Runner(id));
        }

        int bestBuild = -1;
        int bestRunner = -1;
        long bestWait = 0;
        for (int id = 1; id <= buildCount; id++) {
            long arrival = input.nextLong();
            long duration = input.nextLong();

            Runner runner = available.remove();
            long start = Math.max(arrival, runner.finishTime);
            long wait = start - arrival;
            if (wait > bestWait) {
                bestBuild = id;
                bestRunner = runner.id;
                bestWait = wait;
            }

            runner.finishTime = start + duration;
            available.add(runner);
        }

        System.out.println(bestBuild + " " + bestRunner + " " + bestWait);
    }
}
