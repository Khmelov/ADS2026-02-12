package by.it.group510901.derebchinskii.lesson12;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

public interface TreeMapOperations extends Map<Integer, String> {
    OrderedTree tree();

    default boolean allows(int key) { return true; }

    default OrderedTree.Node firstNode() { return OrderedTree.minimum(tree().root); }

    default OrderedTree.Node nextNode(int key) {
        return tree().neighbor(key, true, false);
    }

    @Override default String put(Integer key, String value) {
        if (!allows(key)) throw new IllegalArgumentException("Key outside map range");
        return tree().put(key, value);
    }

    @Override default String get(Object key) {
        int number = (Integer) Objects.requireNonNull(key);
        OrderedTree.Node node = allows(number) ? tree().find(number) : null;
        return node == null ? null : node.value;
    }

    @Override default boolean containsKey(Object key) {
        int number = (Integer) Objects.requireNonNull(key);
        return allows(number) && tree().find(number) != null;
    }

    @Override default String remove(Object key) {
        int number = (Integer) Objects.requireNonNull(key);
        return allows(number) ? tree().remove(number) : null;
    }

    @Override default int size() { return tree().size; }
    @Override default boolean isEmpty() { return size() == 0; }

    @Override default void clear() {
        OrderedTree tree = tree();
        tree.root = null;
        tree.size = 0;
    }

    @Override default boolean containsValue(Object value) {
        for (OrderedTree.Node node = firstNode(); node != null; node = nextNode(node.key)) {
            if (Objects.equals(value, node.value)) return true;
        }
        return false;
    }

    @Override default void putAll(Map<? extends Integer, ? extends String> source) {
        source.forEach(this::put);
    }

    @Override default Set<Entry<Integer, String>> entrySet() {
        return new AbstractSet<>() {
            @Override public int size() { return TreeMapOperations.this.size(); }
            @Override public void clear() { TreeMapOperations.this.clear(); }

            @Override public Iterator<Entry<Integer, String>> iterator() {
                return new Iterator<>() {
                    private Integer next = keyOf(firstNode());
                    private Integer returned;

                    public boolean hasNext() { return next != null; }

                    public Entry<Integer, String> next() {
                        if (!hasNext()) throw new NoSuchElementException();
                        returned = next;
                        next = keyOf(nextNode(returned));
                        return new LiveEntry(TreeMapOperations.this, returned);
                    }

                    public void remove() {
                        if (returned == null) throw new IllegalStateException();
                        TreeMapOperations.this.remove(returned);
                        returned = null;
                    }
                };
            }
        };
    }

    @Override default Set<Integer> keySet() {
        return new AbstractSet<>() {
            @Override public int size() { return TreeMapOperations.this.size(); }
            @Override public void clear() { TreeMapOperations.this.clear(); }
            @Override public Iterator<Integer> iterator() {
                Iterator<Entry<Integer, String>> entries = entrySet().iterator();
                return new Iterator<>() {
                    public boolean hasNext() { return entries.hasNext(); }
                    public Integer next() { return entries.next().getKey(); }
                    public void remove() { entries.remove(); }
                };
            }
        };
    }

    @Override default java.util.Collection<String> values() {
        return new java.util.AbstractCollection<>() {
            @Override public int size() { return TreeMapOperations.this.size(); }
            @Override public void clear() { TreeMapOperations.this.clear(); }
            @Override public Iterator<String> iterator() {
                Iterator<Entry<Integer, String>> entries = entrySet().iterator();
                return new Iterator<>() {
                    public boolean hasNext() { return entries.hasNext(); }
                    public String next() { return entries.next().getValue(); }
                    public void remove() { entries.remove(); }
                };
            }
        };
    }

    static Integer keyOf(OrderedTree.Node node) { return node == null ? null : node.key; }

    default String format() {
        StringBuilder text = new StringBuilder("{");
        String separator = "";
        for (OrderedTree.Node node = firstNode(); node != null; node = nextNode(node.key)) {
            text.append(separator).append(node.key).append('=').append(node.value);
            separator = ", ";
        }
        return text.append('}').toString();
    }

    default boolean sameEntries(Object other) {
        if (other == this) return true;
        if (!(other instanceof Map<?, ?> map) || map.size() != size()) return false;
        try {
            return entrySet().containsAll(map.entrySet());
        } catch (ClassCastException | NullPointerException incompatibleEntry) {
            return false;
        }
    }

    final class LiveEntry implements Entry<Integer, String> {
        private final TreeMapOperations owner;
        private final Integer key;

        LiveEntry(TreeMapOperations owner, Integer key) {
            this.owner = owner;
            this.key = key;
        }

        @Override public Integer getKey() { return key; }
        @Override public String getValue() { return owner.get(key); }
        @Override public String setValue(String value) { return owner.put(key, value); }

        @Override public boolean equals(Object other) {
            return other instanceof Entry<?, ?> entry
                    && key.equals(entry.getKey()) && Objects.equals(getValue(), entry.getValue());
        }

        @Override public int hashCode() { return key.hashCode() ^ Objects.hashCode(getValue()); }
        @Override public String toString() { return key + "=" + getValue(); }
    }
}
