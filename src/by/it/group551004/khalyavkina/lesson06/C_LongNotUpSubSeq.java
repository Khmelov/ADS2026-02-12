package by.it.group551004.khalyavkina.lesson06;

import java.io.FileInputStream;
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
        InputStream stream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        instance.getNotUpSeqSize(stream);
    }

    int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        // Если IDE не скопировала ресурс в каталог сборки,
        // читаем тот же файл из исходной папки проекта.
        if (stream == null) {
            stream = new FileInputStream("src/by/it/group551004/khalyavkina/lesson06/dataC.txt");
        }
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        //общая длина последовательности
        int n = scanner.nextInt();
        int[] m = new int[n];
        //читаем всю последовательность
        for (int i = 0; i < n; i++) {
            m[i] = scanner.nextInt();
        }

        // tails[k] — индекс последнего элемента лучшей
        // невозрастающей подпоследовательности длины k + 1.
        int[] tails = new int[n];
        int[] previous = new int[n];
        int maxLen = 0;

        for (int i = 0; i < n; i++) {
            // Двоичный поиск первой позиции с меньшим значением.
            // Равные элементы разрешены, поэтому идем вправо.
            int left = 0;
            int right = maxLen;

            while (left < right) {
                int mid = left + (right - left) / 2;
                if (m[tails[mid]] >= m[i]) {
                    left = mid + 1;
                } else {
                    right = mid;
                }
            }

            previous[i] = left == 0 ? -1 : tails[left - 1];
            tails[left] = i;

            if (left == maxLen) {
                maxLen++;
            }
        }

        // Восстанавливаем индексы подпоследовательности.
        int[] indexes = new int[maxLen];
        int current = maxLen == 0 ? -1 : tails[maxLen - 1];
        for (int i = maxLen - 1; i >= 0; i--) {
            indexes[i] = current + 1;
            current = previous[current];
        }

        System.out.println(maxLen);
        StringBuilder output = new StringBuilder();
        for (int index : indexes) {
            if (output.length() > 0) {
                output.append(' ');
            }
            output.append(index);
        }
        System.out.println(output);

        return maxLen;
    }

}