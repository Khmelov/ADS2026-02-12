package by.it.group551003.molchan.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    //Создайте class MyPriorityQueue<E>, который реализует интерфейс Queue<E>
    //и работает на основе кучи, построенной на приватном массиве типа E[]
    //БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private Object[] queue = new Object[11];
    private int size = 0;

    private int compareValues(Object a, Object b) {
        return ((Comparable) a).compareTo(b);
    }

    private void grow() {
        Object[] newQueue = new Object[queue.length * 2 + 1];
        for (int i = 0; i < size; i++) {
            newQueue[i] = queue[i];
        }
        queue = newQueue;
    }

    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) / 2;
            Object parentValue = queue[parent];
            if (compareValues(x, parentValue) >= 0) {
                break;
            }
            queue[k] = parentValue;
            k = parent;
        }
        queue[k] = x;
    }

    private void siftDown(int k, E x) {
        int half = size / 2;
        while (k < half) {
            int left = k * 2 + 1;
            int right = left + 1;
            int smallerChild = left;
            if (right < size && compareValues(queue[left], queue[right]) > 0) {
                smallerChild = right;
            }
            Object childValue = queue[smallerChild];
            if (compareValues(x, childValue) <= 0) {
                break;
            }
            queue[k] = childValue;
            k = smallerChild;
        }
        queue[k] = x;
    }

    private void heapify() {
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i, (E) queue[i]);
        }
    }

    @Override
    public String toString() {
        String result = "[";
        for (int i = 0; i < size; i++) {
            result += queue[i];
            if (i < size - 1) {
                result += ", ";
            }
        }
        result += "]";
        return result;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            queue[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        if (size == queue.length) {
            grow();
        }
        siftUp(size, e);
        size = size + 1;
        return true;
    }

    @Override
    public E remove() {
        E result = poll();
        if (result == null) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        int last = size - 1;
        E result = (E) queue[0];
        E moved = (E) queue[last];
        queue[last] = null;
        size = last;
        if (last != 0) {
            siftDown(0, moved);
        }
        return result;
    }

    @Override
    public E peek() {
        return size == 0 ? null : (E) queue[0];
    }

    @Override
    public E element() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) queue[0];
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? queue[i] == null : o.equals(queue[i])) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsAll(Collection c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection c) {
        boolean modified = false;
        for (Object o : c) {
            add((E) o);
            modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection c) {
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(queue[i])) {
                queue[newSize] = queue[i];
                newSize = newSize + 1;
            }
        }
        boolean modified = newSize != size;
        for (int i = newSize; i < size; i++) {
            queue[i] = null;
        }
        size = newSize;
        heapify();
        return modified;
    }

    @Override
    public boolean retainAll(Collection c) {
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(queue[i])) {
                queue[newSize] = queue[i];
                newSize = newSize + 1;
            }
        }
        boolean modified = newSize != size;
        for (int i = newSize; i < size; i++) {
            queue[i] = null;
        }
        size = newSize;
        heapify();
        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean remove(Object o) {
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

}