package by.it.group551004.khalyavkina.lesson02;
/*
Даны
1) объем рюкзака 60
2) число возможных предметов 4
3) сам набор предметов
    60 20
    100 50
    120 30
    100 50
Все это указано в файле greedyKnapsack.txt рядом с классом.

Необходимо собрать наиболее дорогой вариант рюкзака для этого объема
Предметы можно резать на кусочки (т.е. алгоритм будет жадным)
 */

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;

public class C_GreedyKnapsack {
    public static void main(String[] args) throws FileNotFoundException {
        long startTime = System.currentTimeMillis();
        InputStream inputStream = C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt");
        double costFinal = new C_GreedyKnapsack().calc(inputStream);
        long finishTime = System.currentTimeMillis();
        System.out.printf("Общая стоимость %f (время %d)", costFinal, finishTime - startTime);
    }

    double calc(InputStream inputStream) throws FileNotFoundException {
        if (inputStream == null) {
            throw new FileNotFoundException("greedyKnapsack.txt");
        }

        Scanner input = new Scanner(inputStream);
        int n = input.nextInt();      // количество предметов
        int W = input.nextInt();     // вместимость рюкзака
        Item[] items = new Item[n];

        for (int i = 0; i < n; i++) {
            items[i] = new Item(input.nextInt(), input.nextInt());
        }

        // Сортируем по убыванию стоимости одного килограмма.
        Arrays.sort(items);

        double result = 0;
        for (Item item : items) {
            if (W <= 0) {
                break;
            }

            // Берем предмет целиком или его часть.
            int takenWeight = Math.min(W, item.weight);
            result += (double) item.cost / item.weight * takenWeight;
            W -= takenWeight;
        }

        System.out.printf("Удалось собрать рюкзак на сумму %f%n", result);
        return result;
    }

    private static class Item implements Comparable<Item> {
        int cost;
        int weight;

        Item(int cost, int weight) {
            this.cost = cost;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "Item{" +
                    "cost=" + cost +
                    ", weight=" + weight +
                    '}';
        }

        @Override
        public int compareTo(Item o) {
            // Сравниваем удельную стоимость без целочисленного деления.
            return Double.compare((double) o.cost / o.weight,
                    (double) cost / weight);
        }
    }
}