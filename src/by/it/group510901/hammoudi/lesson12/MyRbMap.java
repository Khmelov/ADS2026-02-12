package by.it.group510901.hammoudi.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {

    // Узел красно-чёрного дерева
    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean red;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.red = true; // новый узел красный
        }
    }

    private Node root; // корень дерева
    private int size;  // количество элементов в Map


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
        return getNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    // Рекурсивный поиск значения в дереве.
    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (node.value == null ? value == null : node.value.equals(value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public String get(Object key) {
        Node n = getNode((Integer) key);
        return n == null ? null : n.value;
    }

    // Итеративный поиск узла по ключу.
    private Node getNode(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            // Искомый ключ меньше — идём в левое поддерево
            if (cmp < 0) cur = cur.left;
                // Искомый ключ больше — идём в правое поддерево
            else if (cmp > 0) cur = cur.right;
                // Ключ найден
            else return cur;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        Node y = null;      // родитель будущего нового узла
        Node x = root;      // текущий узел при спуске
        // Спускаемся по дереву до свободного места или до существующего ключа
        while (x != null) {
            y = x;
            int cmp = key.compareTo(x.key);
            if (cmp < 0) x = x.left;
            else if (cmp > 0) x = x.right;
            else {
                // Ключ уже существует: заменяем значение и возвращаем старое
                String old = x.value;
                x.value = value;
                return old;
            }
        }
        // Создаём новый узел и подвешиваем его к родителю y
        Node z = new Node(key, value);
        z.parent = y;
        if (y == null) {
            // Дерево было пустым — новый узел становится корнем
            root = z;
        } else {
            int cmp = key.compareTo(y.key);
            if (cmp < 0) y.left = z;
            else y.right = z;
        }
        z.left = null;
        z.right = null;
        z.red = true;

        size++;
        // Восстанавливаем свойства красно-чёрного дерева
        insertFixup(z);

        // Старого значения не было
        return null;
    }

    // Балансировка после вставки нового красного узла z.
    private void insertFixup(Node z) {
        // Пока нарушено свойство: красный узел не должен иметь красного родителя
        while (z.parent != null && z.parent.red) {

            // Родитель z — левый потомок деда
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right; // дядя

                // Случай 1: дядя красный — перекрашиваем и поднимаемся выше
                if (y != null && y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    // Случай 2: z — правый потомок, нужен малый левый поворот
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }

                    // Случай 3: перекраска и малый правый поворот
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateRight(z.parent.parent);
                }
            } else {
                // Симметричный случай: родитель z — правый потомок деда
                Node y = z.parent.parent.left; // дядя

                // Случай 1: дядя красный
                if (y != null && y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    // Случай 2: z — левый потомок, нужен малый правый поворот
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }

                    // Случай 3: перекраска и малый левый поворот
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateLeft(z.parent.parent);
                }
            }
        }

        // Корень всегда должен быть чёрным
        root.red = false;
    }

    // Малый левый поворот вокруг узла x.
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

    // Малый правый поворот вокруг узла x.
    private void rotateRight(Node x) {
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

    @Override
    public String remove(Object key) {
        Node z = getNode((Integer) key);
        if (z == null) return null;
        String removedValue = z.value;
        deleteNode(z);
        size--;
        return removedValue;
    }

    // Удаление узла z из красно-чёрного дерева.
    private void deleteNode(Node z) {
        Node y = z;              // узел, который фактически удаляется/перемещается
        Node x;                  // потомок y, который займёт его место
        Node xParent;            // родитель x (нужен при x == null)
        boolean yOriginalRed = y.red;

        // Случай: у z нет левого потомка
        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        }

        // Случай: у z нет правого потомка
        else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        }

        // Случай: у z есть оба потомка
        else {
            y = minimum(z.right);          // минимальный узел в правом поддереве
            yOriginalRed = y.red;
            x = y.right;

            if (y.parent == z) {
                xParent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }

            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }

        // Если удалённый/перемещённый узел был чёрным, нужно восстановить баланс
        if (!yOriginalRed) {
            deleteFixup(x, xParent);
        }
    }

    // Заменяет поддерево с корнем u на поддерево с корнем v.
    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;

        if (v != null) v.parent = u.parent;
    }

    // Поиск минимального узла в поддереве.
    private Node minimum(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // Восстановление свойств красно-чёрного дерева после удаления.
    // x — узел, который может быть «дважды чёрным»;
    // parent — его родитель (актуален, если x == null).
    private void deleteFixup(Node x, Node parent) {
        while (x != root && (x == null || !x.red)) {

            // x — левый потомок родителя
            if (x == parent.left) {
                Node w = parent.right; // брат

                // Случай 1: брат красный
                if (w != null && w.red) {
                    w.red = false;
                    parent.red = true;
                    rotateLeft(parent);
                    w = parent.right;
                }

                // Случай 2: оба потомка брата чёрные
                if (w == null || ((w.left == null || !w.left.red) && (w.right == null || !w.right.red))) {
                    if (w != null) w.red = true;
                    x = parent;
                    parent = x.parent;
                } else {
                    // Случай 3: правый потомок брата чёрный
                    if (w.right == null || !w.right.red) {
                        if (w.left != null) w.left.red = false;
                        w.red = true;
                        rotateRight(w);
                        w = parent.right;
                    }

                    // Случай 4: правый потомок брата красный
                    w.red = parent.red;
                    parent.red = false;
                    if (w.right != null) w.right.red = false;
                    rotateLeft(parent);

                    x = root;
                    parent = null;
                }
            } else {
                // Симметричный случай: x — правый потомок родителя
                Node w = parent.left; // брат

                // Случай 1: брат красный
                if (w != null && w.red) {
                    w.red = false;
                    parent.red = true;
                    rotateRight(parent);
                    w = parent.left;
                }

                // Случай 2: оба потомка брата чёрные
                if (w == null || ((w.right == null || !w.right.red) && (w.left == null || !w.left.red))) {
                    if (w != null) w.red = true;
                    x = parent;
                    parent = x.parent;
                } else {
                    // Случай 3: левый потомок брата чёрный
                    if (w.left == null || !w.left.red) {
                        if (w.right != null) w.right.red = false;
                        w.red = true;
                        rotateLeft(w);
                        w = parent.left;
                    }

                    // Случай 4: левый потомок брата красный
                    w.red = parent.red;
                    parent.red = false;
                    if (w.left != null) w.left.red = false;
                    rotateRight(parent);

                    x = root;
                    parent = null;
                }
            }
        }

        // Корень (или конечный x) должен быть чёрным
        if (x != null) x.red = false;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap map = new MyRbMap();
        // Собираем все ключи строго меньше toKey
        addToMap(root, map, null, toKey, true);
        return map;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap map = new MyRbMap();
        // Собираем все ключи, начиная с fromKey включительно
        addToMap(root, map, fromKey, null, false);
        return map;
    }

    // Симметричный обход дерева с копированием подходящих пар в новую map.
    // head == true  — копируем ключи < toKey;
    // head == false — копируем ключи >= fromKey.
    private void addToMap(Node node, MyRbMap map, Integer fromKey, Integer toKey, boolean head) {
        if (node == null) return;

        addToMap(node.left, map, fromKey, toKey, head);

        boolean include = true;

        if (head && toKey != null) {
            if (node.key.compareTo(toKey) >= 0) include = false;
        }

        if (!head && fromKey != null) {
            if (node.key.compareTo(fromKey) < 0) include = false;
        }

        if (include) {
            map.put(node.key, node.value);
        }

        addToMap(node.right, map, fromKey, toKey, head);
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();

        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();

        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);

        // Убираем лишнюю запятую и пробел после последнего элемента
        if (size > 0) sb.setLength(sb.length() - 2);

        sb.append("}");
        return sb.toString();
    }

    // Симметричный обход: вывод пар key=value по возрастанию ключей.
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }


    // Для натурального порядка comparator() возвращает null.
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    // Ниже операции, которые в данной реализации не поддерживаются.

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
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
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }
}