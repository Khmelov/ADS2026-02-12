package by.it.group510901.hammoudi.lesson03;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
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
        System.out.println("MAX=" + instance.findMaxValue(stream));
    }

    //эта процедура читает данные из файла, ее можно не менять.
    Long findMaxValue(InputStream stream) {
        Long maxValue = 0L;
        MaxHeap heap = new MaxHeap();
        //прочитаем строку для кодирования из тестового файла
        Scanner scanner = new Scanner(stream);
        Integer count = scanner.nextInt();
        for (int i = 0; i < count; ) {
            String s = scanner.nextLine();
            if (s.equalsIgnoreCase("extractMax")) {
                Long res = heap.extractMax();
                if (res != null && res > maxValue) maxValue = res;
                System.out.println();
                i++;
            }
            if (s.contains(" ")) {
                String[] p = s.split(" ");
                if (p[0].equalsIgnoreCase("insert"))
                    heap.insert(Long.parseLong(p[1]));
                i++;
                //System.out.println(heap); //debug
            }
        }
        return maxValue;
    }

    private class MaxHeap {
        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
        //тут запишите ваше решение.
        //Будет мало? Ну тогда можете его собрать как Generic и/или использовать в варианте B
        // Хранилище элементов кучи. Индексация с 0.
        private List<Long> heap = new ArrayList<>();

        // Просеивание элемента вниз (для восстановления свойства кучи после удаления корня).
        // @param i индекс элемента, который нужно просеять вниз
        // @return индекс, на котором элемент оказался после просеивания
        int siftDown(int i) { //просеивание вверх
            int n = heap.size();   // текущий размер кучи
            while (true) {
                int left = 2 * i + 1;  // индекс левого потомка
                int right = 2 * i + 2; // индекс правого потомка
                int largest = i;       // предполагаем, что текущий элемент — наибольший
                // Если левый потомок существует и больше текущего наибольшего
                if (left < n && heap.get(left) > heap.get(largest)) {
                    largest = left;
                }
                // Если правый потомок существует и больше текущего наибольшего
                if (right < n && heap.get(right) > heap.get(largest)) {
                    largest = right;
                }
                // Если наибольший элемент — всё ещё текущий, свойство кучи восстановлено
                if (largest == i) {
                    break;
                }
                // Меняем местами текущий элемент с наибольшим потомком
                long temp = heap.get(i);
                heap.set(i, heap.get(largest));
                heap.set(largest, temp);
                // Продолжаем просеивание от нового индекса
                i = largest;
            }
            return i;
        }

        // Просеивание элемента вверх (для восстановления свойства кучи после вставки).
        // @param i индекс элемента, который нужно просеять вверх
        // @return индекс, на котором элемент оказался после просеивания
        int siftUp(int i) { //просеивание вниз
            while (i > 0) {
                int parent = (i - 1) / 2;  // индекс родительского узла
                // Если родительский элемент не меньше текущего, свойство кучи выполнено
                if (heap.get(parent) >= heap.get(i)) {
                    break;
                }
                // Иначе меняем местами с родителем
                long temp = heap.get(parent);
                heap.set(parent, heap.get(i));
                heap.set(i, temp);
                i = parent; // поднимаемся выше
            }
            return i;
        }

        // Вставляет новое значение в кучу.
        // @param value добавляемое значение
        void insert(Long value) { //вставка
            heap.add(value);  // добавляем в конец списка
            siftUp(heap.size() - 1);  // восстанавливаем свойство кучи просеиванием вверх
        }

        // Извлекает максимальный элемент (корень кучи) и удаляет его.
        // @return максимальный элемент, или null, если куча пуста
        Long extractMax() { //извлечение и удаление максимума
            if (heap.isEmpty()) {
                return null;  // куча пуста
            }
            Long result = heap.get(0);  // корень — максимальный элемент
            int lastIdx = heap.size() - 1;  // индекс последнего элемента
            // Перемещаем последний элемент в корень
            heap.set(0, heap.get(lastIdx));
            heap.remove(lastIdx);  // удаляем последний элемент (бывший корень)
            if (!heap.isEmpty()) {
                siftDown(0);   // восстанавливаем свойство кучи просеиванием вниз
            }
            return result;
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! КОНЕЦ ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
    }

    // РЕМАРКА. Это задание исключительно учебное.
    // Свои собственные кучи нужны довольно редко.
    // В реальном приложении все иначе. Изучите и используйте коллекции
    // TreeSet, TreeMap, PriorityQueue и т.д. с нужным CompareTo() для объекта внутри.
}
