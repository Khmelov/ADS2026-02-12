package by.it.group510901.parkhomenko.lesson14;

import java.util.Arrays;
import java.util.StringJoiner;

// Система непересекающихся множеств (DSU).
final class DisjointSets {
    // Объявление класса и поля
    private int[] parents;
    private int size;
    private int components;

    // Конструктор создаёт массив необходимого размера.
    DisjointSets(int capacity) {
        parents = new int[Math.max(1, capacity)];
    }

    // Создаём группу из одного элемента и возвращаем его индекс.
    int add() {
        if (size == parents.length) {
            parents = Arrays.copyOf(parents, Math.multiplyExact(size, 2));
        }
        parents[size] = -1;
        components++;
        return size++;
    }

    // Находим корень группы, которому принадлежит элемент. и происходит сжатие
    private int find(int index) {
        if (parents[index] < 0) {
            return index;
        }
        // Напрямую связываем элемент с корнем.
        parents[index] = find(parents[index]);
        return parents[index];
    }

    // Присоединяем меньшую группу к большей.
    void union(int first, int second) {
        // 1. Находим корень первого элемента.
        int firstRoot = find(first);
        // 2. Находим корень второго элемента.
        int secondRoot = find(second);
        // 3. Проверяем, принадлежат ли элементы одной группе.
        if (firstRoot == secondRoot) {
            return;
        }
        // 4. Сравниваем размеры и при необходимости меняем корни местами.
        if (parents[firstRoot] > parents[secondRoot]) {
            int swap = firstRoot;
            firstRoot = secondRoot;
            secondRoot = swap;
        }
        // 5. Обновляем размер объединённой группы.
        parents[firstRoot] += parents[secondRoot];
        // 6. Присоединяем меньшую группу к большей.
        parents[secondRoot] = firstRoot;
        // 7. Уменьшаем количество групп.
        components--;
    }

    // собирает размеры всех получившихся групп, сортирует их и формирует строку для вывода.
    String formatSizes(boolean ascending) {
        int[] sizes = new int[components];
        int next = 0;
        for (int i = 0; i < size; i++) {
            if (parents[i] < 0) {
                sizes[next++] = -parents[i];
            }
        }
        Arrays.sort(sizes);
        StringJoiner result = new StringJoiner(" ");
        for (int i = 0; i < sizes.length; i++) {
            int index = ascending ? i : sizes.length - 1 - i;
            result.add(Integer.toString(sizes[index]));
        }
        return result.toString();
    }
}
