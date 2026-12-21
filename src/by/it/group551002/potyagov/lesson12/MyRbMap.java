package by.it.group551002.potyagov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = false;
    private static final boolean BLACK = true;

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean color;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.color = RED;
        }
    }

    private final Node nil;
    private Node root;
    private int size;

    public MyRbMap() {
        nil = new Node(null, null);
        nil.color = BLACK;
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;
        root = nil;
    }

    private static Node minimum(Node n, Node nil) {
        while (n.left != nil) {
            n = n.left;
        }
        return n;
    }

    private static Node maximum(Node n, Node nil) {
        while (n.right != nil) {
            n = n.right;
        }
        return n;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != nil) {
            y.right.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.right) {
            x.parent.right = y;
        } else {
            x.parent.left = y;
        }
        y.right = x;
        x.parent = y;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        Node y = nil;
        Node x = root;
        while (x != nil) {
            y = x;
            int cmp = key.compareTo(x.key);
            if (cmp < 0) {
                x = x.left;
            } else if (cmp > 0) {
                x = x.right;
            } else {
                String old = x.value;
                x.value = value;
                return old;
            }
        }
        Node z = new Node(key, value);
        z.parent = y;
        if (y == nil) {
            root = z;
        } else if (key.compareTo(y.key) < 0) {
            y.left = z;
        } else {
            y.right = z;
        }
        z.left = nil;
        z.right = nil;
        size++;
        insertFixup(z);
        return null;
    }

    private void insertFixup(Node z) {
        while (z.parent.color == RED) {
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right;
                if (y.color == RED) {
                    z.parent.color = BLACK;
                    y.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node y = z.parent.parent.left;
                if (y.color == RED) {
                    z.parent.color = BLACK;
                    y.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        Node z = root;
        Integer k = (Integer) key;
        while (z != nil) {
            int cmp = k.compareTo(z.key);
            if (cmp < 0) {
                z = z.left;
            } else if (cmp > 0) {
                z = z.right;
            } else {
                break;
            }
        }
        if (z == nil) {
            return null;
        }
        String old = z.value;
        Node y = z;
        boolean yOriginalColor = y.color;
        Node x;
        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right, nil);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        size--;
        if (yOriginalColor == BLACK) {
            deleteFixup(x);
        }
        return old;
    }

    private void deleteFixup(Node x) {
        while (x != root && x.color == BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == BLACK && w.right.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.right.color == BLACK) {
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == BLACK && w.left.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.left.color == BLACK) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK;
    }

    private Node findNode(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        Node n = root;
        Integer k = (Integer) key;
        while (n != nil) {
            int cmp = k.compareTo(n.key);
            if (cmp < 0) {
                n = n.left;
            } else if (cmp > 0) {
                n = n.right;
            } else {
                return n;
            }
        }
        return null;
    }

    @Override
    public String get(Object key) {
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, Object value) {
        if (n == nil) {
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
        root = nil;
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
        if (root == nil) {
            throw new NoSuchElementException();
        }
        return minimum(root, nil).key;
    }

    @Override
    public Integer lastKey() {
        if (root == nil) {
            throw new NoSuchElementException();
        }
        return maximum(root, nil).key;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    private MyRbMap copyRange(Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        MyRbMap out = new MyRbMap();
        copyRange(root, out, from, fromInclusive, to, toInclusive);
        return out;
    }

    private void copyRange(Node n, MyRbMap out,
                           Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        if (n == nil) {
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
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        if (fromKey == null || toKey == null) {
            throw new NullPointerException("fromKey == null || toKey == null");
        }
        return copyRange(fromKey, true, toKey, false);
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
        if (n == nil) {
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
        if (n == nil) {
            return acc;
        }
        acc += n.key.hashCode() ^ (n.value == null ? 0 : n.value.hashCode());
        acc = hashCodeNode(n.left, acc);
        return hashCodeNode(n.right, acc);
    }

    private void toStringNode(Node n, StringBuilder sb) {
        if (n == nil) {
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
