package by.it.group510902.gordeev.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private static final int INITIAL_CAPACITY = 10;

    private Object[] data = new Object[INITIAL_CAPACITY];   // отсортирован по возрастанию
    private int size;


    @SuppressWarnings("unchecked")
    private static int compare(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    /** Бинарный поиск: индекс элемента, либо -(место вставки) - 1, если его нет. */
    private int search(Object key) {
        if (key == null) {
            throw new NullPointerException();
        }
        int lo = 0;
        int hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = compare(data[mid], key);
            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return mid;
            }
        }
        return -(lo + 1);
    }

    private void insertAt(int index, Object e) {
        if (size == data.length) {
            Object[] bigger = new Object[data.length * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = data[i];
            }
            data = bigger;
        }
        for (int i = size; i > index; i--) {
            data[i] = data[i - 1];
        }
        data[index] = e;
        size++;
    }

    private void removeAt(int index) {
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[--size] = null;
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
            data[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        return search(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        int idx = search(e);
        if (idx >= 0) {
            return false;
        }
        insertAt(-(idx + 1), e);
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = search(o);
        if (idx < 0) {
            return false;
        }
        removeAt(idx);
        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == this) {
            boolean changed = size > 0;
            clear();
            return changed;
        }
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == this) {
            return false;
        }
        return filter(c, true);
    }

    /** Один проход с уплотнением массива: оставляет элементы, для которых c.contains(x) == keepIfContained. */
    private boolean filter(Collection<?> c, boolean keepIfContained) {
        int w = 0;
        for (int r = 0; r < size; r++) {
            if (c.contains(data[r]) == keepIfContained) {
                data[w++] = data[r];
            }
        }
        boolean changed = w != size;
        for (int i = w; i < size; i++) {
            data[i] = null;
        }
        size = w;
        return changed;
    }


    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        String result = "[";
        for (int i = 0; i < size; i++) {
            result += (data[i] == this) ? "(this Collection)" : String.valueOf(data[i]);
            if (i < size - 1) {
                result += ", ";
            }
        }
        return result + "]";
    }


    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (cursor >= size) {
                    throw new NoSuchElementException();
                }
                last = cursor++;
                return (E) data[last];
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                removeAt(last);
                cursor = last;
                last = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        for (int i = 0; i < size; i++) {
            arr[i] = data[i];
        }
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        // без java.lang.reflect.Array новый массив нужного типа не создать,
        // поэтому работает только с достаточно большим переданным массивом
        if (a.length < size) {
            throw new UnsupportedOperationException("array is too small");
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) data[i];
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }


    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Set)) {
            return false;
        }
        Set<?> other = (Set<?>) o;
        if (other.size() != size) {
            return false;
        }
        for (Object x : other) {
            if (x == null || !contains(x)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int sum = 0;
        for (int i = 0; i < size; i++) {
            sum += data[i].hashCode();
        }
        return sum;
    }
}