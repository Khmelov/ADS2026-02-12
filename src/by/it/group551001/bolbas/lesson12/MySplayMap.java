package by.it.group551001.bolbas.lesson12;

import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MySplayMap implements NavigableMap<Integer, String> {

    // ==================== Узел splay-дерева ====================
    private static class Node {
        int key;
        String value;
        Node left, right, parent;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    public MySplayMap() {
        this.root = null;
        this.size = 0;
    }

    // ==================== Повороты и splay ====================
    private void rotateLeft(Node x) {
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

    private void rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == null) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y;
        y.parent = x;
    }

    // Splay: поднимаем узел x в корень
    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;

            if (g == null) {
                // Zig: x — ребёнок корня
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else if (x == p.left && p == g.left) {
                // Zig-zig (левый-левый)
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                // Zig-zig (правый-правый)
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                // Zig-zag (левый-правый)
                rotateLeft(p);
                rotateRight(g);
            } else {
                // Zig-zag (правый-левый)
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }

    // ==================== Поиск с splay ====================
    // Возвращает узел с ключом key или последний посещённый (если ключа нет).
    // После вызова key (или ближайший) — в корне.
    private Node splaySearch(int key) {
        Node current = root;
        Node last = null;

        while (current != null) {
            last = current;
            if (key < current.key) current = current.left;
            else if (key > current.key) current = current.right;
            else {
                splay(current);
                return root;
            }
        }
        if (last != null) splay(last);
        return root;
    }

    // Находит узел по ключу (без splay)
    private Node findNode(int key) {
        Node current = root;
        while (current != null) {
            if (key < current.key) current = current.left;
            else if (key > current.key) current = current.right;
            else return current;
        }
        return null;
    }

    // ==================== put ====================
    @Override
    public String put(Integer key, String value) {
        Objects.requireNonNull(key, "Key cannot be null");

        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }

        // Ищем ключ; после splaySearch корень — ближайший к key
        splaySearch(key);

        if (root.key == key) {
            String old = root.value;
            root.value = value;
            return old;
        }

        // Вставляем новый узел как корень
        Node newNode = new Node(key, value);
        if (key < root.key) {
            newNode.left = root.left;
            if (root.left != null) root.left.parent = newNode;
            newNode.right = root;
            root.left = null;
            root.parent = newNode;
        } else {
            newNode.right = root.right;
            if (root.right != null) root.right.parent = newNode;
            newNode.left = root;
            root.right = null;
            root.parent = newNode;
        }
        root = newNode;
        size++;
        return null;
    }

    // ==================== get ====================
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node n = findNode(k);
        if (n == null) {
            // splay ближайшего — полезно для дальнейших операций
            splaySearch(k);
            return null;
        }
        splay(n);
        return root.value;
    }

    // ==================== containsKey ====================
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return findNode((Integer) key) != null;
    }

    // ==================== containsValue ====================
    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        if (Objects.equals(n.value, value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
    }

    // ==================== remove ====================
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;

        Node n = findNode(k);
        if (n == null) return null;

        String old = n.value;
        splay(n); // теперь удаляемый узел — в корне

        Node leftSub = root.left;
        Node rightSub = root.right;
        if (leftSub != null) leftSub.parent = null;
        if (rightSub != null) rightSub.parent = null;

        if (leftSub == null) {
            root = rightSub;
        } else {
            // Максимум в левом поддереве — новый корень
            Node maxLeft = leftSub;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            splay(maxLeft); // maxLeft — корень левого поддерева (без правого ребёнка)
            maxLeft.right = rightSub;
            if (rightSub != null) rightSub.parent = maxLeft;
            root = maxLeft;
        }

        size--;
        return old;
    }

    // ==================== size / isEmpty / clear ====================
    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // ==================== firstKey / lastKey ====================
    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException("Map is empty");
        Node n = root;
        while (n.left != null) n = n.left;
        splay(n);
        return root.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException("Map is empty");
        Node n = root;
        while (n.right != null) n = n.right;
        splay(n);
        return root.key;
    }

    // ==================== lowerKey / floorKey / ceilingKey / higherKey ====================
    // lowerKey: наибольший ключ < key
    @Override
    public Integer lowerKey(Integer key) {
        Objects.requireNonNull(key);
        Node result = null;
        Node current = root;
        while (current != null) {
            if (current.key < key) {
                result = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        return result == null ? null : result.key;
    }

    // floorKey: наибольший ключ <= key
    @Override
    public Integer floorKey(Integer key) {
        Objects.requireNonNull(key);
        Node result = null;
        Node current = root;
        while (current != null) {
            if (current.key <= key) {
                result = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        return result == null ? null : result.key;
    }

    // ceilingKey: наименьший ключ >= key
    @Override
    public Integer ceilingKey(Integer key) {
        Objects.requireNonNull(key);
        Node result = null;
        Node current = root;
        while (current != null) {
            if (current.key >= key) {
                result = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return result == null ? null : result.key;
    }

    // higherKey: наименьший ключ > key
    @Override
    public Integer higherKey(Integer key) {
        Objects.requireNonNull(key);
        Node result = null;
        Node current = root;
        while (current != null) {
            if (current.key > key) {
                result = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return result == null ? null : result.key;
    }

    // ==================== headMap / tailMap ====================
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        headMapHelper(root, toKey, inclusive, result);
        return result;
    }

    private void headMapHelper(Node n, int toKey, boolean inclusive, MySplayMap result) {
        if (n == null) return;
        boolean inRange = inclusive ? n.key <= toKey : n.key < toKey;
        if (inRange) {
            headMapHelper(n.left, toKey, inclusive, result);
            result.put(n.key, n.value);
            headMapHelper(n.right, toKey, inclusive, result);
        } else {
            headMapHelper(n.left, toKey, inclusive, result);
        }
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        tailMapHelper(root, fromKey, inclusive, result);
        return result;
    }

    private void tailMapHelper(Node n, int fromKey, boolean inclusive, MySplayMap result) {
        if (n == null) return;
        boolean inRange = inclusive ? n.key >= fromKey : n.key > fromKey;
        if (inRange) {
            tailMapHelper(n.left, fromKey, inclusive, result);
            result.put(n.key, n.value);
            tailMapHelper(n.right, fromKey, inclusive, result);
        } else {
            tailMapHelper(n.right, fromKey, inclusive, result);
        }
    }

    // ==================== toString ====================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append("=").append(n.value).append(", ");
        inOrder(n.right, sb);
    }

    // ==================== Заглушки для NavigableMap ====================
    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        Integer k = lowerKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        Integer k = floorKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        Integer k = ceilingKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        Integer k = higherKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public Entry<Integer, String> firstEntry() {
        if (isEmpty()) return null;
        return new SimpleEntry(firstKey(), get(firstKey()));
    }

    @Override
    public Entry<Integer, String> lastEntry() {
        if (isEmpty()) return null;
        return new SimpleEntry(lastKey(), get(lastKey()));
    }

    @Override
    public Entry<Integer, String> pollFirstEntry() {
        if (isEmpty()) return null;
        Entry<Integer, String> e = firstEntry();
        remove(e.getKey());
        return e;
    }

    @Override
    public Entry<Integer, String> pollLastEntry() {
        if (isEmpty()) return null;
        Entry<Integer, String> e = lastEntry();
        remove(e.getKey());
        return e;
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public java.util.NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public java.util.NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        MySplayMap result = new MySplayMap();
        subMapHelper(root, fromKey, fromInclusive, toKey, toInclusive, result);
        return result;
    }

    private void subMapHelper(Node n, int from, boolean fromInc, int to, boolean toInc,
                              MySplayMap result) {
        if (n == null) return;
        boolean leftOk = fromInc ? n.key >= from : n.key > from;
        boolean rightOk = toInc ? n.key <= to : n.key < to;

        if (leftOk && rightOk) {
            subMapHelper(n.left, from, fromInc, to, toInc, result);
            result.put(n.key, n.value);
            subMapHelper(n.right, from, fromInc, to, toInc, result);
        } else if (!leftOk) {
            subMapHelper(n.right, from, fromInc, to, toInc, result);
        } else {
            subMapHelper(n.left, from, fromInc, to, toInc, result);
        }
    }

    @Override
    public java.util.SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null; // натуральный порядок
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public java.util.Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    // Простая реализация Entry для возврата из *Entry методов
    private static class SimpleEntry implements Entry<Integer, String> {
        private final Integer key;
        private String value;

        SimpleEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override public Integer getKey() { return key; }
        @Override public String getValue() { return value; }
        @Override public String setValue(String v) {
            String old = value;
            value = v;
            return old;
        }

        @Override public String toString() { return key + "=" + value; }
        @Override public boolean equals(Object o) {
            if (!(o instanceof Entry)) return false;
            Entry<?, ?> e = (Entry<?, ?>) o;
            return Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }
        @Override public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }
    }
}
