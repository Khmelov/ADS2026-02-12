package by.it.group510901.hammoudi.lesson06;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: наибольшая невозростающая подпоследовательность

Дано:
    целое число 1<=n<=1E5 ( ОБРАТИТЕ ВНИМАНИЕ НА РАЗМЕРНОСТЬ! )
    массив A[1…n] натуральных чисел, не превосходящих 2E9.

Необходимо:
    Выведите максимальное 1<=k<=n, для которого гарантированно найдётся
    подпоследовательность индексов i[1]<i[2]<…<i[k] <= длины k,
    для которой каждый элемент A[i[k]] не больше любого предыдущего
    т.е. для всех 1<=j<k, A[i[j]]>=A[i[j+1]].

    В первой строке выведите её длину k,
    во второй - её индексы i[1]<i[2]<…<i[k]
    соблюдая A[i[1]]>=A[i[2]]>= ... >=A[i[n]].

    (индекс начинается с 1)

Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ

    Sample Input:
    5
    5 3 4 4 2

    Sample Output:
    4
    1 3 4 5
*/


public class C_LongNotUpSubSeq {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_LongDivComSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(stream);
        System.out.print(result);
    }

    int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        //общая длина последовательности
        int n = scanner.nextInt();
        int[] m = new int[n];
        //читаем всю последовательность
        for (int i = 0; i < n; i++) {
            m[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи методами динамического программирования (!!!)
        // Преобразуем массив, заменив числа на противоположные по знаку.
        // Но здесь нам нужна невозрастающая, поэтому достаточно преобразовать и искать
        // наибольшую строго возрастающую подпоследовательность для отрицательных чисел.
        int[] neg = new int[n];

        for (int i = 0; i < n; i++) {
            neg[i] = -m[i];
        }
        // tails[i] — наименьший возможный последний элемент возрастающей подпоследовательности длины i+1
        int[] tails = new int[n];
        // текущая длина максимальной возрастающей подпоследовательности
        int len = 0;
        // Обрабатываем каждый элемент neg в порядке исходной последовательности
        for (int x : neg) {
            // Бинарный поиск позиции, куда можно вставить x в tails,
            // чтобы сохранить свойство tails[i] — минимальные хвосты.
            int lo = 0, hi = len;
            while (lo < hi) {
                int mid = (lo + hi) / 2;
                // Ищем первое место, где tails[mid] > x (для строго возрастающей)
                if (tails[mid] > x) {
                    hi = mid;
                } else {
                    lo = mid + 1;
                }
            }
            // Вставляем x в найденную позицию
            tails[lo] = x;
            // Если вставили в конец, увеличиваем длину
            if (lo == len) len++;
        }
        // len — длина наибольшей возрастающей подпоследовательности для neg,
        // что соответствует длине наибольшей невозрастающей подпоследовательности для m.
        int result = len;
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

}