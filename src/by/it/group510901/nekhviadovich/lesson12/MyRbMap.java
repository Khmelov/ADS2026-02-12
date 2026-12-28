package by.it.group510901.nekhviadovich.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean color;

        Node(int key, String value, boolean color, Node parent) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    // --- Вспомогательные методы для красно-черного дерева ---

    private boolean isRed(Node node) {
        return node != null && node.color == RED;
    }

    private void setColor(Node node, boolean color) {
        if (node != null) {
            node.color = color;
        }
    }

    private Node parentOf(Node node) {
        return node == null ? null : node.parent;
    }

    private Node leftOf(Node node) {
        return node == null ? null : node.left;
    }

    private Node rightOf(Node node) {
        return node == null ? null : node.right;
    }

    private void rotateLeft(Node x) {
        if (x == null) return;
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        if (y == null) return;
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    // Балансировка после вставки
    private void fixAfterInsertion(Node z) {
        while (z != null && z != root && isRed(z.parent)) {
            Node parent = parentOf(z);
            Node grandParent = parentOf(parent);

            if (parent == leftOf(grandParent)) {
                Node uncle = rightOf(grandParent);
                // Случай 1: Дядя красный -> перекрашиваем
                if (isRed(uncle)) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandParent, RED);
                    z = grandParent;
                } else {
                    // Случай 2: Дядя черный, узел справа -> левый поворот
                    if (z == rightOf(parent)) {
                        z = parent;
                        rotateLeft(z);
                        parent = parentOf(z);
                        grandParent = parentOf(parent);
                    }
                    // Случай 3: Дядя черный, узел слева -> правый поворот
                    setColor(parent, BLACK);
                    setColor(grandParent, RED);
                    rotateRight(grandParent);
                }
            } else {
                Node uncle = leftOf(grandParent);
                // Случай 1 (зеркальный): Дядя красный
                if (isRed(uncle)) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandParent, RED);
                    z = grandParent;
                } else {
                    // Случай 2 (зеркальный)
                    if (z == leftOf(parent)) {
                        z = parent;
                        rotateRight(z);
                        parent = parentOf(z);
                        grandParent = parentOf(parent);
                    }
                    // Случай 3 (зеркальный)
                    setColor(parent, BLACK);
                    setColor(grandParent, RED);
                    rotateLeft(grandParent);
                }
            }
        }
        root.color = BLACK;
    }

    // Балансировка после удаления
    private void fixAfterDeletion(Node x, Node xParent) {
        while (x != root && !isRed(x)) {
            if (x == leftOf(xParent)) {
                Node sibling = rightOf(xParent);
                if (isRed(sibling)) {
                    setColor(sibling, BLACK);
                    setColor(xParent, RED);
                    rotateLeft(xParent);
                    sibling = rightOf(xParent);
                }
                if (!isRed(leftOf(sibling)) && !isRed(rightOf(sibling))) {
                    setColor(sibling, RED);
                    x = xParent;
                    xParent = parentOf(x);
                } else {
                    if (!isRed(rightOf(sibling))) {
                        setColor(leftOf(sibling), BLACK);
                        setColor(sibling, RED);
                        rotateRight(sibling);
                        sibling = rightOf(xParent);
                    }
                    setColor(sibling, xParent.color);
                    setColor(xParent, BLACK);
                    setColor(rightOf(sibling), BLACK);
                    rotateLeft(xParent);
                    x = root;
                }
            } else {
                Node sibling = leftOf(xParent);
                if (isRed(sibling)) {
                    setColor(sibling, BLACK);
                    setColor(xParent, RED);
                    rotateRight(xParent);
                    sibling = leftOf(xParent);
                }
                if (!isRed(rightOf(sibling)) && !isRed(leftOf(sibling))) {
                    setColor(sibling, RED);
                    x = xParent;
                    xParent = parentOf(x);
                } else {
                    if (!isRed(leftOf(sibling))) {
                        setColor(rightOf(sibling), BLACK);
                        setColor(sibling, RED);
                        rotateLeft(sibling);
                        sibling = leftOf(xParent);
                    }
                    setColor(sibling, xParent.color);
                    setColor(xParent, BLACK);
                    setColor(leftOf(sibling), BLACK);
                    rotateRight(xParent);
                    x = root;
                }
            }
        }
        setColor(x, BLACK);
    }

    private Node findNode(int key) {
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

    private Node findMin(Node node) {
        if (node == null) return null;
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node findMax(Node node) {
        if (node == null) return null;
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    // --- Обязательные методы ---

    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        String content = inOrderToString(root);
        return "{" + content.substring(0, content.length() - 2) + "}";
    }

    private String inOrderToString(Node node) {
        if (node == null) {
            return "";
        }
        String res = "";
        res += inOrderToString(node.left);
        res += node.key + "=" + node.value + ", ";
        res += inOrderToString(node.right);
        return res;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }
        if (root == null) {
            root = new Node(key, value, BLACK, null);
            size = 1;
            return null;
        }

        Node current = root;
        Node parent = null;
        int k = key;

        while (current != null) {
            parent = current;
            if (k < current.key) {
                current = current.left;
            } else if (k > current.key) {
                current = current.right;
            } else {
                String oldValue = current.value;
                current.value = value;
                return oldValue;
            }
        }

        Node newNode = new Node(k, value, RED, parent);
        if (k < parent.key) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        size++;
        fixAfterInsertion(newNode);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node target = findNode((Integer) key);
        if (target == null) {
            return null;
        }

        String oldValue = target.value;
        deleteNode(target);
        return oldValue;
    }

    private void deleteNode(Node p) {
        size--;

        // Если у узла 2 потомка, заменяем его преемником (минимум справа)
        if (p.left != null && p.right != null) {
            Node successor = findMin(p.right);
            p.key = successor.key;
            p.value = successor.value;
            p = successor;
        }

        Node replacement = (p.left != null ? p.left : p.right);

        if (replacement != null) {
            replacement.parent = p.parent;
            if (p.parent == null) {
                root = replacement;
            } else if (p == p.parent.left) {
                p.parent.left = replacement;
            } else {
                p.parent.right = replacement;
            }

            p.left = p.right = p.parent = null;

            if (p.color == BLACK) {
                fixAfterDeletion(replacement, replacement.parent);
            }
        } else if (p.parent == null) {
            root = null;
        } else {
            if (p.color == BLACK) {
                fixAfterDeletion(null, p.parent);
            }
            if (p.parent != null) {
                if (p == p.parent.left) {
                    p.parent.left = null;
                } else if (p == p.parent.right) {
                    p.parent.right = null;
                }
                p.parent = null;
            }
        }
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
    public boolean containsValue(Object value) {
        return containsValueRecursive(root, value);
    }
    private boolean containsValueRecursive(Node node, Object value) {
        if (node == null) {
            return false;
        }
        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }
        return containsValueRecursive(node.left, value) || containsValueRecursive(node.right, value);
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
    public Integer firstKey() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return findMin(root).key;
    }
    @Override
    public Integer lastKey() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return findMax(root).key;
    }
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException();
        }
        MyRbMap result = new MyRbMap();
        fillHeadMap(root, toKey, result);
        return result;
    }
    private void fillHeadMap(Node node, int toKey, MyRbMap result) {
        if (node == null) return;
        if (node.key < toKey) {
            fillHeadMap(node.left, toKey, result);
            result.put(node.key, node.value);
            fillHeadMap(node.right, toKey, result);
        } else {
// Если текущий ключ >= toKey, все подходящие элементы могут быть только слева
            fillHeadMap(node.left, toKey, result);
        }
    }
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }
        MyRbMap result = new MyRbMap();
        fillTailMap(root, fromKey, result);
        return result;
    }
    private void fillTailMap(Node node, int fromKey, MyRbMap result) {
        if (node == null) return;
        if (node.key >= fromKey) {
            fillTailMap(node.left, fromKey, result);
            result.put(node.key, node.value);
            fillTailMap(node.right, fromKey, result);
        } else {
// Если текущий ключ < fromKey, подходящие элементы могут быть только справа
            fillTailMap(node.right, fromKey, result);
        }
    }








    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }
    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return null;
    }
    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
    }
    @Override
    public Set keySet() {
        return Set.of();
    }
    @Override
    public Collection values() {
        return List.of();
    }
    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }
}