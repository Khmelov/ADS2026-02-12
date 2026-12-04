package by.it.group510901.sidorov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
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

    private void splay(int key) {
        if (root == null) {
            return;
        }
        Node header = new Node(0, null);
        Node l = header;
        Node r = header;
        Node t = root;
        while (true) {
            if (key < t.key) {
                if (t.left == null) {
                    break;
                }
                if (key < t.left.key) {
                    Node y = t.left;
                    t.left = y.right;
                    y.right = t;
                    t = y;
                    if (t.left == null) {
                        break;
                    }
                }
                r.left = t;
                r = t;
                t = t.left;
            } else if (key > t.key) {
                if (t.right == null) {
                    break;
                }
                if (key > t.right.key) {
                    Node y = t.right;
                    t.right = y.left;
                    y.left = t;
                    t = y;
                    if (t.right == null) {
                        break;
                    }
                }
                l.right = t;
                l = t;
                t = t.right;
            } else {
                break;
            }
        }
        // Сборка дерева обратно
        l.right = t.left;
        r.left = t.right;
        t.left = header.right;
        t.right = header.left;
        root = t;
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

    private void fill(Node n, MySplayMap result, int bound, boolean head) {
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
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        splay(key);
        if (key == root.key) {
            String old = root.value;
            root.value = value;
            return old;
        }
        Node n = new Node(key, value);
        if (key < root.key) {
            n.left = root.left;
            n.right = root;
            root.left = null;
        } else {
            n.right = root.right;
            n.left = root;
            root.right = null;
        }
        root = n;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        int k = (Integer) key;
        splay(k);
        if (root == null || root.key != k) {
            return null;
        }
        String old = root.value;
        if (root.left == null) {
            root = root.right;
        } else {
            Node rightPart = root.right;
            root = root.left;
            splay(k);
            root.right = rightPart;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        int k = (Integer) key;
        splay(k);
        return root != null && root.key == k ? root.value : null;
    }

    @Override
    public boolean containsKey(Object key) {
        int k = (Integer) key;
        splay(k);
        return root != null && root.key == k;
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
        MySplayMap result = new MySplayMap();
        fill(root, result, toKey, true);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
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

    @Override
    public Integer lowerKey(Integer key) {
        if (root == null) {
            return null;
        }
        splay(key);
        if (root.key < key) {
            return root.key;
        }
        Node n = root.left;
        if (n == null) {
            return null;
        }
        while (n.right != null) {
            n = n.right;
        }
        return n.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (root == null) {
            return null;
        }
        splay(key);
        if (root.key <= key) {
            return root.key;
        }
        Node n = root.left;
        if (n == null) {
            return null;
        }
        while (n.right != null) {
            n = n.right;
        }
        return n.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (root == null) {
            return null;
        }
        splay(key);
        if (root.key >= key) {
            return root.key;
        }
        Node n = root.right;
        if (n == null) {
            return null;
        }
        while (n.left != null) {
            n = n.left;
        }
        return n.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (root == null) {
            return null;
        }
        splay(key);
        if (root.key > key) {
            return root.key;
        }
        Node n = root.right;
        if (n == null) {
            return null;
        }
        while (n.left != null) {
            n = n.left;
        }
        return n.key;
    }

    @Override public Map.Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Map.Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Map.Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Map.Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public Map.Entry<Integer, String> firstEntry() { return null; }
    @Override public Map.Entry<Integer, String> lastEntry() { return null; }
    @Override public Map.Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Map.Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { return null; }
    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { return null; }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { return null; }
}