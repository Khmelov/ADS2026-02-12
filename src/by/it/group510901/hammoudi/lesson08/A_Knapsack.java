package by.it.group510901.hammoudi.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: рюкзак с повторами

Первая строка входа содержит целые числа
    1<=W<=100000     вместимость рюкзака
    1<=n<=300        сколько есть вариантов золотых слитков
                     (каждый можно использовать множество раз).
Следующая строка содержит n целых чисел, задающих веса слитков:
  0<=w[1]<=100000 ,..., 0<=w[n]<=100000

Найдите методами динамического программирования
максимальный вес золота, который можно унести в рюкзаке.


Sample Input:
10 3
1 4 8
Sample Output:
10

Sample Input 2:

15 3
2 8 16
Sample Output 2:
14

*/

public class A_Knapsack {

    int getMaxWeight(InputStream stream ) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        Scanner scanner = new Scanner(stream);
        // Читаем вместимость рюкзака
        int w = scanner.nextInt();
        // Читаем количество типов слитков
        int n = scanner.nextInt();
        // Массив весов слитков
        int gold[] = new int[n];
        for (int i = 0; i < n; i++) {
            gold[i] = scanner.nextInt();
        }

        // possible[t] = true, если можно набрать суммарный вес t (с повторениями)
        boolean[] possible = new boolean[w + 1];
        possible[0] = true; // базовый случай: вес 0 всегда достижим

        // Динамическое программирование: для каждого веса от 1 до w проверяем,
        // можно ли его получить, добавив один слиток к уже достижимому весу
        for (int weight = 1; weight <= w; weight++) {
            for (int g : gold) {
                // Если слиток ненулевого веса, и его можно добавить к весу (weight - g),
                // который уже достижим, то текущий вес достижим
                if (g != 0 && weight >= g && possible[weight - g]) {
                    possible[weight] = true;
                    break; // достаточно найти один способ
                }
            }
        }

        // Находим максимальный достижимый вес, не превышающий вместимость рюкзака
        int result = 0;
        for (int i = w; i >= 0; i--) {
            if (possible[i]) {
                result = i;
                break;
            }
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_Knapsack.class.getResourceAsStream("dataA.txt");
        A_Knapsack instance = new A_Knapsack();
        int res=instance.getMaxWeight(stream);
        System.out.println(res);
    }
}
