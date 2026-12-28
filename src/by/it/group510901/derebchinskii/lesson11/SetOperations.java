package by.it.group510901.derebchinskii.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public interface SetOperations<E> extends Set<E> {
    @Override default boolean isEmpty() { return size() == 0; }

    @Override default boolean containsAll(Collection<?> values) {
        for (Object value : values) if (!contains(value)) return false;
        return true;
    }

    @Override default boolean addAll(Collection<? extends E> values) {
        boolean changed = false;
        for (E value : values) changed |= add(value);
        return changed;
    }

    @Override default boolean removeAll(Collection<?> values) { return filter(values, false); }
    @Override default boolean retainAll(Collection<?> values) { return filter(values, true); }

    private boolean filter(Collection<?> values, boolean keepMatches) {
        Objects.requireNonNull(values);
        Iterator<E> cursor = iterator();
        boolean changed = false;
        while (cursor.hasNext()) {
            if (values.contains(cursor.next()) != keepMatches) {
                cursor.remove();
                changed = true;
            }
        }
        return changed;
    }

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

    default boolean sameElements(Object other) {
        if (other == this) return true;
        if (!(other instanceof Set<?> set) || set.size() != size()) return false;
        try {
            return containsAll(set);
        } catch (ClassCastException | NullPointerException incompatibleElement) {
            return false;
        }
    }

    default int elementHash() {
        int hash = 0;
        for (E value : this) hash += Objects.hashCode(value);
        return hash;
    }
}
