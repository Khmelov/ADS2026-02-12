package by.it.group510902.gordeev.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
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

    private static class Entry implements Map.Entry<Integer, String> {
        private final Integer key;
        private final String value;

        Entry(int key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Integer getKey() {
            return key;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String setValue(String v) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return key.equals(e.getKey())
                    && (value == null ? e.getValue() == null : value.equals(e.getValue()));
        }

        @Override
        public int hashCode() {
            return key.hashCode() ^ (value == null ? 0 : value.hashCode());
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }

    private Node root;
    private int size;


    /**
     * Выносит в корень узел с ключом key. Если такого ключа нет, в корне окажется
     * последний посещённый узел: ближайший сверху или снизу (предшественник или преемник)
     */
    private void splay(int key) {
        if (root == null) {
            return;
        }
        Node header = new Node(0, null);   // временный узел для левого и правого деревьев
        Node l = header;
        Node r = header;
        Node t = root;
        while (true) {
            if (key < t.key) {
                if (t.left == null) {
                    break;
                }
                if (key < t.left.key) {            // zig-zig: поворот вправо
                    Node y = t.left;
                    t.left = y.right;
                    y.right = t;
                    t = y;
                    if (t.left == null) {
                        break;
                    }
                }
                r.left = t;                         // привязываем t к правому дереву
                r = t;
                t = t.left;
            } else if (key > t.key) {
                if (t.right == null) {
                    break;
                }
                if (key > t.right.key) {           // zig-zig: поворот влево
                    Node y = t.right;
                    t.right = y.left;
                    y.left = t;
                    t = y;
                    if (t.right == null) {
                        break;
                    }
                }
                l.right = t;                        // привязываем t к левому дереву
                l = t;
                t = t.right;
            } else {
                break;
            }
        }
        l.right = t.left;                           // собираем дерево обратно
        r.left = t.right;
        t.left = header.right;
        t.right = header.left;
        root = t;
    }

    private static Node minNode(Node n) {
        if (n == null) {
            return null;
        }
        while (n.left != null) {
            n = n.left;
        }
        return n;
    }

    private static Node maxNode(Node n) {
        if (n == null) {
            return null;
        }
        while (n.right != null) {
            n = n.right;
        }
        return n;
    }

    private Node[] inorder() {
        Node[] res = new Node[size];
        int i = 0;
        Node cur = root;
        while (cur != null) {
            if (cur.left == null) {
                res[i++] = cur;
                cur = cur.right;
            } else {
                Node pre = cur.left;
                while (pre.right != null && pre.right != cur) {
                    pre = pre.right;
                }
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

    private static Entry entryOf(Node n) {
        return n == null ? null : new Entry(n.key, n.value);
    }

    private static Integer keyOf(Node n) {
        return n == null ? null : n.key;
    }

    // ---------- обязательные методы ----------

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

    @Override
    public boolean containsKey(Object key) {
        int k = (Integer) key;                    // null -> NPE, чужой тип -> ClassCastException
        splay(k);
        return root != null && root.key == k;
    }

    @Override
    public String get(Object key) {
        int k = (Integer) key;
        splay(k);
        return (root != null && root.key == k) ? root.value : null;
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node n : inorder()) {
            if (n.value == value || (value != null && value.equals(n.value))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String put(Integer key, String value) {
        int k = key;                              // null -> NPE, как в TreeMap
        if (root == null) {
            root = new Node(k, value);
            size = 1;
            return null;
        }
        splay(k);
        if (root.key == k) {
            String old = root.value;
            root.value = value;
            return old;
        }
        Node n = new Node(k, value);
        if (k < root.key) {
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
            splay(k);                             // k больше всех ключей слева: максимум уходит в корень
            root.right = rightPart;               // у него нет правого потомка, подвешиваем правую часть
        }
        size--;
        return old;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        int k = minNode(root).key;
        splay(k);
        return k;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        int k = maxNode(root).key;
        splay(k);
        return k;
    }

    //навигация: lower / floor / ceiling / higher
    // После splay(key) в корне либо сам ключ, либо его ближайший сосед сверху или снизу.
    // Второго соседа ищем в соответствующем поддереве корня

    private Node lowerNode(int key) {
        if (root == null) {
            return null;
        }
        splay(key);
        return root.key < key ? root : maxNode(root.left);
    }

    private Node floorNode(int key) {
        if (root == null) {
            return null;
        }
        splay(key);
        return root.key <= key ? root : maxNode(root.left);
    }

    private Node ceilingNode(int key) {
        if (root == null) {
            return null;
        }
        splay(key);
        return root.key >= key ? root : minNode(root.right);
    }

    private Node higherNode(int key) {
        if (root == null) {
            return null;
        }
        splay(key);
        return root.key > key ? root : minNode(root.right);
    }

    @Override
    public Integer lowerKey(Integer key) {
        return keyOf(lowerNode(key));
    }

    @Override
    public Integer floorKey(Integer key) {
        return keyOf(floorNode(key));
    }

    @Override
    public Integer ceilingKey(Integer key) {
        return keyOf(ceilingNode(key));
    }

    @Override
    public Integer higherKey(Integer key) {
        return keyOf(higherNode(key));
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        return entryOf(lowerNode(key));
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        return entryOf(floorNode(key));
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        return entryOf(ceilingNode(key));
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        return entryOf(higherNode(key));
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        if (root == null) {
            return null;
        }
        splay(minNode(root).key);
        return entryOf(root);
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        if (root == null) {
            return null;
        }
        splay(maxNode(root).key);
        return entryOf(root);
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        Map.Entry<Integer, String> e = firstEntry();
        if (e != null) {
            remove(e.getKey());
        }
        return e;
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        Map.Entry<Integer, String> e = lastEntry();
        if (e != null) {
            remove(e.getKey());
        }
        return e;
    }

    //диапазоны: независимые копии

    private MySplayMap copyRange(boolean hasFrom, int from, boolean fromInc,
                                 boolean hasTo, int to, boolean toInc) {
        MySplayMap result = new MySplayMap();
        for (Node n : inorder()) {
            if (hasFrom && (n.key < from || (n.key == from && !fromInc))) {
                continue;
            }
            if (hasTo && (n.key > to || (n.key == to && !toInc))) {
                break;                            // обход идёт по возрастанию, дальше только больше
            }
            result.put(n.key, n.value);
        }
        return result;
    }

    /** Ключи строго меньше toKey. */
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return copyRange(false, 0, false, true, toKey, false);
    }

    /** Ключи больше или равные fromKey. */
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return copyRange(true, fromKey, true, false, 0, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        return copyRange(false, 0, false, true, toKey, inclusive);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        return copyRange(true, fromKey, inclusive, false, 0, false);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        int from = fromKey;
        int to = toKey;
        if (from > to) {
            throw new IllegalArgumentException("fromKey > toKey");
        }
        return copyRange(true, from, fromInclusive, true, to, toInclusive);
    }

    // ---------- toString: по возрастанию ключей, формат {k=v, k=v} ----------

    @Override
    public String toString() {
        if (size == 0) {
            return "{}";
        }
        Node[] nodes = inorder();
        String result = "{";
        for (int i = 0; i < nodes.length; i++) {
            if (i > 0) {
                result += ", ";
            }
            result += nodes[i].key + "=" + nodes[i].value;
        }
        return result + "}";
    }

    //остальные методы Map / SortedMap / NavigableMap

    @Override
    public Comparator<? super Integer> comparator() {
        return null;                              // естественный порядок
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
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
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public java.util.NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    //для демонстрации на защите

    /** Ключ в корне: показывает, что последний использованный ключ поднимается наверх. */
    public Integer rootKey() {
        return root == null ? null : root.key;
    }
}