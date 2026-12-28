package by.it.group510901.dremluk.lesson12;

import java.util.Map;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right;
        int height;
        Node(Integer key, String value) { //конструктор узла
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() { //пусто ли
        return size == 0;
    }

    @Override
    public boolean containsKey(Object key) { //есть ли ключ
        Node cur = root;
        while (cur != null) {
            int cmp = ((Integer) key).compareTo(cur.key); //сравниваем
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return true;
        }
        return false;
    }

    @Override
    public String get(Object key) {
        Node cur = root;
        while (cur != null) {
            int cmp = ((Integer) key).compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur.value;
        }
        return null;
    }

    private String oldValue; //канал для возврата старого значения

    @Override
    public String put(Integer key, String value) { //вставка
        oldValue = null;
        root = put(root, key, value);     //рекурсивная вставка
        return oldValue;
    }

    private Node put(Node node, Integer key, String value) { //рекурсивная вставка
        if (node == null) { size++; return new Node(key, value); }
        int cmp = key.compareTo(node.key); // сравнение
        if (cmp < 0) node.left = put(node.left, key, value);
        else if (cmp > 0) node.right = put(node.right, key, value);
        else { oldValue = node.value; node.value = value; return node; } //ключ уже есть
        return balance(node); //балансируем на обратном пути
    }

    private String removedValue; //канал для удалённого значения
    private boolean removedFlag; //было ли удаление

    @Override
    public String remove(Object key) {
        removedValue = null;
        removedFlag = false;
        root = remove(root, (Integer) key);
        if (removedFlag) size--; //уменьшаем только при реальном удалении
        return removedValue;
    }

    private Node remove(Node node, Integer key) { //рекурсивное удаление
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) node.left = remove(node.left, key);
        else if (cmp > 0) node.right = remove(node.right, key);
        else { //нашли узел
            removedFlag = true;
            removedValue = node.value; //сохранили значение для возврата
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else { //два ребёнка
                Node min = node.right;
                while (min.left != null) min = min.left; //минимум справа
                node.key = min.key;                      //копируем ключ
                node.value = min.value;                  //копируем значение
                node.right = removeMin(node.right);      //удаляем минимум
            }
        }
        if (node == null) return null;
        return balance(node); //балансируем на обратном пути
    }

    private Node removeMin(Node node) { //удалить минимум поддерева
        if (node.left == null) return node.right; //самый левый
        node.left = removeMin(node.left);
        return balance(node);
    }

    @Override
    public void clear() { //очистка
        root = null;
        size = 0;
    }

    @Override
    public String toString() { //строка {k=v, ...}
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb); //симметричный обход — по возрастанию
        if (size > 0) sb.setLength(sb.length() - 2); //убираем последнее ", "
        return sb.append("}").toString();
    }

    private void inOrder(Node node, StringBuilder sb) { //симметричный обход
        if (node == null) return;
        inOrder(node.left, sb);   //левое
        sb.append(node.key).append('=').append(node.value).append(", "); //узел
        inOrder(node.right, sb);  //правое
    }

    private int height(Node n) { return n == null ? 0 : n.height; } //высота (null = 0)

    private void updateHeight(Node n) { //пересчёт высоты
        int l = height(n.left), r = height(n.right);
        n.height = 1 + (l > r ? l : r);
    }

    private int balanceFactor(Node n) { return height(n.left) - height(n.right); } //баланс-фактор

    private Node balance(Node n) { //восстановление АВЛ-свойства
        updateHeight(n);
        int bf = balanceFactor(n);
        if (bf > 1) { //перекос влево
            if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left); //LR
            return rotateRight(n); //LL
        }
        if (bf < -1) { //перекос вправо
            if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right); //RL
            return rotateLeft(n); //RR
        }
        return n;
    }

    private Node rotateRight(Node y) { //малый правый поворот
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y); //сначала нижний
        updateHeight(x); //потом верхний
        return x;
    }

    private Node rotateLeft(Node x) { //малый левый поворот
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); } //не реализовано
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); } //не реализовано
    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); } //не реализовано
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); } //не реализовано
    @Override public java.util.Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); } //не реализовано
}