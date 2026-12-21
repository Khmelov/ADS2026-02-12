package by.it.group510901.maizervenia58.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;


public class MyAvlMap implements Map<Integer, String> {

    // Узел АВЛ-дерева
    private class Node {
        int key;
        String value;
        int height = 1;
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

    // высота поддерева (у null = 0)
    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    // пересчитать высоту узла по детям
    private void updateHeight(Node node) {
        int hl = height(node.left);
        int hr = height(node.right);
        node.height = (hl > hr ? hl : hr) + 1;
    }

    // разница высот левого и правого поддерева (норма: -1, 0, 1)
    private int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    // правый поворот: левый сын поднимается наверх
    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    // левый поворот: правый сын поднимается наверх
    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // если разница высот стала 2 - выравниваем поворотами
    private Node balance(Node node) {
        updateHeight(node);
        int bf = balanceFactor(node);
        if (bf == 2) {
            if (balanceFactor(node.left) < 0) node.left = rotateLeft(node.left);    // большой правый поворот
            return rotateRight(node);
        }
        if (bf == -2) {
            if (balanceFactor(node.right) > 0) node.right = rotateRight(node.right); // большой левый поворот
            return rotateLeft(node);
        }
        return node;
    }

    //Добавление элемента, рекурсивная вставка, на обратном пути балансируем
    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value);
        if (key < node.key) node.left = insert(node.left, key, value);
        else node.right = insert(node.right, key, value);
        return balance(node);
    }

    // рекурсивное удаление, на обратном пути балансируем
    private Node delete(Node node, int key) {
        if (node == null) return null;
        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            // два сына - ставим сюда минимум из правого поддерева
            Node min = node.right;
            while (min.left != null) min = min.left;
            node.key = min.key;
            node.value = min.value;
            node.right = delete(node.right, min.key);
        }
        return balance(node);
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
        size++;
        return null;
    }

    // удалить ключ, вернуть его значение (или null)
    @Override
    public String remove(Object key) {
        Node node = find((Integer) key);
        if (node == null) return null;
        String old = node.value;
        root = delete(root, (Integer) key);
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

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public boolean containsValue(Object value) { return false; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}
