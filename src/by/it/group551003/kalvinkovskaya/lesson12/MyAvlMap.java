package by.it.group551003.kalvinkovskaya.lesson12;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Node left;
        Node right;
        Integer key;
        String value;
        int height;

        Node(Integer key, String value, Node left, Node right) {
            this.key = key;
            this.value = value;
            this.left = left;
            this.right = right;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    public MyAvlMap() {
        this.root = null;
        this.size = 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    private int height(Node n) {
        if (n == null) return 0;
        return n.height;
    }

    private int getBalance(Node n) {
        if (n == null) return 0;
        return height(n.left) - height(n.right);
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return y;
    }

    private StringBuilder getStrInOrder(StringBuilder str, Node n) {
        if (n == null) return str;
        getStrInOrder(str, n.left);
        str.append(n.key).append("=").append(n.value).append(", ");
        getStrInOrder(str, n.right);
        return str;
    }

    @Override
    public String toString() {
        if (size == 0) return "{}";

        StringBuilder str = new StringBuilder();
        str.append("{");
        str = getStrInOrder(str, root);

        if (size > 0) {
            str.delete(str.length() - 2, str.length());
        }

        str.append("}");
        return str.toString();
    }

    @Override
    public String get(Object key) {
        if (key == null) return null;
        Node curr = root;
        while (curr != null) {
            int cmp = ((Integer) key).compareTo(curr.key);
            if (cmp == 0) {
                return curr.value;
            } else if (cmp < 0) {
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) return false;
        Node curr = root;
        while (curr != null) {
            int cmp = ((Integer) key).compareTo(curr.key);
            if (cmp == 0) {
                return true;
            } else if (cmp < 0) {
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return false;
    }

    @Override
    public boolean containsValue(Object value) {
        if (value == null) return false;
        return containsValueRecursive(root, value);
    }

    private boolean containsValueRecursive(Node n, Object value) {
        if (n == null) return false;
        if (value.equals(n.value)) return true;
        return containsValueRecursive(n.left, value) || containsValueRecursive(n.right, value);
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("Key cannot be null");
        if (value == null) throw new NullPointerException("Value cannot be null");

        String oldValue = get(key);
        root = put(root, key, value);
        return oldValue;
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private Node put(Node node, Integer key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value, null, null);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = put(node.left, key, value);
        } else if (cmp > 0) {
            node.right = put(node.right, key, value);
        } else {
            node.value = value;
            return node;
        }

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }

        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        if (balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }

        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            return null;
        }

        Integer k = (Integer) key;
        if (!containsKey(k)) {
            return null;
        }

        String oldValue = get(k);
        root = remove(root, k);
        size--;

        return oldValue;
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private Node remove(Node node, Integer key) {
        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            node.left = remove(node.left, key);
        } else if (cmp > 0) {
            node.right = remove(node.right, key);
        } else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                Node temp = getMinValueNode(node.right);
                node.key = temp.key;
                node.value = temp.value;
                node.right = remove(node.right, temp.key);
            }
        }

        if (node == null) {
            return null;
        }

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        int balance = getBalance(node);

        // Левый-Левый (LL) случай
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }

        // Левый-Правый (LR) случай
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // Правый-Правый (RR) случай
        if (balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }

        // Правый-Левый (RL) случай
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    private Node getMinValueNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        if (m == null) throw new NullPointerException();
        for (Map.Entry<? extends Integer, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> keys = new LinkedHashSet<>();
        collectKeys(root, keys);
        return keys;
    }

    private void collectKeys(Node n, Set<Integer> keys) {
        if (n == null) return;
        collectKeys(n.left, keys);
        keys.add(n.key);
        collectKeys(n.right, keys);
    }

    @Override
    public Collection<String> values() {
        Collection<String> vals = new ArrayList<>();
        collectValues(root, vals);
        return vals;
    }

    private void collectValues(Node n, Collection<String> vals) {
        if (n == null) return;
        collectValues(n.left, vals);
        vals.add(n.value);
        collectValues(n.right, vals);
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        Set<Map.Entry<Integer, String>> entries = new LinkedHashSet<>();
        collectEntries(root, entries);
        return entries;
    }

    private void collectEntries(Node n, Set<Map.Entry<Integer, String>> entries) {
        if (n == null) return;
        collectEntries(n.left, entries);
        entries.add(new MyEntry(n.key, n.value));
        collectEntries(n.right, entries);
    }

    private class MyEntry implements Map.Entry<Integer, String> {
        private final Integer key;
        private String value;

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
            if (value == null) throw new NullPointerException();
            String oldValue = this.value;
            this.value = value;
            Node node = getNodeByKey(root, key);
            if (node != null) {
                node.value = value;
            }
            return oldValue;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Map.Entry)) return false;
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) o;
            return key.equals(entry.getKey()) && value.equals(entry.getValue());
        }

        @Override
        public int hashCode() {
            return key.hashCode() ^ (value == null ? 0 : value.hashCode());
        }
    }

    private Node getNodeByKey(Node n, Integer key) {
        if (n == null) return null;
        int cmp = key.compareTo(n.key);
        if (cmp == 0) return n;
        if (cmp < 0) return getNodeByKey(n.left, key);
        return getNodeByKey(n.right, key);
    }
}