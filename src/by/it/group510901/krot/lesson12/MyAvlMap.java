package by.it.group510901.krot.lesson12;

import java.util.Map;
import java.util.Set;
import java.util.Collection;

public class MyAvlMap implements Map<Integer, String> {

    // Узел АВЛ-дерева
    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height = 1;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;

    // Получение высоты узла
    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    // Обновление высоты узла
    private void updateHeight(Node node) {
        int left = height(node.left);
        int right = height(node.right);

        node.height = 1 + (left > right ? left : right);
    }

    // Коэффициент балансировки
    private int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    // Правый поворот
    private Node rotateRight(Node node) {
        Node newRoot = node.left;

        node.left = newRoot.right;
        newRoot.right = node;

        updateHeight(node);
        updateHeight(newRoot);

        return newRoot;
    }

    // Левый поворот
    private Node rotateLeft(Node node) {
        Node newRoot = node.right;

        node.right = newRoot.left;
        newRoot.left = node;

        updateHeight(node);
        updateHeight(newRoot);

        return newRoot;
    }

    // Балансировка дерева
    private Node balance(Node node) {
        updateHeight(node);

        int factor = balanceFactor(node);

        // Перевес в левую сторону
        if (factor > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }

            return rotateRight(node);
        }

        // Перевес в правую сторону
        if (factor < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }

            return rotateLeft(node);
        }

        return node;
    }

    // Поиск узла по ключу
    private Node findNode(Integer key) {
        Node current = root;

        while (current != null) {
            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                return current;
            }
        }

        return null;
    }

    // Рекурсивное добавление узла
    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            return new Node(key, value);
        }

        if (key < node.key) {
            node.left = insert(node.left, key, value);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value);
        } else {
            node.value = value;
            return node;
        }

        return balance(node);
    }

    // Добавление элемента
    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node existing = findNode(key);
        String oldValue = null;

        if (existing != null) {
            oldValue = existing.value;
        } else {
            size++;
        }

        root = insert(root, key, value);

        return oldValue;
    }

    // Поиск минимального элемента поддерева
    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    // Рекурсивное удаление узла
    private Node delete(Node node, Integer key) {
        if (node == null) {
            return null;
        }

        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {

            // Нет левого потомка
            if (node.left == null) {
                return node.right;
            }

            // Нет правого потомка
            if (node.right == null) {
                return node.left;
            }

            // Узел имеет двух потомков
            Node min = findMin(node.right);

            node.key = min.key;
            node.value = min.value;

            node.right = delete(node.right, min.key);
        }

        return balance(node);
    }

    // Удаление элемента
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Integer intKey = (Integer) key;
        Node existing = findNode(intKey);

        if (existing == null) {
            return null;
        }

        String oldValue = existing.value;

        root = delete(root, intKey);
        size--;

        return oldValue;
    }

    // Получение значения по ключу
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = findNode((Integer) key);

        return node == null ? null : node.value;
    }

    // Проверка наличия ключа
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }

        return findNode((Integer) key) != null;
    }

    // Симметричный обход дерева
    private String inorder(Node node) {
        if (node == null) {
            return "";
        }

        String result = "";

        if (node.left != null) {
            result += inorder(node.left) + ", ";
        }

        result += node.key + "=" + node.value;

        if (node.right != null) {
            result += ", " + inorder(node.right);
        }

        return result;
    }

    // Вывод элементов в порядке возрастания ключей
    @Override
    public String toString() {
        return "{" + inorder(root) + "}";
    }

    // Количество элементов
    @Override
    public int size() {
        return size;
    }

    // Очистка дерева
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // Проверка дерева на пустоту
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Необязательные методы интерфейса Map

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
