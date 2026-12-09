package by.it.group510901.tsimoshenko.lesson12;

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


    @Override
    public String put(Integer key, String value) {
        int k = key;
        if (root == null) {
            root = new Node(k, value);
            size++;
            return null;
        }
        root = splay(root, k);
        if (root.key == k) {
            String old = root.value;
            root.value = value;
            return old;
        }
        Node node = new Node(k, value);
        if (k < root.key) {
            node.left = root.left;
            node.right = root;
            root.left = null;
        } else {
            node.right = root.right;
            node.left = root;
            root.right = null;
        }
        root = node;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return null;
        }
        int k = (Integer) key;
        root = splay(root, k);
        if (root.key != k) {
            return null;
        }
        String old = root.value;
        if (root.left == null) {
            root = root.right;
        } else {
            Node rightPart = root.right;
            root = splay(root.left, k);
            root.right = rightPart;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return null;
        }
        int k = (Integer) key;
        root = splay(root, k);
        if (root.key == k) {
            return root.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return false;
        }
        int k = (Integer) key;
        root = splay(root, k);
        return root.key == k;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueIn(root, value);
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
        return headMap(toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        fillHead(root, toKey, inclusive, result);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        fillTail(root, fromKey, inclusive, result);
        return result;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Integer result = null;
        Node node = root;
        while (node != null) {
            if (node.key < key) {
                result = node.key;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return result;
    }

    @Override
    public Integer floorKey(Integer key) {
        Integer result = null;
        Node node = root;
        while (node != null) {
            if (node.key <= key) {
                result = node.key;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return result;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Integer result = null;
        Node node = root;
        while (node != null) {
            if (node.key >= key) {
                result = node.key;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return result;
    }

    @Override
    public Integer higherKey(Integer key) {
        Integer result = null;
        Node node = root;
        while (node != null) {
            if (node.key > key) {
                result = node.key;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }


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

    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        return x;
    }

    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        return x;
    }

    private Node splay(Node h, int key) {
        if (h == null) {
            return null;
        }
        if (key < h.key) {
            if (h.left == null) {
                return h;
            }
            if (key < h.left.key) {
                // zig-zig
                h.left.left = splay(h.left.left, key);
                h = rotateRight(h);
            } else if (key > h.left.key) {
                // zig-zag
                h.left.right = splay(h.left.right, key);
                if (h.left.right != null) {
                    h.left = rotateLeft(h.left);
                }
            }
            if (h.left == null) {
                return h;
            }
            return rotateRight(h);
        } else if (key > h.key) {
            if (h.right == null) {
                return h;
            }
            if (key > h.right.key) {
                // zig-zig
                h.right.right = splay(h.right.right, key);
                h = rotateLeft(h);
            } else if (key < h.right.key) {
                // zig-zag
                h.right.left = splay(h.right.left, key);
                if (h.right.left != null) {
                    h.right = rotateRight(h.right);
                }
            }
            if (h.right == null) {
                return h;
            }
            return rotateLeft(h);
        }
        return h;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;   // естественный порядок
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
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
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
    private boolean containsValueIn(Node node, Object value) {
        if (node == null) {
            return false;
        }
        boolean same;
        if (value == null) {
            same = node.value == null;
        } else {
            same = value.equals(node.value);
        }
        return same
                || containsValueIn(node.left, value)
                || containsValueIn(node.right, value);
    }

    private void fillHead(Node node, int toKey, boolean inclusive, MySplayMap result) {
        if (node == null) {
            return;
        }
        fillHead(node.left, toKey, inclusive, result);
        if (node.key < toKey || (inclusive && node.key == toKey)) {
            result.put(node.key, node.value);
            fillHead(node.right, toKey, inclusive, result);
        }
    }

    private void fillTail(Node node, int fromKey, boolean inclusive, MySplayMap result) {
        if (node == null) {
            return;
        }
        if (node.key > fromKey || (inclusive && node.key == fromKey)) {
            fillTail(node.left, fromKey, inclusive, result);
            result.put(node.key, node.value);
        }
        fillTail(node.right, fromKey, inclusive, result);
    }
}