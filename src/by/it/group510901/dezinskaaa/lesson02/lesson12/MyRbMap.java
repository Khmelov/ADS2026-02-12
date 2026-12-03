package by.it.group510901.dezinskaaa.lesson02.lesson12;

import java.util.*;
//красно-черное дерево, держ баланс на цветах, а не на высотах
//5 правил раскраски не дают дереву перекос, вставка/удаление чинят нарушения
public class MyRbMap implements SortedMap<Integer, String> {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static final class Node {
        int key;
        String value;
        Node left, right, parent; //parent нужен чтобы ходить вверх при fixup
        boolean color; //цвет узла, новый всегда красный

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.color = RED; //нов узел красный, чтобы не ломать черную высоту
        }
    }

    private Node root;
    private int size;


    private static boolean isRed(Node n) { //null не красный
        return n != null && n.color == RED;
    }

    private static boolean isBlack(Node n) { //null считаем черным, упрощ ветки
        return n == null || n.color == BLACK;
    }



    private void rotateLeft(Node x) { //прав реб у подним наверх, х станов лев ребен у, сред дер перевеш к х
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

    private void rotateRight(Node x) { //левый поворот, симметр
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


    private void insertFixup(Node z) { // смотрим кто какого цвета и думаем о баланс
        //если отец красный перекрас или поворот, 3 случая
        while (z.parent != null && isRed(z.parent)) { //пока есть отец и он красный
            Node p = z.parent;
            Node g = p.parent; //дед точно есть, тк корень черный

            if (p == g.left) { //отец  лев ребенок деда
                Node u = g.right; //дядя
                if (isRed(u)) { //дядя красный перекрас, идем выше
                    p.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else { //дядя черный  повороты
                    if (z == p.right) { //зигзаг, сначала лев поворот
                        z = p;
                        rotateLeft(z);
                        p = z.parent;
                        g = p.parent;
                    }
                    p.color = BLACK; //прямая, перекрас + прав поворот
                    g.color = RED;
                    rotateRight(g);
                }
            } else { //симметр: отец — прав ребенок деда
                Node u = g.left;
                if (isRed(u)) { //дядя красный
                    p.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == p.left) { //зигзаг
                        z = p;
                        rotateRight(z);
                        p = z.parent;
                        g = p.parent;
                    }
                    p.color = BLACK; //прямая
                    g.color = RED;
                    rotateLeft(g);
                }
            }
        }
        root.color = BLACK; //корень всегда черный
    }


    private void transplant(Node u, Node v) { //постав поддер v на место u
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private Node minNode(Node n) { //самый левый
        while (n.left != null) n = n.left;
        return n;
    }

    private Node maxNode(Node n) { //самый правый
        while (n.right != null) n = n.right;
        return n;
    }

    private void deleteFixup(Node x, Node xParent) { //удалили черный  не хват черн на пути, 4 случая
        while (x != root && isBlack(x)) { //пока x не корень и черный
            if (xParent == null) break; //защита от некорректного состояния

            if (x == xParent.left) { //x лев ребенок
                Node w = xParent.right; //брат

                if (isRed(w)) { //случай 1: брат красный — поворот, свед к 2/3/4
                    w.color = BLACK;
                    xParent.color = RED;
                    rotateLeft(xParent);
                    w = xParent.right;
                }

                if (isBlack(w.left) && isBlack(w.right)) { //случай 2: оба реб брата черн — брат краснеет, идем выше
                    if (w != null) w.color = RED;
                    x = xParent;
                    xParent = x.parent;
                } else {
                    if (isBlack(w.right)) { //случай 3: дальн реб черн, ближ красн — поворот
                        if (w.left != null) w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = xParent.right;
                    }
                    w.color = xParent.color; //случай 4: дальн реб красн — перекрас + поворот
                    xParent.color = BLACK;
                    if (w.right != null) w.right.color = BLACK;
                    rotateLeft(xParent);
                    x = root;
                    xParent = null;
                }
            } else { //симметр: x — прав ребенок
                Node w = xParent.left;

                if (isRed(w)) { //случай 1
                    w.color = BLACK;
                    xParent.color = RED;
                    rotateRight(xParent);
                    w = xParent.left;
                }

                if (isBlack(w.left) && isBlack(w.right)) { //случай 2
                    if (w != null) w.color = RED;
                    x = xParent;
                    xParent = x.parent;
                } else {
                    if (isBlack(w.left)) { //случай 3
                        if (w.right != null) w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = xParent.left;
                    }
                    w.color = xParent.color; //случай 4
                    xParent.color = BLACK;
                    if (w.left != null) w.left.color = BLACK;
                    rotateRight(xParent);
                    x = root;
                    xParent = null;
                }
            }
        }
        if (x != null) x.color = BLACK; //x должен быть черным
    }

    private void deleteNode(Node z) { //удал по 3 случаям, потом fixup если удал черный
        Node y = z; //y — узел, который реально удаляем
        Node x; //x — узел, занявший место y
        Node xParent;
        boolean yOriginalColor = y.color; //цвет реально удаленного

        if (z.left == null) { //нет лев реб — ставим правого
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) { //нет прав реб — ставим левого
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else { //два реб — берем мин из прав поддер (преемника)
            y = minNode(z.right);
            yOriginalColor = y.color;
            x = y.right;

            if (y.parent == z) {
                xParent = y;
                // y остаётся на своём месте: y.right всё ещё x
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }

            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color; //y наследует цвет z
        }

        if (yOriginalColor == BLACK) { //удалили черный — чёрн высота нарушена
            deleteFixup(x, xParent);
        }
    }


    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() { //просто обнул корень
        root = null;
        size = 0;
    }

    @Override
    public String put(Integer key, String value) { //спуск как в BST, встав красн, потом fixup
        if (key == null) throw new NullPointerException("key == null");
        int k = key;

        if (root == null) { //пустое дерево — черный корень
            root = new Node(k, value);
            root.color = BLACK;
            size = 1;
            return null;
        }

        Node parent = null;
        Node cur = root;
        int cmp = 0;

        while (cur != null) { //идем вниз, запоминая родителя и последнее сравн
            parent = cur;
            cmp = Integer.compare(k, cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else { //ключ есть — обнов знач
                String old = cur.value;
                cur.value = value;
                return old;
            }
        }

        Node z = new Node(k, value);
        z.parent = parent;
        if (cmp < 0) parent.left = z; //цепляем по последнему cmp
        else parent.right = z;

        size++;
        insertFixup(z); //чиним нарушения
        return null;
    }

    @Override
    public String remove(Object key) { //проверка типа, find, deleteNode, size--, вернуть старое
        if (key == null) return null;
        if (!(key instanceof Integer)) return null;
        Node z = find((Integer) key);
        if (z == null) return null;

        String old = z.value;
        deleteNode(z);
        size--;
        return old;
    }

    @Override
    public String get(Object key) { //поиск по BST
        if (key == null) return null;
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) { //через find
        if (key == null) return false;
        if (!(key instanceof Integer)) return false;
        return find((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) { //обход всего дерева, O(n)
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null ? n.value == null : v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    private Node find(Integer key) { //сравн ключ и уход влев вправ пока не найдем
        Node n = root;
        int k = key;
        while (n != null) {
            int c = Integer.compare(k, n.key);
            if (c < 0) n = n.left;
            else if (c > 0) n = n.right;
            else return n;
        }
        return null;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { return null; }
    @Override public Comparator<? super Integer> comparator() { return null; } //null = естеств порядок

    // ---------- SortedMap ----------

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { //[from, to)
        MyRbMap m = new MyRbMap();
        copyRange(root, fromKey, true, toKey, false, m);
        return m;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) { //(-inf, to)
        MyRbMap m = new MyRbMap();
        copyRange(root, null, true, toKey, false, m);
        return m;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) { //[from, +inf)
        MyRbMap m = new MyRbMap();
        copyRange(root, fromKey, true, null, true, m);
        return m;
    }

    @Override
    public Integer firstKey() { //минимум, на пустом — искл
        if (root == null) throw new NoSuchElementException();
        return minNode(root).key;
    }

    @Override
    public Integer lastKey() { //максимум, на пустом — искл
        if (root == null) throw new NoSuchElementException();
        return maxNode(root).key;
    }

    private void copyRange(Node n,
                           Integer from, boolean fromInclusive,
                           Integer to, boolean toInclusive,
                           MyRbMap target) { //in-order обход, добавл ключи в диапазон
        if (n == null) return;
        copyRange(n.left, from, fromInclusive, to, toInclusive, target);

        boolean okFrom = true;
        if (from != null) {
            int c = Integer.compare(n.key, from);
            okFrom = fromInclusive ? c >= 0 : c > 0;
        }

        boolean okTo = true;
        if (to != null) {
            int c = Integer.compare(n.key, to);
            okTo = toInclusive ? c <= 0 : c < 0;
        }

        if (okFrom && okTo) {
            target.put(n.key, n.value);
        }

        copyRange(n.right, from, fromInclusive, to, toInclusive, target);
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