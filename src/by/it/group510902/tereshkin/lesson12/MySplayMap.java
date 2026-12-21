package by.it.group510902.tereshkin.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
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

    // ==================== splay ====================

    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;
        if (g != null) {
            if (g.left == p) g.left = x;
            else g.right = x;
        } else {
            root = x;
        }
        x.parent = g;
        if (p.left == x) {
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else {
            p.right = x.left;
            if (x.left != null) x.left.parent = p;
            x.left = p;
        }
        p.parent = x;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                rotate(x);
            } else if ((g.left == p) == (p.left == x)) {
                rotate(p);
                rotate(x);
            } else {
                rotate(x);
                rotate(x);
            }
        }
    }

    // ==================== put / get ====================

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        Node n = root;
        Node prev = null;
        while (n != null) {
            int cmp = key.compareTo(n.key);
            if (cmp == 0) {
                String old = n.value;
                n.value = value;
                splay(n);
                return old;
            }
            prev = n;
            n = cmp < 0 ? n.left : n.right;
        }
        Node z = new Node(key, value);
        z.parent = prev;
        if (key.compareTo(prev.key) < 0) prev.left = z;
        else prev.right = z;
        size++;
        splay(z);
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        if (root == null) return null;
        Node n = root;
        Node prev = null;
        while (n != null) {
            int cmp = k.compareTo(n.key);
            if (cmp == 0) {
                splay(n);
                return n.value;
            }
            prev = n;
            n = cmp < 0 ? n.left : n.right;
        }
        if (prev != null) splay(prev);
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        Integer k = (Integer) key;
        if (root == null) return false;
        Node n = root;
        Node prev = null;
        while (n != null) {
            int cmp = k.compareTo(n.key);
            if (cmp == 0) { splay(n); return true; }
            prev = n;
            n = cmp < 0 ? n.left : n.right;
        }
        if (prev != null) splay(prev);
        return false;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueRec(root, value);
    }

    private boolean containsValueRec(Node n, Object value) {
        if (n == null) return false;
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValueRec(n.left, value) || containsValueRec(n.right, value);
    }

    // ==================== remove ====================

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        if (root == null) return null;
        Node n = root;
        Node prev = null;
        while (n != null) {
            int cmp = k.compareTo(n.key);
            if (cmp == 0) break;
            prev = n;
            n = cmp < 0 ? n.left : n.right;
        }
        if (n == null) {
            if (prev != null) splay(prev);
            return null;
        }
        splay(n);
        String old = n.value;
        Node L = n.left;
        Node R = n.right;
        n.left = n.right = null;
        if (L != null) L.parent = null;
        if (R != null) R.parent = null;
        size--;
        if (L == null) {
            root = R;
            return old;
        }
        root = L;
        Node m = L;
        while (m.right != null) m = m.right;
        splay(m);
        m.right = R;
        if (R != null) R.parent = m;
        return old;
    }

    // ==================== Map ====================

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append("=").append(n.value);
        inorder(n.right, sb);
    }

    // ==================== NavigableMap: обязательные ====================

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        splay(n);
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        splay(n);
        return n.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) < 0) { result = n.key; n = n.right; }
            else n = n.left;
        }
        return result;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) <= 0) { result = n.key; n = n.right; }
            else n = n.left;
        }
        return result;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) >= 0) { result = n.key; n = n.left; }
            else n = n.right;
        }
        return result;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) > 0) { result = n.key; n = n.left; }
            else n = n.right;
        }
        return result;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        headMapRec(root, toKey, result);
        return result;
    }

    private void headMapRec(Node n, Integer toKey, MySplayMap result) {
        if (n == null) return;
        headMapRec(n.left, toKey, result);
        if (n.key.compareTo(toKey) < 0) result.put(n.key, n.value);
        headMapRec(n.right, toKey, result);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        tailMapRec(root, fromKey, result);
        return result;
    }

    private void tailMapRec(Node n, Integer fromKey, MySplayMap result) {
        if (n == null) return;
        tailMapRec(n.left, fromKey, result);
        if (n.key.compareTo(fromKey) >= 0) result.put(n.key, n.value);
        tailMapRec(n.right, fromKey, result);
    }

    @Override
    public Comparator<? super Integer> comparator() { return null; }

    // ==================== stubs ====================

    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { throw new UnsupportedOperationException(); }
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
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}