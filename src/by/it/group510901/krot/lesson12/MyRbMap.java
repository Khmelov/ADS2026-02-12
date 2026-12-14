package by.it.group510901.krot.lesson12;

import java.util.Map;
import java.util.SortedMap;
import java.util.Set;
import java.util.Collection;
import java.util.Comparator;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    // Узел красно-чёрного дерева
    private static class Node {
        Integer key;
        String value;

        Node left;
        Node right;
        Node parent;

        boolean color = RED;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    // Получение цвета узла
    private boolean colorOf(Node node) {
        return node == null ? BLACK : node.color;
    }

    // Изменение цвета узла
    private void setColor(Node node, boolean color) {
        if (node != null) {
            node.color = color;
        }
    }

    // Получение родителя
    private Node parentOf(Node node) {
        return node == null ? null : node.parent;
    }

    // Получение левого потомка
    private Node leftOf(Node node) {
        return node == null ? null : node.left;
    }

    // Получение правого потомка
    private Node rightOf(Node node) {
        return node == null ? null : node.right;
    }

    // Левый поворот
    private void rotateLeft(Node node) {
        Node right = node.right;

        node.right = right.left;

        if (right.left != null) {
            right.left.parent = node;
        }

        right.parent = node.parent;

        if (node.parent == null) {
            root = right;
        } else if (node == node.parent.left) {
            node.parent.left = right;
        } else {
            node.parent.right = right;
        }

        right.left = node;
        node.parent = right;
    }

    // Правый поворот
    private void rotateRight(Node node) {
        Node left = node.left;

        node.left = left.right;

        if (left.right != null) {
            left.right.parent = node;
        }

        left.parent = node.parent;

        if (node.parent == null) {
            root = left;
        } else if (node == node.parent.right) {
            node.parent.right = left;
        } else {
            node.parent.left = left;
        }

        left.right = node;
        node.parent = left;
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

    // Добавление элемента
    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        if (root == null) {
            root = new Node(key, value, null);
            root.color = BLACK;
            size++;

            return null;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;

            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                String oldValue = current.value;
                current.value = value;

                return oldValue;
            }
        }

        Node newNode = new Node(key, value, parent);

        if (key < parent.key) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        size++;

        fixAfterInsertion(newNode);

        return null;
    }

    // Балансировка после добавления
    private void fixAfterInsertion(Node node) {
        node.color = RED;

        while (node != root &&
                colorOf(parentOf(node)) == RED) {

            Node parent = parentOf(node);
            Node grandparent = parentOf(parent);

            // Родитель является левым потомком
            if (parent == leftOf(grandparent)) {
                Node uncle = rightOf(grandparent);

                // Дядя красный
                if (colorOf(uncle) == RED) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandparent, RED);

                    node = grandparent;
                } else {

                    // Дядя чёрный, узел находится справа
                    if (node == rightOf(parent)) {
                        node = parent;
                        rotateLeft(node);
                    }

                    setColor(parentOf(node), BLACK);
                    setColor(parentOf(parentOf(node)), RED);

                    rotateRight(parentOf(parentOf(node)));
                }

            } else {

                // Симметричный случай
                Node uncle = leftOf(grandparent);

                if (colorOf(uncle) == RED) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandparent, RED);

                    node = grandparent;
                } else {

                    if (node == leftOf(parent)) {
                        node = parent;
                        rotateRight(node);
                    }

                    setColor(parentOf(node), BLACK);
                    setColor(parentOf(parentOf(node)), RED);

                    rotateLeft(parentOf(parentOf(node)));
                }
            }
        }

        root.color = BLACK;
    }

    // Поиск минимального узла
    private Node findMin(Node node) {
        if (node == null) {
            return null;
        }

        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    // Поиск максимального узла
    private Node findMax(Node node) {
        if (node == null) {
            return null;
        }

        while (node.right != null) {
            node = node.right;
        }

        return node;
    }

    // Удаление элемента
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = findNode((Integer) key);

        if (node == null) {
            return null;
        }

        String oldValue = node.value;

        deleteNode(node);
        size--;

        return oldValue;
    }

    // Удаление узла дерева
    private void deleteNode(Node node) {

        // Если у узла два потомка
        if (node.left != null && node.right != null) {
            Node successor = findMin(node.right);

            node.key = successor.key;
            node.value = successor.value;

            node = successor;
        }

        // Выбираем единственного потомка
        Node replacement = node.left != null
                ? node.left
                : node.right;

        if (replacement != null) {

            replacement.parent = node.parent;

            if (node.parent == null) {
                root = replacement;
            } else if (node == node.parent.left) {
                node.parent.left = replacement;
            } else {
                node.parent.right = replacement;
            }

            node.left = null;
            node.right = null;
            node.parent = null;

            if (node.color == BLACK) {
                fixAfterDeletion(replacement);
            }

        } else if (node.parent == null) {

            // Удаляется единственный узел дерева
            root = null;

        } else {

            // Удаляется лист
            if (node.color == BLACK) {
                fixAfterDeletion(node);
            }

            if (node.parent != null) {
                if (node == node.parent.left) {
                    node.parent.left = null;
                } else if (node == node.parent.right) {
                    node.parent.right = null;
                }

                node.parent = null;
            }
        }
    }

    // Балансировка после удаления
    private void fixAfterDeletion(Node node) {

        while (node != root && colorOf(node) == BLACK) {

            // Узел находится слева от родителя
            if (node == leftOf(parentOf(node))) {

                Node sibling = rightOf(parentOf(node));

                // Брат красный
                if (colorOf(sibling) == RED) {
                    setColor(sibling, BLACK);
                    setColor(parentOf(node), RED);

                    rotateLeft(parentOf(node));

                    sibling = rightOf(parentOf(node));
                }

                // Оба потомка брата чёрные
                if (colorOf(leftOf(sibling)) == BLACK &&
                        colorOf(rightOf(sibling)) == BLACK) {

                    setColor(sibling, RED);

                    node = parentOf(node);

                } else {

                    // Правый потомок брата чёрный
                    if (colorOf(rightOf(sibling)) == BLACK) {
                        setColor(leftOf(sibling), BLACK);
                        setColor(sibling, RED);

                        rotateRight(sibling);

                        sibling = rightOf(parentOf(node));
                    }

                    setColor(sibling, colorOf(parentOf(node)));
                    setColor(parentOf(node), BLACK);
                    setColor(rightOf(sibling), BLACK);

                    rotateLeft(parentOf(node));

                    node = root;
                }

            } else {

                // Симметричный случай
                Node sibling = leftOf(parentOf(node));

                if (colorOf(sibling) == RED) {
                    setColor(sibling, BLACK);
                    setColor(parentOf(node), RED);

                    rotateRight(parentOf(node));

                    sibling = leftOf(parentOf(node));
                }

                if (colorOf(rightOf(sibling)) == BLACK &&
                        colorOf(leftOf(sibling)) == BLACK) {

                    setColor(sibling, RED);

                    node = parentOf(node);

                } else {

                    if (colorOf(leftOf(sibling)) == BLACK) {
                        setColor(rightOf(sibling), BLACK);
                        setColor(sibling, RED);

                        rotateLeft(sibling);

                        sibling = leftOf(parentOf(node));
                    }

                    setColor(sibling, colorOf(parentOf(node)));
                    setColor(parentOf(node), BLACK);
                    setColor(leftOf(sibling), BLACK);

                    rotateRight(parentOf(node));

                    node = root;
                }
            }
        }

        setColor(node, BLACK);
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

    // Рекурсивный поиск значения
    private boolean searchValue(Node node, Object value) {
        if (node == null) {
            return false;
        }

        if (value == null
                ? node.value == null
                : value.equals(node.value)) {

            return true;
        }

        return searchValue(node.left, value)
                || searchValue(node.right, value);
    }

    // Проверка наличия значения
    @Override
    public boolean containsValue(Object value) {
        return searchValue(root, value);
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

    // Вывод элементов по возрастанию ключей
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

    // Заполнение headMap
    private void fillHeadMap(Node node,
                             Integer toKey,
                             MyRbMap result) {

        if (node == null) {
            return;
        }

        fillHeadMap(node.left, toKey, result);

        if (node.key < toKey) {
            result.put(node.key, node.value);

            fillHeadMap(node.right, toKey, result);
        }
    }

    // Все элементы с ключами меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException();
        }

        MyRbMap result = new MyRbMap();

        fillHeadMap(root, toKey, result);

        return result;
    }

    // Заполнение tailMap
    private void fillTailMap(Node node,
                             Integer fromKey,
                             MyRbMap result) {

        if (node == null) {
            return;
        }

        if (node.key >= fromKey) {

            fillTailMap(node.left, fromKey, result);

            result.put(node.key, node.value);
        }

        fillTailMap(node.right, fromKey, result);
    }

    // Все элементы с ключами не меньше fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }

        MyRbMap result = new MyRbMap();

        fillTailMap(root, fromKey, result);

        return result;
    }

    // Наименьший ключ
    @Override
    public Integer firstKey() {
        Node min = findMin(root);

        if (min == null) {
            throw new java.util.NoSuchElementException();
        }

        return min.key;
    }

    // Наибольший ключ
    @Override
    public Integer lastKey() {
        Node max = findMax(root);

        if (max == null) {
            throw new java.util.NoSuchElementException();
        }

        return max.key;
    }

    // Остальные методы интерфейса SortedMap

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(
            Integer fromKey, Integer toKey) {

        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(
            Map<? extends Integer, ? extends String> m) {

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
