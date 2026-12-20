package by.it.group551001.bolbas.lesson12;

import java.util.Map;
import java.util.Objects;

public class MyAvlMap implements Map<Integer, String> {

    // ==================== Узел АВЛ-дерева ====================
    private static class Node {
        int key;
        String value;
        int height;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    public MyAvlMap() {
        this.root = null;
        this.size = 0;
    }

    // ==================== Высота и баланс ====================
    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    // ==================== Повороты ====================
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    private Node balance(Node node) {
        updateHeight(node);
        int bf = balanceFactor(node);

        // Левый перекос
        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        // Правый перекос
        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    // ==================== put ====================
    @Override
    public String put(Integer key, String value) {
        Objects.requireNonNull(key, "Key cannot be null");
        String[] oldValue = new String[1];
        root = insert(root, key, value, oldValue);
        if (oldValue[0] == null && !containsOldFlag) {
            // size увеличивается только при новой вставке
        }
        return oldValue[0];
    }

    private boolean containsOldFlag = false;

    private Node insert(Node node, int key, String value, String[] oldValue) {
        if (node == null) {
            size++;
            containsOldFlag = true;
            return new Node(key, value);
        }

        if (key < node.key) {
            node.left = insert(node.left, key, value, oldValue);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value, oldValue);
        } else {
            // Ключ уже есть — заменяем значение
            oldValue[0] = node.value;
            node.value = value;
            return node;
        }

        return balance(node);
    }

    // ==================== get ====================
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node current = root;
        while (current != null) {
            if (k < current.key) current = current.left;
            else if (k > current.key) current = current.right;
            else return current.value;
        }
        return null;
    }

    // ==================== containsKey ====================
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        int k = (Integer) key;
        Node current = root;
        while (current != null) {
            if (k < current.key) current = current.left;
            else if (k > current.key) current = current.right;
            else return true;
        }
        return false;
    }

    // ==================== remove ====================
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        String[] removed = new String[1];
        root = delete(root, k, removed);
        return removed[0];
    }

    private Node delete(Node node, int key, String[] removed) {
        if (node == null) return null;

        if (key < node.key) {
            node.left = delete(node.left, key, removed);
        } else if (key > node.key) {
            node.right = delete(node.right, key, removed);
        } else {
            removed[0] = node.value;
            size--;

            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            // Узел с двумя детьми: находим минимальный в правом поддереве
            Node minNode = findMin(node.right);
            node.key = minNode.key;
            node.value = minNode.value;
            // Удаляем дубликат (size уже уменьшен, поэтому компенсируем)
            size++;
            node.right = delete(node.right, minNode.key, new String[1]);
        }

        return balance(node);
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // ==================== size ====================
    @Override
    public int size() {
        return size;
    }

    // ==================== isEmpty ====================
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // ==================== clear ====================
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // ==================== toString ====================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2); // убираем последнюю ", "
        }
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    // ==================== Необязательные методы Map ====================
    // Реализованы минимально, чтобы класс компилировался

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (Objects.equals(node.value, value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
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
}
