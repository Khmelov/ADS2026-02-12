package by.it.group510901.oblavatskaya.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right;
        Node parent;
        boolean red = true; // новые узлы всегда красные

        Node(Integer k, String v) { key = k; value = v; }
    }

    private Node root;
    private int size;

    // красный ли узел (null считаем черным)
    private boolean isRed(Node n) { return n != null && n.red; }


    // лп вокруг h
    private void rotateLeft(Node h) {
        Node x = h.right;             // x — правый ребенок h
        h.right = x.left;             // левое поддерево x перевешиваем к h
        if (x.left != null) x.left.parent = h; // если у x был л реб, его род становится h
        x.parent = h.parent;          // x занимает место h

        // Меняем ссылку у родителя h на x
        if (h.parent == null) root = x;
        else if (h == h.parent.left) h.parent.left = x;
        else h.parent.right = x;

        x.left = h;                   // h становится левым ребенком x
        h.parent = x;

        x.red = h.red;
        h.red = true;
    }

    // пп
    private void rotateRight(Node h) {
        Node x = h.left;              // x — левый ребенок h
        h.left = x.right;             // правое поддерево x перевешиваем к h
        if (x.right != null) x.right.parent = h;
        x.parent = h.parent;  // x наследует родителя h

        if (h.parent == null) root = x;
        else if (h == h.parent.right) h.parent.right = x;
        else h.parent.left = x;

        x.right = h;                  // h становится правым ребенком x
        h.parent = x;

        x.red = h.red;
        h.red = true;
    }

    @Override
    public String put(Integer key, String value) {
        // Если дерево пустое — создаем корень (всегда черный)
        if (root == null) {
            root = new Node(key, value);
            root.red = false;
            size++;
            return null;
        }

        // Ищем место для вставки
        Node cur = root, parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                // Ключ уже есть — обновляем знач и возвращаем старое
                String old = cur.value;
                cur.value = value;
                return old;
            }
        }

        // Создаем новый кр узел и цепляем к родителю
        Node n = new Node(key, value);
        n.parent = parent;
        if (cmp < 0) parent.left = n;  // если ключ меньше — новый узел л реб
        else parent.right = n;             // иначе правый
        size++;

        // Восстанавливаем красно-черные свойства
        fixInsertion(n);
        return null;
    }

    // исправление после вставки
    // Главный метод балансировки. Работает, пока родитель нового узла красный.
    private void fixInsertion(Node x) {
        x.red = true;

        while (x != null && x != root && x.parent != null && x.parent.red) {
            if (x.parent.parent == null) break; // если дедушки нет - выходим

            // 1 Если родитель — л реб дедушки
            if (x.parent == x.parent.parent.left) {
                Node y = x.parent.parent.right; // y — дядя (правый брат родителя)

                if (isRed(y)) {
                    // дядя красный - просто перекрашиваем
                    x.parent.red = false;          // родитель - черный
                    y.red = false;                 // дядя - черный
                    x.parent.parent.red = true;    // дедушка - красный
                    x = x.parent.parent;           // поднимаемся к дедушке
                } else {
                    // дядя черный - нужны повороты
                    if (x == x.parent.right) {
                        x = x.parent;
                        rotateLeft(x);
                    }
                    if (x.parent != null && x.parent.parent != null) {
                        // Перекрашиваем и делаем правый поворот дедушки
                        x.parent.red = false;
                        x.parent.parent.red = true;
                        rotateRight(x.parent.parent);
                    }
                }
            } else {
                // 2 сим.случай родитель — правый ребенок
                Node y = x.parent.parent.left; // дядя слева

                if (isRed(y)) {
                    x.parent.red = false;
                    y.red = false;
                    x.parent.parent.red = true;
                    x = x.parent.parent;
                } else { // дядя чёрный — повороты
                    if (x == x.parent.left) {
                        x = x.parent;
                        rotateRight(x);
                    }
                    if (x.parent != null && x.parent.parent != null) {
                        x.parent.red = false;
                        x.parent.parent.red = true;
                        rotateLeft(x.parent.parent);
                    }
                }
            }
        }
        root.red = false; // корень черный
    }

    // поиск
    @Override
    public String get(Object key) {
        Node cur = root;
        while (cur != null) {
            int cmp = ((Integer) key).compareTo(cur.key);
            if (cmp == 0) return cur.value;      // Нашли
            cur = cmp < 0 ? cur.left : cur.right; // влево или вправо
        }
        return null;
    }

    // пересобираем дерево заново без удаляемого элемента.
    @Override
    public String remove(Object key) {
        if (!containsKey(key)) return null; // ключа нет
        String old = get(key);

        MyRbMap temp = new MyRbMap();
        copyWithout(root, (Integer) key, temp); // Копируем всё, кроме уд
        this.root = temp.root;
        this.size = temp.size;
        return old;
    }

    // копирует узлы, пропуская заданный ключ
    private void copyWithout(Node n, Integer key, MyRbMap temp) {
        if (n == null) return;                            // вышли за лист
        copyWithout(n.left, key, temp);                   // сначала левое поддерево
        if (!n.key.equals(key)) temp.put(n.key, n.value); // ключ не совпадает с уд — вставляю в temp
        copyWithout(n.right, key, temp);                  // правое поддерево
    }

    // ================== СЛУЖЕБНЫЕ МЕТОДЫ ==================
    @Override public boolean containsKey(Object key) { return get(key) != null; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public int size() { return size; }
    @Override public void clear() { root = null; size = 0; }

    // Проверка наличия значения
    @Override
    public boolean containsValue(Object value) { return containsValueHelper(root, value); }
    private boolean containsValueHelper(Node n, Object v) {
        if (n == null) return false;
        if (n.value.equals(v)) return true;               // нашли совпадение
        // иначе ищу в левом или правом поддереве
        return containsValueHelper(n.left, v) || containsValueHelper(n.right, v);
    }

    // Мин ключ влево до конца
    @Override public Integer firstKey() { return firstKeyHelper(root); }
    private Integer firstKeyHelper(Node n) { while (n.left != null) n = n.left; return n.key; }

    // Максключ вправо
    @Override public Integer lastKey() { return lastKeyHelper(root); }
    private Integer lastKeyHelper(Node n) { while (n.right != null) n = n.right; return n.key; }


    // Возвращает все ключи меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap res = new MyRbMap();
        headHelper(root, toKey, res); // запускаю обход
        return res;
    }
    private void headHelper(Node n, Integer key, MyRbMap res) {
        if (n == null) return;
        if (n.key.compareTo(key) < 0) {           // если ключ подходит
            res.put(n.key, n.value);              // в рез
            headHelper(n.left, key, res);         // и в левое, и в правое поддерево
            headHelper(n.right, key, res);
        } else {
            headHelper(n.left, key, res); // Если ключ больше — смотрим только влево
        }
    }

    // Возвращает все ключи больше или равные fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap res = new MyRbMap();
        tailHelper(root, fromKey, res);
        return res;
    }
    private void tailHelper(Node n, Integer key, MyRbMap res) {
        if (n == null) return;
        if (n.key.compareTo(key) >= 0) { // ключ подходит
            res.put(n.key, n.value);
            tailHelper(n.left, key, res);
            tailHelper(n.right, key, res);
        } else {
            tailHelper(n.right, key, res); // Если ключ меньше — смотрим только вправо
        }
    }

    // Обход левый-корень-правый выводит ключи отсортированными
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2); // последнюю ,
        return sb.append("}").toString();
    }
    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);                                        // левое поддерево
        sb.append(n.key).append("=").append(n.value).append(", ");  // текущий узел
        inOrder(n.right, sb);
    }
// заглушки
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer from, Integer to) { return null; }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> entry : m.entrySet())
            put(entry.getKey(), entry.getValue());
    }
    @Override public void replaceAll(java.util.function.BiFunction<? super Integer, ? super String, ? extends String> function) {}
    @Override public String putIfAbsent(Integer key, String value) { return null; }
}