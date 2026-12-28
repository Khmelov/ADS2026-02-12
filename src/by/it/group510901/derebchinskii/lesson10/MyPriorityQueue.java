package by.it.group510901.derebchinskii.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Queue;
import java.util.function.Predicate;

public class MyPriorityQueue<E> implements Queue<E> {
    private E[] heap = newArray(8);
    private int size;

    @SuppressWarnings("unchecked")
    private E[] newArray(int length) { return (E[]) new Object[length]; }

    @SuppressWarnings("unchecked")
    private int compare(E left, E right) { return ((Comparable<? super E>) left).compareTo(right); }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public E peek() { return size == 0 ? null : heap[0]; }

    @Override public E element() {
        if (size == 0) throw new NoSuchElementException();
        return heap[0];
    }

    @Override public boolean add(E value) { return offer(value); }

    @Override public boolean offer(E value) {
        Objects.requireNonNull(value);
        if (!(value instanceof Comparable<?>)) throw new ClassCastException();
        if (size == heap.length) {
            E[] larger = newArray(size * 2);
            System.arraycopy(heap, 0, larger, 0, size);
            heap = larger;
        }
        siftUp(size, value);
        size++;
        return true;
    }

    private void siftUp(int index, E value) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (compare(value, heap[parent]) >= 0) break;
            heap[index] = heap[parent];
            index = parent;
        }
        heap[index] = value;
    }

    private void siftDown(int index, E value) {
        while (index < size / 2) {
            int child = index * 2 + 1;
            if (child + 1 < size && compare(heap[child], heap[child + 1]) > 0) child++;
            if (compare(value, heap[child]) <= 0) break;
            heap[index] = heap[child];
            index = child;
        }
        heap[index] = value;
    }

    @Override public E poll() {
        if (size == 0) return null;
        E result = heap[0];
        removeAt(0);
        return result;
    }

    @Override public E remove() {
        if (size == 0) throw new NoSuchElementException();
        return poll();
    }

    private void removeAt(int index) {
        E last = heap[--size];
        heap[size] = null;
        if (index == size) return;
        int parent = (index - 1) / 2;
        if (index > 0 && compare(last, heap[parent]) < 0) siftUp(index, last);
        else siftDown(index, last);
    }

    private int indexOf(Object value) {
        for (int i = 0; i < size; i++) if (Objects.equals(value, heap[i])) return i;
        return -1;
    }

    @Override public boolean contains(Object value) { return indexOf(value) >= 0; }

    @Override public boolean remove(Object value) {
        int index = indexOf(value);
        if (index < 0) return false;
        removeAt(index);
        return true;
    }

    @Override public boolean containsAll(Collection<?> values) {
        for (Object value : values) if (!contains(value)) return false;
        return true;
    }

    @Override public boolean addAll(Collection<? extends E> values) {
        if (values == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E value : values) changed |= add(value);
        return changed;
    }

    @Override public boolean removeAll(Collection<?> values) {
        Objects.requireNonNull(values);
        return removeIf(values::contains);
    }

    @Override public boolean retainAll(Collection<?> values) {
        Objects.requireNonNull(values);
        return removeIf(value -> !values.contains(value));
    }

    @Override public boolean removeIf(Predicate<? super E> remove) {
        Objects.requireNonNull(remove);
        int kept = 0;
        for (int i = 0; i < size; i++) {
            if (!remove.test(heap[i])) heap[kept++] = heap[i];
        }
        if (kept == size) return false;
        while (size > kept) heap[--size] = null;
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(i, heap[i]);
        return true;
    }

    @Override public void clear() { while (size > 0) heap[--size] = null; }

    @Override public Iterator<E> iterator() {
        return new Iterator<>() {
            private int index;
            public boolean hasNext() { return index < size; }
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return heap[index++];
            }
        };
    }

    @Override public Object[] toArray() { return toArray(new Object[size]); }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] copy) {
        if (copy.length < size) {
            copy = (T[]) java.lang.reflect.Array.newInstance(copy.getClass().getComponentType(), size);
        }
        System.arraycopy(heap, 0, copy, 0, size);
        if (copy.length > size) copy[size] = null;
        return copy;
    }

    @Override public String toString() {
        StringBuilder text = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) text.append(", ");
            text.append(heap[i]);
        }
        return text.append(']').toString();
    }
}
