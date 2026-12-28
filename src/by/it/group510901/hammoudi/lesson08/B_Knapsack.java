package by.it.group510901.hammoudi.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: рюкзак без повторов

Первая строка входа содержит целые числа
    1<=W<=100000     вместимость рюкзака
    1<=n<=300        число золотых слитков
                    (каждый можно использовать только один раз).
Следующая строка содержит n целых чисел, задающих веса каждого из слитков:
  0<=w[1]<=100000 ,..., 0<=w[n]<=100000

Найдите методами динамического программирования
максимальный вес золота, который можно унести в рюкзаке.

Sample Input:
10 3
1 4 8
Sample Output:
9

*/

public class B_Knapsack {

    int getMaxWeight(InputStream stream ) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        Scanner scanner = new Scanner(stream);
        // Вместимость рюкзака
        int w = scanner.nextInt();
        // Количество слитков
        int n = scanner.nextInt();
        // Массив весов слитков
        int gold[] = new int[n];
        for (int i = 0; i < n; i++) {
            gold[i] = scanner.nextInt();
        }

        // possible[t] = true, если можно набрать суммарный вес t, possible[t] означает, можно ли набрать вес t
        // используя каждый слиток не более одного раза
        boolean[] possible = new boolean[w + 1];
        possible[0] = true; // вес 0 достижим (ничего не кладём)

        // Перебираем все слитки
        // Для каждого слитка массив обновляется в обратном направлении
        for (int i = 0; i < n; i++) {
            int weight = gold[i];
            // Идём от максимального веса вниз, чтобы не использовать один слиток несколько раз
            for (int j = w; j >= weight; j--) {
                if (possible[j - weight]) {
                    possible[j] = true;
                }
            }
        }

        // В конце программа находит и возвращает наибольший достижимый вес, не превышающий вместимость.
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
        InputStream stream = B_Knapsack.class.getResourceAsStream("dataB.txt");
        B_Knapsack instance = new B_Knapsack();
        int res=instance.getMaxWeight(stream);
        System.out.println(res);
    }

}
