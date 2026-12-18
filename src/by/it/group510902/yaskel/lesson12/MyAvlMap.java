package by.it.group510902.yaskel.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        int height = 1;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;
    private String oldValue; // служебное поле: старое значение при put

    // ---------------------------------------------------------------
    // Вспомогательные методы АВЛ-дерева
    // ---------------------------------------------------------------

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = Math.max(height(n.left), height(n.right)) + 1;
    }

    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        if (bf > 1) {
            if (balanceFactor(n.left) < 0) {      // LR
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);                // LL
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0) {     // RL
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);                 // RR
        }
        return n;
    }

    private Node findNode(int key) {
        Node cur = root;
        while (cur != null) {
            if (key < cur.key) {
                cur = cur.left;
            } else if (key > cur.key) {
                cur = cur.right;
            } else {
                return cur;
            }
        }
        return null;
    }

    private Node minNode(Node n) {
        while (n.left != null) {
            n = n.left;
        }
        return n;
    }

    // ---------------------------------------------------------------
    // put
    // ---------------------------------------------------------------

    @Override
    public String put(Integer key, String value) {
        oldValue = null;
        root = insert(root, key, value);
        return oldValue;
    }

    private Node insert(Node n, int key, String value) {
        if (n == null) {
            size++;
            return new Node(key, value);
        }
        if (key < n.key) {
            n.left = insert(n.left, key, value);
        } else if (key > n.key) {
            n.right = insert(n.right, key, value);
        } else {
            oldValue = n.value;
            n.value = value;
            return n;
        }
        return balance(n);
    }

    // ---------------------------------------------------------------
    // remove
    // ---------------------------------------------------------------

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        int k = (Integer) key;
        Node found = findNode(k);
        if (found == null) {
            return null;
        }
        String result = found.value;
        root = delete(root, k);
        size--;
        return result;
    }

    private Node delete(Node n, int key) {
        if (n == null) {
            return null;
        }
        if (key < n.key) {
            n.left = delete(n.left, key);
        } else if (key > n.key) {
            n.right = delete(n.right, key);
        } else {
            if (n.left == null) {
                return n.right;
            }
            if (n.right == null) {
                return n.left;
            }
            Node min = minNode(n.right);
            n.key = min.key;
            n.value = min.value;
            n.right = delete(n.right, min.key);
        }
        return balance(n);
    }

    // ---------------------------------------------------------------
    // get / containsKey
    // ---------------------------------------------------------------

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }
        return findNode((Integer) key) != null;
    }

    // ---------------------------------------------------------------
    // size / isEmpty / clear
    // ---------------------------------------------------------------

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

    // ---------------------------------------------------------------
    // toString: {1=a, 2=b, 3=c}
    // ---------------------------------------------------------------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append('}');
        return sb.toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) {
            return;
        }
        inOrder(n.left, sb);
        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(n.key).append('=').append(n.value);
        inOrder(n.right, sb);
    }

    // ---------------------------------------------------------------
    // Остальные методы интерфейса Map (не обязательны по заданию)
    // ---------------------------------------------------------------

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}