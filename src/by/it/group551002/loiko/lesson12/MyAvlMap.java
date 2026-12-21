package by.it.group551002.loiko.lesson12;

import java.util.Map;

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

    public MyAvlMap() {
        root = null;
        size = 0;
    }

    // ===== Вспомогательные методы АВЛ-дерева =====

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = Math.max(height(n.left), height(n.right)) + 1;
    }

    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.right) - height(n.left);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node rebalance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        // Левое поддерево перевесило
        if (bf < -1) {
            if (balanceFactor(n.left) > 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        // Правое поддерево перевесило
        if (bf > 1) {
            if (balanceFactor(n.right) < 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    // ===== Рекурсивные операции =====

    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        if (key < node.key) {
            node.left = insert(node.left, key, value);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value);
        } else {
            node.value = value; // Ключ уже есть — обновляем значение
            return node;
        }
        return rebalance(node);
    }

    private Node remove(Node node, Integer key) {
        if (node == null) return null;

        if (key < node.key) {
            node.left = remove(node.left, key);
        } else if (key > node.key) {
            node.right = remove(node.right, key);
        } else {
            size--;
            // Узел найден
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // Находим минимальный в правом поддереве
                Node temp = node.right;
                while (temp.left != null) temp = temp.left;
                node.key = temp.key;
                node.value = temp.value;
                // И удаляем этот минимальный
                size++;
                node.right = remove(node.right, temp.key);
            }
        }
        if (node == null) return null;
        return rebalance(node);
    }

    private Node find(Node node, Integer key) {
        if (node == null) return null;
        if (key.equals(node.key)) return node;
        return key < node.key ? find(node.left, key) : find(node.right, key);
    }

    private void inorder(Node node, StringBuilder sb) {
        if (node == null) return;
        inorder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inorder(node.right, sb);
    }

    // ===== Обязательные методы Map =====

    @Override
    public String put(Integer key, String value) {
        Node existing = find(root, key);
        String oldValue = existing == null ? null : existing.value;
        root = insert(root, key, value);
        return oldValue;
    }

    @Override
    public String remove(Object key) {
        Node existing = find(root, (Integer) key);
        if (existing == null) return null;
        String oldValue = existing.value;
        root = remove(root, (Integer) key);
        return oldValue;
    }

    @Override
    public String get(Object key) {
        Node n = find(root, (Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return find(root, (Integer) key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public String toString() {
        if (size == 0) return "{}";
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        sb.setLength(sb.length() - 2); // Убираем последнюю запятую и пробел
        return sb.append("}").toString();
    }

    // ===== Заглушки для остальных методов интерфейса Map =====
    // Тест их не дергает, но без них интерфейс не скомпилируется.
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}