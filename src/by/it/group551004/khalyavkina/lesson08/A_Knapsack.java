package by.it.group551004.khalyavkina.lesson08;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.UncheckedIOException;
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
        // Резервное чтение, если IDE не скопировала ресурс в каталог сборки.
        if (stream == null) {
            try {
                stream = new FileInputStream(
                        "src/by/it/group551004/khalyavkina/lesson08/dataA.txt");
            } catch (FileNotFoundException e) {
                throw new UncheckedIOException(e);
            }
        }
        Scanner scanner = new Scanner(stream);
        int w = scanner.nextInt();
        int n = scanner.nextInt();
        int[] gold = new int[n];
        for (int i = 0; i < n; i++) {
            gold[i] = scanner.nextInt();
        }
        scanner.close();

        // dp[j] — максимальный вес при вместимости j.
        int[] dp = new int[w + 1];
        for (int weight : gold) {
            // Нулевой вес не меняет результат.
            if (weight == 0 || weight > w) {
                continue;
            }

            // Движемся слева направо: один слиток можно использовать
            // несколько раз, поскольку dp[j - weight] уже обновлен.
            for (int j = weight; j <= w; j++) {
                dp[j] = Math.max(dp[j], dp[j - weight] + weight);
            }
        }

        return dp[w];
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_Knapsack.class.getResourceAsStream("dataA.txt");
        A_Knapsack instance = new A_Knapsack();
        int res=instance.getMaxWeight(stream);
        System.out.println(res);
    }
}
