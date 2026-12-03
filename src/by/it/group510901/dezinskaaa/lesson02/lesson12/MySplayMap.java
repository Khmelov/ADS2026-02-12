package by.it.group510901.dezinskaaa.lesson02.lesson12;

import java.util.*;

//splay-дерево: обыч дер котор после кажд обращ к узл тащит этот уз в самый верх в корень

public class MySplayMap implements NavigableMap<Integer, String> {
    private static class Node {
        Integer key;
        String value;
        Node left, right, parent; //parent нужен для splay — ходим вверх

        Node(Integer k, String v) { key = k; value = v; }
    }

    private Node root;
    private int size;

    private void rotateLeft(Node x) { //прав реб у подним наверх, х станов лев ребен у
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

    private void rotateRight(Node x) { //лев поворот, симметр
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void splay(Node x) { //подним х в корень серией поворотов
        while (x.parent != null) {
            Node p = x.parent, g = p.parent;
            if (g == null) { //зиг: отец — корень, один поворот
                if (x == p.left) rotateRight(p); else rotateLeft(p);
            } else if (x == p.left && p == g.left) { //зиг-зиг (оба лев): снача дед, потом отец
                rotateRight(g); rotateRight(p);
            } else if (x == p.right && p == g.right) { //зиг-зиг (оба прав)
                rotateLeft(g); rotateLeft(p);
            } else if (x == p.right && p == g.left) { //зиг-заг: лев у отца, прав у деда
                rotateLeft(p); rotateRight(g);
            } else { //зиг-заг зеркальный
                rotateRight(p); rotateLeft(g);
            }
        }
    }

    // возвращ узел с ключ key, подним его (или последний посещ) в корень
    private Node findAndSplay(Integer key) {
        Node cur = root, last = null;
        while (cur != null) { //поиск как в BST
            last = cur;
            int c = key.compareTo(cur.key);
            if (c < 0) cur = cur.left;
            else if (c > 0) cur = cur.right;
            else { splay(cur); return cur; } //нашли — сразу splay
        }
        if (last != null) splay(last); //не нашли — splay последн посещ
        return null;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; } //просто обнул корень

    @Override
    public String get(Object key) { //поиск + splay
        Node n = findAndSplay((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) { return get(key) != null; } //через get

    @Override
    public String put(Integer key, String value) { //спуск как в BST, встав, потом splay
        if (root == null) { //пустое дерево — корень
            root = new Node(key, value);
            size++;
            return null;
        }
        Node cur = root, last = null;
        while (cur != null) { //идем вниз, запоминая последн
            last = cur;
            int c = key.compareTo(cur.key);
            if (c < 0) cur = cur.left;
            else if (c > 0) cur = cur.right;
            else { String old = cur.value; cur.value = value; splay(cur); return old; } //ключ есть — обнов и splay
        }
        Node z = new Node(key, value);
        int c = key.compareTo(last.key);
        z.parent = last;
        if (c < 0) last.left = z; else last.right = z; //цепляем по последн cmp
        size++;
        splay(z); //нов узел сразу в корень
        return null;
    }

    @Override
    public String remove(Object key) { //findAndSplay, отрезаем L и R, max из L в корень
        Node n = findAndSplay((Integer) key);
        if (n == null) return null;
        String old = n.value;
        Node L = n.left, R = n.right;
        if (L != null) L.parent = null;
        if (R != null) R.parent = null;
        if (L == null) { //нет лев поддер — корень R
            root = R;
        } else {
            // Максимум левого поддерева поднять в корень
            Node max = L;
            while (max.right != null) max = max.right;
            root = L;
            splay(max); //max в корне L, у него нет прав реб
            root.right = R;
            if (R != null) R.parent = root;
        }
        size--;
        return old;
    }

    @Override
    public boolean containsValue(Object value) { return containsValue(root, value); } //обход всего дерева, O(n)

    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null ? n.value == null : v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { return null; }
    @Override public Comparator<? super Integer> comparator() { return null; } //null = естеств порядок

    @Override public SortedMap<Integer, String> subMap(Integer a, Integer b) { //[a, b)
        MySplayMap m = new MySplayMap(); copyRange(root, a, true, b, false, m); return m;
    }
    @Override public SortedMap<Integer, String> headMap(Integer to) { //(-inf, to)
        MySplayMap m = new MySplayMap(); copyRange(root, null, true, to, false, m); return m;
    }
    @Override public SortedMap<Integer, String> tailMap(Integer from) { //[from, +inf)
        MySplayMap m = new MySplayMap(); copyRange(root, from, true, null, true, m); return m;
    }

    @Override public Integer firstKey() { if (root == null) throw new NoSuchElementException(); Node n = root; while (n.left != null) n = n.left; return n.key; } //самый лев
    @Override public Integer lastKey() { if (root == null) throw new NoSuchElementException(); Node n = root; while (n.right != null) n = n.right; return n.key; } //самый прав

    @Override public Map.Entry<Integer, String> lowerEntry(Integer k) { return null; }
    @Override public Map.Entry<Integer, String> floorEntry(Integer k) { return null; }
    @Override public Map.Entry<Integer, String> ceilingEntry(Integer k) { return null; }
    @Override public Map.Entry<Integer, String> higherEntry(Integer k) { return null; }
    @Override public Map.Entry<Integer, String> firstEntry() { return null; }
    @Override public Map.Entry<Integer, String> lastEntry() { return null; }
    @Override public Map.Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Map.Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }

    @Override
    public Integer lowerKey(Integer key) { //наиб ключ строго < key
        Integer best = null;
        Node n = root;
        while (n != null) {
            if (n.key < key) { best = n.key; n = n.right; } else n = n.left; //кандидат — пробуем больше справа
        }
        return best;
    }

    @Override
    public Integer floorKey(Integer key) { //наиб ключ <= key
        Integer best = null;
        Node n = root;
        while (n != null) {
            if (n.key <= key) { best = n.key; n = n.right; } else n = n.left;
        }
        return best;
    }

    @Override
    public Integer ceilingKey(Integer key) { //наим ключ >= key
        Integer best = null;
        Node n = root;
        while (n != null) {
            if (n.key >= key) { best = n.key; n = n.left; } else n = n.right; //кандидат — пробуем меньше слева
        }
        return best;
    }

    @Override
    public Integer higherKey(Integer key) { //наим ключ строго > key
        Integer best = null;
        Node n = root;
        while (n != null) {
            if (n.key > key) { best = n.key; n = n.left; } else n = n.right;
        }
        return best;
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer a, boolean ai, Integer b, boolean bi) { //с флагами вкл
        MySplayMap m = new MySplayMap(); copyRange(root, a, ai, b, bi, m); return m;
    }
    @Override
    public NavigableMap<Integer, String> headMap(Integer to, boolean inc) {
        MySplayMap m = new MySplayMap(); copyRange(root, null, true, to, inc, m); return m;
    }
    @Override
    public NavigableMap<Integer, String> tailMap(Integer from, boolean inc) {
        MySplayMap m = new MySplayMap(); copyRange(root, from, inc, null, true, m); return m;
    }

    private void copyRange(Node n, Integer from, boolean fi, Integer to, boolean ti, MySplayMap t) { //in-order обход, добавл ключи в диапазон
        if (n == null) return;
        copyRange(n.left, from, fi, to, ti, t);
        boolean okFrom = true;
        if (from != null) { int c = n.key.compareTo(from); okFrom = fi ? c >= 0 : c > 0; }
        boolean okTo = true;
        if (to != null) { int c = n.key.compareTo(to); okTo = ti ? c <= 0 : c < 0; }
        if (okFrom && okTo) t.put(n.key, n.value);
        copyRange(n.right, from, fi, to, ti, t);
    }

    @Override
    public String toString() { //обход апенд и убирает послед запят
        StringBuilder sb = new StringBuilder("{");
        append(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        return sb.append('}').toString();
    }

    private void append(Node n, StringBuilder sb) { //ключ по возраст (in-order)
        if (n == null) return;
        append(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        append(n.right, sb);
    }
}