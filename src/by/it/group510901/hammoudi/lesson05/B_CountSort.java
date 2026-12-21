package by.it.group510901.hammoudi.lesson05;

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
        // Максимальное возможное значение элемента (по условию числа не превышают 10)
        int maxValue = 10;
        // Массив для подсчёта количества вхождений каждого значения от 0 до maxValue
        int[] count = new int[maxValue + 1];

        // Проходим по исходному массиву и увеличиваем счётчик для каждого элемента
        for (int i = 0; i < n; i++) {
            count[points[i]]++;
        }

        // Заполняем исходный массив отсортированными значениями
        int idx = 0;
        // Перебираем все возможные значения от 1 до maxValue (0 не встречается, т.к. числа натуральные)
        for (int value = 1; value <= maxValue; value++) {
            // Печатаем значение value столько раз, сколько оно встретилось
            for (int j = 0; j < count[value]; j++) {
                points[idx++] = value;
            }
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return points;
    }

}
