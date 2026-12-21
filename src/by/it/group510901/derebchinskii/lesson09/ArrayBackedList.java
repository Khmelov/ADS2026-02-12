package by.it.group510901.derebchinskii.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public interface ArrayBackedList<E> extends List<E> {
    Storage<E> storage();

    @Override
    default int size() { return storage().size; }

    @Override
    default boolean isEmpty() { return size() == 0; }

    @Override
    default E get(int index) {
        Objects.checkIndex(index, size());
        return storage().element(index);
    }

    @Override
    default E set(int index, E value) {
        E old = get(index);
        storage().elements[index] = value;
        return old;
    }

    @Override
    default boolean add(E value) {
        add(size(), value);
        return true;
    }

    @Override
    default void add(int index, E value) {
        Objects.checkIndex(index, size() + 1);
        Storage<E> data = storage();
        data.reserve(data.size + 1);
        System.arraycopy(data.elements, index, data.elements, index + 1, data.size - index);
        data.elements[index] = value;
        data.size++;
    }

    @Override
    default E remove(int index) {
        E old = get(index);
        Storage<E> data = storage();
        System.arraycopy(data.elements, index + 1, data.elements, index, data.size - index - 1);
        data.elements[--data.size] = null;
        return old;
    }

    @Override
    default boolean remove(Object value) {
        int index = indexOf(value);
        if (index < 0) return false;
        remove(index);
        return true;
    }

    @Override
    default void clear() {
        Storage<E> data = storage();
        while (data.size > 0) data.elements[--data.size] = null;
    }

    @Override
    default int indexOf(Object value) {
        for (int i = 0; i < size(); i++) {
            if (Objects.equals(value, storage().elements[i])) return i;
        }
        return -1;
    }

    @Override
    default int lastIndexOf(Object value) {
        for (int i = size() - 1; i >= 0; i--) {
            if (Objects.equals(value, storage().elements[i])) return i;
        }
        return -1;
    }

    @Override
    default boolean contains(Object value) { return indexOf(value) >= 0; }

    @Override
    default boolean containsAll(Collection<?> values) {
        for (Object value : values) {
            if (!contains(value)) return false;
        }
        return true;
    }

    @Override
    default boolean addAll(Collection<? extends E> values) { return addAll(size(), values); }

    @Override
    default boolean addAll(int index, Collection<? extends E> values) {
        Objects.checkIndex(index, size() + 1);
        Object[] incoming = values.toArray();
        if (incoming.length == 0) return false;
        Storage<E> data = storage();
        data.reserve(data.size + incoming.length);
        System.arraycopy(data.elements, index, data.elements, index + incoming.length, data.size - index);
        System.arraycopy(incoming, 0, data.elements, index, incoming.length);
        data.size += incoming.length;
        return true;
    }

    @Override
    default boolean removeAll(Collection<?> values) { return filter(values, false); }

    @Override
    default boolean retainAll(Collection<?> values) { return filter(values, true); }

    private boolean filter(Collection<?> values, boolean keepMatches) {
        Objects.requireNonNull(values);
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

    @Override
    default Object[] toArray() {
        Object[] copy = new Object[size()];
        return toArray(copy);
    }

    @Override
    @SuppressWarnings("unchecked")
    default <T> T[] toArray(T[] copy) {
        if (copy.length < size()) {
            copy = (T[]) java.lang.reflect.Array.newInstance(copy.getClass().getComponentType(), size());
        }
        System.arraycopy(storage().elements, 0, copy, 0, size());
        if (copy.length > size()) copy[size()] = null;
        return copy;
    }

    @Override
    default Iterator<E> iterator() { return listIterator(); }

    @Override
    default ListIterator<E> listIterator() { return listIterator(0); }

    @Override
    default ListIterator<E> listIterator(int index) {
        Objects.checkIndex(index, size() + 1);
        return new ListIterator<>() {
            private int cursor = index;
            private int returned = -1;

            public boolean hasNext() { return cursor < size(); }
            public boolean hasPrevious() { return cursor > 0; }
            public int nextIndex() { return cursor; }
            public int previousIndex() { return cursor - 1; }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                returned = cursor++;
                return get(returned);
            }

            public E previous() {
                if (!hasPrevious()) throw new NoSuchElementException();
                returned = --cursor;
                return get(returned);
            }

            public void remove() {
                if (returned < 0) throw new IllegalStateException();
                ArrayBackedList.this.remove(returned);
                if (returned < cursor) cursor--;
                returned = -1;
            }

            public void set(E value) {
                if (returned < 0) throw new IllegalStateException();
                ArrayBackedList.this.set(returned, value);
            }

            public void add(E value) {
                ArrayBackedList.this.add(cursor++, value);
                returned = -1;
            }
        };
    }

    @Override
    default List<E> subList(int from, int to) {
        Objects.checkFromToIndex(from, to, size());
        throw new UnsupportedOperationException();
    }

    default String format() {
        StringBuilder text = new StringBuilder("[");
        for (int i = 0; i < size(); i++) {
            if (i > 0) text.append(", ");
            E value = get(i);
            text.append(value == this ? "(this Collection)" : value);
        }
        return text.append(']').toString();
    }

    default boolean sameElements(Object other) {
        if (other == this) return true;
        if (!(other instanceof List<?> list) || size() != list.size()) return false;
        Iterator<?> cursor = list.iterator();
        for (E value : this) {
            if (!Objects.equals(value, cursor.next())) return false;
        }
        return true;
    }

    default int elementHash() {
        int hash = 1;
        for (E value : this) hash = 31 * hash + Objects.hashCode(value);
        return hash;
    }

    final class Storage<E> {
        private Object[] elements = new Object[8];
        private int size;

        @SuppressWarnings("unchecked")
        private E element(int index) { return (E) elements[index]; }

        private void reserve(int capacity) {
            if (capacity <= elements.length) return;
            Object[] larger = new Object[Math.max(capacity, elements.length * 2)];
            System.arraycopy(elements, 0, larger, 0, size);
            elements = larger;
        }
    }
}
