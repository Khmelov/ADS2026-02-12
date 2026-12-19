package by.it.group510902.yaskel.lesson12;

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
        Node parent;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    // ---------------------------------------------------------------
    // Splay-операции
    // ---------------------------------------------------------------

    /** Поворот узла x вокруг его родителя. */
    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;

        if (p.left == x) {
            p.left = x.right;
            if (x.right != null) {
                x.right.parent = p;
            }
            x.right = p;
        } else {
            p.right = x.left;
            if (x.left != null) {
                x.left.parent = p;
            }
            x.left = p;
        }
        p.parent = x;
        x.parent = g;

        if (g == null) {
            root = x;
        } else if (g.left == p) {
            g.left = x;
        } else {
            g.right = x;
        }
    }

    /** Поднимает узел x в корень. */
    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                rotate(x);                                  // zig
            } else if ((g.left == p) == (p.left == x)) {
                rotate(p);                                  // zig-zig
                rotate(x);
            } else {
                rotate(x);                                  // zig-zag
                rotate(x);
            }
        }
    }

    /**
     * Ищет ключ. Найденный узел поднимается в корень.
     * Если ключа нет, в корень поднимается последний посещённый узел.
     */
    private Node access(int key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            if (key < cur.key) {
                cur = cur.left;
            } else if (key > cur.key) {
                cur = cur.right;
            } else {
                splay(cur);
                return cur;
            }
        }
        if (last != null) {
            splay(last);
        }
        return null;
    }

    private static Node minNode(Node n) {
        while (n.left != null) {
            n = n.left;
        }
        return n;
    }

    private static Node maxNode(Node n) {
        while (n.right != null) {
            n = n.right;
        }
        return n;
    }

    private static Node successor(Node n) {
        if (n.right != null) {
            return minNode(n.right);
        }
        Node cur = n;
        while (cur.parent != null && cur == cur.parent.right) {
            cur = cur.parent;
        }
        return cur.parent;
    }

    // ---------------------------------------------------------------
    // put
    // ---------------------------------------------------------------

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }

        Node cur = root;
        Node parent;
        boolean goLeft;
        do {
            parent = cur;
            if (key < cur.key) {
                cur = cur.left;
                goLeft = true;
            } else if (key > cur.key) {
                cur = cur.right;
                goLeft = false;
            } else {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
        } while (cur != null);

        Node created = new Node(key, value);
        created.parent = parent;
        if (goLeft) {
            parent.left = created;
        } else {
            parent.right = created;
        }
        size++;
        splay(created);
        return null;
    }

    // ---------------------------------------------------------------
    // remove
    // ---------------------------------------------------------------

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node n = access((Integer) key);
        if (n == null) {
            return null;
        }
        // n сейчас в корне
        String old = n.value;
        Node leftTree = n.left;
        Node rightTree = n.right;
        if (leftTree != null) {
            leftTree.parent = null;
        }
        if (rightTree != null) {
            rightTree.parent = null;
        }

        if (leftTree == null) {
            root = rightTree;
        } else {
            root = leftTree;
            Node m = maxNode(leftTree);
            splay(m);                 // у m нет правого ребёнка
            m.right = rightTree;
            if (rightTree != null) {
                rightTree.parent = m;
            }
        }
        size--;
        return old;
    }

    // ---------------------------------------------------------------
    // get / containsKey / containsValue
    // ---------------------------------------------------------------

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node n = access((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }
        return access((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        if (root == null) {
            return false;
        }
        for (Node n = minNode(root); n != null; n = successor(n)) {
            boolean same = (value == null) ? n.value == null : value.equals(n.value);
            if (same) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------
    // size / isEmpty / clear
    // ---------------------------------------------------------------

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // ---------------------------------------------------------------
    // firstKey / lastKey
    // ---------------------------------------------------------------

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node m = minNode(root);
        splay(m);
        return m.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node m = maxNode(root);
        splay(m);
        return m.key;
    }

    // ---------------------------------------------------------------
    // lowerKey / floorKey / ceilingKey / higherKey
    // ---------------------------------------------------------------

    /** Наибольший ключ строго меньше key. */
    @Override
    public Integer lowerKey(Integer key) {
        int k = key;
        Node cur = root;
        Node res = null;
        while (cur != null) {
            if (cur.key < k) {
                res = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return finishNav(res);
    }

    /** Наибольший ключ меньше или равный key. */
    @Override
    public Integer floorKey(Integer key) {
        int k = key;
        Node cur = root;
        Node res = null;
        while (cur != null) {
            if (cur.key <= k) {
                res = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return finishNav(res);
    }

    /** Наименьший ключ больше или равный key. */
    @Override
    public Integer ceilingKey(Integer key) {
        int k = key;
        Node cur = root;
        Node res = null;
        while (cur != null) {
            if (cur.key >= k) {
                res = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return finishNav(res);
    }

    /** Наименьший ключ строго больше key. */
    @Override
    public Integer higherKey(Integer key) {
        int k = key;
        Node cur = root;
        Node res = null;
        while (cur != null) {
            if (cur.key > k) {
                res = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return finishNav(res);
    }

    private Integer finishNav(Node res) {
        if (res == null) {
            return null;
        }
        splay(res);
        return res.key;
    }

    // ---------------------------------------------------------------
    // headMap / tailMap / subMap (возвращают копии)
    // ---------------------------------------------------------------

    /** Ключи строго меньше toKey. */
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    /** Ключи больше или равные fromKey. */
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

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

    // null вместо границы означает "без границы"
    private MySplayMap range(Integer from, boolean fromInc, Integer to, boolean toInc) {
        MySplayMap result = new MySplayMap();
        if (root == null) {
            return result;
        }
        for (Node n = minNode(root); n != null; n = successor(n)) {
            if (to != null && (n.key > to || (n.key == to.intValue() && !toInc))) {
                break;
            }
            boolean aboveFrom = from == null
                    || n.key > from
                    || (n.key == from.intValue() && fromInc);
            if (aboveFrom) {
                result.put(n.key, n.value);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------
    // toString: {1=a, 2=b, 3=c}
    // ---------------------------------------------------------------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        if (root != null) {
            for (Node n = minNode(root); n != null; n = successor(n)) {
                if (sb.length() > 1) {
                    sb.append(", ");
                }
                sb.append(n.key).append('=').append(n.value);
            }
        }
        sb.append('}');
        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Остальные методы интерфейсов (не обязательны по заданию)
    // ---------------------------------------------------------------

    @Override
    public Comparator<? super Integer> comparator() {
        return null; // естественный порядок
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
}
