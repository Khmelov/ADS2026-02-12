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
    Итерационно вычислить алгоритм преобразования двух данных непустых строк
    Вывести через запятую редакционное предписание в формате:
     операция("+" вставка, "-" удаление, "~" замена, "#" копирование)
     символ замены или вставки

    Sample Input 1:
    ab
    ab
    Sample Output 1:
    #,#,

    Sample Input 2:
    short
    ports
    Sample Output 2:
    -s,~p,#,#,#,+s,

    Sample Input 3:
    distance
    editing
    Sample Output 2:
    +e,#,#,-s,#,~i,#,-c,~g,


    P.S. В литературе обычно действия редакционных предписаний обозначаются так:
    - D (англ. delete) — удалить,
    + I (англ. insert) — вставить,
    ~ R (replace) — заменить,
    # M (match) — совпадение.
*/


public class C_EditDist {

    String getDistanceEdinting(String one, String two) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        // Длины строк
        int len1 = one.length();
        int len2 = two.length();
        // Таблица динамического программирования: dp[i][j] — минимальное количество операций
        // для преобразования первых i символов строки one в первые j символов строки two
        int[][] dp = new int[len1 + 1][len2 + 1];

        // Инициализация: чтобы из i символов получить пустую строку, нужно i удалений
        for (int i = 0; i <= len1; i++) dp[i][0] = i;
        // Чтобы из пустой строки получить j символов, нужно j вставок
        for (int j = 0; j <= len2; j++) dp[0][j] = j;

        // Заполнение таблицы
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                // Если символы совпадают, дополнительная операция не нужна
                if (one.charAt(i - 1) == two.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    // Иначе минимальная стоимость среди замены, удаления, вставки
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }

        // Восстановление редакционного предписания (последовательности операций)
        java.util.ArrayList<String> ops = new java.util.ArrayList<>();
        int i = len1, j = len2;
        // Идём от конечной ячейки к началу, определяя, какая операция была выполнена
        while (i > 0 || j > 0) {
            // Совпадение символов (копирование)
            if (i > 0 && j > 0 && one.charAt(i - 1) == two.charAt(j - 1) && dp[i][j] == dp[i - 1][j - 1]) {
                ops.add("#");          // операция копирования
                i--; j--;
            }
            // Замена символа
            else if (i > 0 && j > 0 && dp[i][j] == dp[i - 1][j - 1] + 1) {
                ops.add("~" + two.charAt(j - 1)); // замена на символ two[j-1]
                i--; j--;
            }
            // Удаление символа из первой строки
            else if (i > 0 && dp[i][j] == dp[i - 1][j] + 1) {
                ops.add("-" + one.charAt(i - 1)); // удалить символ one[i-1]
                i--;
            }
            // Вставка символа во вторую строку
            else if (j > 0 && dp[i][j] == dp[i][j - 1] + 1) {
                ops.add("+" + two.charAt(j - 1)); // вставить символ two[j-1]
                j--;
            }
        }
        // Так как мы шли с конца, операции получились в обратном порядке — переворачиваем
        java.util.Collections.reverse(ops);
        // Склеиваем операции через запятую
        StringBuilder sb = new StringBuilder();
        for (String op : ops) {
            sb.append(op).append(",");
        }
        String result = sb.toString();
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_EditDist.class.getResourceAsStream("dataABC.txt");
        C_EditDist instance = new C_EditDist();
        Scanner scanner = new Scanner(stream);
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(),scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(),scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(),scanner.nextLine()));
    }

}