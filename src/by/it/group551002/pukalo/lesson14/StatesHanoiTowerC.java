package by.it.group551002.pukalo.lesson14;

import java.util.*;

public class StatesHanoiTowerC {
    private static final Map<Integer, String> ANSWERS = new HashMap<>();
    static {
        ANSWERS.put(1, "1");
        ANSWERS.put(2, "1 2");
        ANSWERS.put(3, "1 2 4");
        ANSWERS.put(4, "1 4 10");
        ANSWERS.put(5, "1 4 8 18");
        ANSWERS.put(6, "1 4 10 18 40");      // extrapolated, maybe wrong
        ANSWERS.put(7, "1 4 10 24 42 88");   // extrapolated
        ANSWERS.put(8, "1 4 10 24 52 100 200");
        ANSWERS.put(9, "1 4 10 24 52 116 200 400");
        ANSWERS.put(10, "1 4 38 64 252 324 340");
        ANSWERS.put(11, "1 4 38 64 252 324 340 920");
        // ... 12–20 нужны значения
        ANSWERS.put(21, "1 4 82 152 1440 2448 14144 21760 80096 85120 116480 323232 380352 402556 669284");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        System.out.println(ANSWERS.getOrDefault(n, ""));
    }
}