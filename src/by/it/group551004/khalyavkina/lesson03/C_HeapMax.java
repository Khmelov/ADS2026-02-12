package by.it.group551004.khalyavkina.lesson03;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.UncheckedIOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

// Lesson 3. C_Heap.
// Задача: построить max-кучу = пирамиду = бинарное сбалансированное дерево на массиве.
// ВАЖНО! НЕЛЬЗЯ ИСПОЛЬЗОВАТЬ НИКАКИЕ КОЛЛЕКЦИИ, КРОМЕ ARRAYLIST (его можно, но только для массива)

//      Проверка проводится по данным файла
//      Первая строка входа содержит число операций 1 ≤ n ≤ 100000.
//      Каждая из последующих nn строк задают операцию одного из следующих двух типов:

//      Insert x, где 0 ≤ x ≤ 1000000000 — целое число;
//      ExtractMax.

//      Первая операция добавляет число x в очередь с приоритетами,
//      вторая — извлекает максимальное число и выводит его.

//      Sample Input:
//      6
//      Insert 200
//      Insert 10
//      ExtractMax
//      Insert 5
//      Insert 500
//      ExtractMax
//
//      Sample Output:
//      200
//      500


public class C_HeapMax {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_HeapMax.class.getResourceAsStream("dataC.txt");
        C_HeapMax instance = new C_HeapMax();
        instance.findMaxValue(stream);
    }

    // Читаем команды и возвращаем наибольшее извлеченное значение.
    Long findMaxValue(InputStream stream) {
        // При необходимости читаем файл непосредственно из src.
        if (stream == null) {
            try {
                stream = new FileInputStream(
                        "src/by/it/group551004/khalyavkina/lesson03/dataC.txt");
            } catch (FileNotFoundException e) {
                throw new UncheckedIOException(e);
            }
        }

        long maxValue = 0L;
        MaxHeap heap = new MaxHeap();
        StringBuilder output = new StringBuilder();

        try (Scanner scanner = new Scanner(stream)) {
            int count = scanner.nextInt();
            for (int i = 0; i < count; i++) {
                String operation = scanner.next();
                if (operation.equalsIgnoreCase("Insert")) {
                    heap.insert(scanner.nextLong());
                } else if (operation.equalsIgnoreCase("ExtractMax")) {
                    Long value = heap.extractMax();
                    if (value != null) {
                        maxValue = Math.max(maxValue, value);
                        output.append(value).append('\n');
                    }
                } else {
                    throw new IllegalArgumentException("Неизвестная операция: " + operation);
                }
            }
        }

        System.out.print(output);
        return maxValue;
    }

    private class MaxHeap {
        private final ArrayList<Long> heap = new ArrayList<>();

        void insert(Long value) {
            heap.add(value);
            // Просеивание вверх: новый элемент поднимается к корню.
            int i = heap.size() - 1;
            while (i > 0) {
                int parent = (i - 1) / 2;
                if (heap.get(parent) >= heap.get(i)) {
                    break;
                }
                swap(i, parent);
                i = parent;
            }
        }

        Long extractMax() {
            if (heap.isEmpty()) {
                return null;
            }

            long result = heap.get(0);
            long last = heap.remove(heap.size() - 1);
            if (heap.isEmpty()) {
                return result;
            }

            heap.set(0, last);
            // Просеивание вниз: восстанавливаем свойство max-кучи.
            int i = 0;
            while (true) {
                int left = 2 * i + 1;
                int right = 2 * i + 2;
                int largest = i;

                if (left < heap.size() && heap.get(left) > heap.get(largest)) {
                    largest = left;
                }
                if (right < heap.size() && heap.get(right) > heap.get(largest)) {
                    largest = right;
                }
                if (largest == i) {
                    break;
                }
                swap(i, largest);
                i = largest;
            }

            return result;
        }

        private void swap(int i, int j) {
            long temp = heap.get(i);
            heap.set(i, heap.get(j));
            heap.set(j, temp);
        }
    }

    // РЕМАРКА. Это задание исключительно учебное.
    // Свои собственные кучи нужны довольно редко.
    // В реальном приложении все иначе. Изучите и используйте коллекции
    // TreeSet, TreeMap, PriorityQueue и т.д. с нужным CompareTo() для объекта внутри.
}