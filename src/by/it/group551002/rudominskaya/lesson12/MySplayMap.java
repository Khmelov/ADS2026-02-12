package by.it.group551002.rudominskaya.lesson12;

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
        Node left;
        Node right;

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

    private Node splay(Node h, Integer key) {
        if (h == null) {
            return null;
        }

        int cmp1 = key.compareTo(h.key);

        if (cmp1 < 0) {
            if (h.left == null) {
                return h;
            }
            int cmp2 = key.compareTo(h.left.key);
            if (cmp2 < 0) {
                h.left.left = splay(h.left.left, key);
                h = rotateRight(h);
            } else if (cmp2 > 0) {
                h.left.right = splay(h.left.right, key);
                if (h.left.right != null) {
                    h.left = rotateLeft(h.left);
                }
            }

            if (h.left == null) {
                return h;
            } else {
                return rotateRight(h);
            }
        } else if (cmp1 > 0) {
            if (h.right == null) {
                return h;
            }
            int cmp2 = key.compareTo(h.right.key);
            if (cmp2 < 0) {
                h.right.left = splay(h.right.left, key);
                if (h.right.left != null) {
                    h.right = rotateRight(h.right);
                }
            } else if (cmp2 > 0) {
                h.right.right = splay(h.right.right, key);
                h = rotateLeft(h);
            }

            if (h.right == null) {
                return h;
            } else {
                return rotateLeft(h);
            }
        } else {
            return h;
        }
    }

    @Override
    public String toString() {
        if (root == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderTraversal(root, sb);
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrderTraversal(Node node, StringBuilder sb) {
        if (node != null) {
            inOrderTraversal(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrderTraversal(node.right, sb);
        }
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }

        root = splay(root, key);
        int cmp = key.compareTo(root.key);

        if (cmp < 0) {
            Node n = new Node(key, value);
            n.left = root.left;
            n.right = root;
            root.left = null;
            root = n;
            size++;
            return null;
        } else if (cmp > 0) {
            Node n = new Node(key, value);
            n.right = root.right;
            n.left = root;
            root.right = null;
            root = n;
            size++;
            return null;
        } else {
            String oldValue = root.value;
            root.value = value;
            return oldValue;
        }
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return null;
        }
        Integer k = (Integer) key;
        root = splay(root, k);

        if (k.compareTo(root.key) != 0) {
            return null;
        }

        String oldValue = root.value;

        if (root.left == null) {
            root = root.right;
        } else {
            Node x = root.right;
            root = root.left;
            root = splay(root, k);
            root.right = x;
        }
        size--;
        return oldValue;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return null;
        }
        Integer k = (Integer) key;
        root = splay(root, k);
        if (k.compareTo(root.key) == 0) {
            return root.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return false;
        }
        Integer k = (Integer) key;
        root = splay(root, k);
        return k.compareTo(root.key) == 0;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueNode(root, value);
    }

    private boolean containsValueNode(Node node, Object value) {
        if (node == null) {
            return false;
        }
        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }
        return containsValueNode(node.left, value) || containsValueNode(node.right, value);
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
        if (toKey == null) {
            throw new NullPointerException();
        }
        MySplayMap result = new MySplayMap();
        fillHeadMap(root, toKey, result);
        return result;
    }

    private void fillHeadMap(Node node, Integer toKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmp = node.key.compareTo(toKey);
        if (cmp < 0) {
            fillHeadMap(node.left, toKey, result);
            result.put(node.key, node.value);
            fillHeadMap(node.right, toKey, result);
        } else {
            fillHeadMap(node.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }
        MySplayMap result = new MySplayMap();
        fillTailMap(root, fromKey, result);
        return result;
    }

    private void fillTailMap(Node node, Integer fromKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmp = node.key.compareTo(fromKey);
        if (cmp >= 0) {
            fillTailMap(node.left, fromKey, result);
            result.put(node.key, node.value);
            fillTailMap(node.right, fromKey, result);
        } else {
            fillTailMap(node.right, fromKey, result);
        }
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node curr = root;
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        return curr.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }
        Node curr = root;
        Integer res = null;
        while (curr != null) {
            int cmp = curr.key.compareTo(key);
            if (cmp < 0) {
                res = curr.key;
                curr = curr.right;
            } else {
                curr = curr.left;
            }
        }
        return res;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }
        Node curr = root;
        Integer res = null;
        while (curr != null) {
            int cmp = curr.key.compareTo(key);
            if (cmp == 0) {
                return curr.key;
            } else if (cmp < 0) {
                res = curr.key;
                curr = curr.right;
            } else {
                curr = curr.left;
            }
        }
        return res;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }
        Node curr = root;
        Integer res = null;
        while (curr != null) {
            int cmp = curr.key.compareTo(key);
            if (cmp == 0) {
                return curr.key;
            } else if (cmp > 0) {
                res = curr.key;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return res;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }
        Node curr = root;
        Integer res = null;
        while (curr != null) {
            int cmp = curr.key.compareTo(key);
            if (cmp > 0) {
                res = curr.key;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return res;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableSet navigableKeySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableSet descendingKeySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }
    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Set keySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Collection values() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }
}