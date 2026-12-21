package by.it.group510901.derebchinskii.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public interface DequeOperations<E> extends Deque<E> {
    @Override default boolean isEmpty() { return size() == 0; }
    @Override default boolean add(E value) { addLast(value); return true; }
    @Override default boolean offer(E value) { return add(value); }
    @Override default boolean offerFirst(E value) { addFirst(value); return true; }
    @Override default boolean offerLast(E value) { addLast(value); return true; }
    @Override default void push(E value) { addFirst(value); }
    @Override default E pop() { return removeFirst(); }
    @Override default E remove() { return removeFirst(); }
    @Override default E poll() { return pollFirst(); }
    @Override default E peek() { return peekFirst(); }
    @Override default E element() { return getFirst(); }

    @Override default E getFirst() {
        if (isEmpty()) throw new NoSuchElementException();
        return peekFirst();
    }

    @Override default E getLast() {
        if (isEmpty()) throw new NoSuchElementException();
        return peekLast();
    }

    @Override default E removeFirst() {
        if (isEmpty()) throw new NoSuchElementException();
        return pollFirst();
    }

    @Override default E removeLast() {
        if (isEmpty()) throw new NoSuchElementException();
        return pollLast();
    }

    @Override default boolean remove(Object value) { return removeFirstOccurrence(value); }

    @Override default boolean removeFirstOccurrence(Object value) { return removeMatch(value, iterator()); }

    @Override default boolean removeLastOccurrence(Object value) { return removeMatch(value, descendingIterator()); }

    private boolean removeMatch(Object value, Iterator<E> cursor) {
        while (cursor.hasNext()) {
            if (java.util.Objects.equals(value, cursor.next())) {
                cursor.remove();
                return true;
            }
        }
        return false;
    }

    @Override default boolean contains(Object value) {
        for (E item : this) if (java.util.Objects.equals(item, value)) return true;
        return false;
    }

    @Override default boolean containsAll(Collection<?> values) {
        for (Object value : values) if (!contains(value)) return false;
        return true;
    }

    @Override default boolean addAll(Collection<? extends E> values) {
        if (values == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E value : values) changed |= add(value);
        return changed;
    }

    @Override default boolean removeAll(Collection<?> values) { return filter(values, false); }
    @Override default boolean retainAll(Collection<?> values) { return filter(values, true); }

    private boolean filter(Collection<?> values, boolean keepMatches) {
        java.util.Objects.requireNonNull(values);
        boolean changed = false;
        Iterator<E> cursor = iterator();
        while (cursor.hasNext()) {
            if (values.contains(cursor.next()) != keepMatches) {
                cursor.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override default void clear() { while (!isEmpty()) pollFirst(); }

    @Override default Object[] toArray() { return toArray(new Object[size()]); }

    @Override
    @SuppressWarnings("unchecked")
    default <T> T[] toArray(T[] copy) {
        if (copy.length < size()) {
            copy = (T[]) java.lang.reflect.Array.newInstance(copy.getClass().getComponentType(), size());
        }
        int index = 0;
        for (E value : this) copy[index++] = (T) value;
        if (copy.length > index) copy[index] = null;
        return copy;
    }

    default String format() {
        StringBuilder text = new StringBuilder("[");
        String separator = "";
        for (E value : this) {
            text.append(separator).append(value == this ? "(this Collection)" : value);
            separator = ", ";
        }
        return text.append(']').toString();
    }
}
