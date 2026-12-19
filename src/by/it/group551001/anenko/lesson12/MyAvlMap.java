package by.it.group551001.anenko.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    // Узел АВЛ-дерева
    private static class Node {
        Integer key;
        String value;
        int height;
        Node left;
        Node right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size = 0;

    // Вспомогательная обертка для возврата старого значения при put / remove
    private static class OldValueWrapper {
        String value = null;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Операции балансировки АВЛ-дерева             ///////
    /////////////////////////////////////////////////////////////////////////

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int getBalance(Node n) {
        return n == null ? 0 : height(n.right) - height(n.left);
    }

    private void updateHeight(Node n) {
        int hl = height(n.left);
        int hr = height(n.right);
        n.height = (hl > hr ? hl : hr) + 1;
    }

    // Правый малый поворот
    private Node rotateRight(Node p) {
        Node q = p.left;
        p.left = q.right;
        q.right = p;
        updateHeight(p);
        updateHeight(q);
        return q;
    }

    // Левый малый поворот
    private Node rotateLeft(Node q) {
        Node p = q.right;
        q.right = p.left;
        p.left = q;
        updateHeight(q);
        updateHeight(p);
        return p;
    }

    // Балансировка узла
    private Node balance(Node p) {
        updateHeight(p);
        int balanceFactor = getBalance(p);

        if (balanceFactor == 2) {
            // Правый-левый поворот
            if (getBalance(p.right) < 0) {
                p.right = rotateRight(p.right);
            }
            return rotateLeft(p);
        }
        if (balanceFactor == -2) {
            // Левый-правый поворот
            if (getBalance(p.left) > 0) {
                p.left = rotateLeft(p.left);
            }
            return rotateRight(p);
        }
        return p;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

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
        return get(key) != null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Integer k = (Integer) key;
        Node curr = root;
        while (curr != null) {
            int cmp = k.compareTo(curr.key);
            if (cmp < 0) {
                curr = curr.left;
            } else if (cmp > 0) {
                curr = curr.right;
            } else {
                return curr.value;
            }
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        OldValueWrapper wrapper = new OldValueWrapper();
        root = put(root, key, value, wrapper);
        return wrapper.value;
    }

    private Node put(Node node, Integer key, String value, OldValueWrapper wrapper) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = put(node.left, key, value, wrapper);
        } else if (cmp > 0) {
            node.right = put(node.right, key, value, wrapper);
        } else {
            wrapper.value = node.value;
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
        OldValueWrapper wrapper = new OldValueWrapper();
        root = remove(root, (Integer) key, wrapper);
        return wrapper.value;
    }

    private Node remove(Node node, Integer key, OldValueWrapper wrapper) {
        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = remove(node.left, key, wrapper);
        } else if (cmp > 0) {
            node.right = remove(node.right, key, wrapper);
        } else {
            // Узел найден
            wrapper.value = node.value;
            size--;

            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // У узла два потомка: ищем минимум в правом поддереве
                Node minNode = findMin(node.right);
                node.key = minNode.key;
                node.value = minNode.value;
                node.right = removeMin(node.right);
            }
        }

        if (node == null) {
            return null;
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

    @Override
    public String toString() {
        if (root == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    // Симметричный обход (In-Order traversal) выводит ключи в порядке возрастания
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);

        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(node.key).append("=").append(node.value);

        inOrder(node.right, sb);
    }

    /////////////////////////////////////////////////////////////////////////
    //////        Остальные методы Map для успешной компиляции        ///////
    /////////////////////////////////////////////////////////////////////////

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