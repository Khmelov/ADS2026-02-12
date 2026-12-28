package by.it.group510901.semenov.lesson12;

import java.util.NavigableMap;
import java.util.NavigableSet;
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

public class MySplayMap implements NavigableMap<Integer, String> {

    // ==================== Splay Tree Node ====================
    private static final class Node {
        Integer key;
        String value;
        Node left, right, parent;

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

    // ==================== Splay Operations ====================

    // Вращение влево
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

    // Вращение вправо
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

    // Поднятие узла в корень
    private void splay(Node x) {
        if (x == null) return;
        while (x.parent != null) {
            Node parent = x.parent;
            Node grandParent = parent.parent;

            if (grandParent == null) {
                // Zig
                if (x == parent.left) rotateRight(parent);
                else rotateLeft(parent);
            } else if ((x == parent.left && parent == grandParent.left) ||
                    (x == parent.right && parent == grandParent.right)) {
                // Zig-Zig
                if (x == parent.left) {
                    rotateRight(grandParent);
                    rotateRight(parent);
                } else {
                    rotateLeft(grandParent);
                    rotateLeft(parent);
                }
            } else {
                // Zig-Zag
                if (x == parent.right) {
                    rotateLeft(parent);
                    rotateRight(grandParent);
                } else {
                    rotateRight(parent);
                    rotateLeft(grandParent);
                }
            }
        }
    }

    // ==================== Internal Tree Helpers ====================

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
            if (cmp < 0) cur = cur.left;
            else cur = cur.right;
        }
        if (last != null) splay(last); // Splay ближайший узел, даже если не найден
        return null;
    }

    private Node treeMin(Node n) {
        if (n == null) return null;
        while (n.left != null) n = n.left;
        return n;
    }

    private Node treeMax(Node n) {
        if (n == null) return null;
        while (n.right != null) n = n.right;
        return n;
    }

    // ==================== NavigableMap Methods ====================

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("key is null");
        if (root == null) {
            root = new Node(key, value);
            size = 1;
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
            if (cmp < 0) cur = cur.left;
            else cur = cur.right;
        }

        Node newNode = new Node(key, value);
        newNode.parent = parent;
        int cmp = key.compareTo(parent.key);
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;
        size++;
        splay(newNode);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node node = findNode(k);
        if (node == null) return null;

        String removedValue = node.value;
        splay(node); // Поднимаем удаляемый узел в корень

        Node leftTree = node.left;
        Node rightTree = node.right;
        if (leftTree != null) leftTree.parent = null;
        if (rightTree != null) rightTree.parent = null;

        if (leftTree == null) {
            root = rightTree;
        } else {
            // Ищем максимум в левом поддереве и сплаим его
            Node maxLeft = treeMax(leftTree);
            root = maxLeft;
            splay(maxLeft);
            root.right = rightTree;
            if (rightTree != null) rightTree.parent = root;
        }
        size--;
        return removedValue;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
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
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node min = treeMin(root);
        splay(min);
        return min.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node max = treeMax(root);
        splay(max);
        return max.key;
    }

    // ==================== NavigableMap specific (lower, floor, etc.) ====================

    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Node result = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp <= 0) {
                cur = cur.left;
            } else {
                result = cur;
                cur = cur.right;
            }
        }
        if (result != null) splay(result);
        return result == null ? null : result.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Node result = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else {
                result = cur;
                if (cmp == 0) break;
                cur = cur.right;
            }
        }
        if (result != null) splay(result);
        return result == null ? null : result.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Node result = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp > 0) {
                cur = cur.right;
            } else {
                result = cur;
                if (cmp == 0) break;
                cur = cur.left;
            }
        }
        if (result != null) splay(result);
        return result == null ? null : result.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Node result = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp >= 0) {
                cur = cur.right;
            } else {
                result = cur;
                cur = cur.left;
            }
        }
        if (result != null) splay(result);
        return result == null ? null : result.key;
    }

    // ==================== SortedMap / NavigableMap views ====================

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        collectHead(root, toKey, inclusive, result);
        return result;
    }

    private void collectHead(Node n, Integer toKey, boolean inclusive, MySplayMap result) {
        if (n == null) return;
        int cmp = n.key.compareTo(toKey);
        if (cmp < 0 || (inclusive && cmp == 0)) {
            collectHead(n.left, toKey, inclusive, result);
            result.put(n.key, n.value);
            collectHead(n.right, toKey, inclusive, result);
        } else {
            collectHead(n.left, toKey, inclusive, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        collectTail(root, fromKey, inclusive, result);
        return result;
    }

    private void collectTail(Node n, Integer fromKey, boolean inclusive, MySplayMap result) {
        if (n == null) return;
        int cmp = n.key.compareTo(fromKey);
        if (cmp > 0 || (inclusive && cmp == 0)) {
            collectTail(n.left, fromKey, inclusive, result);
            result.put(n.key, n.value);
            collectTail(n.right, fromKey, inclusive, result);
        } else {
            collectTail(n.right, fromKey, inclusive, result);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        MySplayMap result = new MySplayMap();
        collectSub(root, fromKey, fromInclusive, toKey, toInclusive, result);
        return result;
    }

    private void collectSub(Node n, Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive, MySplayMap result) {
        if (n == null) return;
        int cmpFrom = n.key.compareTo(fromKey);
        int cmpTo = n.key.compareTo(toKey);

        if (cmpFrom > 0 || (fromInclusive && cmpFrom == 0)) {
            if (cmpTo < 0 || (toInclusive && cmpTo == 0)) {
                collectSub(n.left, fromKey, fromInclusive, toKey, toInclusive, result);
                result.put(n.key, n.value);
                collectSub(n.right, fromKey, fromInclusive, toKey, toInclusive, result);
            } else {
                collectSub(n.left, fromKey, fromInclusive, toKey, toInclusive, result);
            }
        } else {
            collectSub(n.right, fromKey, fromInclusive, toKey, toInclusive, result);
        }
    }

    // ==================== toString ====================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2); // Убираем последнюю запятую и пробел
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

    // ==================== Stubs & Iterators ====================

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Map.Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }

    @Override
    public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }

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

    // Обход дерева (для итераторов)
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
            MySplayMap.this.remove(lastReturned.key);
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

    private static class EntryWrapper implements Map.Entry<Integer, String> {
        private final Node node;
        private final MySplayMap map;

        EntryWrapper(Node node, MySplayMap map) {
            this.node = node;
            this.map = map;
        }

        @Override
        public Integer getKey() { return node.key; }

        @Override
        public String getValue() { return node.value; }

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
            return new EntryWrapper(node, MySplayMap.this);
        }
    }
}