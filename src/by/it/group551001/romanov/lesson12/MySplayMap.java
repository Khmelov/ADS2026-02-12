package by.it.group551001.romanov.lesson12;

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
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private interface Visitor {
        void visit(Node n);
    }

    private Node root;
    private int size;

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("{");
        inOrder(new Visitor() {
            @Override
            public void visit(Node n) {
                if (sb.length() > 1) sb.append(", ");   // уже есть что-то кроме "{" -> нужен разделитель
                sb.append(n.key).append('=').append(n.value);
            }
        });
        sb.append('}');
        return sb.toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("null keys are not supported");

        if (root == null) {                 // дерево пустое: новый узел становится корнем
            root = new Node(key, value);
            size = 1;
            return null;
        }

        splay(key);                         // в корне теперь key или ближайший к нему ключ

        if (key == root.key) {              // ключ уже был: меняем значение
            String old = root.value;
            root.value = value;
            return old;
        }

        Node n = new Node(key, value);
        if (key < root.key) {               // старый корень и его правая часть больше key
            n.left = root.left;
            n.right = root;
            root.left = null;
        } else {                            // старый корень и его левая часть меньше key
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

        splay(k);
        if (root.key != k) return null;     // ключа нет

        String old = root.value;
        if (root.left == null) {
            root = root.right;              // слева пусто: правое поддерево и есть новое дерево
        } else {
            Node rightPart = root.right;
            root = root.left;               // берём левое поддерево
            splay(k);                       // k больше всех ключей слева -> его максимум станет корнем
            // (без правого ребёнка)
            root.right = rightPart;         // присоединяем правую часть
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer) || root == null) return null;
        int k = (Integer) key;
        splay(k);
        return root.key == k ? root.value : null;
    }

    /** containsKey(key): true, если ключ есть в карте. */
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer) || root == null) return false;
        int k = (Integer) key;
        splay(k);
        return root.key == k;
    }

    /** containsValue(value): true, если значение есть хотя бы у одного ключа. Полный обход: O(n). */
    @Override
    public boolean containsValue(final Object value) {
        final boolean[] found = {false};
        inOrder(new Visitor() {
            @Override
            public void visit(Node n) {
                if (value == null ? n.value == null : value.equals(n.value)) found[0] = true;
            }
        });
        return found[0];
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

    /** headMap(toKey): копия карты с ключами < toKey. */
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) throw new NullPointerException();
        return copyRange(null, toKey);
    }

    /** tailMap(fromKey): копия карты с ключами >= fromKey. */
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) throw new NullPointerException();
        return copyRange(fromKey, null);
    }

    /** firstKey(): наименьший ключ; для пустой карты бросает NoSuchElementException. */
    @Override
    public Integer firstKey() {
        Node n = minOf(root);
        if (n == null) throw new NoSuchElementException();
        splay(n.key);                       // как и любое обращение, поднимаем узел в корень
        return n.key;
    }

    /** lastKey(): наибольший ключ; для пустой карты бросает NoSuchElementException. */
    @Override
    public Integer lastKey() {
        Node n = maxOf(root);
        if (n == null) throw new NoSuchElementException();
        splay(n.key);
        return n.key;
    }

    /**
     * lowerKey(key): наибольший ключ, СТРОГО меньший key (или null).
     * После splay(key) в корне либо подходящий ключ, либо ближайший больший;
     * тогда ответ - максимум левого поддерева.
     */
    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) throw new NullPointerException();
        if (root == null) return null;
        splay(key);
        if (root.key < key) return root.key;
        Node n = maxOf(root.left);
        return n == null ? null : n.key;
    }

    /** floorKey(key): наибольший ключ, <= key (или null). */
    @Override
    public Integer floorKey(Integer key) {
        if (key == null) throw new NullPointerException();
        if (root == null) return null;
        splay(key);
        if (root.key <= key) return root.key;
        Node n = maxOf(root.left);
        return n == null ? null : n.key;
    }

    /**
     * ceilingKey(key): наименьший ключ, больший ИЛИ РАВНЫЙ key (или null).
     * Зеркально lowerKey: если корень меньше key, ответ - минимум правого поддерева.
     */
    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) throw new NullPointerException();
        if (root == null) return null;
        splay(key);
        if (root.key >= key) return root.key;
        Node n = minOf(root.right);
        return n == null ? null : n.key;
    }

    /** higherKey(key): наименьший ключ, СТРОГО больший key (или null). */
    @Override
    public Integer higherKey(Integer key) {
        if (key == null) throw new NullPointerException();
        if (root == null) return null;
        splay(key);
        if (root.key > key) return root.key;
        Node n = minOf(root.right);
        return n == null ? null : n.key;
    }

    private void splay(int key) {
        if (root == null) return;

        Node header = new Node(0, null);   // временный "якорь": header.right - левое дерево, header.left - правое
        Node l = header, r = header;
        Node t = root;

        while (true) {
            if (key < t.key) {
                if (t.left == null) break;                   // идти дальше некуда
                if (key < t.left.key) {                      // zig-zig: поворот вправо
                    Node y = t.left;
                    t.left = y.right;
                    y.right = t;
                    t = y;
                    if (t.left == null) break;
                }
                r.left = t;                                  // t и его правое поддерево > key
                r = t;
                t = t.left;
            } else if (key > t.key) {
                if (t.right == null) break;
                if (key > t.right.key) {                     // zig-zig: поворот влево
                    Node y = t.right;
                    t.right = y.left;
                    y.left = t;
                    t = y;
                    if (t.right == null) break;
                }
                l.right = t;                                 // t и его левое поддерево < key
                l = t;
                t = t.right;
            } else {
                break;                                       // нашли точное совпадение
            }
        }

        // Сборка: детей t передаём вспомогательным деревьям, а их самих делаем детьми t
        l.right = t.left;
        r.left = t.right;
        t.left = header.right;
        t.right = header.left;
        root = t;
    }

    /** minOf: самый левый узел поддерева n (null, если n == null). */
    private Node minOf(Node n) {
        if (n == null) return null;
        while (n.left != null) n = n.left;
        return n;
    }

    /** maxOf: самый правый узел поддерева n (null, если n == null). */
    private Node maxOf(Node n) {
        if (n == null) return null;
        while (n.right != null) n = n.right;
        return n;
    }

    private void inOrder(Visitor v) {
        Node cur = root;
        while (cur != null) {
            if (cur.left == null) {
                v.visit(cur);
                cur = cur.right;
            } else {
                Node pred = cur.left;                       // ищем предшественника cur
                while (pred.right != null && pred.right != cur) pred = pred.right;
                if (pred.right == null) {                   // первый заход: ставим "нить", идём влево
                    pred.right = cur;
                    cur = cur.left;
                } else {                                    // второй заход: убираем нить, посещаем cur
                    pred.right = null;
                    v.visit(cur);
                    cur = cur.right;
                }
            }
        }
    }

    /**
     * copyRange: новая карта с ключами из диапазона [from, to).
     * null означает "без ограничения с этой стороны".
     */
    private MySplayMap copyRange(final Integer from, final Integer to) {
        final MySplayMap result = new MySplayMap();
        inOrder(new Visitor() {
            @Override
            public void visit(Node n) {
                if ((from == null || n.key >= from) && (to == null || n.key < to)) {
                    result.put(n.key, n.value);
                }
            }
        });
        return result;
    }

    @Override public Comparator<? super Integer> comparator() { return null; } // null = естественный порядок

    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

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

    @Override public NavigableMap<Integer, String> subMap(Integer a, boolean ai, Integer b, boolean bi) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
}