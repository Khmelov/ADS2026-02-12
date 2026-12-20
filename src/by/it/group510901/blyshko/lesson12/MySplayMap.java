package by.it.group510901.blyshko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {
    private static class Node {
        int key;
        String value;
        Node left, right, parent;

        Node(int key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(Object key) { return find((Integer) key) != null; }

    @Override
    public String get(Object key) {
        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsValue(Object value) { return containsValue(root, value); }

    private boolean containsValue(Node node, Object value) {
        for (Node current = minimum(node); current != null; current = successor(current)) {
            if (value == null ? current.value == null : value.equals(current.value)) {
                splay(current);
                return true;
            }
        }
        return false;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) {
        for (Entry<? extends Integer, ? extends String> entry : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    // These optional views are outside the lesson's required operations.
    @Override
    public Set<Integer> keySet() { throw new UnsupportedOperationException(); }

    @Override
    public Collection<String> values() { throw new UnsupportedOperationException(); }

    @Override
    public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("{");
        append(root, text);
        return text.append('}').toString();
    }

    private Node minimum(Node node) {
        if (node != null) while (node.left != null) node = node.left;
        return node;
    }

    private Node successor(Node node) {
        if (node.right != null) return minimum(node.right);
        while (node.parent != null && node == node.parent.right) node = node.parent;
        return node.parent;
    }

    private void append(Node node, StringBuilder text) {
        for (Node current = minimum(node); current != null; current = successor(current)) {
            if (text.length() > 1) text.append(", ");
            text.append(current.key).append('=').append(current.value);
        }
    }

    @Override
    public boolean equals(Object object) {
        if (object == this) return true;
        if (!(object instanceof Map<?, ?> map) || map.size() != size) return false;
        return sameEntries(root, map);
    }

    private boolean sameEntries(Node node, Map<?, ?> map) {
        for (Node current = minimum(node); current != null; current = successor(current)) {
            Object value = map.get(current.key);
            if (current.value == null ? value != null || !map.containsKey(current.key) : !current.value.equals(value)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() { return hash(root); }

    private int hash(Node node) {
        int result = 0;
        for (Node current = minimum(node); current != null; current = successor(current)) {
            result += Integer.hashCode(current.key) ^ (current.value == null ? 0 : current.value.hashCode());
        }
        return result;
    }

    @Override
    public Comparator<? super Integer> comparator() { return null; }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node node = root;
        while (node.left != null) node = node.left;
        splay(node);
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node node = root;
        while (node.right != null) node = node.right;
        splay(node);
        return node.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) throw new NullPointerException("toKey");
        return range(null, false, toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) throw new NullPointerException("fromKey");
        return range(fromKey, true, null, false);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        if (fromKey > toKey) throw new IllegalArgumentException("fromKey > toKey");
        return range(fromKey, true, toKey, false);
    }

    private MySplayMap range(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        MySplayMap result = new MySplayMap();
        copyRange(root, result, from, includeFrom, to, includeTo);
        return result;
    }

    private void copyRange(Node node, MySplayMap result, Integer from, boolean includeFrom,
                           Integer to, boolean includeTo) {
        for (Node current = minimum(node); current != null; current = successor(current)) {
            boolean above = from == null || current.key > from || includeFrom && current.key == from;
            boolean below = to == null || current.key < to || includeTo && current.key == to;
            if (!below) break;
            if (above) result.put(current.key, current.value);
        }
    }

    private void rotate(Node child) {
        Node parent = child.parent;
        Node grandparent = parent.parent;
        if (child == parent.left) {
            parent.left = child.right;
            if (child.right != null) child.right.parent = parent;
            child.right = parent;
        } else {
            parent.right = child.left;
            if (child.left != null) child.left.parent = parent;
            child.left = parent;
        }
        parent.parent = child;
        child.parent = grandparent;
        if (grandparent == null) root = child;
        else if (grandparent.left == parent) grandparent.left = child;
        else grandparent.right = child;
    }

    private void splay(Node node) {
        while (node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;
            if (grandparent != null) {
                if ((node == parent.left) == (parent == grandparent.left)) rotate(parent);
                else rotate(node);
            }
            rotate(node);
        }
    }

    private Node find(Integer key) {
        if (key == null) throw new NullPointerException("key");
        Node node = root;
        Node last = null;
        while (node != null) {
            last = node;
            if (key == node.key) {
                splay(node);
                return node;
            }
            node = key < node.key ? node.left : node.right;
        }
        if (last != null) splay(last);
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("key");
        if (root == null) {
            root = new Node(key, value, null);
            size = 1;
            return null;
        }
        Node node = root;
        while (true) {
            if (key == node.key) {
                String previous = node.value;
                node.value = value;
                splay(node);
                return previous;
            }
            if (key < node.key) {
                if (node.left == null) {
                    node.left = new Node(key, value, node);
                    splay(node.left);
                    break;
                }
                node = node.left;
            } else {
                if (node.right == null) {
                    node.right = new Node(key, value, node);
                    splay(node.right);
                    break;
                }
                node = node.right;
            }
        }
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node node = find((Integer) key);
        if (node == null) return null;
        String previous = node.value;
        Node left = node.left;
        Node right = node.right;
        if (left != null) left.parent = null;
        if (right != null) right.parent = null;
        if (left == null) root = right;
        else {
            root = left;
            Node maximum = left;
            while (maximum.right != null) maximum = maximum.right;
            splay(maximum);
            root.right = right;
            if (right != null) right.parent = root;
        }
        size--;
        return previous;
    }

    private Integer neighbor(Integer key, boolean lower, boolean inclusive) {
        if (key == null) throw new NullPointerException("key");
        Node node = root;
        Node candidate = null;
        Node last = null;
        while (node != null) {
            last = node;
            if (inclusive && key == node.key) {
                candidate = node;
                break;
            }
            if (lower ? node.key < key : node.key > key) {
                candidate = node;
                node = lower ? node.right : node.left;
            } else node = lower ? node.left : node.right;
        }
        if (candidate != null) splay(candidate);
        else if (last != null) splay(last);
        return candidate == null ? null : candidate.key;
    }

    @Override
    public Integer lowerKey(Integer key) { return neighbor(key, true, false); }
    @Override
    public Integer floorKey(Integer key) { return neighbor(key, true, true); }
    @Override
    public Integer ceilingKey(Integer key) { return neighbor(key, false, true); }
    @Override
    public Integer higherKey(Integer key) { return neighbor(key, false, false); }

    @Override
    public NavigableMap<Integer, String> headMap(Integer key, boolean inclusive) {
        if (key == null) throw new NullPointerException("key");
        return range(null, false, key, inclusive);
    }
    @Override
    public NavigableMap<Integer, String> tailMap(Integer key, boolean inclusive) {
        if (key == null) throw new NullPointerException("key");
        return range(key, inclusive, null, false);
    }
    @Override
    public NavigableMap<Integer, String> subMap(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        if (from > to) throw new IllegalArgumentException("from > to");
        return range(from, includeFrom, to, includeTo);
    }

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
}
