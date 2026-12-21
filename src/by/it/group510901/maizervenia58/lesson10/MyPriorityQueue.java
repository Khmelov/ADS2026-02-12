package by.it.group510901.maizervenia58.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.Queue;


// дети лежат в 2*i+1 и 2*i+2, родитель - в (i-1)/2.
public class MyPriorityQueue<E> implements Queue<E> {

    private E[] heap = (E[]) new Object[10];
    private int size = 0;

    // сравнение двух элементов: <0 если a<b, 0 если равны, >0 если a>b
    private int compare(E a, E b) {
        return ((Comparable<E>) a).compareTo(b);
    }

    private void swap(int i, int j) {
        E tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    // поднимаем элемент вверх, пока он меньше родителя
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (compare(heap[i], heap[parent]) >= 0) break;
            swap(i, parent);
            i = parent;
        }
    }

    // опускаем элемент вниз, пока он больше меньшего из детей
    private void siftDown(int i) {
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;                  // левый ребёнок
            int right = child + 1;
            if (right < size && compare(heap[right], heap[child]) < 0) {
                child = right;                      // правый меньше - берём его
            }
            if (compare(heap[i], heap[child]) <= 0) break;
            swap(i, child);
            i = child;
        }
    }

    // перестроить всю кучу заново
    private void heapify() {
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////            Обязательные к реализации методы          ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(heap[i]);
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
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public E remove() {
        if (size == 0) throw new java.util.NoSuchElementException();
        return poll();
    }

    @Override
    public boolean contains(Object element) {
        for (int i = 0; i < size; i++) {
            if (heap[i].equals(element)) return true;
        }
        return false;
    }

    @Override
    public boolean offer(E element) {
        if (size == heap.length) {                  // массив полон - расширяем
            E[] newHeap = (E[]) new Object[heap.length * 2];
            for (int i = 0; i < size; i++) newHeap[i] = heap[i];
            heap = newHeap;
        }
        heap[size] = element;                       // кладём в конец
        siftUp(size);                               // и поднимаем на место
        size++;
        return true;
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        E result = heap[0];
        size--;
        heap[0] = heap[size];                       // последний ставим наверх
        heap[size] = null;
        siftDown(0);                                // и опускаем на место
        return result;
    }

    @Override
    public E peek() {
        if (size == 0) return null;
        return heap[0];
    }

    @Override
    public E element() {
        if (size == 0) throw new java.util.NoSuchElementException();
        return heap[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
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
        for (E e : c) {
            offer(e);
        }
        return !c.isEmpty();
    }

    // оставляем только те элементы, которых НЕТ в c, потом чиним кучу
    @Override
    public boolean removeAll(Collection<?> c) {
        int j = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(heap[i])) heap[j++] = heap[i];
        }
        return finishRemove(j);
    }

    // оставляем только те элементы, которые ЕСТЬ в c, потом чиним кучу
    @Override
    public boolean retainAll(Collection<?> c) {
        int j = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(heap[i])) heap[j++] = heap[i];
        }
        return finishRemove(j);
    }

    // newSize - сколько элементов осталось
    private boolean finishRemove(int newSize) {
        if (newSize == size) return false;          // ничего не удалили
        for (int i = newSize; i < size; i++) heap[i] = null;
        size = newSize;
        heapify();
        return true;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public boolean remove(Object o) { return false; }
    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
}
