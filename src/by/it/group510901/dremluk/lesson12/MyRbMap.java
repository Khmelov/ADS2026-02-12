package by.it.group510901.dremluk.lesson12;

import java.util.SortedMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Comparator;
import java.util.Set;
import java.util.Collection;

public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean red;
        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.red = true;
        }
    }

    private Node root;
    private int size;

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
    public boolean containsKey(Object key) { //есть ли ключ
        return getNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) { //есть ли значение
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) { //рекурсивный поиск значения
        if (node == null) return false;
        if (node.value == null ? value == null : node.value.equals(value)) return true; //нашли
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value); //в поддеревьях
    }

    @Override
    public String get(Object key) {
        Node n = getNode((Integer) key);
        return n == null ? null : n.value;
    }

    private Node getNode(Integer key) { //поиск узла по ключу
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) { //вставка
        Node y = null;       //родитель для нового узла
        Node x = root;
        while (x != null) {  //спуск по дереву
            y = x;
            int cmp = key.compareTo(x.key);
            if (cmp < 0) x = x.left;
            else if (cmp > 0) x = x.right;
            else { String old = x.value; x.value = value; return old; } //ключ есть — обновляем
        }
        Node z = new Node(key, value); //создаём новый узел
        z.parent = y;
        if (y == null) root = z;       //дерево было пустым
        else {
            int cmp = key.compareTo(y.key);
            if (cmp < 0) y.left = z;
            else y.right = z;          //вправо
        }
        z.left = null;
        z.right = null;
        z.red = true;                  //новый узел красный
        size++;
        insertFixup(z);                //восстанавливаем свойства КЧ-дерева
        return null;
    }

    private void insertFixup(Node z) { //балансировка после вставки
        while (z.parent != null && z.parent.red) { //пока нарушение (два красных подряд)
            if (z.parent == z.parent.parent.left) { //отец — левый ребёнок
                Node y = z.parent.parent.right;     //дядя
                if (y != null && y.red) {           //случай 1: дядя красный
                    z.parent.red = false;           //перекрашиваем отца
                    y.red = false;                  //дядю
                    z.parent.parent.red = true;     //деда в красный
                    z = z.parent.parent;            //поднимаемся выше
                } else {                            //дядя чёрный
                    if (z == z.parent.right) {      //случай 2: зигзаг
                        z = z.parent;
                        rotateLeft(z);              //превращаем в случай 3
                    }
                    z.parent.red = false;           //случай 3: перекраска + поворот
                    z.parent.parent.red = true;
                    rotateRight(z.parent.parent);
                }
            } else {                                //симметрично: отец — правый ребёнок
                Node y = z.parent.parent.left;
                if (y != null && y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.red = false; //корень всегда чёрный
    }

    private void rotateLeft(Node x) { //малый левый поворот
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;                    //x был корнем
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) { //малый правый поворот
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
    public String remove(Object key) { //удаление
        Node z = getNode((Integer) key);
        if (z == null) return null;   //нет такого ключа
        String removedValue = z.value;
        deleteNode(z);
        size--;
        return removedValue;
    }

    private void deleteNode(Node z) { //удаление узла с балансировкой
        Node y = z;
        Node x;
        Node xParent;
        boolean yOriginalRed = y.red; //запоминаем цвет удаляемого

        if (z.left == null) {           //нет левого ребёнка
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {   //нет правого ребёнка
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {                        //два ребёнка
            y = minimum(z.right);       //преемник — минимум справа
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
            y.red = z.red;              //наследуем цвет удалённого
        }

        if (!yOriginalRed) {            //удалили чёрный узел — нарушение
            deleteFixup(x, xParent);
        }
    }

    private void transplant(Node u, Node v) { //замена поддерева u на v
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private Node minimum(Node node) { //минимум поддерева
        while (node.left != null) node = node.left;
        return node;
    }

    private void deleteFixup(Node x, Node parent) { //балансировка после удаления
        while (x != root && (x == null || !x.red)) { //пока «двойная чернота»
            if (x == parent.left) {                  //x — левый ребёнок
                Node w = parent.right;               //брат
                if (w != null && w.red) {            //случай 1: брат красный
                    w.red = false;
                    parent.red = true;
                    rotateLeft(parent);
                    w = parent.right;
                }
                if (w == null || ((w.left == null || !w.left.red) && (w.right == null || !w.right.red))) {
                    if (w != null) w.red = true;     //случай 2: оба ребёнка брата чёрные
                    x = parent;
                    parent = x.parent;
                } else {
                    if (w.right == null || !w.right.red) { //случай 3: правый чёрный
                        if (w.left != null) w.left.red = false;
                        w.red = true;
                        rotateRight(w);
                        w = parent.right;
                    }
                    w.red = parent.red;              //случай 4
                    parent.red = false;
                    if (w.right != null) w.right.red = false;
                    rotateLeft(parent);
                    x = root;
                    parent = null;
                }
            } else {                                 //симметрично: x — правый ребёнок
                Node w = parent.left;
                if (w != null && w.red) {
                    w.red = false;
                    parent.red = true;
                    rotateRight(parent);
                    w = parent.left;
                }
                if (w == null || ((w.right == null || !w.right.red) && (w.left == null || !w.left.red))) {
                    if (w != null) w.red = true;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (w.left == null || !w.left.red) {
                        if (w.right != null) w.right.red = false;
                        w.red = true;
                        rotateLeft(w);
                        w = parent.left;
                    }
                    w.red = parent.red;
                    parent.red = false;
                    if (w.left != null) w.left.red = false;
                    rotateRight(parent);
                    x = root;
                    parent = null;
                }
            }
        }
        if (x != null) x.red = false; //корень (или x) чёрный
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) { //часть < toKey
        MyRbMap map = new MyRbMap();
        addToMap(root, map, null, toKey, true); //head = true
        return map;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) { //часть >= fromKey
        MyRbMap map = new MyRbMap();
        addToMap(root, map, fromKey, null, false); //head = false
        return map;
    }

    private void addToMap(Node node, MyRbMap map, Integer fromKey, Integer toKey, boolean head) { //копирование подходящих узлов
        if (node == null) return;
        addToMap(node.left, map, fromKey, toKey, head);
        boolean include = true;
        if (head && toKey != null) {                    //headMap: key < toKey
            if (node.key.compareTo(toKey) >= 0) include = false;
        }
        if (!head && fromKey != null) {                 //tailMap: key >= fromKey
            if (node.key.compareTo(fromKey) < 0) include = false;
        }
        if (include) map.put(node.key, node.value);     //добавляем в результат
        addToMap(node.right, map, fromKey, toKey, head);
    }

    @Override
    public Integer firstKey() { //наименьший ключ
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.key;
    }

    @Override
    public Integer lastKey() { //наибольший ключ
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public String toString() { //строка {k=v, ...}
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);  //симметричный обход — по возрастанию
        if (size > 0) sb.setLength(sb.length() - 2); //убираем ", "
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) { //симметричный обход
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    @Override
    public Comparator<? super Integer> comparator() { //натуральный порядок
        return null; //null = естественный порядок
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) { //не реализовано
        throw new UnsupportedOperationException();
    }
}