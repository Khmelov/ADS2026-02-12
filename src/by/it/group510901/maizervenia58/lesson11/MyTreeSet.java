package by.it.group510901.maizervenia58.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;


public class MyTreeSet<E> implements Set<E> {

    private E[] arr = (E[]) new Object[10];
    private int size = 0;

    //отрицательное, если a меньше b;
    //0, если они равны;
    //положительное, если a больше b
    private int compare(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    // индекс элемента в массиве или -1, если его нет
    private int find(Object o) {
        for (int i = 0; i < size; i++) {
            if (compare(arr[i], o) == 0) return i;
        }
        return -1;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) arr[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) return false;

        if (size == arr.length) {                 // массив полон - расширяем
            E[] newArr = (E[]) new Object[arr.length * 2];
            for (int i = 0; i < size; i++) newArr[i] = arr[i];
            arr = newArr;
        }

        // ищем место: сдвигаем вправо все элементы больше нового
        int i = size - 1;
        while (i >= 0 && compare(arr[i], element) > 0) {
            arr[i + 1] = arr[i];
            i--;
        }
        arr[i + 1] = element;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int idx = find(element);
        if (idx == -1) return false;
        // сдвигаем всё, что правее, на одну влево
        for (int i = idx; i < size - 1; i++) {
            arr[i] = arr[i + 1];
        }
        size--;
        arr[size] = null;
        return true;
    }

    @Override
    public boolean contains(Object element) {
        return find(element) != -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    // удалить у себя всё, что есть в c
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (c.contains(arr[i])) {
                remove(arr[i]);       // после удаления на месте i уже следующий элемент
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    // оставить у себя только то, что есть в c
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (!c.contains(arr[i])) {
                remove(arr[i]);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
}
