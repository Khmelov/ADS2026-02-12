package by.it.group551002.sikorski.lesson12;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

/**
 * Карта на основе splay-дерева.
 * После каждого обращения к элементу он выносится в корень дерева,
 * за счёт чего повторные обращения к одним и тем же ключам быстрые.
 */
public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    private void rotateLeft(Node node) {
        Node right = node.right;
        node.right = right.left;
        if (right.left != null) {
            right.left.parent = node;
        }
        right.parent = node.parent;
        if (node.parent == null) {
            root = right;
        } else if (node == node.parent.left) {
            node.parent.left = right;
        } else {
            node.parent.right = right;
        }
        right.left = node;
        node.parent = right;
    }

    private void rotateRight(Node node) {
        Node left = node.left;
        node.left = left.right;
        if (left.right != null) {
            left.right.parent = node;
        }
        left.parent = node.parent;
        if (node.parent == null) {
            root = left;
        } else if (node == node.parent.right) {
            node.parent.right = left;
        } else {
            node.parent.left = left;
        }
        left.right = node;
        node.parent = left;
    }

    /** Вынести узел в корень дерева последовательностью поворотов. */
    private void splay(Node node) {
        while (node.parent != null) {
            Node parent = node.parent;
            Node grand = parent.parent;
            if (grand == null) {
                if (node == parent.left) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            } else if (node == parent.left && parent == grand.left) {
                rotateRight(grand);
                rotateRight(parent);
            } else if (node == parent.right && parent == grand.right) {
                rotateLeft(grand);
                rotateLeft(parent);
            } else if (node == parent.right && parent == grand.left) {
                rotateLeft(parent);
                rotateRight(grand);
            } else {
                rotateRight(parent);
                rotateLeft(grand);
            }
        }
        root = node;
    }

    private Node findNode(Integer key) {
        Node node = root;
        while (node != null) {
            int cmp = Integer.compare(key, node.key);
            if (cmp == 0) {
                splay(node);
                return node;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return null;
    }

    private Node minNode(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node maxNode(Node node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    /** Объединить левое и правое поддеревья после удаления корня. */
    private Node join(Node left, Node right) {
        if (left == null) {
            return right;
        }
        Node maximum = maxNode(left);
        if (maximum != left) {
            Node parent = maximum.parent;
            parent.right = maximum.left;
            if (maximum.left != null) {
                maximum.left.parent = parent;
            }
            maximum.left = left;
            left.parent = maximum;
        }
        maximum.right = right;
        if (right != null) {
            right.parent = maximum;
        }
        maximum.parent = null;
        return maximum;
    }

    private Node search(Integer key, boolean allowEqual, boolean lower) {
        Node candidate = null;
        Node node = root;
        while (node != null) {
            int cmp = Integer.compare(node.key, key);
            if (cmp < 0) {
                if (lower) {
                    candidate = node;
                }
                node = node.right;
            } else if (cmp > 0) {
                if (!lower) {
                    candidate = node;
                }
                node = node.left;
            } else {
                if (allowEqual) {
                    return node;
                }
                node = lower ? node.left : node.right;
            }
        }
        return candidate;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("{");
        appendInOrder(root, out);
        return out.append('}').toString();
    }

    private void appendInOrder(Node node, StringBuilder out) {
        if (node == null) {
            return;
        }
        appendInOrder(node.left, out);
        if (out.length() > 1) {
            out.append(", ");
        }
        out.append(node.key).append('=').append(node.value);
        appendInOrder(node.right, out);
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
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer && findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node node : nodes()) {
            if (Objects.equals(node.value, value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        Objects.requireNonNull(key);
        if (root == null) {
            root = new Node(key, value, null);
            size++;
            return null;
        }
        Node node = root;
        while (true) {
            int cmp = Integer.compare(key, node.key);
            if (cmp == 0) {
                String old = node.value;
                node.value = value;
                splay(node);
                return old;
            }
            if (cmp < 0) {
                if (node.left == null) {
                    node.left = new Node(key, value, node);
                    splay(node.left);
                    size++;
                    return null;
                }
                node = node.left;
            } else {
                if (node.right == null) {
                    node.right = new Node(key, value, node);
                    splay(node.right);
                    size++;
                    return null;
                }
                node = node.right;
            }
        }
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node removed = findNode((Integer) key);
        if (removed == null) {
            return null;
        }
        String old = removed.value;
        root = join(removed.left, removed.right);
        if (root != null) {
            root.parent = null;
        }
        size--;
        return old;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = minNode(root);
        splay(node);
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = maxNode(root);
        splay(node);
        return node.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        return keyOf(search(key, false, true));
    }

    @Override
    public Integer floorKey(Integer key) {
        return keyOf(search(key, true, true));
    }

    @Override
    public Integer ceilingKey(Integer key) {
        return keyOf(search(key, true, false));
    }

    @Override
    public Integer higherKey(Integer key) {
        return keyOf(search(key, false, false));
    }

    private Integer keyOf(Node node) {
        if (node == null) {
            return null;
        }
        splay(node);
        return node.key;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return headMap(toKey, false).tailMap(fromKey, true);
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        NavigableMap<Integer, String> result = new MySplayMap();
        for (Node node : nodes()) {
            int cmp = Integer.compare(node.key, toKey);
            if (cmp > 0 || (cmp == 0 && !inclusive)) {
                break;
            }
            result.put(node.key, node.value);
        }
        return result;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        NavigableMap<Integer, String> result = new MySplayMap();
        for (Node node : nodes()) {
            int cmp = Integer.compare(node.key, fromKey);
            if (cmp > 0 || (cmp == 0 && inclusive)) {
                result.put(node.key, node.value);
            }
        }
        return result;
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        NavigableMap<Integer, String> result = new MySplayMap();
        for (Node node : nodes()) {
            int low = Integer.compare(node.key, fromKey);
            int high = Integer.compare(node.key, toKey);
            boolean afterFrom = low > 0 || (low == 0 && fromInclusive);
            boolean beforeTo = high < 0 || (high == 0 && toInclusive);
            if (afterFrom && beforeTo) {
                result.put(node.key, node.value);
            }
        }
        return result;
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        Integer found = lowerKey(key);
        return found == null ? null : new AbstractMap.SimpleEntry<>(found, get(found));
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        Integer found = floorKey(key);
        return found == null ? null : new AbstractMap.SimpleEntry<>(found, get(found));
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        Integer found = ceilingKey(key);
        return found == null ? null : new AbstractMap.SimpleEntry<>(found, get(found));
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        Integer found = higherKey(key);
        return found == null ? null : new AbstractMap.SimpleEntry<>(found, get(found));
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        Integer key = firstKey();
        return new AbstractMap.SimpleEntry<>(key, get(key));
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        Integer key = lastKey();
        return new AbstractMap.SimpleEntry<>(key, get(key));
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        if (isEmpty()) {
            return null;
        }
        Integer key = firstKey();
        String value = remove(key);
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        if (isEmpty()) {
            return null;
        }
        Integer key = lastKey();
        String value = remove(key);
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        return null;
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        return null;
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        return null;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> keys = new LinkedHashSet<>();
        for (Node node : nodes()) {
            keys.add(node.key);
        }
        return keys;
    }

    @Override
    public Collection<String> values() {
        Collection<String> values = new ArrayList<>();
        for (Node node : nodes()) {
            values.add(node.value);
        }
        return values;
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        Set<Entry<Integer, String>> entries = new LinkedHashSet<>();
        for (Node node : nodes()) {
            entries.add(new AbstractMap.SimpleEntry<>(node.key, node.value));
        }
        return entries;
    }

    private Collection<Node> nodes() {
        Collection<Node> result = new ArrayList<>();
        collect(root, result);
        return result;
    }

    private void collect(Node node, Collection<Node> result) {
        if (node == null) {
            return;
        }
        collect(node.left, result);
        result.add(node);
        collect(node.right, result);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}
