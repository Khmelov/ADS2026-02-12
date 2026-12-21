package by.it.group510901.derebchinskii.lesson11;

import java.util.Iterator;

public class MyLinkedHashSet<E> implements SetOperations<E> {
    private final HashTable<E> table = new HashTable<>();

    @Override public int size() { return table.size(); }
    @Override public boolean add(E value) { return table.add(value); }
    @Override public boolean remove(Object value) { return table.remove(value); }
    @Override public boolean contains(Object value) { return table.contains(value); }
    @Override public void clear() { table.clear(); }
    @Override public Iterator<E> iterator() { return table.iterator(); }
    @Override public String toString() { return format(); }
    @Override public boolean equals(Object other) { return sameElements(other); }
    @Override public int hashCode() { return elementHash(); }
}
