package by.it.group510901.tsimoshenko.lesson11;

public class MyHashSet<E> implements java.util.Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    // Узел односвязного списка (цепочка для коллизий)
    private static class Node<E> {
        final E value;
        final int hash;
        Node<E> next;

        Node(E value, int hash, Node<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;

    public MyHashSet() {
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

    private void resize() {
        Node<E>[] old = table;
        Node<E>[] bigger = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> head : old) {
            Node<E> cur = head;
            while (cur != null) {
                Node<E> next = cur.next;
                int idx = indexFor(cur.hash, bigger.length);
                cur.next = bigger[idx];
                bigger[idx] = cur;
                cur = next;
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
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int h = hash(e);
        int idx = indexFor(h, table.length);
        for (Node<E> n = table[idx]; n != null; n = n.next) {
            if (n.hash == h && same(n.value, e)) {
                return false; // уже есть
            }
        }
        table[idx] = new Node<>(e, h, table[idx]);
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
                if (prev == null) {
                    table[idx] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int h = hash(o);
        for (Node<E> n = table[indexFor(h, table.length)]; n != null; n = n.next) {
            if (n.hash == h && same(n.value, o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                if (!first) sb.append(", ");
                sb.append(n.value);
                first = false;
            }
        }
        return sb.append(']').toString();
    }

    // ---------- остальные методы интерфейса Set ----------

    @Override
    public java.util.Iterator<E> iterator() {
        return new java.util.Iterator<E>() {
            private int bucket = 0;
            private Node<E> next = advance(null);
            private Node<E> last = null;

            // ищет следующий узел после current (или первый, если current == null)
            private Node<E> advance(Node<E> current) {
                if (current != null && current.next != null) {
                    return current.next;
                }
                while (bucket < table.length) {
                    Node<E> head = table[bucket++];
                    if (head != null) return head;
                }
                return null;
            }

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
                next = advance(next);
                return last.value;
            }

            @Override
            public void remove() {
                if (last == null) {
                    throw new IllegalStateException();
                }
                MyHashSet.this.remove(last.value);
                last = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                result[i++] = n.value;
            }
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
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
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                h += (n.value == null) ? 0 : n.value.hashCode();
            }
        }
        return h;
    }
}