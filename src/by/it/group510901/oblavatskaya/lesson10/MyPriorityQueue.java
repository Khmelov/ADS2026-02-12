package by.it.group510901.oblavatskaya.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private static final int DEFAULT_CAPACITY = 11;

    private Object[] queue;
    private int size = 0;

    public MyPriorityQueue() {
        queue = new Object[DEFAULT_CAPACITY];
    }

    // ---------- Обязательные методы ----------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(queue[i]);
            if (i < size - 1) sb.append(", ");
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
        for (int i = 0; i < size; i++) queue[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public E remove() {
        E x = poll();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        for (int i = 0; i < size; i++) {
            if (o.equals(queue[i])) return true;
        }
        return false;
    }

    @Override
    public boolean offer(E element) {
        if (element == null) throw new NullPointerException();
        if (size == queue.length) grow();
        if (size == 0) {
            queue[0] = element;
            size = 1;
            return true;
        }
        siftUp(size, element);
        size++;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E poll() {
        if (size == 0) return null;
        E result = (E) queue[0];
        int s = --size;
        if (s != 0) {
            E moved = (E) queue[s];
            queue[s] = null;
            siftDown(0, moved);
        } else {
            queue[0] = null;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        return (size == 0) ? null : (E) queue[0];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return (E) queue[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // ---------- Массовые операции ----------

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        if (c == this) throw new IllegalArgumentException();
        boolean modified = false;
        for (E e : c) {
            offer(e);
            modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        // Быстрый путь: строим новый массив без удаляемых элементов,
        // затем heapify — O(n).
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(queue[i])) {
                queue[newSize++] = queue[i];
            }
        }
        // Зануляем освободившиеся ячейки
        for (int i = newSize; i < size; i++) queue[i] = null;
        boolean modified = (newSize != size);
        size = newSize;
        if (modified) heapify();
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(queue[i])) {
                queue[newSize++] = queue[i];
            }
        }
        for (int i = newSize; i < size; i++) queue[i] = null;
        boolean modified = (newSize != size);
        size = newSize;
        if (modified) heapify();
        return modified;
    }

    // ---------- Внутренняя куча ----------

    @SuppressWarnings("unchecked")
    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) >>> 1;
            Object e = queue[parent];
            if (((Comparable<? super E>) x).compareTo((E) e) >= 0) break;
            queue[k] = e;
            k = parent;
        }
        queue[k] = x;
    }

    @SuppressWarnings("unchecked")
    private void siftDown(int k, E x) {
        int half = size >>> 1;
        while (k < half) {
            int child = (k << 1) + 1;
            Object c = queue[child];
            int right = child + 1;
            if (right < size &&
                    ((Comparable<? super E>) c).compareTo((E) queue[right]) > 0) {
                c = queue[child = right];
            }
            if (((Comparable<? super E>) x).compareTo((E) c) <= 0) break;
            queue[k] = c;
            k = child;
        }
        queue[k] = x;
    }

    @SuppressWarnings("unchecked")
    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, (E) queue[i]);
        }
    }

    private void grow() {
        int oldCap = queue.length;
        int newCap = oldCap + (oldCap < 64 ? oldCap + 2 : oldCap >> 1);
        Object[] newQueue = new Object[newCap];
        System.arraycopy(queue, 0, newQueue, 0, size);
        queue = newQueue;
    }

    // ---------- Остальные методы Queue — заглушки ----------

    @Override public boolean remove(Object o) { return false; }
    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return null; }
    @Override public <T> T[] toArray(T[] a) { return null; }
}