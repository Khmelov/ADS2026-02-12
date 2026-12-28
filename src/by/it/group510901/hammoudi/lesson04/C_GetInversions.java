package by.it.group510901.hammoudi.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Рассчитать число инверсий одномерного массива.
Сложность алгоритма должна быть не хуже, чем O(n log n)

Первая строка содержит число 1<=n<=10000,
вторая - массив A[1…n], содержащий натуральные числа, не превосходящие 10E9.
Необходимо посчитать число пар индексов 1<=i<j<n, для которых A[i]>A[j].

    (Такая пара элементов называется инверсией массива.
    Количество инверсий в массиве является в некотором смысле
    его мерой неупорядоченности: например, в упорядоченном по неубыванию
    массиве инверсий нет вообще, а в массиве, упорядоченном по убыванию,
    инверсию образуют каждые (т.е. любые) два элемента.
    )

Sample Input:
5
2 3 9 2 9
Sample Output:
2

Головоломка (т.е. не обязательно).
Попробуйте обеспечить скорость лучше, чем O(n log n) за счет многопоточности.
Докажите рост производительности замерами времени.
Большой тестовый массив можно прочитать свой или сгенерировать его программно.
*/


public class C_GetInversions {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_GetInversions.class.getResourceAsStream("dataC.txt");
        C_GetInversions instance = new C_GetInversions();
        //long startTime = System.currentTimeMillis();
        int result = instance.calc(stream);
        //long finishTime = System.currentTimeMillis();
        System.out.print(result);
    }

    int calc(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!
        //размер массива
        int n = scanner.nextInt();
        //сам массив
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextInt();
        }
        int result = 0;
        //!!!!!!!!!!!!!!!!!!!!!!!!     тут ваше решение   !!!!!!!!!!!!!!!!!!!!!!!!
        // Временный массив для слияния
        int[] temp = new int[n];
        // ссылка на исходный массив
        int[] arr = a;
        // вспомогательный массив
        int[] aux = temp;
        // Счётчик инверсий
        int invCount = 0;

        // Итеративная сортировка слиянием снизу вверх (без рекурсии)
        // считает количество инверсий, В процессе слияния
        for (int width = 1; width < n; width *= 2) {
            // width — размер сливаемых подмассивов (1,2,4,8,...)
            for (int left = 0; left < n; left += 2 * width) {
                // Границы двух сливаемых блоков:
                // конец первого подмассива
                int mid = Math.min(left + width - 1, n - 1);
                // конец второго подмассива
                int right = Math.min(left + 2 * width - 1, n - 1);
                // Если второго подмассива нет — пропускаем
                if (mid >= right) continue;
                // Слияние arr[left..mid] и arr[mid+1..right] во вспомогательный массив
                int i = left, j = mid + 1, k = left;
                while (i <= mid && j <= right) {
                    if (arr[i] <= arr[j]) {
                        // Нет инверсии, просто копируем
                        aux[k++] = arr[i++];
                    } else {
                        // Встретили инверсию: все оставшиеся элементы из левой части
                        // arr[i..mid] больше, чем arr[j] (т.к. arr[i] > arr[j])
                        invCount += (mid - i + 1);
                        aux[k++] = arr[j++];
                    }
                }
                // Копируем остатки из левой части
                while (i <= mid) aux[k++] = arr[i++];
                // Копируем остатки из правой части
                while (j <= right) aux[k++] = arr[j++];
                // Возвращаем слитые данные обратно в исходный массив
                for (int t = left; t <= right; t++) arr[t] = aux[t];
            }
        }
        result = invCount;
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }
}
