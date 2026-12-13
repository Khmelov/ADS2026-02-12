package by.it.group551001.kuzminich.lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;
    //  SPLAY
    //  Ищет key и поднимает на место корня найденный узел
    //  Если ключа нет, в корень поднимается последний узел на пути поиска
    private static Node splay(Node t, int key) {
        if (t == null) return null;
        Node header = new Node(0, null); // временный "хозяин" двух вспомогательных деревьев
        Node l = header, r = header;     // l собирает дерево "меньших", r дерево "больших"

        while (true) {
            if (key < t.key) {
                if (t.left == null) break;
                if (key < t.left.key) {          // zig-zig: поворот вправо
                    Node y = t.left;
                    t.left = y.right;
                    y.right = t;
                    t = y;
                    if (t.left == null) break;
                }
                r.left = t;                      // t и его правая часть уходят в дерево "больших"
                r = t;
                t = t.left;
            } else if (key > t.key) {
                if (t.right == null) break;
                if (key > t.right.key) {         // zig-zig: поворот влево
                    Node y = t.right;
                    t.right = y.left;
                    y.left = t;
                    t = y;
                    if (t.right == null) break;
                }
                l.right = t;                     // t и его левая часть уходят в дерево "меньших"
                l = t;
                t = t.right;
            } else {
                break;                           // нашли
            }
        }
        // сборка: детей найденного узла вешаем на хвосты, а оба дерева делаем его детьми
        l.right = t.left;
        r.left = t.right;
        t.left = header.right;
        t.right = header.left;
        return t;
    }

    private Node[] inOrder() {
        Node[] res = new Node[size];
        int i = 0;
        Node cur = root;
        while (cur != null) {
            if (cur.left == null) {
                res[i++] = cur;
                cur = cur.right;
            } else {
                Node pre = cur.left;
                while (pre.right != null && pre.right != cur) pre = pre.right;
                if (pre.right == null) {
                    pre.right = cur;
                    cur = cur.left;
                } else {
                    pre.right = null;
                    res[i++] = cur;
                    cur = cur.right;
                }
            }
        }
        return res;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        Node[] nodes = inOrder();
        for (int i = 0; i < nodes.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(nodes[i].key).append("=").append(nodes[i].value);
        }
        return sb.append("}").toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        int k = key;
        if (root == null) {
            root = new Node(k, value);
            size = 1;
            return null;
        }
        root = splay(root, k);
        if (root.key == k) {
            String old = root.value;
            root.value = value;
            return old;
        }
        Node n = new Node(k, value);
        if (k < root.key) {
            n.right = root;
            n.left = root.left;
            root.left = null;
        } else {
            n.left = root;
            n.right = root.right;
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
        String old = root.value;
        if (root.left == null) {
            root = root.right;
        } else {
            Node rightPart = root.right;
            // k больше всех ключей слева, поэтому в корень поднимется максимум левой части,
            // и у него не будет правого ребёнка
            root = splay(root.left, k);
            root.right = rightPart;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer) || root == null) return null;
        int k = (Integer) key;
        root = splay(root, k);
        return root.key == k ? root.value : null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer) || root == null) return false;
        int k = (Integer) key;
        root = splay(root, k);
        return root.key == k;
    }

    @Override
    public boolean containsValue(Object value) {
        Node[] nodes = inOrder();
        for (Node n : nodes) {
            if (Objects.equals(n.value, value)) return true;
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

    private MySplayMap range(Integer from, boolean fromInc, Integer to, boolean toInc) {
        MySplayMap res = new MySplayMap();
        Node[] nodes = inOrder();
        for (Node n : nodes) {
            if (from != null) {
                int f = from;
                if (n.key < f || (n.key == f && !fromInc)) continue;
            }
            if (to != null) {
                int t = to;
                if (n.key > t || (n.key == t && !toInc)) break;
            }
            res.put(n.key, n.value);
        }
        return res;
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
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        return range(null, false, toKey, inclusive);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        return range(fromKey, inclusive, null, false);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return range(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        return range(fromKey, fromInclusive, toKey, toInclusive);
    }


    private Integer maxOf(Node sub) {
        if (sub == null) return null;
        Node n = sub;
        while (n.right != null) n = n.right;
        root = splay(root, n.key);
        return n.key;
    }

    private Integer minOf(Node sub) {
        if (sub == null) return null;
        Node n = sub;
        while (n.left != null) n = n.left;
        root = splay(root, n.key);
        return n.key;
    }

    @Override
    public Integer lowerKey(Integer key) {          // наибольший ключ строго меньше key
        if (root == null) return null;
        int k = key;
        root = splay(root, k);
        if (root.key < k) return root.key;
        return maxOf(root.left);
    }

    @Override
    public Integer floorKey(Integer key) {          // наибольший ключ <= key
        if (root == null) return null;
        int k = key;
        root = splay(root, k);
        if (root.key <= k) return root.key;
        return maxOf(root.left);
    }

    @Override
    public Integer ceilingKey(Integer key) {        // наименьший ключ >= key
        if (root == null) return null;
        int k = key;
        root = splay(root, k);
        if (root.key >= k) return root.key;
        return minOf(root.right);
    }

    @Override
    public Integer higherKey(Integer key) {         // наименьший ключ строго больше key
        if (root == null) return null;
        int k = key;
        root = splay(root, k);
        if (root.key > k) return root.key;
        return minOf(root.right);
    }


    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Map.Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
