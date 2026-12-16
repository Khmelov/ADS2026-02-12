package by.it.group551003.kalvinkovskaya.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyTreeSet<E extends Comparable<E>> implements Set<E> {

    private Object[] arr;
    private int size;
    private int capacity;

    public MyTreeSet() {
        this.capacity = 16;
        this.arr = new Object[capacity];
        this.size = 0;
    }

    private void resize(int newCapacity) {
        Object[] newArray = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newArray[i] = arr[i];
        }
        this.arr = newArray;
        this.capacity = newCapacity;
    }

    private int binarySearch(Object key) {
        int left = 0;
        int right = size - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            @SuppressWarnings("unchecked")
            E midVal = (E) arr[mid];
            @SuppressWarnings("unchecked")
            int cmp = midVal.compareTo((E) key);

            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -(left + 1);
    }

    @Override
    public String toString() {
        if (size == 0)
            return ("[]");
        StringBuilder str = new StringBuilder();
        str.append("[");
        str.append(arr[0]);
        for (int i = 1; i < size; i++)
            str.append(", " + arr[i]);
        str.append(']');
        return str.toString();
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
        for (int i = 0; i < size; i++)
            arr[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null)
            throw new NullPointerException();
        int ind = binarySearch(e);
        if (ind >= 0)
            return false;
        if (size == capacity)
            resize(capacity * 2);
        int pos = -(ind + 1);
        for (int i = size; i > pos; i--) {
            arr[i] = arr[i - 1];
        }
        arr[pos] = e;
        size++;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return false;
        return binarySearch(o) >= 0;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null)
            return false;
        int ind = binarySearch(o);
        if (ind < 0)
            return false;
        for (int i = ind + 1; i < size; i++)
            arr[i - 1] = arr[i];
        size--;
        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        for (Object o : c) {
            if (remove(o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        for (int i = size - 1; i >= 0; i--) {
            if (!c.contains(arr[i])) {
                remove(arr[i]);
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int currentIndex = 0;
            private int lastReturnedIndex = -1;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                lastReturnedIndex = currentIndex;
                @SuppressWarnings("unchecked")
                E result = (E) arr[currentIndex];
                currentIndex++;
                return result;
            }

            @Override
            public void remove() {
                if (lastReturnedIndex == -1) {
                    throw new IllegalStateException();
                }
                for (int i = lastReturnedIndex; i < size - 1; i++) {
                    arr[i] = arr[i + 1];
                }
                arr[size - 1] = null;
                size--;

                currentIndex = lastReturnedIndex;
                lastReturnedIndex = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = arr[i];
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) arr[i];
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Set)) return false;
        Collection<?> c = (Collection<?>) o;
        if (c.size() != size) return false;
        try {
            return containsAll(c);
        } catch (ClassCastException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int i = 0; i < size; i++) {
            E e = (E) arr[i];
            if (e != null) {
                h += e.hashCode();
            }
        }
        return h;
    }
}
