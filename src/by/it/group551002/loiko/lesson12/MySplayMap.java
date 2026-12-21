package by.it.group551002.loiko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    public MySplayMap() {
        root = null;
        size = 0;
    }

    // ===== Вспомогательные методы Splay-дерева =====

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            if (x.parent.parent == null) {
                if (x == x.parent.left) rotateRight(x.parent);
                else rotateLeft(x.parent);
            } else if (x == x.parent.left && x.parent == x.parent.parent.left) {
                rotateRight(x.parent.parent);
                rotateRight(x.parent);
            } else if (x == x.parent.right && x.parent == x.parent.parent.right) {
                rotateLeft(x.parent.parent);
                rotateLeft(x.parent);
            } else if (x == x.parent.right && x.parent == x.parent.parent.left) {
                rotateLeft(x.parent);
                rotateRight(x.parent);
            } else {
                rotateRight(x.parent);
                rotateLeft(x.parent);
            }
        }
    }

    private Node findNode(Integer key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                splay(cur);
                return cur;
            }
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        if (last != null) splay(last); // Поднимаем последний посещенный узел
        return null;
    }

    private void inorder(Node node, StringBuilder sb) {
        if (node == null) return;
        inorder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inorder(node.right, sb);
    }

    private Node getMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private Node getMax(Node node) {
        while (node.right != null) node = node.right;
        return node;
    }

    // ===== Основные методы =====

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }

        Node cur = root;
        Node parent = null;
        while (cur != null) {
            parent = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
            cur = (cmp < 0) ? cur.left : cur.right;
        }

        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (key.compareTo(parent.key) < 0) parent.left = newNode;
        else parent.right = newNode;

        splay(newNode);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = findNode((Integer) key);
        if (n == null) return null;

        String old = n.value;
        // Разделяем дерево на левое и правое поддеревья
        Node leftSub = n.left;
        Node rightSub = n.right;
        if (leftSub != null) leftSub.parent = null;
        if (rightSub != null) rightSub.parent = null;

        if (leftSub == null) {
            root = rightSub;
        } else {
            // Находим максимум в левом поддереве, делаем его корнем,
            // и пришиваем правое поддерево
            Node maxLeft = getMax(leftSub);
            root = leftSub;
            splay(maxLeft);
            root.right = rightSub;
            if (rightSub != null) rightSub.parent = root;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (value == null ? node.value == null : value.equals(node.value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public int size() { return size; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public String toString() {
        if (size == 0) return "{}";
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        sb.setLength(sb.length() - 2);
        return sb.append("}").toString();
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        return getMin(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        return getMax(root).key;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        MySplayMap res = new MySplayMap();
        addToMap(root, null, toKey, res, false);
        return res;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap res = new MySplayMap();
        addToMap(root, fromKey, null, res, true);
        return res;
    }

    private void addToMap(Node node, Integer from, Integer to, MySplayMap map, boolean inclusiveFrom) {
        if (node == null) return;
        addToMap(node.left, from, to, map, inclusiveFrom);

        boolean okFrom = (from == null) || (inclusiveFrom ? node.key.compareTo(from) >= 0 : node.key.compareTo(from) > 0);
        boolean okTo = (to == null) || (node.key.compareTo(to) < 0);

        if (okFrom && okTo) {
            map.put(node.key, node.value);
        }
        addToMap(node.right, from, to, map, inclusiveFrom);
    }

    // ===== Навигационные методы (lower, floor, ceiling, higher) =====

    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (key.compareTo(cur.key) > 0) {
                res = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return res;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (key.compareTo(cur.key) >= 0) {
                res = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return res;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (key.compareTo(cur.key) <= 0) {
                res = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return res;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (key.compareTo(cur.key) < 0) {
                res = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return res;
    }

    // ===== Заглушки для остальных методов интерфейса =====

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
    @Override public void putAll(java.util.Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
}