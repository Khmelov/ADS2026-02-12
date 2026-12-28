package by.it.group551001.kuzminich.lesson12;
import java.util.Map;
import java.util.Collection;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    // узел АВЛ-дерева
    private static class Node {
        int key;
        String value;
        int height; // Высота поддерева
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // Новый узел всегда лист, его высота равна 1
        }
    }

    private Node root;
    private int size = 0;

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return get((Integer) key) != null;
    }

    // поиск в дереве поиска (BST)// влево если меньше, вправо если больше
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node curr = root;
        while (curr != null) {
            if (k < curr.key) curr = curr.left;
            else if (k > curr.key) curr = curr.right;
            else return curr.value;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new IllegalArgumentException();
        String old = get(key);
        root = insert(root, key, value); // Рекурсивная вставка с балансировкой
        return old;
    }

    // Рекурсивная вставка узла и последующая поддержка баланса АВЛ
    private Node insert(Node node, int key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        if (key < node.key) node.left = insert(node.left, key, value);
        else if (key > node.key) node.right = insert(node.right, key, value);
        else {
            node.value = value; // Ключ уже есть, обновляем значение
            return node;
        }

        updateHeight(node);      // Шаг 1: обновить высоту текущего узла
        return balance(node);    // Шаг 2: проверить баланс и применить повороты при необходимости
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        String old = get(k);
        if (old != null) {
            root = delete(root, k);
            size--;
        }
        return old;
    }

    // Удаление узла с последующей рекурсивной балансировкой пути
    private Node delete(Node node, int key) {
        if (node == null) return null;
        if (key < node.key) node.left = delete(node.left, key);
        else if (key > node.key) node.right = delete(node.right, key);
        else {
            // Узел найден. Случай 1: 0 или 1 потомок
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // Случай 2: 2 потомка — заменяем на минимальный элемент из правого поддерева
                Node min = getMin(node.right);
                node.key = min.key;
                node.value = min.value;
                node.right = delete(node.right, min.key);
            }
        }
        if (node == null) return null;
        updateHeight(node);
        return balance(node);
    }

    private Node getMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private int height(Node n) { return n == null ? 0 : n.height; }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    // Баланс-фактор: разница высот левого и правого поддеревьев (должна быть -1, 0 или 1)
    private int getBalance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    // Правый поворот (при перевесе влево)
    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    // Левый поворот (ри перевесе вправо)
    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // Анализ баланс-фактора и выбор типа поворота (одинарный или двойной)
    private Node balance(Node node) {
        int bf = getBalance(node);
        // Левый перевес
        if (bf > 1) {
            if (getBalance(node.left) < 0) node.left = leftRotate(node.left); // Большой правый
            return rightRotate(node);
        }
        // Правый перевес
        if (bf < -1) {
            if (getBalance(node.right) > 0) node.right = rightRotate(node.right); // Большой левый
            return leftRotate(node);
        }
        return node;
    }

    @Override
    public void clear() { root = null; size = 0; }

    // Симметричный обход --вывод  в порядке возрастания ключей
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n != null) {
            inOrder(n.left, sb);
            sb.append(n.key).append("=").append(n.value).append(", ");
            inOrder(n.right, sb);
        }
    }

    @Override public boolean containsValue(Object v) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}