package by.it.group551001.bolbas.lesson12;

import java.util.Objects;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    // ==================== Цвета ====================
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    // ==================== Узел КЧ-дерева ====================
    private static class Node {
        int key;
        String value;
        boolean color;
        Node left, right, parent;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.color = RED; // новый узел всегда красный
        }
    }

    private Node root;
    private Node nil; // сентинел (лист)
    private int size;

    public MyRbMap() {
        nil = new Node(0, null);
        nil.color = BLACK;
        nil.left = nil.right = nil.parent = nil;
        root = nil;
        size = 0;
    }

    // ==================== Вспомогательные ====================
    private boolean isRed(Node n) { return n != nil && n.color == RED; }
    private boolean isBlack(Node n) { return n == nil || n.color == BLACK; }

    private Node minimum(Node n) {
        while (n.left != nil) n = n.left;
        return n;
    }

    private Node maximum(Node n) {
        while (n.right != nil) n = n.right;
        return n;
    }

    private Node successor(Node x) {
        if (x.right != nil) return minimum(x.right);
        Node y = x.parent;
        while (y != nil && x == y.right) {
            x = y;
            y = y.parent;
        }
        return y;
    }

    private Node predecessor(Node x) {
        if (x.left != nil) return maximum(x.left);
        Node y = x.parent;
        while (y != nil && x == y.left) {
            x = y;
            y = y.parent;
        }
        return y;
    }

    // ==================== Повороты ====================
    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == nil) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != nil) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == nil) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y;
        y.parent = x;
    }

    // ==================== put ====================
    @Override
    public String put(Integer key, String value) {
        Objects.requireNonNull(key, "Key cannot be null");
        Node y = nil;
        Node x = root;
        while (x != nil) {
            y = x;
            if (key < x.key) x = x.left;
            else if (key > x.key) x = x.right;
            else {
                // ключ уже есть — обновляем значение
                String old = x.value;
                x.value = value;
                return old;
            }
        }
        Node z = new Node(key, value);
        z.parent = y;
        z.left = z.right = nil;
        if (y == nil) root = z;
        else if (key < y.key) y.left = z;
        else y.right = z;

        insertFixup(z);
        size++;
        return null;
    }

    private void insertFixup(Node z) {
        while (isRed(z.parent)) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (isRed(uncle)) {
                    // случай 1: дядя красный
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // случай 2: z — правый ребёнок
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // случай 3: z — левый ребёнок
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                // симметрично
                Node uncle = z.parent.parent.left;
                if (isRed(uncle)) {
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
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

    // ==================== Поиск ====================
    private Node findNode(int key) {
        Node x = root;
        while (x != nil) {
            if (key < x.key) x = x.left;
            else if (key > x.key) x = x.right;
            else return x;
        }
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer && findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == nil) return false;
        if (Objects.equals(n.value, value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
    }

    // ==================== remove ====================
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node z = findNode((Integer) key);
        if (z == null) return null;

        String oldValue = z.value;
        deleteNode(z);
        size--;
        return oldValue;
    }

    private void deleteNode(Node z) {
        Node y = z;
        Node x;
        boolean yOriginalColor = y.color;

        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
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

        if (yOriginalColor == BLACK) {
            deleteFixup(x);
        }
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        v.parent = u.parent;
    }

    private void deleteFixup(Node x) {
        while (x != root && isBlack(x)) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (isRed(w)) {
                    // случай 1
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (isBlack(w.left) && isBlack(w.right)) {
                    // случай 2
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (isBlack(w.right)) {
                        // случай 3
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    // случай 4
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                // симметрично
                Node w = x.parent.left;
                if (isRed(w)) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (isBlack(w.right) && isBlack(w.left)) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (isBlack(w.left)) {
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

    // ==================== size / isEmpty / clear ====================
    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = nil;
        size = 0;
    }

    // ==================== firstKey / lastKey ====================
    @Override
    public Integer firstKey() {
        if (root == nil) throw new java.util.NoSuchElementException("Map is empty");
        return minimum(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == nil) throw new java.util.NoSuchElementException("Map is empty");
        return maximum(root).key;
    }

    // ==================== headMap / tailMap ====================
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        headMapHelper(root, toKey, result);
        return result;
    }

    private void headMapHelper(Node n, int toKey, MyRbMap result) {
        if (n == nil) return;
        if (n.key < toKey) {
            headMapHelper(n.left, toKey, result);
            result.put(n.key, n.value);
            headMapHelper(n.right, toKey, result);
        } else {
            headMapHelper(n.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        tailMapHelper(root, fromKey, result);
        return result;
    }

    private void tailMapHelper(Node n, int fromKey, MyRbMap result) {
        if (n == nil) return;
        if (n.key >= fromKey) {
            tailMapHelper(n.left, fromKey, result);
            result.put(n.key, n.value);
            tailMapHelper(n.right, fromKey, result);
        } else {
            tailMapHelper(n.right, fromKey, result);
        }
    }

    // ==================== toString ====================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n == nil) return;
        inOrder(n.left, sb);
        sb.append(n.key).append("=").append(n.value).append(", ");
        inOrder(n.right, sb);
    }

    // ==================== Заглушки для остальных методов SortedMap ====================
    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null; // натуральный порядок
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MyRbMap result = new MyRbMap();
        subMapHelper(root, fromKey, toKey, result);
        return result;
    }

    private void subMapHelper(Node n, int from, int to, MyRbMap result) {
        if (n == nil) return;
        if (n.key >= from && n.key < to) {
            subMapHelper(n.left, from, to, result);
            result.put(n.key, n.value);
            subMapHelper(n.right, from, to, result);
        } else if (n.key < from) {
            subMapHelper(n.right, from, to, result);
        } else {
            subMapHelper(n.left, from, to, result);
        }
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public java.util.Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }
}
