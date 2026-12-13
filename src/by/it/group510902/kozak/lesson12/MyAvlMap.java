package by.it.group510902.kozak.lesson12;

import java.util.Map;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

public class MyAvlMap implements Map<Integer, String> {

    private Node root;
    private int size;


    private static class Node {
        Integer key;
        String value;

        Node left;
        Node right;

        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 0;
        }
    }


    private int height(Node node) {
        return node == null ? -1 : node.height;
    }


    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    // Вычисляет баланс-фактор
    private int getBalance(Node node) {
        return height(node.right) - height(node.left);
    }


    private Node rotateRight(Node node) {
        Node leftChild = node.left;

        node.left = leftChild.right;
        leftChild.right = node;

        updateHeight(node);
        updateHeight(leftChild);

        return leftChild;
    }


    private Node rotateLeft(Node node) {
        Node rightChild = node.right;

        node.right = rightChild.left;
        rightChild.left = node;

        updateHeight(node);
        updateHeight(rightChild);

        return rightChild;
    }


    private Node balance(Node node) {
        if (node == null) {
            return null;
        }

        updateHeight(node);

        int bf = getBalance(node);

        // Перекос вправо
        if (bf == 2) {
            if (getBalance(node.right) < 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        // Перекос влево
        if (bf == -2) {
            if (getBalance(node.left) > 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        return node;
    }

    // Добавление элемента
    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node existing = findNode(root, key);
        String oldValue = existing == null ? null : existing.value;

        root = put(root, key, value);

        if (existing == null) {
            size++;
        }

        return oldValue;
    }

    // Рекурсивная вставка
    private Node put(Node node, Integer key, String value) {
        if (node == null) {
            return new Node(key, value);
        }

        int comparison = key.compareTo(node.key);

        if (comparison < 0) {
            node.left = put(node.left, key, value);
        } else if (comparison > 0) {
            node.right = put(node.right, key, value);
        } else {
            node.value = value;
            return node;
        }

        return balance(node);
    }


    private Node findNode(Node node, Integer key) {
        while (node != null) {
            int comparison = key.compareTo(node.key);

            if (comparison == 0) {
                return node;
            } else if (comparison < 0) {
                node = node.left;
            } else {
                node = node.right;
            }
        }

        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Integer intKey = (Integer) key;

        Node existing = findNode(root, intKey);

        if (existing == null) {
            return null;
        }

        String oldValue = existing.value;

        root = remove(root, intKey);
        size--;

        return oldValue;
    }


    private Node remove(Node node, Integer key) {
        if (node == null) {
            return null;
        }

        int comparison = key.compareTo(node.key);

        if (comparison < 0) {
            node.left = remove(node.left, key);
        } else if (comparison > 0) {
            node.right = remove(node.right, key);
        } else {
            // Нет левого потомка
            if (node.left == null) {
                return node.right;
            }

            // Нет правого потомка
            if (node.right == null) {
                return node.left;
            }

            // Есть оба потомка
            Node min = findMin(node.right);

            node.key = min.key;
            node.value = min.value;

            node.right = removeMin(node.right);
        }

        return balance(node);
    }


    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }

        return node;
    }


    private Node removeMin(Node node) {
        if (node.left == null) {
            return node.right;
        }

        node.left = removeMin(node.left);

        return balance(node);
    }

    // Получение значения по ключу
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = findNode(root, (Integer) key);

        return node == null ? null : node.value;
    }

    // Проверка наличия ключа
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }

        return findNode(root, (Integer) key) != null;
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
        StringBuilder result = new StringBuilder("{");

        inorder(root, result);

        result.append("}");

        return result.toString();
    }

    private void inorder(Node node, StringBuilder result) {
        if (node == null) {
            return;
        }

        inorder(node.left, result);

        if (result.length() > 1) {
            result.append(", ");
        }

        result.append(node.key).append("=").append(node.value);

        inorder(node.right, result);
    }

    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
    }

    @Override
    public Set<Integer> keySet() {
        return null;
    }

    @Override
    public Collection<String> values() {
        return null;
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return null;
    }
}
