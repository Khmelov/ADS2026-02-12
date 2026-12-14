package by.it.group510902.kozak.lesson12;


import java.util.Map;
import java.util.SortedMap;
import java.util.Comparator;
import java.util.Set;
import java.util.Collection;
import java.util.NoSuchElementException;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private Node root;
    private int size;


    private static class Node {
        Integer key;
        String value;

        Node left;
        Node right;
        Node parent;

        boolean color;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
            this.color = RED;
        }
    }


    private boolean colorOf(Node node) {
        return node == null ? BLACK : node.color;
    }


    private void setColor(Node node, boolean color) {
        if (node != null) {
            node.color = color;
        }
    }


    private void rotateLeft(Node node) {
        if (node == null || node.right == null) {
            return;
        }

        Node rightChild = node.right;

        node.right = rightChild.left;

        if (rightChild.left != null) {
            rightChild.left.parent = node;
        }

        rightChild.parent = node.parent;

        if (node.parent == null) {
            root = rightChild;
        } else if (node == node.parent.left) {
            node.parent.left = rightChild;
        } else {
            node.parent.right = rightChild;
        }

        rightChild.left = node;
        node.parent = rightChild;
    }


    private void rotateRight(Node node) {
        if (node == null || node.left == null) {
            return;
        }

        Node leftChild = node.left;

        node.left = leftChild.right;

        if (leftChild.right != null) {
            leftChild.right.parent = node;
        }

        leftChild.parent = node.parent;

        if (node.parent == null) {
            root = leftChild;
        } else if (node == node.parent.right) {
            node.parent.right = leftChild;
        } else {
            node.parent.left = leftChild;
        }

        leftChild.right = node;
        node.parent = leftChild;
    }


    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node parent = null;
        Node current = root;

        while (current != null) {
            parent = current;

            int comparison = key.compareTo(current.key);

            if (comparison < 0) {
                current = current.left;
            } else if (comparison > 0) {
                current = current.right;
            } else {
                String oldValue = current.value;
                current.value = value;
                return oldValue;
            }
        }

        Node newNode = new Node(key, value, parent);

        if (parent == null) {
            root = newNode;
        } else if (key.compareTo(parent.key) < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        size++;

        fixAfterInsertion(newNode);

        return null;
    }


    private void fixAfterInsertion(Node node) {
        node.color = RED;

        while (node != root && colorOf(node.parent) == RED) {

            Node parent = node.parent;
            Node grandparent = parent.parent;

            if (parent == grandparent.left) {

                Node uncle = grandparent.right;

                // дядя красный
                if (colorOf(uncle) == RED) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandparent, RED);

                    node = grandparent;

                } else {

                    // внутренний узел
                    if (node == parent.right) {
                        node = parent;
                        rotateLeft(node);
                    }

                    // внешний узел
                    setColor(node.parent, BLACK);
                    setColor(node.parent.parent, RED);

                    rotateRight(node.parent.parent);
                }

            } else {

                Node uncle = grandparent.left;


                if (colorOf(uncle) == RED) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandparent, RED);

                    node = grandparent;

                } else {


                    if (node == parent.left) {
                        node = parent;
                        rotateRight(node);
                    }


                    setColor(node.parent, BLACK);
                    setColor(node.parent.parent, RED);

                    rotateLeft(node.parent.parent);
                }
            }
        }

        root.color = BLACK;
    }


    private Node findNode(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Integer intKey = (Integer) key;
        Node current = root;

        while (current != null) {
            int comparison = intKey.compareTo(current.key);

            if (comparison == 0) {
                return current;
            } else if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return null;
    }


    @Override
    public String get(Object key) {
        Node node = findNode(key);

        return node == null ? null : node.value;
    }


    @Override
    public boolean containsKey(Object key) {
        return findNode(key) != null;
    }


    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == null) {
            return false;
        }

        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }

        return containsValue(node.left, value)
                || containsValue(node.right, value);
    }


    @Override
    public String remove(Object key) {
        Node node = findNode(key);

        if (node == null) {
            return null;
        }

        String oldValue = node.value;

        deleteNode(node);

        return oldValue;
    }


    private void deleteNode(Node node) {
        Node replacement = node;
        boolean originalColor = replacement.color;

        Node child;
        Node childParent;

        if (node.left == null) {

            child = node.right;
            childParent = node.parent;

            transplant(node, node.right);

            if (child != null) {
                childParent = child.parent;
            }

        } else if (node.right == null) {

            child = node.left;
            childParent = node.parent;

            transplant(node, node.left);

            if (child != null) {
                childParent = child.parent;
            }

        } else {

            replacement = minimum(node.right);
            originalColor = replacement.color;
            child = replacement.right;

            if (replacement.parent == node) {
                childParent = replacement;

                if (child != null) {
                    child.parent = replacement;
                }

            } else {
                childParent = replacement.parent;

                transplant(replacement, replacement.right);

                replacement.right = node.right;
                replacement.right.parent = replacement;
            }

            transplant(node, replacement);

            replacement.left = node.left;
            replacement.left.parent = replacement;

            replacement.color = node.color;
        }

        size--;

        if (originalColor == BLACK) {
            fixAfterDeletion(child, childParent);
        }
    }


    private void transplant(Node oldNode, Node newNode) {
        if (oldNode.parent == null) {
            root = newNode;
        } else if (oldNode == oldNode.parent.left) {
            oldNode.parent.left = newNode;
        } else {
            oldNode.parent.right = newNode;
        }

        if (newNode != null) {
            newNode.parent = oldNode.parent;
        }
    }


    private void fixAfterDeletion(Node node, Node parent) {

        while (node != root && colorOf(node) == BLACK) {

            if (parent == null) {
                break;
            }

            if (node == parent.left) {

                Node sibling = parent.right;

                // брат красный
                if (colorOf(sibling) == RED) {
                    setColor(sibling, BLACK);
                    setColor(parent, RED);

                    rotateLeft(parent);

                    sibling = parent.right;
                }

                // брат и его дети чёрные
                if (colorOf(sibling == null ? null : sibling.left) == BLACK
                        && colorOf(sibling == null ? null : sibling.right) == BLACK) {

                    setColor(sibling, RED);

                    node = parent;
                    parent = node.parent;

                } else {

                    // дальний ребёнок брата чёрный
                    if (colorOf(sibling == null ? null : sibling.right) == BLACK) {
                        setColor(sibling == null ? null : sibling.left, BLACK);
                        setColor(sibling, RED);

                        rotateRight(sibling);

                        sibling = parent.right;
                    }

                    // дальний ребёнок брата красный
                    setColor(sibling, colorOf(parent));
                    setColor(parent, BLACK);
                    setColor(sibling == null ? null : sibling.right, BLACK);

                    rotateLeft(parent);

                    node = root;
                    parent = null;
                }

            } else {



                Node sibling = parent.left;

                // Случай 1: брат красный.
                if (colorOf(sibling) == RED) {
                    setColor(sibling, BLACK);
                    setColor(parent, RED);

                    rotateRight(parent);

                    sibling = parent.left;
                }


                if (colorOf(sibling == null ? null : sibling.right) == BLACK
                        && colorOf(sibling == null ? null : sibling.left) == BLACK) {

                    setColor(sibling, RED);

                    node = parent;
                    parent = node.parent;

                } else {


                    if (colorOf(sibling == null ? null : sibling.left) == BLACK) {
                        setColor(sibling == null ? null : sibling.right, BLACK);
                        setColor(sibling, RED);

                        rotateLeft(sibling);

                        sibling = parent.left;
                    }


                    setColor(sibling, colorOf(parent));
                    setColor(parent, BLACK);
                    setColor(sibling == null ? null : sibling.left, BLACK);

                    rotateRight(parent);

                    node = root;
                    parent = null;
                }
            }
        }

        setColor(node, BLACK);
    }

    // Поиск минимального узла.
    private Node minimum(Node node) {
        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    // Поиск максимального узла.
    private Node maximum(Node node) {
        while (node.right != null) {
            node = node.right;
        }

        return node;
    }

    // Первый (минимальный) ключ.
    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }

        return minimum(root).key;
    }

    // Последний (максимальный) ключ.
    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }

        return maximum(root).key;
    }

    // Количество элементов.
    @Override
    public int size() {
        return size;
    }

    // Проверка на пустоту.
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Очистка дерева.
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // Формирование строки.
    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{");

        inorder(root, result);

        result.append("}");

        return result.toString();
    }

    // Симметричный обход дерева.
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

    // Возвращает карту с ключами меньше toKey.
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException();
        }

        MyRbMap result = new MyRbMap();

        copyRange(root, result, null, toKey);

        return result;
    }

    // Возвращает карту с ключами больше или равными fromKey.
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }

        MyRbMap result = new MyRbMap();

        copyRange(root, result, fromKey, null);

        return result;
    }

    // Копирование элементов заданного диапазона.
    private void copyRange(Node node, MyRbMap result,
                           Integer fromKey, Integer toKey) {
        if (node == null) {
            return;
        }

        if (fromKey == null || node.key.compareTo(fromKey) >= 0) {
            copyRange(node.left, result, fromKey, toKey);
        }

        boolean greaterOrEqual = fromKey == null
                || node.key.compareTo(fromKey) >= 0;

        boolean lessThan = toKey == null
                || node.key.compareTo(toKey) < 0;

        if (greaterOrEqual && lessThan) {
            result.put(node.key, node.value);
        }

        if (toKey == null || node.key.compareTo(toKey) < 0) {
            copyRange(node.right, result, fromKey, toKey);
        }
    }

    // Остальные методы интерфейса SortedMap и Map.

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return null;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) {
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

