package by.it.group551002.shender.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private class Node {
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

    private void leftRotate(Node x) {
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

    private void rightRotate(Node x) {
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
                if (x == x.parent.left) rightRotate(x.parent); // Zig
                else leftRotate(x.parent); // Zag
            } else if (x == x.parent.left && x.parent == x.parent.parent.left) {
                rightRotate(x.parent.parent); // Zig-Zig
                rightRotate(x.parent);
            } else if (x == x.parent.right && x.parent == x.parent.parent.right) {
                leftRotate(x.parent.parent); // Zag-Zag
                leftRotate(x.parent);
            } else if (x == x.parent.right && x.parent == x.parent.parent.left) {
                leftRotate(x.parent); // Zig-Zag
                rightRotate(x.parent);
            } else {
                rightRotate(x.parent); // Zag-Zig
                leftRotate(x.parent);
            }
        }
    }

    @Override
    public String put(Integer key, String value) {
        Node current = root, parent = null;
        while (current != null) {
            parent = current;
            int cmp = key.compareTo(current.key);
            if (cmp < 0) current = current.left;
            else if (cmp > 0) current = current.right;
            else {
                String old = current.value;
                current.value = value;
                splay(current);
                return old;
            }
        }
        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (parent == null) root = newNode;
        else if (key.compareTo(parent.key) < 0) parent.left = newNode;
        else parent.right = newNode;

        splay(newNode);
        size++;
        return null;
    }

    @Override
    public String get(Object key) {
        Node n = getNode((Integer) key);
        return n == null ? null : n.value;
    }

    private Node getNode(Integer key) {
        Node current = root;
        Node lastAccessed = null;
        while (current != null) {
            lastAccessed = current;
            int cmp = key.compareTo(current.key);
            if (cmp < 0) current = current.left;
            else if (cmp > 0) current = current.right;
            else {
                splay(current);
                return current;
            }
        }
        if (lastAccessed != null) splay(lastAccessed);
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = getNode((Integer) key); // Уже поднимает узел в корень (splay)
        if (n == null) return null;

        String oldVal = n.value;
        if (n.left == null) {
            root = n.right;
            if (root != null) root.parent = null;
        } else {
            Node rightSubtree = n.right;
            root = n.left;
            root.parent = null;
            Node maxLeft = root;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            splay(maxLeft);
            root.right = rightSubtree;
            if (rightSubtree != null) rightSubtree.parent = root;
        }
        size--;
        return oldVal;
    }

    @Override public boolean containsKey(Object key) { return get(key) != null; }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, Object value) {
        if (n == null) return false;
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValue(n.left, value) || containsValue(n.right, value);
    }

    @Override public int size() { return size; }
    @Override public void clear() { root = null; size = 0; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public Integer firstKey() {
        if (root == null) return null;
        Node n = root;
        while (n.left != null) n = n.left;
        splay(n);
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) return null;
        Node n = root;
        while (n.right != null) n = n.right;
        splay(n);
        return n.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        getNode(key);
        if (root == null) return null;
        if (root.key.compareTo(key) < 0) return root.key;
        Node n = root.left;
        if (n == null) return null;
        while (n.right != null) n = n.right;
        return n.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (containsKey(key)) return key;
        return lowerKey(key);
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (containsKey(key)) return key;
        return higherKey(key);
    }

    @Override
    public Integer higherKey(Integer key) {
        getNode(key);
        if (root == null) return null;
        if (root.key.compareTo(key) > 0) return root.key;
        Node n = root.right;
        if (n == null) return null;
        while (n.left != null) n = n.left;
        return n.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap subMap = new MySplayMap();
        buildSubMap(root, null, toKey, subMap);
        return subMap;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap subMap = new MySplayMap();
        buildSubMap(root, fromKey, null, subMap);
        return subMap;
    }

    private void buildSubMap(Node n, Integer from, Integer to, MySplayMap map) {
        if (n == null) return;
        buildSubMap(n.left, from, to, map);
        boolean ok = true;
        if (from != null && n.key.compareTo(from) < 0) ok = false;
        if (to != null && n.key.compareTo(to) >= 0) ok = false;
        if (ok) map.put(n.key, n.value); // Вставка в subMap делает splay, но для тестов приемлемо
        buildSubMap(n.right, from, to, map);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node != null) {
            inOrder(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrder(node.right, sb);
        }
    }

    // --- Заглушки NavigableMap / SortedMap / Map ---
    @Override public Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> firstEntry() { return null; }
    @Override public Entry<Integer, String> lastEntry() { return null; }
    @Override public Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { return null; }
    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { return null; }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { return null; }
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) {}
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}