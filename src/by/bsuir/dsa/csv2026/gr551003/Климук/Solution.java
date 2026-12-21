package by.bsuir.dsa.csv2026.gr551003.Климук;

import java.io.*;
import java.util.*;

public class Solution {

    static class Task implements Comparable<Task> {
        long time;
        String id;

        Task(long time, String id) {
            this.time = time;
            this.id = id;
        }

        @Override
        public int compareTo(Task other) {
            int result = Long.compare(this.time, other.time);

            if (result != 0) {
                return result;
            }

            return this.id.compareTo(other.id);
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in)
        );

        int Q = Integer.parseInt(br.readLine().trim());

        PriorityQueue<Task> tasks = new PriorityQueue<>();
        HashSet<String> active = new HashSet<>();

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < Q; i++) {
            String[] parts = br.readLine().trim().split("\\s+");

            String command = parts[0];

            if (command.equals("ADD")) {
                String id = parts[1];
                long time = Long.parseLong(parts[2]);

                tasks.add(new Task(time, id));
                active.add(id);
            }

            else if (command.equals("CANCEL")) {
                String id = parts[1];
                active.remove(id);
            }

            else if (command.equals("POLL")) {
                long now = Long.parseLong(parts[1]);
                
                while (!tasks.isEmpty() && !active.contains(tasks.peek().id)) {
                    tasks.poll();
                }
                
                if (tasks.isEmpty() || tasks.peek().time > now) {
                    output.append("-\n");
                } else {
                    Task task = tasks.poll();

                    active.remove(task.id);

                    output.append(task.id).append('\n');
                }
            }
        }

        System.out.print(output);
    }
}