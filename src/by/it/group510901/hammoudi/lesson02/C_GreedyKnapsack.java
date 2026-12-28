package by.it.group510901.hammoudi.lesson02;
/*
Даны
1) объем рюкзака 4
2) число возможных предметов 60
3) сам набор предметов
    100 50
    120 30
    100 50
Все это указано в файле (by/it/a_khmelev/lesson02/greedyKnapsack.txt)

Необходимо собрать наиболее дорогой вариант рюкзака для этого объема
Предметы можно резать на кусочки (т.е. алгоритм будет жадным)
 */

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;

public class C_GreedyKnapsack {
    public static void main(String[] args) throws FileNotFoundException {
        // Засекаем время начала работы программы
        long startTime = System.currentTimeMillis();
        // Получаем входной поток данных из файла greedyKnapsack.txt, лежащего рядом с классом
        InputStream inputStream = C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt");
        // Создаём экземпляр класса и вызываем метод calc, который решает задачу
        double costFinal = new C_GreedyKnapsack().calc(inputStream);
        // Засекаем время окончания
        long finishTime = System.currentTimeMillis();
        // Выводим результат: максимальную стоимость и затраченное время
        System.out.printf("Общая стоимость %f (время %d)", costFinal, finishTime - startTime);
    }
    // Основной метод решения задачи о непрерывном рюкзаке (жадный алгоритм).
    // @param inputStream поток с входными данными: первое число — количество предметов,
    // второе — вместимость рюкзака, далее пары (стоимость, вес)
    // @return максимально возможная суммарная стоимость предметов (дробных)
    double calc(InputStream inputStream) throws FileNotFoundException {
        // Создаём сканер для чтения из потока
        Scanner input = new Scanner(inputStream);
        int n = input.nextInt();      //сколько предметов в файле, считываем количество предметов
        int W = input.nextInt();      //какой вес у рюкзака, считываем вместимость рюкзака (в кг)
        Item[] items = new Item[n];   //получим список предметов,  массив для хранения предметов
        // Заполняем массив предметами: каждому задаём стоимость и вес
        for (int i = 0; i < n; i++) { //создавая каждый конструктором
            items[i] = new Item(input.nextInt(), input.nextInt());
        }
        //покажем предметы
        // Выводим все предметы (для отладки)
        for (Item item : items) {
            System.out.println(item);
        }
        System.out.printf("Всего предметов: %d. Рюкзак вмещает %d кг.\n", n, W);

        //тут необходимо реализовать решение задачи
        //итогом является максимально воможная стоимость вещей в рюкзаке
        //вещи можно резать на кусочки (непрерывный рюкзак)
        // Сортируем предметы по убыванию удельной стоимости (cost/weight).
        // Чем выше стоимость за 1 кг, тем выгоднее брать такой предмет первым.
        // Используем лямбда-выражение для сравнения: (a, b) -> Double.compare(..., ...)
        // Обратите внимание: сравниваем b и a, чтобы получить сортировку по убыванию.
        Arrays.sort(items, (a, b) -> Double.compare(b.cost * 1.0 / b.weight, a.cost * 1.0 / a.weight));

        // накопленная стоимость предметов в рюкзаке
        double totalValue = 0.0;
        //тут реализуйте алгоритм сбора рюкзака
        //будет особенно хорошо, если с собственной сортировкой
        //кроме того, можете описать свой компаратор в классе Item

        //ваше решение.
        // оставшееся свободное место (в кг)
        int remainingCapacity = W;
        // Проходим по всем предметам в порядке убывания удельной стоимости
        for (Item item : items) {
            // Если рюкзак уже заполнен, выходим из цикла
            if (remainingCapacity <= 0) break;
            // Если предмет целиком помещается в оставшееся место
            if (item.weight <= remainingCapacity) {
                // take whole item
                totalValue += item.cost;
                remainingCapacity -= item.weight;
            } else {
                // Иначе берём только часть предмета (дробную), чтобы заполнить рюкзак до конца
                // take fraction of the item
                double fraction = (double) remainingCapacity / item.weight;
                totalValue += item.cost * fraction;
                remainingCapacity = 0;  // место закончилось
            }
        }
        // результат — максимальная стоимость
        double result = totalValue;
        // Выводим результат (два одинаковых вывода в оригинальном коде, оставляем как есть)
        System.out.printf("Удалось собрать рюкзак на сумму %f\n", result);
        System.out.printf("Удалось собрать рюкзак на сумму %f\n", result);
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
            //тут может быть ваш компаратор


            return 0;
        }
    }
}