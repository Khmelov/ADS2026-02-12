package by.it.group510901.sidorov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        boolean red = true;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    // Вспомогательные методы дерева

    private boolean isRed(Node n) {
        return n != null && n.red;
    }

    private Node find(int key) {
        Node n = root;
        while (n != null) {
            if (key < n.key) {
                n = n.left;
            } else if (key > n.key) {
                n = n.right;
            } else {
                return n;
            }
        }
        return null;
    }

    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.red = h.red;
        h.red = true;
        return x;
    }

    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.red = h.red;
        h.red = true;
        return x;
    }

    private void flipColors(Node h) {
        h.red = !h.red;
        h.left.red = !h.left.red;
        h.right.red = !h.right.red;
    }

    private Node balance(Node h) {
        if (isRed(h.right) && !isRed(h.left)) { // Исправляем правый наклон дерева
            h = rotateLeft(h);
        }
        if (isRed(h.left) && isRed(h.left.left)) { // Исправляем двойной красный слева
            h = rotateRight(h);
        }
        if (isRed(h.left) && isRed(h.right)) { // Расщепление переполненного узла (оба ребенка красные)
            flipColors(h);
        }
        return h;
    }

    private Node insert(Node h, int key, String value) {
        if (h == null) {
            return new Node(key, value);
        }
        if (key < h.key) {
            h.left = insert(h.left, key, value);
        } else {
            h.right = insert(h.right, key, value);
        }
        return balance(h);
    }

    private Node moveRedLeft(Node h) {
        flipColors(h);
        if (isRed(h.right.left)) {
            h.right = rotateRight(h.right);
            h = rotateLeft(h);
            flipColors(h);
        }
        return h;
    }

    private Node moveRedRight(Node h) {
        flipColors(h);
        if (isRed(h.left.left)) {
            h = rotateRight(h);
            flipColors(h);
        }
        return h;
    }

    private Node deleteMin(Node h) {
        if (h.left == null) {
            return null;
        }
        if (!isRed(h.left) && !isRed(h.left.left)) {
            h = moveRedLeft(h);
        }
        h.left = deleteMin(h.left);
        return balance(h);
    }

    private Node delete(Node h, int key) {
        if (key < h.key) {
            if (!isRed(h.left) && !isRed(h.left.left)) {
                h = moveRedLeft(h); // Подтягиваем красный цвет слева, чтобы не сломать чёрную высоту дерева при удалении
            }
            h.left = delete(h.left, key);
        } else {
            if (isRed(h.left)) {
                h = rotateRight(h);
            }
            if (key == h.key && h.right == null) {
                return null;
            }
            if (!isRed(h.right) && !isRed(h.right.left)) {
                h = moveRedRight(h); // Подтягиваем красный цвет справа, чтобы не сломать чёрную высоту дерева при удалении
            }
            if (key == h.key) {
                Node min = h.right;
                while (min.left != null) {
                    min = min.left;
                }
                h.key = min.key;
                h.value = min.value;
                h.right = deleteMin(h.right);
            } else {
                h.right = delete(h.right, key);
            }
        }
        return balance(h);
    }

    private void collect(Node n, StringBuilder sb) {
        if (n == null) {
            return;
        }
        collect(n.left, sb);
        sb.append(", ").append(n.key).append("=").append(n.value);
        collect(n.right, sb);
    }

    private boolean hasValue(Node n, Object value) {
        if (n == null) {
            return false;
        }
        if (value == null ? n.value == null : value.equals(n.value)) {
            return true;
        }
        return hasValue(n.left, value) || hasValue(n.right, value);
    }

    private void fill(Node n, MyRbMap result, int bound, boolean head) {
        if (n == null) {
            return;
        }
        if (head ? n.key < bound : n.key >= bound) {
            result.put(n.key, n.value);
        }
        fill(n.left, result, bound, head);
        fill(n.right, result, bound, head);
    }

    // Обязательные методы

    @Override
    public String toString() {
        if (size == 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        collect(root, sb);
        return "{" + sb.substring(2) + "}";
    }

    @Override
    public String put(Integer key, String value) {
        Node n = find(key);
        if (n != null) {
            String old = n.value;
            n.value = value;
            return old;
        }
        root = insert(root, key, value);
        root.red = false;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) {
            return null;
        }
        String old = n.value;
        if (!isRed(root.left) && !isRed(root.right)) {
            root.red = true;
        }
        root = delete(root, (Integer) key);
        size--;
        if (root != null) {
            root.red = false;
        }
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return hasValue(root, value);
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
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        fill(root, result, toKey, true);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        fill(root, result, fromKey, false);
        return result;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new RuntimeException("Map is empty");
        }
        Node n = root;
        while (n.left != null) {
            n = n.left;
        }
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new RuntimeException("Map is empty");
        }
        Node n = root;
        while (n.right != null) {
            n = n.right;
        }
        return n.key;
    }

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { return null; }
}