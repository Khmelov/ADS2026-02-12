package by.it.group551002.mazin.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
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

    // Вспомогательные поля для возврата предыдущего значения при рекурсивных put/remove
    private String oldValue;
    private boolean nodeRemoved;

    public MyAvlMap() {
        root = null;
        size = 0;
    }

    // =========================================================================
    // Вспомогательные методы АВЛ-дерева (высота и балансировка)
    // =========================================================================

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private int balanceFactor(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        if (node != null) {
            node.height = 1 + Math.max(height(node.left), height(node.right));
        }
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

    private Node balance(Node node) {
        updateHeight(node);
        int bf = balanceFactor(node);

        // Левое поддерево перевешивает
        if (bf > 1) {
            // Случай Left-Right (большой правый поворот)
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            // Случай Left-Left (малый правый поворот)
            return rotateRight(node);
        }

        // Правое поддерево перевешивает
        if (bf < -1) {
            // Случай Right-Left (большой левый поворот)
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            // Случай Right-Right (малый левый поворот)
            return rotateLeft(node);
        }

        return node;
    }

    // =========================================================================
    // Основные операции Map<Integer, String>
    // =========================================================================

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

    private Node findNode(Integer key) {
        if (key == null) {
            throw new NullPointerException("Null keys are not supported");
        }
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                return current;
            }
        }
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }
        return findNode((Integer) key) != null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("Null keys are not supported");
        }
        oldValue = null;
        root = insert(root, key, value);
        return oldValue;
    }

    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, value);
        } else {
            // Ключ уже существует — обновляем значение и запоминаем старое
            oldValue = node.value;
            node.value = value;
            return node;
        }

        return balance(node);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        oldValue = null;
        nodeRemoved = false;
        root = delete(root, (Integer) key);
        if (nodeRemoved) {
            size--;
        }
        return oldValue;
    }

    private Node delete(Node node, Integer key) {
        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            // Узел найден
            if (!nodeRemoved) {
                oldValue = node.value;
                nodeRemoved = true;
            }

            // Случай 1 или 2: у узла 0 или 1 потомок
            if (node.left == null || node.right == null) {
                return (node.left != null) ? node.left : node.right;
            }

            // Случай 3: у узла 2 потомка — ищем минимальный узел в правом поддереве
            Node minRight = findMin(node.right);
            node.key = minRight.key;
            node.value = minRight.value;
            node.right = delete(node.right, minRight.key);
        }

        return balance(node);
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderToString(root, sb);
        // Удаляем последнюю лишнюю запятую и пробел ", "
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    // Симметричный обход (In-Order): Левое поддерево -> Корень -> Правое поддерево
    private void inOrderToString(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrderToString(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrderToString(node.right, sb);
    }

    // =========================================================================
    // Остальные методы интерфейса Map<Integer, String> (заглушки)
    // =========================================================================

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
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}

