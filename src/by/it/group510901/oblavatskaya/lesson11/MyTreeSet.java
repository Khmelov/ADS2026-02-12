package by.it.group510901.oblavatskaya.lesson11;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;
import java.util.Comparator;

public class MyTreeSet<E> implements Set<E> {

    private Object[] data;                   // отсортированный
    private int size;
    private final Comparator<? super E> cmp; // компаратор (если передан)

    public MyTreeSet() {
        this(null);
    }

    public MyTreeSet(Comparator<? super E> cmp) {
        this.data = new Object[10];          // начальная емкость массива
        this.size = 0;
        this.cmp = cmp;
    }

    // Сравнение двух элементов
    @SuppressWarnings("unchecked")
    private int compare(E a, E b) {
        if (cmp != null) return cmp.compare(a, b);             // используем компаратор
        return ((Comparable<? super E>) a).compareTo(b);       // или естественный порядок
    }

    @SuppressWarnings("unchecked")
    private int find(E e) {                  // Бинарный поиск
        int lo = 0, hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = compare(e, (E) data[mid]); // Сравниваем
            if (c == 0) return mid;          // Нашли - возвращаем индекс
            if (c < 0) hi = mid - 1;         // Влево
            else lo = mid + 1;               // Вправо
        }
        return -(lo + 1);                    // Не нашли (место вставки)
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    // Очистка: создаем новый массив
    @Override
    public void clear() {
        data = new Object[10];
        size = 0;
    }

    // Добавление элемента с сохранением сортировки
    @Override
    public boolean add(E e) {
        int idx = find(e);
        if (idx >= 0) return false;          // уже есть
        int ins = -idx - 1;                  // индекс для вставки
        if (size == data.length) grow();     // расширяем массив при необходимости
        System.arraycopy(data, ins, data, ins + 1, size - ins); // Сдвиг вправо, для места
        data[ins] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {        // Удаление
        @SuppressWarnings("unchecked")
        int idx = find((E) o);               // Ищем
        if (idx < 0) return false;           // Нет такого
        System.arraycopy(data, idx + 1, data, idx, size - idx - 1); // Сдвиг влево
        data[--size] = null;                 // Обнуляем последнюю
        return true;
    }

    // Проверка наличия через бинарный поиск
    @Override
    public boolean contains(Object o) {      // Проверка наличия
        @SuppressWarnings("unchecked")
        int idx = find((E) o);               // Ищем
        return idx >= 0;                     // Есть, если индекс >= 0
    }

    // Увеличение массива в 2 раза
    private void grow() {
        Object[] n = new Object[data.length * 2];
        System.arraycopy(data, 0, n, 0, size);
        data = n;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i]);
        }
        return sb.append("]").toString();
    }

    // Итератор по элементам в порядке возрастания
    @Override
        public Iterator<E> iterator() {          // Итератор
            return new Iterator<E>() {           // Анонимный
                private int i = 0;               // Индекс
                @Override public boolean hasNext() { return i < size; } // Есть ли следующий
                @Override @SuppressWarnings("unchecked")
                public E next() { return (E) data[i++]; } // Возвращаем и сдвигаем
        };
    }

    // Возвращает массив элементов
    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        System.arraycopy(data, 0, arr, 0, size); // копируем данные
        return arr;
    }

    // Типизированный массив
    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) a[i] = (T) data[i];
        if (a.length > size) a[size] = null; // обнуляем лишнее
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) if (remove(o)) changed = true; // удаляем каждый
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        MyTreeSet<E> keep = new MyTreeSet<>(cmp); // временное множество
        for (int i = 0; i < size; i++) {
            @SuppressWarnings("unchecked")
            E e = (E) data[i];
            if (c.contains(e)) keep.add(e);  // копируем только нужные
        }
        boolean changed = keep.size != this.size;
        this.data = keep.data;               // заменяем данные
        this.size = keep.size;
        return changed;
    }
}