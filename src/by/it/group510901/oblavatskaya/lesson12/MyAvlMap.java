package by.it.group510901.oblavatskaya.lesson12;

import java.util.Map;
import java.util.Set;
import java.util.Collection;

public class MyAvlMap implements Map<Integer, String> {
    private static class Node {
        Integer key;
        String value;
        Node left, right;
        int height; // высота поддерева (для баланса)

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // новый лист = 1
        }
    }

    private Node root;
    private int size;

    private int height(Node n) { return n == null ? 0 : n.height; }

    // пересчёт высоты: 1 + максимум из детей
    private void updateHeight(Node n) {
        if (n != null) n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    // баланс-фактор  Норма: -1, 0, 1
    private int balanceFactor(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

    // правый поворот (перевес слева)
    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y); // сначала нижний
        updateHeight(x);
        return x;
    }

    // левый поворот (перевес справа)
    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // главный метод: смотрим баланс, если перевес — крутим
    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);
        if (bf > 1) { // перевес слева
            if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left); // млп
            return rotateRight(n);
        }
        if (bf < -1) { // перевес справа
            if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right); // мпп
            return rotateLeft(n);
        }
        return n;
    }

    @Override
    public String put(Integer key, String value) {
        String[] old = new String[1]; // массив-контейнер
        root = insert(root, key, value, old); // рекурсивная от корня
        return old[0]; // уже был — старое, иначе null
    }

    // рекурсивный спуск, на обратном пути — balance
    private Node insert(Node n, Integer key, String value, String[] old) {
        if (n == null) {
            size++;
            return new Node(key, value); // создаём лист
        }

        int cmp = key.compareTo(n.key); // сравниваем ключ с текущим
        if (cmp < 0) n.left = insert(n.left, key, value, old);       // меньше — влево
        else if (cmp > 0) n.right = insert(n.right, key, value, old); // вправо
        else { // совпал — обновляем значение
            old[0] = n.value;
            n.value = value;  // новое
            return n;
        }
        return balance(n); // на обратном баланс
    }

    @Override
    public String remove(Object key) {
        if (root == null || !containsKey(key)) return null; // нет ключа — выходим
        String[] old = new String[1]; // контейнер для старого
        root = delete(root, (Integer) key, old); // рекурсивное удаление
        size--;
        return old[0];
    }

    // удаление: 3 случая — нет левого, нет правого, оба есть
    private Node delete(Node n, Integer key, String[] old) {
        if (n == null) return null;

        int cmp = key.compareTo(n.key);
        if (cmp < 0) n.left = delete(n.left, key, old);       // влево
        else if (cmp > 0) n.right = delete(n.right, key, old); // вправо
        else {
            // нашли
            old[0] = n.value; // запоминаем

            // 2 нет левого ребёнка — возвращаем правого
            if (n.left == null) return n.right;
            // 2: нет правого — левого
            if (n.right == null) return n.left;

            // 3 есть оба ребёнка
            Node min = n.right;                 // ищем мин в правом поддереве
            while (min.left != null) min = min.left; // мин - самый левый
            n.key = min.key;      // копируем ключ минимума в тек
            n.value = min.value;  // копируем
            // удаляем дубликат мин из правого поддерева
            n.right = delete(n.right, min.key, new String[1]);
        }
        return balance(n);
    }

    @Override
    public String get(Object key) { // поиск знач по ключу
        Node cur = root;
        while (cur != null) {
            int cmp = ((Integer) key).compareTo(cur.key);
            if (cmp == 0) return cur.value; // нашли — возвращаем
            cur = cmp < 0 ? cur.left : cur.right; // меньше влево, больше вправо
        }
        return null; // не нашли
    }

    // ================== СЛУЖЕБНЫЕ ==================
    @Override public boolean containsKey(Object key) { return get(key) != null; } // просто вызываем get
    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb); // обходим дерево in-order (левый-корень-правый)
        if (sb.length() > 1) sb.setLength(sb.length() - 2); // убираем последнюю ,
        return sb.append("}").toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);                                       // 1. обходим левое поддерево
        sb.append(n.key).append("=").append(n.value).append(", "); // 2. добавляем текущий узел
        inOrder(n.right, sb);                                      // 3. обходим правое поддерево
    }
// заглушки
    @Override public boolean containsValue(Object value) { return false; }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void replaceAll(java.util.function.BiFunction<? super Integer, ? super String, ? extends String> function) {}

    @Override
    public String putIfAbsent(Integer key, String value) { return null; }
}