package by.it.group551002.zolotenkov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String val;
        Node left;
        Node right;

        Node(int key, String val) {
            this.key = key;
            this.val = val;
        }
    }

    private Node root;
    private int size;

    public MySplayMap() {
        root = null;
        size = 0;
    }

    private Node splay(Node t, int key) {
        if (t == null) return null;
        Node header = new Node(0, null);
        Node l = header;
        Node r = header;

        while (true) {
            if (key < t.key) {
                if (t.left == null) break;
                if (key < t.left.key) {
                    Node y = t.left;
                    t.left = y.right;
                    y.right = t;
                    t = y;
                    if (t.left == null) break;
                }
                r.left = t;
                r = t;
                t = t.left;
            } else if (key > t.key) {
                if (t.right == null) break;
                if (key > t.right.key) {
                    Node y = t.right;
                    t.right = y.left;
                    y.left = t;
                    t = y;
                    if (t.right == null) break;
                }
                l.right = t;
                l = t;
                t = t.right;
            } else {
                break;
            }
        }
        l.right = t.left;
        r.left = t.right;
        t.left = header.right;
        t.right = header.left;
        return t;
    }

    private Node[] nodes() {
        Node[] out = new Node[size];
        Node[] stack = new Node[size + 1];
        int sp = 0;
        int k = 0;
        Node n = root;
        while (n != null || sp > 0) {
            while (n != null) {
                stack[sp++] = n;
                n = n.left;
            }
            n = stack[--sp];
            out[k++] = n;
            n = n.right;
        }
        return out;
    }

    private MySplayMap range(Integer lo, boolean loInc, Integer hi, boolean hiInc) {
        MySplayMap result = new MySplayMap();
        for (Node n : nodes()) {
            boolean okLo = lo == null || n.key > lo || (loInc && n.key == lo);
            boolean okHi = hi == null || n.key < hi || (hiInc && n.key == hi);
            if (okLo && okHi) result.put(n.key, n.val);
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        Node[] all = nodes();
        for (int i = 0; i < all.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(all[i].key).append("=").append(all[i].val);
        }
        return sb.append("}").toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        root = splay(root, key);
        if (root.key == key) {
            String old = root.val;
            root.val = value;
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
        if (!(key instanceof Integer) || root == null) return null;
        int k = (Integer) key;
        root = splay(root, k);
        if (root.key != k) return null;
        String old = root.val;
        if (root.left == null) {
            root = root.right;
        } else {
            Node rightPart = root.right;
            // k больше всех ключей левого поддерева -> в корне окажется его максимум
            root = splay(root.left, k);
            root.right = rightPart;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer) || root == null) return null;
        root = splay(root, (Integer) key);
        return root.key == (Integer) key ? root.val : null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer) || root == null) return false;
        root = splay(root, (Integer) key);
        return root.key == (Integer) key;
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node n : nodes()) {
            if (value == null ? n.val == null : value.equals(n.val)) return true;
        }
        return false;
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
        return range(null, false, toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return range(fromKey, true, null, false);
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        root = splay(root, n.key);
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        root = splay(root, n.key);
        return n.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node n = root;
        Integer res = null;
        while (n != null) {
            if (n.key < key) {
                res = n.key;
                n = n.right;
            } else n = n.left;
        }
        return res;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node n = root;
        Integer res = null;
        while (n != null) {
            if (n.key <= key) {
                res = n.key;
                n = n.right;
            } else n = n.left;
        }
        return res;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node n = root;
        Integer res = null;
        while (n != null) {
            if (n.key >= key) {
                res = n.key;
                n = n.left;
            } else n = n.right;
        }
        return res;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node n = root;
        Integer res = null;
        while (n != null) {
            if (n.key > key) {
                res = n.key;
                n = n.left;
            } else n = n.right;
        }
        return res;
    }

    /// /////////////////////////////////////////////  ///
    ///               дальше бога нет                  ///
    /// ////////////////////////////////////////////// ///

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        return range(null, false, toKey, inclusive);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        return range(fromKey, inclusive, null, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        return range(fromKey, fromInclusive, toKey, toInclusive);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return range(fromKey, true, toKey, false);
    }

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        return null;
    }

    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        return null;
    }

    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        return null;
    }

    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        return null;
    }

    @Override
    public Entry<Integer, String> firstEntry() {
        return null;
    }

    @Override
    public Entry<Integer, String> lastEntry() {
        return null;
    }

    @Override
    public Entry<Integer, String> pollFirstEntry() {
        return null;
    }

    @Override
    public Entry<Integer, String> pollLastEntry() {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        return null;
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        return null;
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        return null;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> e : m.entrySet())
            put(e.getKey(), e.getValue());
    }

    @Override
    public Set<Integer> keySet() {
        return Set.of();
    }

    @Override
    public Collection<String> values() {
        return List.of();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }
}