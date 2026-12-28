package by.it.group510901.maizervenia58.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;


// левостороннее красно-чёрное дерево (красный узел может быть только левым сыном)
public class MyRbMap implements SortedMap<Integer, String> {

    // Узел дерева
    private class Node {
        int key;
        String value;
        boolean red = true;       // новый узел всегда красный
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;

    // обычный поиск: меньше - влево, больше - вправо
    private Node find(int key) {
        Node cur = root;
        while (cur != null) {
            if (key < cur.key) cur = cur.left;
            else if (key > cur.key) cur = cur.right;
            else return cur;
        }
        return null;
    }

    // обход лево-корень-право даёт ключи по возрастанию
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(node.key).append("=").append(node.value);
        inOrder(node.right, sb);
    }

    // сравнение с учётом null
    private boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    // рекурсивный поиск значения во всех узлах
    private boolean containsValue(Node node, Object value) {
        if (node == null) return false;
        if (same(node.value, value)) return true;
        return containsValue(node.left, value) || containsValue(node.right, value);
    }

    // копирует в result все ключи < toKey
    private void copyHead(Node node, int toKey, MyRbMap result) {
        if (node == null) return;
        copyHead(node.left, toKey, result);
        if (node.key < toKey) result.put(node.key, node.value);
        copyHead(node.right, toKey, result);
    }

    // копирует в result все ключи >= fromKey
    private void copyTail(Node node, int fromKey, MyRbMap result) {
        if (node == null) return;
        copyTail(node.left, fromKey, result);
        if (node.key >= fromKey) result.put(node.key, node.value);
        copyTail(node.right, fromKey, result);
    }

    // null считается чёрным
    private boolean isRed(Node node) {
        return node != null && node.red;
    }

    // левый поворот, поднявшийся узел берёт цвет старого
    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.red = h.red;
        h.red = true;
        return x;
    }

    // правый поворот, поднявшийся узел берёт цвет старого
    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.red = h.red;
        h.red = true;
        return x;
    }

    // узел и оба сына меняют цвет
    private void flipColors(Node h) {
        h.red = !h.red;
        h.left.red = !h.left.red;
        h.right.red = !h.right.red;
    }

    // три правила починки после вставки/удаления
    private Node fixUp(Node h) {
        if (isRed(h.right) && !isRed(h.left)) h = rotateLeft(h);       // красный справа
        if (isRed(h.left) && isRed(h.left.left)) h = rotateRight(h);   // два красных подряд
        if (isRed(h.left) && isRed(h.right)) flipColors(h);            // оба сына красные
        return h;
    }

    // рекурсивная вставка, на обратном пути чиним
    private Node insert(Node h, int key, String value) {
        if (h == null) return new Node(key, value);
        if (key < h.key) h.left = insert(h.left, key, value);
        else h.right = insert(h.right, key, value);
        return fixUp(h);
    }

    // при удалении спускаемся так, чтобы удаляемый узел оказался красным
    private Node moveRedLeft(Node h) {
        flipColors(h);
        if (isRed(h.right.left)) {
            h.right = rotateRight(h.right);
            h = rotateLeft(h);
            flipColors(h);
        }
        return h;
    }

    // делаем красным правого сына (или его сына)
    private Node moveRedRight(Node h) {
        flipColors(h);
        if (isRed(h.left.left)) {
            h = rotateRight(h);
            flipColors(h);
        }
        return h;
    }

    // удалить минимальный узел в поддереве
    private Node deleteMin(Node h) {
        if (h.left == null) return null;
        if (!isRed(h.left) && !isRed(h.left.left)) h = moveRedLeft(h);
        h.left = deleteMin(h.left);
        return fixUp(h);
    }

    // рекурсивное удаление ключа
    private Node delete(Node h, int key) {
        if (key < h.key) {
            if (!isRed(h.left) && !isRed(h.left.left)) h = moveRedLeft(h);
            h.left = delete(h.left, key);
        } else {
            if (isRed(h.left)) h = rotateRight(h);
            if (key == h.key && h.right == null) return null;
            if (!isRed(h.right) && !isRed(h.right.left)) h = moveRedRight(h);
            if (key == h.key) {
                // ставим сюда минимум из правого поддерева и удаляем его там
                Node min = h.right;
                while (min.left != null) min = min.left;
                h.key = min.key;
                h.value = min.value;
                h.right = deleteMin(h.right);
            } else {
                h.right = delete(h.right, key);
            }
        }
        return fixUp(h);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    // вывод в порядке возрастания ключей: {1=a, 2=b}
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    // добавить пару, вернуть старое значение (или null)
    @Override
    public String put(Integer key, String value) {
        Node node = find(key);
        if (node != null) {                  // ключ уже есть - меняем значение
            String old = node.value;
            node.value = value;
            return old;
        }
        root = insert(root, key, value);
        root.red = false;                    // корень всегда чёрный
        size++;
        return null;
    }

    // удалить ключ, вернуть его значение (или null)
    @Override
    public String remove(Object key) {
        Node node = find((Integer) key);
        if (node == null) return null;
        String old = node.value;
        if (!isRed(root.left) && !isRed(root.right)) root.red = true;
        root = delete(root, (Integer) key);
        if (root != null) root.red = false;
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
        return containsValue(root, value);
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
        MyRbMap result = new MyRbMap();
        copyHead(root, toKey, result);
        return result;
    }

    // новый словарь с ключами >= fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        copyTail(root, fromKey, result);
        return result;
    }

    // самый маленький ключ
    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.key;
    }

    // самый большой ключ
    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}
