<<<<<<<< HEAD:src/by/it/group510901/kushnerevich/lesson05/B_CountSort.java
package by.it.group510901.kushnerevich.lesson05;
========
package by.it.group551004.sidorova.lesson05;
>>>>>>>> a5d2eafe37414f501ad288bb677e420ab451eb9d:src/by/it/group551004/sidorova/lesson05/B_CountSort.java

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Первая строка содержит число 1<=n<=10000, вторая - n натуральных чисел, не превышающих 10.
Выведите упорядоченную по неубыванию последовательность этих чисел.

При сортировке реализуйте метод со сложностью O(n)

Пример: https://karussell.wordpress.com/2010/03/01/fast-integer-sorting-algorithm-on/
Вольный перевод: http://programador.ru/sorting-positive-int-linear-time/
*/

public class B_CountSort {


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_CountSort.class.getResourceAsStream("dataB.txt");
        B_CountSort instance = new B_CountSort();
        int[] result = instance.countSort(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] countSort(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        //размер массива
        int n = scanner.nextInt();
        int[] points = new int[n];

        //читаем точки
        for (int i = 0; i < n; i++) {
            points[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи с применением сортировки подсчетом

        // Так как числа не превышают 10, диапазон значений от 0 до 10
        // (натуральные числа, скорее всего от 1 до 10, но для надежности возьмем 0-10)
        int MAX_VALUE = 10;

        //  Создаем массив для подсчета количества каждого числа
        int[] count = new int[MAX_VALUE + 1]; // индексы 0..10

        //  Подсчитываем, сколько раз встречается каждое число
        for (int i = 0; i < n; i++) {
            count[points[i]]++;
        }

        //  Восстанавливаем отсортированный массив
        int index = 0; // текущая позиция для записи в результирующий массив
        for (int value = 0; value <= MAX_VALUE; value++) {
            // Записываем число value столько раз, сколько оно встретилось
            for (int j = 0; j < count[value]; j++) {
                points[index++] = value;
            }
        }

        // Альтернативный, более эффективный способ без вложенного цикла:
        // Можно было бы использовать второй массив для результата,
        // но для простоты и наглядности оставим текущий вариант

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return points;
    }

}