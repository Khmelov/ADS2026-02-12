package by.it.group551004.khalyavkina.lesson10;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {
    private E[] elements;
    private int size;
    private int modCount;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        elements = (E[]) new Object[11];
    }

    @SuppressWarnings("unchecked")
    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == elements.length) {
            E[] enlarged = (E[]) new Object[elements.length * 2];
            for (int i = 0; i < size; i++) enlarged[i] = elements[i];
            elements = enlarged;
        }
    }

    // Просеивание вверх: после добавления или замены элемента.
    private void siftUp(int index, E value) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (compare(value, elements[parent]) >= 0) break;
            elements[index] = elements[parent];
            index = parent;
        }
        elements[index] = value;
    }

    // Просеивание вниз: меньший из детей поднимается к корню.
    private int siftDown(int index, E value) {
        int half = size / 2;
        while (index < half) {
            int child = 2 * index + 1;
            int right = child + 1;
            if (right < size && compare(elements[child], elements[right]) > 0) {
                child = right;
            }
            if (compare(value, elements[child]) <= 0) break;
            elements[index] = elements[child];
            index = child;
        }
        elements[index] = value;
        return index;
    }

    @Override
    public boolean offer(E element) {
        if (element == null) throw new NullPointerException();
        if (!(element instanceof Comparable<?>)) throw new ClassCastException();
        ensureCapacity();
        siftUp(size, element);
        size++;
        modCount++;
        return true;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public E peek() {
        return size == 0 ? null : elements[0];
    }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return elements[0];
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        E result = elements[0];
        E moved = elements[--size];
        elements[size] = null;
        if (size != 0) siftDown(0, moved);
        modCount++;
        return result;
    }

    @Override
    public E remove() {
        if (size == 0) throw new NoSuchElementException();
        return poll();
    }

    private void removeAt(int index) {
        E moved = elements[--size];
        elements[size] = null;
        if (index != size) {
            int end = siftDown(index, moved);
            if (end == index) siftUp(index, moved);
        }
        modCount++;
    }

    @Override
    public boolean remove(Object value) {
        if (value == null) return false;
        for (int i = 0; i < size; i++) {
            if (value.equals(elements[i])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object value) {
        if (value == null) return false;
        for (int i = 0; i < size; i++) {
            if (value.equals(elements[i])) return true;
        }
        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[i] = null;
        size = 0;
        modCount++;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        for (Object value : c) if (!contains(value)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        if (c == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E element : c) {
            add(element);
            changed = true;
        }
        return changed;
    }

    // Массовое удаление: помечаем, уплотняем массив и строим кучу
    // снизу вверх. O(n), если Collection.contains работает за O(1).
    private boolean filter(Collection<?> c, boolean retain) {
        if (c == null) throw new NullPointerException();

        boolean[] remove = new boolean[size];
        int removed = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i]) != retain) {
                remove[i] = true;
                removed++;
            }
        }
        if (removed == 0) return false;

        int write = 0;
        for (int i = 0; i < size; i++) {
            if (!remove[i]) elements[write++] = elements[i];
        }
        for (int i = write; i < size; i++) elements[i] = null;
        size = write;
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i, elements[i]);
        }
        modCount++;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elements[i];
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        }
        Object[] result = a;
        for (int i = 0; i < size; i++) result[i] = elements[i];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        // Снимок порядка кучи позволяет не пропустить элементы при remove().
        Object[] snapshot = toArray();
        return new Iterator<E>() {
            private int cursor;
            private int last = -1;
            private int expected = modCount;

            private void check() {
                if (expected != modCount) throw new ConcurrentModificationException();
            }

            @Override
            public boolean hasNext() {
                return cursor < snapshot.length;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                check();
                if (!hasNext()) throw new NoSuchElementException();
                last = cursor;
                return (E) snapshot[cursor++];
            }

            @Override
            public void remove() {
                check();
                if (last < 0) throw new IllegalStateException();
                for (int i = 0; i < size; i++) {
                    if (elements[i] == snapshot[last]) {
                        removeAt(i);
                        expected = modCount;
                        last = -1;
                        return;
                    }
                }
                throw new ConcurrentModificationException();
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) result.append(", ");
            result.append(elements[i]);
        }
        return result.append(']').toString();
    }
}
