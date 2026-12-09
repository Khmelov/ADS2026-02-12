package by.it.group510901.tsimoshenko.lesson11;

public class MyLinkedHashSet<E> implements java.util.Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private static class Node<E> {
        final E value;
        final int hash;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(E value, int hash, Node<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private Node<E> head;
    private Node<E> tail;
    private int size;


    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
    }

    // ---------- вспомогательные методы ----------

    private static int hash(Object o) {
        if (o == null) return 0;
        int h = o.hashCode();
        return h ^ (h >>> 16);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    private static boolean same(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    private Node<E> findNode(Object o) {
        int h = hash(o);
        for (Node<E> n = table[indexFor(h, table.length)]; n != null; n = n.next) {
            if (n.hash == h && same(n.value, o)) {
                return n;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = table;
        Node<E>[] bigger = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> bucketHead : old) {
            Node<E> cur = bucketHead;
            while (cur != null) {
                Node<E> nextInChain = cur.next;
                int idx = indexFor(cur.hash, bigger.length);
                cur.next = bigger[idx];
                bigger[idx] = cur;
                cur = nextInChain;
            }
        }
        table = bigger;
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
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        if (findNode(e) != null) {
            return false;
        }
        int h = hash(e);
        int idx = indexFor(h, table.length);
        Node<E> node = new Node<>(e, h, table[idx]);
        table[idx] = node;
        if (tail == null) {
            head = node;
        } else {
            tail.after = node;
            node.before = tail;
        }
        tail = node;

        size++;
        if (size > table.length * LOAD_FACTOR) {
            resize();
        }
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Node<E> prev = null;
        for (Node<E> n = table[idx]; n != null; prev = n, n = n.next) {
            if (n.hash == h && same(n.value, o)) {
                // убираем из цепочки коллизий
                if (prev == null) {
                    table[idx] = n.next;
                } else {
                    prev.next = n.next;
                }
                // убираем из списка порядка добавления
                if (n.before == null) {
                    head = n.after;
                } else {
                    n.before.after = n.after;
                }
                if (n.after == null) {
                    tail = n.before;
                } else {
                    n.after.before = n.before;
                }
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return findNode(o) != null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.after) {
            sb.append(n.value);
            if (n.after != null) sb.append(", ");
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
        boolean changed = false;
        java.util.Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    // ---------- остальные методы интерфейса Set ----------

    @Override
    public java.util.Iterator<E> iterator() {
        return new java.util.Iterator<E>() {
            private Node<E> next = head;
            private Node<E> last = null;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) {
                    throw new java.util.NoSuchElementException();
                }
                last = next;
                next = next.after;
                return last.value;
            }

            @Override
            public void remove() {
                if (last == null) {
                    throw new IllegalStateException();
                }
                MyLinkedHashSet.this.remove(last.value);
                last = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            result[i++] = n.value;
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        // Создать массив нужного типа без рефлексии нельзя,
        // поэтому поддерживается только достаточно большой массив
        if (a.length < size) {
            throw new UnsupportedOperationException("array is too small");
        }
        int i = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            a[i++] = (T) n.value;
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
        for (Node<E> n = head; n != null; n = n.after) {
            h += (n.value == null) ? 0 : n.value.hashCode();
        }
        return h;
    }
}