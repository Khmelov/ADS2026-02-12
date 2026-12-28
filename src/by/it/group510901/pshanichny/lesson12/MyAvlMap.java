package by.it.group510901.pshanichny.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        int height;
        Node left;
        Node right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // Новый лист всегда имеет высоту 1
        }
    }

    private Node root;
    private int size;

    public MyAvlMap() {
        this.root = null;
        this.size = 0;
    }

    // Вспомогательный методы Map

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private int max(int a, int b) {
        return (a > b) ? a : b;
    }

    private void updateHeight(Node node) {
        node.height = 1 + max(height(node.left), height(node.right));
    }

    private int getBalance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    // Малый правый поворот
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        // Сначала пересчитываем нижний узел (y), затем верхний (x)
        updateHeight(y);
        updateHeight(x);

        return x;
    }

    // Малый левый поворот
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        // Сначала пересчитываем нижний узел (x), затем верхний (y)
        updateHeight(x);
        updateHeight(y);

        return y;
    }

    // Выравнивание узла при перекосе на +-2
    private Node balance(Node node) {
        int bf = getBalance(node);

        // Перевес влево
        if (bf > 1) {
            // Если перекос «зигзагом» (влево-вправо), сначала выпрямляем нижний узел
            if (getBalance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        // Перевес вправо
        if (bf < -1) {
            // Если перекос «зигзагом» (вправо-влево), сначала выпрямляем нижний узел
            if (getBalance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    // Обязательные методы Map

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
        return findNode(key) != null;
    }

    @Override
    public String get(Object key) {
        Node found = findNode(key);
        return found == null ? null : found.value;
    }

    private Node findNode(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Integer target = (Integer) key;
        Node current = root;

        while (current != null) {
            int cmp = target.compareTo(current.key);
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
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("Ключ не может быть null");
        }
        String[] oldValue = new String[1];
        root = putRecursive(root, key, value, oldValue);
        return oldValue[0];
    }

    private Node putRecursive(Node node, Integer key, String value, String[] oldValue) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = putRecursive(node.left, key, value, oldValue);
        } else if (cmp > 0) {
            node.right = putRecursive(node.right, key, value, oldValue);
        } else {
            // Ключ уже есть — сохраняем старое значение и перезаписываем новым
            oldValue[0] = node.value;
            node.value = value;
            return node;
        }

        updateHeight(node);
        return balance(node);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        String[] removedValue = new String[1];
        root = removeRecursive(root, (Integer) key, removedValue);
        return removedValue[0];
    }

    private Node removeRecursive(Node node, Integer key, String[] removedValue) {
        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = removeRecursive(node.left, key, removedValue);
        } else if (cmp > 0) {
            node.right = removeRecursive(node.right, key, removedValue);
        } else {
            // Узел найден. Если передан массив removedValue, фиксируем удаление
            if (removedValue != null) {
                removedValue[0] = node.value;
                size--;
            }

            // Случай 1 и 2: нет детей или только один потомок
            if (node.left == null || node.right == null) {
                return (node.left != null) ? node.left : node.right;
            }

            // Случай 3: два потомка — ищем минимум в правом поддереве
            Node minRight = findMin(node.right);
            node.key = minRight.key;
            node.value = minRight.value;

            // Удаляем перенесённый узел (передаём null, чтобы повторно не уменьшать size)
            node.right = removeRecursive(node.right, minRight.key, null);
        }

        updateHeight(node);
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
        if (size == 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.setLength(sb.length() - 2); // Убираем последнюю запятую с пробелом
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    // Заглушки

    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}