package by.it.group551001.romanov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;


public class MyRbMap implements SortedMap<Integer, String> {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        boolean color;
        Node left, right, parent;
    }

    private final Node NIL;
    private Node root;
    private int size;

    /** Создаёт пустую карту: инициализирует NIL и делает корнем NIL. */
    public MyRbMap() {
        NIL = new Node();
        NIL.color = BLACK;
        NIL.left = NIL.right = NIL.parent = NIL;
        root = NIL;
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        appendInOrder(root, sb);
        sb.append('}');
        return sb.toString();
    }

    /**
     * Вспомогательный: симметричный обход (левое поддерево -> узел -> правое).
     * Такой обход по BST даёт ключи в порядке возрастания.
     */
    private void appendInOrder(Node n, StringBuilder sb) {
        if (n == NIL) return;
        appendInOrder(n.left, sb);
        if (sb.length() > 1) {          // в строке уже есть что-то кроме "{"
            sb.append(", ");            // значит нужен разделитель
        }
        sb.append(n.key).append('=').append(n.value);
        appendInOrder(n.right, sb);
    }

    /**
     * put(key, value): добавляет пару. Если ключ уже есть, заменяет значение
     * и возвращает старое. Если ключа не было, возвращает null.
     * После вставки новый узел красный, и дерево может нарушить правила,
     * поэтому вызывается insertFixup.
     */
    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("null keys are not supported");

        // 1) Спускаемся вниз как в обычном двоичном дереве поиска
        Node parent = NIL;
        Node cur = root;
        while (cur != NIL) {
            parent = cur;
            if (key < cur.key) {
                cur = cur.left;
            } else if (key > cur.key) {
                cur = cur.right;
            } else {
                String old = cur.value;
                cur.value = value;
                return old;
            }
        }

        // 2) Создаём новый красный узел и подвешиваем к найденному родителю
        Node z = new Node();
        z.key = key;
        z.value = value;
        z.color = RED;
        z.left = z.right = NIL;
        z.parent = parent;

        if (parent == NIL) {
            root = z;                    // дерево было пустым
        } else if (key < parent.key) {
            parent.left = z;
        } else {
            parent.right = z;
        }
        size++;

        // 3) Восстанавливаем свойства красно-чёрного дерева
        insertFixup(z);
        return null;
    }

    /**
     * remove(key): удаляет пару по ключу, возвращает удалённое значение
     * (или null, если такого ключа не было).
     */
    @Override
    public String remove(Object key) {
        Node z = findNode(key);
        if (z == NIL) return null;
        String old = z.value;
        deleteNode(z);
        size--;
        return old;
    }

    /** get(key): возвращает значение по ключу или null, если ключа нет. */
    @Override
    public String get(Object key) {
        Node n = findNode(key);
        return n == NIL ? null : n.value;
    }

    /** containsKey(key): true, если ключ есть в карте. */
    @Override
    public boolean containsKey(Object key) {
        return findNode(key) != NIL;
    }

    /**
     * containsValue(value): true, если такое значение есть хотя бы у одного ключа.
     * Дерево упорядочено по ключам, поэтому приходится перебирать все узлы: O(n).
     */
    @Override
    public boolean containsValue(Object value) {
        return containsValueFrom(root, value);
    }

    /** Вспомогательный: обход поддерева в поисках значения. */
    private boolean containsValueFrom(Node n, Object value) {
        if (n == NIL) return false;
        boolean same = (value == null) ? n.value == null : value.equals(n.value);
        return same
                || containsValueFrom(n.left, value)
                || containsValueFrom(n.right, value);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = NIL;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * headMap(toKey): новая карта со всеми парами, у которых ключ СТРОГО меньше toKey.
     * Возвращается копия, а не view на исходную карту.
     */
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) throw new NullPointerException();
        MyRbMap result = new MyRbMap();
        collectHead(root, toKey, result);
        return result;
    }

    /** Вспомогательный для headMap: обходит только нужную часть дерева. */
    private void collectHead(Node n, int toKey, MyRbMap result) {
        if (n == NIL) return;
        collectHead(n.left, toKey, result);   // левые ключи меньше, обходим всегда
        if (n.key < toKey) {
            result.put(n.key, n.value);
            collectHead(n.right, toKey, result); // справа могут быть подходящие
        }
        // иначе вся правая часть >= toKey, её пропускаем
    }

    /**
     * tailMap(fromKey): новая карта со всеми парами, у которых ключ >= fromKey
     * (включая сам fromKey). Возвращается копия.
     */
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) throw new NullPointerException();
        MyRbMap result = new MyRbMap();
        collectTail(root, fromKey, result);
        return result;
    }

    /** Вспомогательный для tailMap: обходит только нужную часть дерева. */
    private void collectTail(Node n, int fromKey, MyRbMap result) {
        if (n == NIL) return;
        if (n.key >= fromKey) {
            collectTail(n.left, fromKey, result); // слева могут быть подходящие
            result.put(n.key, n.value);
        }
        // иначе левая часть меньше fromKey, её пропускаем
        collectTail(n.right, fromKey, result);    // правые ключи больше, обходим всегда
    }

    /** firstKey(): наименьший ключ (самый левый узел). Для пустой карты бросает исключение. */
    @Override
    public Integer firstKey() {
        if (root == NIL) throw new NoSuchElementException();
        return minimum(root).key;
    }

    /** lastKey(): наибольший ключ (самый правый узел). Для пустой карты бросает исключение. */
    @Override
    public Integer lastKey() {
        if (root == NIL) throw new NoSuchElementException();
        Node n = root;
        while (n.right != NIL) n = n.right;
        return n.key;
    }

    /**
     * findNode: ищет узел по ключу. Возвращает NIL, если не найден
     * или если передан не Integer.
     */
    private Node findNode(Object key) {
        if (!(key instanceof Integer)) return NIL;
        int k = (Integer) key;
        Node cur = root;
        while (cur != NIL) {
            if (k < cur.key) cur = cur.left;
            else if (k > cur.key) cur = cur.right;
            else return cur;
        }
        return NIL;
    }

    private Node minimum(Node n) {
        while (n.left != NIL) n = n.left;
        return n;
    }

    private void leftRotate(Node x) {
        Node y = x.right;
        x.right = y.left;                 // поддерево b переходит к x
        if (y.left != NIL) y.left.parent = x;
        y.parent = x.parent;              // y занимает место x у родителя
        if (x.parent == NIL) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rightRotate(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != NIL) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == NIL) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y;
        y.parent = x;
    }

    private void insertFixup(Node z) {
        while (z.parent.color == RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.color == RED) {
                    // Случай 1: дядя красный, перекрашивание
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // Случай 2: "излом", выпрямляем поворотом
                        z = z.parent;
                        leftRotate(z);
                    }
                    // Случай 3: поворот деда и перекраска
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rightRotate(z.parent.parent);
                }
            } else {
                // Зеркальные случаи (родитель справа от деда)
                Node uncle = z.parent.parent.left;
                if (uncle.color == RED) {
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rightRotate(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    leftRotate(z.parent.parent);
                }
            }
        }
        root.color = BLACK;   // корень всегда чёрный
    }

    /**
     * transplant(u, v): заменяет в дереве поддерево u поддеревом v
     * (меняет только ссылки родителя, детей u не трогает).
     */
    private void transplant(Node u, Node v) {
        if (u.parent == NIL) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        v.parent = u.parent;
    }

    private void deleteNode(Node z) {
        Node y = z;                    // узел, который реально удаляется или перемещается
        boolean yOriginalColor = y.color;
        Node x;                        // узел, который займёт место y

        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);      // преемник
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;         // преемник наследует цвет удаляемого
        }

        if (yOriginalColor == BLACK) {
            deleteFixup(x);
        }
    }

    private void deleteFixup(Node x) {
        while (x != root && x.color == BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right;                  // брат
                if (w.color == RED) {                     // Случай 1
                    w.color = BLACK;
                    x.parent.color = RED;
                    leftRotate(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == BLACK && w.right.color == BLACK) {
                    w.color = RED;                        // Случай 2
                    x = x.parent;
                } else {
                    if (w.right.color == BLACK) {         // Случай 3
                        w.left.color = BLACK;
                        w.color = RED;
                        rightRotate(w);
                        w = x.parent.right;
                    }
                    w.color = x.parent.color;             // Случай 4
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    leftRotate(x.parent);
                    x = root;                             // выходим из цикла
                }
            } else {
                // Зеркальные случаи (x справа от родителя)
                Node w = x.parent.left;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rightRotate(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == BLACK && w.left.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.left.color == BLACK) {
                        w.right.color = BLACK;
                        w.color = RED;
                        leftRotate(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.left.color = BLACK;
                    rightRotate(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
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