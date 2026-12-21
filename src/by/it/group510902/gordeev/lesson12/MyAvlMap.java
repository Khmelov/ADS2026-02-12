package by.it.group510902.gordeev.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        final int key;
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

    //вспомогательные методы АВЛ-дерева

    private static int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private static void update(Node n) {
        int l = height(n.left);
        int r = height(n.right);
        n.height = 1 + (l > r ? l : r);
    }

    private static int balance(Node n) {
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

    /** Пересчитывает высоту узла и при необходимости выполняет поворот(ы). */
    private static Node rebalance(Node n) {
        update(n);
        int b = balance(n);
        if (b > 1) {
            if (balance(n.left) < 0) {
                n.left = rotateLeft(n.left);      // лево-правый случай
            }
            return rotateRight(n);
        }
        if (b < -1) {
            if (balance(n.right) > 0) {
                n.right = rotateRight(n.right);   // право-левый случай
            }
            return rotateLeft(n);
        }
        return n;
    }

    private static Node insert(Node n, int key, String value) {
        if (n == null) {
            return new Node(key, value);
        }
        if (key < n.key) {
            n.left = insert(n.left, key, value);
        } else {
            n.right = insert(n.right, key, value);
        }
        return rebalance(n);
    }

    private static Node min(Node n) {
        while (n.left != null) {
            n = n.left;
        }
        return n;
    }

    private static Node deleteMin(Node n) {
        if (n.left == null) {
            return n.right;
        }
        n.left = deleteMin(n.left);
        return rebalance(n);
    }

    private static Node delete(Node n, int key) {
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
            Node m = min(n.right);               // преемник: минимум правого поддерева
            m.right = deleteMin(n.right);
            m.left = n.left;
            n = m;
        }
        return rebalance(n);
    }

    private Node find(int key) {
        Node n = root;
        while (n != null) {
            if (key < n.key) {
                n = n.left;
            } else if (key > n.key) {
                n = n.right;
            } else {
                return n;
            }
        }
        return null;
    }

    private static boolean same(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    private static boolean hasValue(Node n, Object value) {
        return n != null
                && (same(n.value, value) || hasValue(n.left, value) || hasValue(n.right, value));
    }

    private static String inorder(Node n) {
        if (n == null) {
            return "";
        }
        String l = inorder(n.left);
        String r = inorder(n.right);
        String result = n.key + "=" + n.value;
        if (!l.isEmpty()) {
            result = l + ", " + result;
        }
        if (!r.isEmpty()) {
            result = result + ", " + r;
        }
        return result;
    }

    //обязательные методы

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
        return find((Integer) key) != null;       // null -> NPE, чужой тип -> ClassCastException
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public String put(Integer key, String value) {
        int k = key;                              // null -> NPE, как в TreeMap
        Node n = find(k);
        if (n != null) {
            String old = n.value;
            n.value = value;                      // ключ уже есть: структура дерева не меняется
            return old;
        }
        root = insert(root, k, value);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        int k = (Integer) key;
        Node n = find(k);
        if (n == null) {
            return null;
        }
        String old = n.value;
        root = delete(root, k);
        size--;
        return old;
    }

    //toString: по возрастанию ключей, формат {k=v, k=v}

    @Override
    public String toString() {
        return "{" + inorder(root) + "}";
    }

    //остальные методы интерфейса

    @Override
    public boolean containsValue(Object value) {
        return hasValue(root, value);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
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

    public int treeHeight() {
        return height(root);
    }
}