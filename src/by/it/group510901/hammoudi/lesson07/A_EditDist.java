package by.it.group510901.hammoudi.lesson07;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: расстояние Левенштейна
    https://ru.wikipedia.org/wiki/Расстояние_Левенштейна
    http://planetcalc.ru/1721/

Дано:
    Две данных непустые строки длины не более 100, содержащие строчные буквы латинского алфавита.

Необходимо:
    Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ
    Рекурсивно вычислить расстояние редактирования двух данных непустых строк

    Sample Input 1:
    ab
    ab
    Sample Output 1:
    0

    Sample Input 2:
    short
    ports
    Sample Output 2:
    3

    Sample Input 3:
    distance
    editing
    Sample Output 3:
    5

*/

public class A_EditDist {


    int getDistanceEdinting(String one, String two) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        // Длины строк
        int len1 = one.length();
        int len2 = two.length();

        // создаётся таблица, где каждая ячейка хранит минимальное расстояние для первых символов первой строки и первых символов второй.
        // между первыми i символами строки one и первыми j символами строки two
        int[][] dp = new int[len1 + 1][len2 + 1];

        // Инициализация: чтобы получить пустую строку из i символов, нужно i удалений
        for (int i = 0; i <= len1; i++) {
            dp[i][0] = i;
        }
        // Чтобы получить строку из j символов из пустой строки, нужно j вставок
        for (int j = 0; j <= len2; j++) {
            dp[0][j] = j;
        }
        // Заполнение таблицы, Таблица заполняется слева направо и сверху вниз,
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                // Если символы совпадают, дополнительная операция не нужна
                if (one.charAt(i - 1) == two.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    // Иначе берём минимум из трёх возможных операций:
                    // замена (dp[i-1][j-1]), удаление (dp[i-1][j]), вставка (dp[i][j-1])
                    // и прибавляем 1 (стоимость операции)
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }
        // Результат — значение в правой нижней ячейке таблицы
        // считывает пары строк из файла и выводит для каждой расстояние редактирования.
        int result = dp[len1][len2];
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_EditDist.class.getResourceAsStream("dataABC.txt");
        A_EditDist instance = new A_EditDist();
        Scanner scanner = new Scanner(stream);
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
    }
}
