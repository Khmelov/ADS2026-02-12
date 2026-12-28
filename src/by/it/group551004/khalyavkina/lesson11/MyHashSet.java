
package lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.lang.reflect.Array;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        table = (Node<E>[]) new Node[16];
    }

    private int index(Object value, int length) {
        int hash = value == null ? 0 : value.hashCode();
        hash ^= (hash >>> 16);
        return (hash & 0x7fffffff) % length;
    }

    private boolean same(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = table;
        table = (Node<E>[]) new Node[old.length * 2];

        for (Node<E> node : old) {
            while (node != null) {
                Node<E> next = node.next;
                int i = index(node.value, table.length);
                node.next = table[i];
                table[i] = node;
                node = next;
            }
        }
    }

    @Override
    public boolean add(E e) {
        if (contains(e)) {
            return false;
        }

        if (size + 1 > table.length * 0.75) {
            resize();
        }

        int i = index(e, table.length);
        table[i] = new Node<>(e, table[i]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int i = index(o, table.length);
        Node<E> current = table[i];
        Node<E> previous = null;

        while (current != null) {
            if (same(current.value, o)) {
                if (previous == null) {
                    table[i] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int i = index(o, table.length);
        Node<E> current = table[i];

        while (current != null) {
            if (same(current.value, o)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void clear() {
        table = (Node<E>[]) new Node[16];
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Iterator<E> it = iterator();

        while (it.hasNext()) {
            E value = it.next();
            sb.append(value == this ? "(this Set)" : value);
            if (it.hasNext()) {
                sb.append(", ");
            }
        }

        return sb.append("]").toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object value : c) {
            if (!contains(value)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E value : c) {
            if (add(value)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();

        while (it.hasNext()) {
            if (c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();

        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucket = 0;
            private Node<E> next = findNext();
            private Node<E> last;
            private boolean canRemove;

            private Node<E> findNext() {
                while (bucket < table.length) {
                    Node<E> node = table[bucket++];
                    if (node != null) {
                        return node;
                    }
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
                E result = next.value;
                next = next.next;

                if (next == null) {
                    next = findNext();
                }

                canRemove = true;
                return result;
            }

            @Override
            public void remove() {
                if (!canRemove) {
                    throw new IllegalStateException();
                }
                MyHashSet.this.remove(last.value);
                canRemove = false;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (E value : this) {
            result[i++] = value;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        T[] result = a.length >= size
                ? a
                : (T[]) Array.newInstance(
                a.getClass().getComponentType(), size);

        int i = 0;
        for (E value : this) {
            result[i++] = (T) value;
        }

        if (result.length > size) {
            result[size] = null;
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Set<?> other)) {
            return false;
        }
        return size == other.size() && containsAll(other);
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (E value : this) {
            if (value != null) {
                hash += value.hashCode();
            }
        }
        return hash;
    }
}
// храню элементы в хеш-таблице, определяю их位置 по хеш-коду.