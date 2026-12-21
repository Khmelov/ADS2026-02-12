package by.it.group510901.hammoudi.lesson12;

import java.util.Map;
public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right;
        int height; // высота узла

        Node(Integer key, String value) {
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
    public boolean isEmpty() {
        return size == 0;
    }

    // Поиск ключа в дереве.
    // Возвращает true, если ключ найден.
    @Override
    public boolean containsKey(Object key) {
        Node cur = root;
        while (cur != null) {
            int cmp = ((Integer) key).compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return true;
        }
        return false;
    }

    // Получение значения по ключу.
    // Если ключ не найден — возвращается null.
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

    @Override
    public String put(Integer key, String value) {
        oldValue = null; // сбрасываем сохранённое старое значение
        root = put(root, key, value);
        return oldValue;
    }

    // Поле для возврата старого значения из рекурсивного метода put.
    private String oldValue;

    // Рекурсивная вставка узла в AVL-дерево.
    private Node put(Node node, Integer key, String value) {
        if (node == null) {
            size++; // новый ключ — увеличиваем размер
            return new Node(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = put(node.left, key, value);
        } else if (cmp > 0) {
            node.right = put(node.right, key, value);
        } else {
            // Ключ уже существует — заменяем значение и запоминаем старое
            oldValue = node.value;
            node.value = value;
            return node;
        }

        // После вставки балансируем текущий узел
        return balance(node);
    }

    // Удаление элемента по ключу.
    // Возвращает удалённое значение или null, если ключа не было.
    @Override
    public String remove(Object key) {
        removedValue = null;
        removedFlag = false;
        root = remove(root, (Integer) key);
        if (removedFlag) size--; // уменьшаем размер только если элемент реально был удалён
        return removedValue;
    }

    // Поля для возврата результата удаления из рекурсивного метода.
    private String removedValue;
    private boolean removedFlag;

    // Рекурсивное удаление узла по ключу.
    private Node remove(Node node, Integer key) {
        if (node == null) return null;

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = remove(node.left, key);
        } else if (cmp > 0) {
            node.right = remove(node.right, key);
        } else {
            // Нашли удаляемый узел
            removedFlag = true;
            removedValue = node.value;
            //0 или 1 потомка: заменяем узел его потомком
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // Случай двух потомков: находим минимальный узел в правом поддереве
                Node min = node.right;
                while (min.left != null) min = min.left;
                // Переносим ключ и значение минимального узла в текущий узел
                node.key = min.key;
                node.value = min.value;
                // Удаляем минимальный узел из правого поддерева
                node.right = removeMin(node.right);
            }
        }

        if (node == null) return null;

        // Балансируем узел после удаления
        return balance(node);
    }

    // Удаление минимального узла в поддереве.
    private Node removeMin(Node node) {
        if (node.left == null) return node.right;
        node.left = removeMin(node.left);
        return balance(node);
    }

    // Полная очистка Map.
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // Строковое представление Map в виде {key=value, key=value}.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);

        // Убираем лишнюю запятую и пробел после последнего элемента
        if (size > 0) sb.setLength(sb.length() - 2);

        return sb.append("}").toString();
    }

    // Симметричный обход дерева: ключи выводятся по возрастанию.
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append('=').append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    // Высота узла; для null считается равной 0.
    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    // Пересчёт высоты узла по высотам потомков.
    private void updateHeight(Node n) {
        int l = height(n.left), r = height(n.right);
        n.height = 1 + (l > r ? l : r);
    }

    // Фактор баланса: разность высот левого и правого поддеревьев.
    private int balanceFactor(Node n) {
        return height(n.left) - height(n.right);
    }

    // Балансировка AVL-узла: выполняет нужные повороты.
    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        // Левое поддерево слишком высокое
        if (bf > 1) {
            // Большой левый поворот: сначала малый левый для левого потомка
            if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left);
            return rotateRight(n);
        }

        // Правое поддерево слишком высокое
        if (bf < -1) {
            // Большой правый поворот: сначала малый правый для правого потомка
            if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right);
            return rotateLeft(n);
        }

        return n;
    }

    // Малый правый поворот.
    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    // Малый левый поворот.
    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // Ниже операции Map, которые в данной реализации не поддерживаются.

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}