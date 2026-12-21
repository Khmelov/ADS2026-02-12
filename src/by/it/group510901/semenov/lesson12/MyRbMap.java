package by.it.group510901.semenov.lesson12;

import java.util.SortedMap;
import java.util.Collection;
import java.util.Set;
import java.util.Comparator;
import java.util.AbstractSet;
import java.util.AbstractCollection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Map;
import java.util.Objects;

public class MyRbMap implements SortedMap<Integer, String> {

    // ==================== Красно-чёрное дерево ====================
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static final class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value, boolean color, Node parent) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    public MyRbMap() {
        root = null;
        size = 0;
    }

    // ==================== Вспомогательные операции (дерево) ====================
    private boolean isRed(Node n) {
        return n != null && n.color == RED;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
        return y;
    }

    private Node rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
        return y;
    }

    private void fixInsert(Node z) {
        while (z.parent != null && isRed(z.parent)) {
            Node parent = z.parent;
            Node grand = parent.parent;
            if (parent == grand.left) {
                Node uncle = grand.right;
                if (isRed(uncle)) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    z = grand;
                } else {
                    if (z == parent.right) {
                        z = parent;
                        rotateLeft(z);
                        parent = z.parent;
                    }
                    parent.color = BLACK;
                    grand.color = RED;
                    rotateRight(grand);
                }
            } else {
                Node uncle = grand.left;
                if (isRed(uncle)) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    z = grand;
                } else {
                    if (z == parent.left) {
                        z = parent;
                        rotateRight(z);
                        parent = z.parent;
                    }
                    parent.color = BLACK;
                    grand.color = RED;
                    rotateLeft(grand);
                }
            }
        }
        root.color = BLACK;
    }

    private void fixDelete(Node x, Node parent) {
        while (x != root && (x == null || x.color == BLACK)) {
            if (x == parent.left) {
                Node brother = parent.right;
                if (isRed(brother)) {
                    brother.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    brother = parent.right;
                }
                if ((brother == null) ||
                        (!isRed(brother.left) && !isRed(brother.right))) {
                    if (brother != null) brother.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(brother.right)) {
                        if (brother.left != null) brother.left.color = BLACK;
                        brother.color = RED;
                        rotateRight(brother);
                        brother = parent.right;
                    }
                    brother.color = parent.color;
                    parent.color = BLACK;
                    if (brother.right != null) brother.right.color = BLACK;
                    rotateLeft(parent);
                    x = root;
                    parent = null;
                }
            } else {
                Node brother = parent.left;
                if (isRed(brother)) {
                    brother.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    brother = parent.left;
                }
                if ((brother == null) ||
                        (!isRed(brother.left) && !isRed(brother.right))) {
                    if (brother != null) brother.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(brother.left)) {
                        if (brother.right != null) brother.right.color = BLACK;
                        brother.color = RED;
                        rotateLeft(brother);
                        brother = parent.left;
                    }
                    brother.color = parent.color;
                    parent.color = BLACK;
                    if (brother.left != null) brother.left.color = BLACK;
                    rotateRight(parent);
                    x = root;
                    parent = null;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    private Node findNode(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur;
        }
        return null;
    }

    private Node treeMin(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private Node treeMax(Node n) {
        while (n.right != null) n = n.right;
        return n;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    // ==================== Обязательные методы ====================
    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("key is null");
        Node parent = null;
        Node cur = root;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                String old = cur.value;
                cur.value = value;
                return old;
            }
        }
        Node z = new Node(key, value, RED, parent);
        if (parent == null) root = z;
        else if (cmp < 0) parent.left = z;
        else parent.right = z;
        size++;
        fixInsert(z);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node z = findNode(k);
        if (z == null) return null;

        String removedValue = z.value;
        Node y = z;
        Node x;
        Node xParent;
        boolean yOriginalColor = y.color;

        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = treeMin(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
                if (x != null) x.parent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        size--;
        if (yOriginalColor == BLACK) {
            fixDelete(x, xParent);
        }
        return removedValue;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        if (Objects.equals(value, n.value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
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
        collectHead(root, toKey, result);
        return result;
    }

    private void collectHead(Node n, Integer toKey, MyRbMap result) {
        if (n == null) return;
        if (n.key.compareTo(toKey) < 0) {
            collectHead(n.left, toKey, result);
            result.put(n.key, n.value);
            collectHead(n.right, toKey, result);
        } else {
            collectHead(n.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        collectTail(root, fromKey, result);
        return result;
    }

    private void collectTail(Node n, Integer fromKey, MyRbMap result) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {
            collectTail(n.left, fromKey, result);
            result.put(n.key, n.value);
            collectTail(n.right, fromKey, result);
        } else {
            collectTail(n.right, fromKey, result);
        }
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        return treeMin(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        return treeMax(root).key;
    }

    // ==================== toString ====================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2); // убрать последнюю ", "
        }
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append("=").append(n.value).append(", ");
        inOrder(n.right, sb);
    }

    // ==================== Остальные методы интерфейса SortedMap ====================
    @Override
    public Comparator<? super Integer> comparator() {
        return null; // Естественный порядок
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MyRbMap result = new MyRbMap();
        collectSub(root, fromKey, toKey, result);
        return result;
    }

    private void collectSub(Node n, Integer fromKey, Integer toKey, MyRbMap result) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {
            collectSub(n.left, fromKey, toKey, result);
            if (n.key.compareTo(toKey) < 0) {
                result.put(n.key, n.value);
            }
            collectSub(n.right, fromKey, toKey, result);
        } else {
            collectSub(n.right, fromKey, toKey, result);
        }
    }

    // Внутренний класс для Set ключей
    @Override
    public Set<Integer> keySet() {
        return new AbstractSet<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                return new KeyIterator();
            }
            @Override
            public int size() {
                return size;
            }
        };
    }

    // Внутренний класс для Collection значений
    @Override
    public Collection<String> values() {
        return new AbstractCollection<String>() {
            @Override
            public Iterator<String> iterator() {
                return new ValueIterator();
            }
            @Override
            public int size() {
                return size;
            }
        };
    }

    // Внутренний класс для Set пар ключ-значение
    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return new AbstractSet<Map.Entry<Integer, String>>() {
            @Override
            public Iterator<Map.Entry<Integer, String>> iterator() {
                return new EntryIterator();
            }
            @Override
            public int size() {
                return size;
            }
        };
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    // ==================== Итераторы ====================
    // Базовый итератор для обхода в порядке возрастания ключей (in-order)
    private abstract class RbIterator<T> implements Iterator<T> {
        private Node nextNode;
        private Node lastReturned;

        RbIterator() {
            nextNode = treeMin(root);
        }

        @Override
        public boolean hasNext() {
            return nextNode != null;
        }

        @Override
        public T next() {
            if (nextNode == null) throw new NoSuchElementException();
            lastReturned = nextNode;
            nextNode = successor(nextNode);
            return getValue(lastReturned);
        }

        @Override
        public void remove() {
            if (lastReturned == null) throw new IllegalStateException();
            MyRbMap.this.remove(lastReturned.key);
            lastReturned = null;
        }

        protected abstract T getValue(Node node);

        private Node successor(Node n) {
            if (n == null) return null;
            if (n.right != null) return treeMin(n.right);
            Node parent = n.parent;
            while (parent != null && n == parent.right) {
                n = parent;
                parent = parent.parent;
            }
            return parent;
        }
    }

    private class KeyIterator extends RbIterator<Integer> {
        @Override
        protected Integer getValue(Node node) {
            return node.key;
        }
    }

    private class ValueIterator extends RbIterator<String> {
        @Override
        protected String getValue(Node node) {
            return node.value;
        }
    }

    // Обертка для Map.Entry
    private static class EntryWrapper implements Map.Entry<Integer, String> {
        private final Node node;
        private final MyRbMap map;

        EntryWrapper(Node node, MyRbMap map) {
            this.node = node;
            this.map = map;
        }

        @Override
        public Integer getKey() {
            return node.key;
        }

        @Override
        public String getValue() {
            return node.value;
        }

        @Override
        public String setValue(String value) {
            String old = node.value;
            node.value = value;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Map.Entry)) return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(node.key, e.getKey()) && Objects.equals(node.value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(node.key) ^ Objects.hashCode(node.value);
        }
    }

    private class EntryIterator extends RbIterator<Map.Entry<Integer, String>> {
        @Override
        protected Map.Entry<Integer, String> getValue(Node node) {
            return new EntryWrapper(node, MyRbMap.this);
        }
    }
}