package by.it.group510901.maizervenia58.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;


public class MySplayMap implements NavigableMap<Integer, String> {

    // Узел дерева (parent нужен, чтобы поднимать узел вверх без рекурсии)
    private class Node {
        int key;
        String value;
        Node left, right, parent;

        Node(int key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    // поворот: x поднимается на место родителя
    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;
        if (p.left == x) { //правый поворот
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else { //левый поворот
            p.right = x.left;
            if (x.left != null) x.left.parent = p;
            x.left = p;
        }
        p.parent = x;
        x.parent = g;
        if (g == null) root = x;
        else if (g.left == p) g.left = x;
        else g.right = x;
    }

    // поднимаем x в корень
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

    // поиск; последний узел, до которого дошли, поднимаем в корень
    private Node find(int key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            if (key < cur.key) cur = cur.left;
            else if (key > cur.key) cur = cur.right;
            else break;
        }
        if (last != null) splay(last);
        return cur;
    }

    // самый маленький узел
    private Node first() {
        if (root == null) return null;
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur;
    }

    // следующий узел по возрастанию
    private Node next(Node node) {
        if (node.right != null) {
            Node cur = node.right;
            while (cur.left != null) cur = cur.left;
            return cur;
        }
        Node cur = node;
        Node p = node.parent;
        while (p != null && cur == p.right) {
            cur = p;
            p = p.parent;
        }
        return p;
    }

    // для lower/floor/ceiling/higher: найденный узел в корень и вернуть ключ
    private Integer keyOf(Node node) {
        if (node == null) return null;
        splay(node);
        return node.key;
    }

    // сравнение с учётом null
    private boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    // вывод в порядке возрастания ключей: {1=a, 2=b}
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        for (Node cur = first(); cur != null; cur = next(cur)) {
            if (sb.length() > 1) sb.append(", ");
            sb.append(cur.key).append("=").append(cur.value);
        }
        sb.append("}");
        return sb.toString();
    }

    // добавить пару, вернуть старое значение (или null)
    @Override
    public String put(Integer key, String value) {
        int k = key;
        Node cur = root;
        Node parent = null;
        while (cur != null) {
            parent = cur;
            if (k < cur.key) cur = cur.left;
            else if (k > cur.key) cur = cur.right;
            else {                           // ключ уже есть - меняем значение
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
        }
        Node node = new Node(k, value, parent);
        if (parent == null) root = node;
        else if (k < parent.key) parent.left = node;
        else parent.right = node;
        splay(node);
        size++;
        return null;
    }

    // удалить ключ, вернуть его значение (или null)
    @Override
    public String remove(Object key) {
        Node node = find((Integer) key);     // найденный узел уже в корне
        if (node == null) return null;
        String old = node.value;
        Node left = node.left;
        Node right = node.right;
        if (left == null) {
            root = right;
            if (right != null) right.parent = null;
        } else {
            // максимум левого поддерева в корень, к нему справа подвешиваем right
            left.parent = null;
            root = left;
            Node max = left;
            while (max.right != null) max = max.right;
            splay(max);
            root.right = right;
            if (right != null) right.parent = root;
        }
        size--;
        return old;
    }

    // значение по ключу (или null)
    @Override
    public String get(Object key) {
        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    // есть ли такой ключ
    @Override
    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    // есть ли такое значение (проходим все узлы)
    @Override
    public boolean containsValue(Object value) {
        for (Node cur = first(); cur != null; cur = next(cur)) {
            if (same(cur.value, value)) return true;
        }
        return false;
    }

    // количество элементов
    @Override
    public int size() {
        return size;
    }

    // очистить словарь
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // пустой ли словарь
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // новый словарь с ключами < toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        for (Node cur = first(); cur != null && cur.key < toKey; cur = next(cur)) {
            result.put(cur.key, cur.value);
        }
        return result;
    }

    // новый словарь с ключами >= fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        for (Node cur = first(); cur != null; cur = next(cur)) {
            if (cur.key >= fromKey) result.put(cur.key, cur.value);
        }
        return result;
    }

    // самый маленький ключ
    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node node = first();
        splay(node);
        return node.key;
    }

    // самый большой ключ
    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node node = root;
        while (node.right != null) node = node.right;
        splay(node);
        return node.key;
    }

    // наибольший ключ < key
    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root, best = null;
        while (cur != null) {
            if (cur.key < key) {
                best = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return keyOf(best);
    }

    // наибольший ключ <= key
    @Override
    public Integer floorKey(Integer key) {
        Node cur = root, best = null;
        while (cur != null) {
            if (cur.key <= key) {
                best = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return keyOf(best);
    }

    // наименьший ключ >= key
    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root, best = null;
        while (cur != null) {
            if (cur.key >= key) {
                best = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return keyOf(best);
    }

    // наименьший ключ > key
    @Override
    public Integer higherKey(Integer key) {
        Node cur = root, best = null;
        while (cur != null) {
            if (cur.key > key) {
                best = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return keyOf(best);
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> firstEntry() { return null; }
    @Override public Entry<Integer, String> lastEntry() { return null; }
    @Override public Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { return null; }
    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { return null; }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}
