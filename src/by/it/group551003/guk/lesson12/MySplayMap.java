package by.it.group551003.guk.lesson12;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.NavigableMap;
import java.util.NavigableSet;

public class MySplayMap implements NavigableMap<Integer, String> {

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
    private final Comparator<? super Integer> comparator;

    public MySplayMap() {
        this.comparator = null;
    }

    public MySplayMap(Comparator<? super Integer> comparator) {
        this.comparator = comparator;
    }

    private int compare(Integer a, Integer b) {
        return comparator != null ? comparator.compare(a, b) : a.compareTo(b);
    }


    private void rotateLeft(Node x) {
        Node y = x.right;
        if (y == null) return;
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
        if (y == null) return;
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
        if (x == null) return;
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else if (x == p.left && p == g.left) {
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                rotateLeft(p);
                rotateRight(g);
            } else {
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }


    private Node findNode(Integer key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = compare(key, cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                splay(cur);
                return cur;
            }
        }
        if (last != null) splay(last);
        return null;
    }


    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        Node cur = root;
        Node parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = compare(key, cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
        }
        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;
        size++;
        splay(newNode);
        return null;
    }


    @Override
    public String remove(Object keyObj) {
        if (keyObj == null) return null;
        Integer key;
        try {
            key = (Integer) keyObj;
        } catch (ClassCastException e) {
            return null;
        }
        Node node = findNode(key);
        if (node == null) return null;
        String old = node.value;
        deleteRoot();
        size--;
        return old;
    }

    private void deleteRoot() {
        if (root == null) return;
        Node leftTree = root.left;
        Node rightTree = root.right;
        if (leftTree != null) leftTree.parent = null;
        if (rightTree != null) rightTree.parent = null;
        if (leftTree == null) {
            root = rightTree;
            return;
        }
        Node maxLeft = leftTree;
        while (maxLeft.right != null) maxLeft = maxLeft.right;
        root = leftTree;
        splay(maxLeft);
        root.right = rightTree;
        if (rightTree != null) rightTree.parent = root;
    }


    @Override
    public String get(Object keyObj) {
        if (keyObj == null) return null;
        Integer key;
        try {
            key = (Integer) keyObj;
        } catch (ClassCastException e) {
            return null;
        }
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) return false;
        Integer k;
        try {
            k = (Integer) key;
        } catch (ClassCastException e) {
            return false;
        }
        return findNode(k) != null;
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
        if (key == null) throw new NullPointerException();
        Node cur = root;
        Node best = null;
        while (cur != null) {
            int cmp = compare(key, cur.key);
            if (cmp <= 0) {
                cur = cur.left;
            } else {
                best = cur;
                cur = cur.right;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node cur = root;
        Node best = null;
        while (cur != null) {
            int cmp = compare(key, cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                best = cur;
                cur = cur.right;
            } else {
                return cur.key;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node cur = root;
        Node best = null;
        while (cur != null) {
            int cmp = compare(key, cur.key);
            if (cmp > 0) {
                cur = cur.right;
            } else if (cmp < 0) {
                best = cur;
                cur = cur.left;
            } else {
                return cur.key;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node cur = root;
        Node best = null;
        while (cur != null) {
            int cmp = compare(key, cur.key);
            if (cmp >= 0) {
                cur = cur.right;
            } else {
                best = cur;
                cur = cur.left;
            }
        }
        return best == null ? null : best.key;
    }


    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap m = new MySplayMap(comparator);
        fillHead(root, toKey, inclusive, m);
        return m;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    private void fillHead(Node n, Integer toKey, boolean inclusive, MySplayMap m) {
        if (n == null) return;
        int cmp = compare(n.key, toKey);
        if (cmp < 0 || (inclusive && cmp == 0)) {
            fillHead(n.left, toKey, inclusive, m);
            m.put(n.key, n.value);
            fillHead(n.right, toKey, inclusive, m);
        } else {
            fillHead(n.left, toKey, inclusive, m);
        }
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap m = new MySplayMap(comparator);
        fillTail(root, fromKey, inclusive, m);
        return m;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    private void fillTail(Node n, Integer fromKey, boolean inclusive, MySplayMap m) {
        if (n == null) return;
        int cmp = compare(n.key, fromKey);
        if (cmp > 0 || (inclusive && cmp == 0)) {
            fillTail(n.left, fromKey, inclusive, m);
            m.put(n.key, n.value);
            fillTail(n.right, fromKey, inclusive, m);
        } else {
            fillTail(n.right, fromKey, inclusive, m);
        }
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        return sb.append("}").toString();
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append("=").append(n.value);
        inorder(n.right, sb);
    }


    @Override
    public Comparator<? super Integer> comparator() {
        return comparator;
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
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
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }
}