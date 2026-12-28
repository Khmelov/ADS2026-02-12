package by.it.group551002.potyagov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
import java.util.NavigableMap;
import java.util.NavigableSet;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private static final class MyEntry implements Entry<Integer, String> {
        private final Integer key;
        private final String value;

        MyEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Integer getKey() {
            return key;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String setValue(String value) {
            throw new UnsupportedOperationException("entry is immutable");
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Entry)) {
                return false;
            }
            Entry<?, ?> other = (Entry<?, ?>) o;
            return (key == null ? other.getKey() == null : key.equals(other.getKey()))
                    && (value == null ? other.getValue() == null : value.equals(other.getValue()));
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode())
                    ^ (value == null ? 0 : value.hashCode());
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }

    private Node root;
    private int size;

    private void rotateLeft(Node x) {
        Node p = x.parent;
        p.right = x.left;
        if (x.left != null) {
            x.left.parent = p;
        }
        x.parent = p.parent;
        if (p.parent == null) {
            root = x;
        } else if (p.parent.left == p) {
            p.parent.left = x;
        } else {
            p.parent.right = x;
        }
        x.left = p;
        p.parent = x;
    }

    private void rotateRight(Node x) {
        Node p = x.parent;
        p.left = x.right;
        if (x.right != null) {
            x.right.parent = p;
        }
        x.parent = p.parent;
        if (p.parent == null) {
            root = x;
        } else if (p.parent.left == p) {
            p.parent.left = x;
        } else {
            p.parent.right = x;
        }
        x.right = p;
        p.parent = x;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (p.left == x) {
                    rotateRight(x);
                } else {
                    rotateLeft(x);
                }
            } else if (g.left == p && p.left == x) {
                rotateRight(p);
                rotateRight(x);
            } else if (g.right == p && p.right == x) {
                rotateLeft(p);
                rotateLeft(x);
            } else {
                if (g.left == p) {
                    rotateLeft(x);
                    rotateRight(x);
                } else {
                    rotateRight(x);
                    rotateLeft(x);
                }
            }
        }
        root = x;
    }

    private Node findNode(Integer key) {
        Node current = root;
        Node last = null;
        while (current != null) {
            last = current;
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                splay(current);
                return current;
            }
        }
        if (last != null) {
            splay(last);
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        Node current = root;
        Node parent = null;
        int cmp = 0;
        while (current != null) {
            parent = current;
            cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                String old = current.value;
                current.value = value;
                splay(current);
                return old;
            }
        }
        Node z = new Node(key, value);
        z.parent = parent;
        if (cmp < 0) {
            parent.left = z;
        } else {
            parent.right = z;
        }
        size++;
        splay(z);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        Node z = findNode((Integer) key);
        if (z == null) {
            return null;
        }
        Node left = z.left;
        Node right = z.right;
        if (left != null) {
            left.parent = null;
        }
        if (right != null) {
            right.parent = null;
        }
        if (left == null) {
            root = right;
        } else {
            Node max = left;
            while (max.right != null) {
                max = max.right;
            }
            splay(max);
            max.right = right;
            if (right != null) {
                right.parent = max;
            }
            root = max;
        }
        size--;
        return z.value;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node n = lowerNode(key);
        return n == null ? null : n.key;
    }

    private Node lowerNode(Integer key) {
        Node current = root;
        Node best = null;
        while (current != null) {
            if (key.compareTo(current.key) > 0) {
                best = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        if (best != null) {
            splay(best);
        }
        return best;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node n = floorNode(key);
        return n == null ? null : n.key;
    }

    private Node floorNode(Integer key) {
        Node current = root;
        Node best = null;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp >= 0) {
                best = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        if (best != null) {
            splay(best);
        }
        return best;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node n = ceilingNode(key);
        return n == null ? null : n.key;
    }

    private Node ceilingNode(Integer key) {
        Node current = root;
        Node best = null;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp <= 0) {
                best = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        if (best != null) {
            splay(best);
        }
        return best;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node n = higherNode(key);
        return n == null ? null : n.key;
    }

    private Node higherNode(Integer key) {
        Node current = root;
        Node best = null;
        while (current != null) {
            if (key.compareTo(current.key) < 0) {
                best = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        if (best != null) {
            splay(best);
        }
        return best;
    }

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        Node n = lowerNode(key);
        return n == null ? null : new MyEntry(n.key, n.value);
    }

    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        Node n = floorNode(key);
        return n == null ? null : new MyEntry(n.key, n.value);
    }

    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        Node n = ceilingNode(key);
        return n == null ? null : new MyEntry(n.key, n.value);
    }

    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        Node n = higherNode(key);
        return n == null ? null : new MyEntry(n.key, n.value);
    }

    @Override
    public Entry<Integer, String> firstEntry() {
        if (root == null) {
            return null;
        }
        Node n = root;
        while (n.left != null) {
            n = n.left;
        }
        return new MyEntry(n.key, n.value);
    }

    @Override
    public Entry<Integer, String> lastEntry() {
        if (root == null) {
            return null;
        }
        Node n = root;
        while (n.right != null) {
            n = n.right;
        }
        return new MyEntry(n.key, n.value);
    }

    @Override
    public Entry<Integer, String> pollFirstEntry() {
        Entry<Integer, String> e = firstEntry();
        if (e != null) {
            remove(e.getKey());
        }
        return e;
    }

    @Override
    public Entry<Integer, String> pollLastEntry() {
        Entry<Integer, String> e = lastEntry();
        if (e != null) {
            remove(e.getKey());
        }
        return e;
    }

    private Node findNodeByKey(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        return findNode((Integer) key);
    }

    @Override
    public String get(Object key) {
        Node n = findNodeByKey(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNodeByKey(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, Object value) {
        if (n == null) {
            return false;
        }
        if (value == null ? n.value == null : value.equals(n.value)) {
            return true;
        }
        return containsValue(n.left, value) || containsValue(n.right, value);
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
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node n = root;
        while (n.left != null) {
            n = n.left;
        }
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node n = root;
        while (n.right != null) {
            n = n.right;
        }
        return n.key;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    private MySplayMap copyRange(Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        MySplayMap out = new MySplayMap();
        copyRange(root, out, from, fromInclusive, to, toInclusive);
        return out;
    }

    private void copyRange(Node n, MySplayMap out,
                           Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        if (n == null) {
            return;
        }
        boolean aboveFrom = from == null || n.key.compareTo(from) > 0 || (fromInclusive && n.key.compareTo(from) == 0);
        boolean belowTo = to == null || n.key.compareTo(to) < 0 || (toInclusive && n.key.compareTo(to) == 0);
        if (aboveFrom && belowTo) {
            out.put(n.key, n.value);
        }
        if (from == null || n.key.compareTo(from) > 0) {
            copyRange(n.left, out, from, fromInclusive, to, toInclusive);
        }
        if (to == null || n.key.compareTo(to) < 0) {
            copyRange(n.right, out, from, fromInclusive, to, toInclusive);
        }
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException("toKey == null");
        }
        return copyRange(null, false, toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException("fromKey == null");
        }
        return copyRange(fromKey, true, null, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        if (toKey == null) {
            throw new NullPointerException("toKey == null");
        }
        return copyRange(null, false, toKey, inclusive);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        if (fromKey == null) {
            throw new NullPointerException("fromKey == null");
        }
        return copyRange(fromKey, inclusive, null, false);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        if (fromKey == null || toKey == null) {
            throw new NullPointerException("fromKey == null || toKey == null");
        }
        return copyRange(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        if (fromKey == null || toKey == null) {
            throw new NullPointerException("fromKey == null || toKey == null");
        }
        return copyRange(fromKey, fromInclusive, toKey, toInclusive);
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException("descendingMap is not required by the task");
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException("navigableKeySet is not required by the task");
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException("descendingKeySet is not required by the task");
    }

    @Override
    public NavigableMap<Integer, String> reversed() {
        throw new UnsupportedOperationException("reversed is not required by the task");
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException("keySet is not required by the task");
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException("values is not required by the task");
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException("entrySet is not required by the task");
    }

    private static boolean sameValue(String a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        Map<?, ?> other = (Map<?, ?>) o;
        if (size != other.size()) {
            return false;
        }
        return equalsNode(root, other);
    }

    private boolean equalsNode(Node n, Map<?, ?> other) {
        if (n == null) {
            return true;
        }
        return equalsNode(n.left, other)
                && other.containsKey(n.key)
                && sameValue(n.value, other.get(n.key))
                && equalsNode(n.right, other);
    }

    @Override
    public int hashCode() {
        return hashCodeNode(root, 0);
    }

    private int hashCodeNode(Node n, int acc) {
        if (n == null) {
            return acc;
        }
        acc += n.key.hashCode() ^ (n.value == null ? 0 : n.value.hashCode());
        acc = hashCodeNode(n.left, acc);
        return hashCodeNode(n.right, acc);
    }

    private void toStringNode(Node n, StringBuilder sb) {
        if (n == null) {
            return;
        }
        toStringNode(n.left, sb);
        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(n.key).append('=').append(n.value);
        toStringNode(n.right, sb);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        toStringNode(root, sb);
        return sb.append('}').toString();
    }
}
