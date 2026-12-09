package by.it.group510901.tsimoshenko.lesson11;

public class MyTreeSet<E> implements java.util.Set<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;
    private final java.util.Comparator<? super E> comparator;

    public MyTreeSet() {
        this(null);
    }

    public MyTreeSet(java.util.Comparator<? super E> comparator) {
        this.comparator = comparator;
        this.elements = new Object[DEFAULT_CAPACITY];
    }

    // ---------- вспомогательные методы ----------

    @SuppressWarnings("unchecked")
    private int compare(Object a, Object b) {
        if (comparator != null) {
            return comparator.compare((E) a, (E) b);
        }
        return ((Comparable<Object>) a).compareTo(b);
    }

    // Бинарный поиск. Возвращает индекс элемента, если он найден,
    // иначе -(точка вставки) - 1
    private int indexOf(Object o) {
        int lo = 0;
        int hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = compare(elements[mid], o);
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

    private void ensureCapacity() {
        if (size == elements.length) {
            Object[] bigger = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = elements[i];
            }
            elements = bigger;
        }
    }

    private void removeAt(int index) {
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
        elements[--size] = null; // чтобы не держать ссылку
    }

    // ---------- обязательные методы ----------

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
    public boolean add(E e) {
        if (e == null && comparator == null) {
            throw new NullPointerException("null is not supported with natural ordering");
        }
        int idx = indexOf(e);
        if (idx >= 0) {
            return false; // уже есть
        }
        int pos = -idx - 1;
        ensureCapacity();
        for (int i = size; i > pos; i--) {
            elements[i] = elements[i - 1];
        }
        elements[pos] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null && comparator == null) {
            return false;
        }
        int idx = indexOf(o);
        if (idx < 0) {
            return false;
        }
        removeAt(idx);
        return true;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null && comparator == null) {
            return false;
        }
        return indexOf(o) >= 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(elements[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public boolean containsAll(java.util.Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(java.util.Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(java.util.Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(java.util.Collection<?> c) {
        int write = 0;
        for (int read = 0; read < size; read++) {
            if (c.contains(elements[read])) {
                elements[write++] = elements[read];
            }
        }
        boolean changed = write != size;
        for (int i = write; i < size; i++) {
            elements[i] = null;
        }
        size = write;
        return changed;
    }

    // ---------- остальные методы интерфейса Set ----------

    @Override
    public java.util.Iterator<E> iterator() {
        return new java.util.Iterator<E>() {
            private int cursor = 0;
            private int lastIndex = -1;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override

            public E next() {
                if (cursor >= size) {
                    throw new java.util.NoSuchElementException();
                }
                lastIndex = cursor++;
                return (E) elements[lastIndex];
            }

            @Override
            public void remove() {
                if (lastIndex < 0) {
                    throw new IllegalStateException();
                }
                removeAt(lastIndex);
                cursor = lastIndex;
                lastIndex = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[i];
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            throw new UnsupportedOperationException("array is too small");
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) elements[i];
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof java.util.Set)) return false;
        java.util.Set<?> other = (java.util.Set<?>) o;
        return other.size() == size && containsAll(other);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int i = 0; i < size; i++) {
            h += (elements[i] == null) ? 0 : elements[i].hashCode();
        }
        return h;
    }
}