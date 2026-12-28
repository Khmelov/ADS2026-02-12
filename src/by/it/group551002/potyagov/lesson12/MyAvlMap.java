package by.it.group551002.potyagov.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    private static int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private static void update(Node n) {
        int hl = height(n.left);
        int hr = height(n.right);
        n.height = (hl > hr ? hl : hr) + 1;
    }

    private static int balanceFactor(Node n) {
        return height(n.left) - height(n.right);
    }

    private static Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        update(y);
        update(x);
        return x;
    }

    private static Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        update(x);
        update(y);
        return y;
    }

    private static Node rebalance(Node n) {
        update(n);
        int b = balanceFactor(n);
        if (b > 1) {
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        if (b < -1) {
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    private static Node minimum(Node n) {
        while (n.left != null) {
            n = n.left;
        }
        return n;
    }

    private static Node removeMinimum(Node n) {
        if (n.left == null) {
            return n.right;
        }
        n.left = removeMinimum(n.left);
        return rebalance(n);
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        String[] previous = new String[1];
        root = insert(root, key, value, previous);
        return previous[0];
    }

    private Node insert(Node n, Integer key, String value, String[] previous) {
        if (n == null) {
            size++;
            return new Node(key, value);
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = insert(n.left, key, value, previous);
        } else if (cmp > 0) {
            n.right = insert(n.right, key, value, previous);
        } else {
            previous[0] = n.value;
            n.value = value;
            return n;
        }
        return rebalance(n);
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        String[] previous = new String[1];
        root = delete(root, (Integer) key, previous);
        return previous[0];
    }

    private Node delete(Node n, Integer key, String[] previous) {
        if (n == null) {
            return null;
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = delete(n.left, key, previous);
        } else if (cmp > 0) {
            n.right = delete(n.right, key, previous);
        } else {
            previous[0] = n.value;
            size--;
            if (n.left == null) {
                return n.right;
            }
            if (n.right == null) {
                return n.left;
            }
            Node s = minimum(n.right);
            n.key = s.key;
            n.value = s.value;
            n.right = removeMinimum(n.right);
        }
        return rebalance(n);
    }

    @Override
    public String get(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        Node n = root;
        Integer k = (Integer) key;
        while (n != null) {
            int cmp = k.compareTo(n.key);
            if (cmp < 0) {
                n = n.left;
            } else if (cmp > 0) {
                n = n.right;
            } else {
                return n.value;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) {
            throw new NullPointerException("key == null");
        }
        if (!(key instanceof Integer)) {
            throw new ClassCastException();
        }
        Node n = root;
        Integer k = (Integer) key;
        while (n != null) {
            int cmp = k.compareTo(n.key);
            if (cmp < 0) {
                n = n.left;
            } else if (cmp > 0) {
                n = n.right;
            } else {
                return true;
            }
        }
        return false;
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
