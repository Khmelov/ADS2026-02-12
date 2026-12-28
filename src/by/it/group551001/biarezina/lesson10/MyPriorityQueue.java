package by.it.group551001.biarezina.lesson10;


//    Задание на уровень C
//
//    Создайте class MyPriorityQueue<E>, который реализует интерфейс Queue<E>
//    и работает на основе кучи, построенной на приватном массиве типа E[]
//    БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ
//
//    /////////////////////////////////////////////////////////////////////////
//    //////               Обязательные к реализации методы             ///////
//    /////////////////////////////////////////////////////////////////////////
//
//                toString()
//                size()
//                clear()
//                add(E element)
//                remove()
//                contains(E element)
//
//                offer(E element)
//                poll()
//                peek()
//                element()
//                isEmpty()
//
//                containsAll(Collection<E> c)
//                addAll(Collection<E> c)
//                removeAll(Collection<E> c)
//                retainAll(Collection<E> c)


import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private E[] queue;
    private int size = 0;

    private static final int DEFAULT_INITIAL_CAPACITY = 11;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        this.queue = (E[]) new Object[DEFAULT_INITIAL_CAPACITY];
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        int oldCapacity = queue.length;
        int newCapacity = oldCapacity + (oldCapacity < 64 ? oldCapacity + 2 : oldCapacity >> 1);
        E[] newQueue = (E[]) new Object[newCapacity];
        System.arraycopy(queue, 0, newQueue, 0, size);
        this.queue = newQueue;
    }

    // =========================================================================
    //               Обязательные к реализации методы (Задание C)
    // =========================================================================

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            queue[i] = null;
        }
        size = 0;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(queue[i]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        if (size >= queue.length) {
            grow();
        }
        siftUp(size, element);
        size++;
        return true;
    }

    @Override
    public E peek() {
        return (size == 0) ? null : queue[0];
    }

    @Override
    public E element() {
        E x = peek();
        if (x != null) {
            return x;
        }
        throw new NoSuchElementException();
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        int s = --size;
        E result = queue[0];
        E x = queue[s];
        queue[s] = null;
        if (s != 0) {
            siftDown(0, x);
        }
        return result;
    }

    @Override
    public E remove() {
        E x = poll();
        if (x != null) {
            return x;
        }
        throw new NoSuchElementException();
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    // Быстрое массовое удаление с сохранением порядка
    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        int w = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(queue[i])) {
                queue[w++] = queue[i];
            }
        }
        if (w != size) {
            for (int i = w; i < size; i++) {
                queue[i] = null;
            }
            size = w;
            heapify();
            return true;
        }
        return false;
    }

    // Быстрое пересечение с сохранением эталонного порядка
    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        int w = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(queue[i])) {
                queue[w++] = queue[i];
            }
        }
        if (w != size) {
            for (int i = w; i < size; i++) {
                queue[i] = null;
            }
            size = w;
            heapify();
            return true;
        }
        return false;
    }

    // =========================================================================
    //               Вспомогательные методы кучи (Heap algorithms)
    // =========================================================================

    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++) {
                if (o.equals(queue[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    private void siftUp(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        while (k > 0) {
            int parent = (k - 1) / 2;
            Object e = queue[parent];
            if (key.compareTo((E) e) >= 0) {
                break;
            }
            queue[k] = (E) e;
            k = parent;
        }
        queue[k] = (E) key;
    }

    @SuppressWarnings("unchecked")
    private void siftDown(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        int half = size / 2;
        while (k < half) {
            int child = (k * 2) + 1;
            Object c = queue[child];
            int right = child + 1;
            if (right < size && ((Comparable<? super E>) c).compareTo((E) queue[right]) > 0) {
                c = queue[child = right];
            }
            if (key.compareTo((E) c) <= 0) {
                break;
            }
            queue[k] = (E) c;
            k = child;
        }
        queue[k] = (E) key;
    }

    // Алгоритм Флойда построения кучи за O(n)
    private void heapify() {
        for (int i = (size / 2) - 1; i >= 0; i--) {
            siftDown(i, queue[i]);
        }
    }

    // =========================================================================
    //   Заглушки для оставшихся методов интерфейса Queue
    // =========================================================================

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
}