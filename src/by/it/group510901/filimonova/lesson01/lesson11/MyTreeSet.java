package by.it.group510901.filimonova.lesson01.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> { // по возрастанию
    // Первые size элементов массива всегда расположены по возрастанию.
    private Object[] elements = new Object[10];
    private int size;

    @SuppressWarnings("unchecked")
    private int compare(Object first, Object second) {
        return ((Comparable<Object>) first).compareTo(second);
    }

    @SuppressWarnings("unchecked")
    private int findPosition(Object value) {
        if (value == null) {
            throw new NullPointerException();
        }
        Comparable<Object> key = (Comparable<Object>) value;
        int position = 0;
        while (position < size && key.compareTo(elements[position]) > 0) { //по массиву слева направо
            // пока элементы меньше искомого
            position++;
        }
        return position;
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
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E value) {
        int position = findPosition(value);
        if (position < size && compare(value, elements[position]) == 0) {
            return false;
        }
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }
        for (int i = size; i > position; i--) {
            elements[i] = elements[i - 1];
        }
        elements[position] = value;
        size++;
        return true;
    }

    @Override
    public boolean contains(Object value) {
        int position = findPosition(value);
        return position < size && compare(value, elements[position]) == 0;
    }

    private void removeAt(int position) {
        for (int i = position; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
        size--;
        elements[size] = null;
    }

    @Override
    public boolean remove(Object value) {
        int position = findPosition(value);
        if (position == size || compare(value, elements[position]) != 0) {
            return false;
        }
        removeAt(position);
        return true;
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        if (collection == this) {
            return true;
        }
        for (Object value : collection) {
            if (!contains(value)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        if (collection == this) {
            return false;
        }
        boolean changed = false;
        for (E value : collection) {
            if (add(value)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (collection.contains(elements[i])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (!collection.contains(elements[i])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public String toString() {
        String result = "[";
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                result += ", ";
            }
            result += elements[i];
        }
        return result + "]";
    }

    // Эти методы интерфейса Set не входят в задание.
    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] array) {
        throw new UnsupportedOperationException();
    }
}
