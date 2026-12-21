package by.it.group510901.hammoudi.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Реализуйте сортировку слиянием для одномерного массива.
Сложность алгоритма должна быть не хуже, чем O(n log n)

Первая строка содержит число 1<=n<=10000,
вторая - массив A[1…n], содержащий натуральные числа, не превосходящие 10E9.
Необходимо отсортировать полученный массив.

Sample Input:
5
2 3 9 2 9
Sample Output:
2 2 3 9 9
*/
public class B_MergeSort {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_MergeSort.class.getResourceAsStream("dataB.txt");
        B_MergeSort instance = new B_MergeSort();
        //long startTime = System.currentTimeMillis();
        int[] result = instance.getMergeSort(stream);
        //long finishTime = System.currentTimeMillis();
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getMergeSort(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!

        //размер массива
        int n = scanner.nextInt();
        //сам массив
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextInt();
            System.out.println(a[i]);
        }
        // тут ваше решение (реализуйте сортировку слиянием)
        // https://ru.wikipedia.org/wiki/Сортировка_слиянием
        // Временный массив для слияния
        int[] temp = new int[n];
        // Итеративная сортировка слиянием снизу вверх:
        // width — размер сливаемых подмассивов (1,2,4,8,...)
        for (int width = 1; width < n; width *= 2) {
            // сливает их в пары, удваивая размер сливаемых блоков на каждом шаге.
            // Проходим по массиву с шагом 2*width (каждая пара сливаемых блоков)
            for (int left = 0; left < n; left += 2 * width) {
                // Определяем границы двух сливаемых подмассивов:
                // left..mid — первый подмассив,
                // mid+1..right — второй подмассив
                int mid = Math.min(left + width - 1, n - 1);
                int right = Math.min(left + 2 * width - 1, n - 1);
                // Если второй подмассив существует (есть что сливать)
                if (mid < right) {
                    // слияние a[left..mid] и a[mid+1..right] во временный массив
                    int i = left, j = mid + 1, k = left;
                    // Пока есть элементы в обоих подмассивах, выбираем меньший
                    while (i <= mid && j <= right) {
                        if (a[i] <= a[j]) temp[k++] = a[i++];
                        else temp[k++] = a[j++];
                    }
                    // Копируем остатки из первого подмассива
                    while (i <= mid) temp[k++] = a[i++];
                    // Копируем остатки из второго подмассива
                    while (j <= right) temp[k++] = a[j++];
                    // Возвращаем слитые данные обратно в исходный массив
                    for (int t = left; t <= right; t++) a[t] = temp[t];
                }
            }
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return a;
    }


}
