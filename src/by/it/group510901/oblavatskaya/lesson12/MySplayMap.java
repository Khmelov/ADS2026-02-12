package by.it.group510901.oblavatskaya.lesson12;

import java.util.*;

// Splay-дерево: при каждом обращении к узлу он "поднимается" в корень (splay)
public class MySplayMap implements NavigableMap<Integer, String> {
    private static class Node {
        Integer key;
        String value;
        Node left, right, parent; // parent нужен для подъема вверх

        Node(Integer k, String v) { key = k; value = v; }
    }

    private Node root;
    private int size;

    // лп
    private void rotateLeft(Node x) {
        Node y = x.right;                  // y — правый ребенок x
        x.right = y.left;                  // левое поддерево y перевешиваем к x
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;               // y занимает место x
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;                        // x становится левым ребенком y
        x.parent = y;
    }

    // пп
    private void rotateRight(Node y) {
        Node x = y.left;                   // x — левый ребенок y
        y.left = x.right;                  // правое поддерево x перевешиваем к y
        if (x.right != null) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == null) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y;                       // y становится правым ребенком x
        y.parent = x;
    }

    // поднимает узел n в корень
    private void splay(Node n) {
        while (n.parent != null) {
            Node p = n.parent;             // родитель
            Node g = p.parent;             // дедушка
            if (g == null) {
                // zig: просто один поворот
                if (n == p.left) rotateRight(p); else rotateLeft(p);
            } else if (n == p.left && p == g.left) {
                // zig-zig (оба левых): сначала дедушку, потом родителя
                rotateRight(g); rotateRight(p);
            } else if (n == p.right && p == g.right) {
                // zig-zig (оба правых)
                rotateLeft(g); rotateLeft(p);
            } else if (n == p.left && p == g.right) {
                // zig-zag (левый-правый): сначала родителя, потом дедушку
                rotateRight(p); rotateLeft(g);
            } else {
                // zig-zag (правый-левый)
                rotateLeft(p); rotateRight(g);
            }
        }
    }

    @Override
    public String put(Integer key, String value) {
        if (root == null) { root = new Node(key, value); size++; return null; }

        // спуск по дереву, ищем место вставки
        Node cur = root, parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else { String old = cur.value;
                cur.value = value;
                splay(cur);
                return old; } // ключ есть — обновляем + splay
        }

        // вставка нового узла
        Node n = new Node(key, value);
        n.parent = parent;
        if (cmp < 0) parent.left = n;
        else parent.right = n;
        size++;
        splay(n); // поднимаем новый узел в корень
        return null;
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        if (n != null)
        {
            splay(n);
            return n.value; } // нашли — поднимаем в корень
        return null;
    }

    // обычный поиск
    private Node find(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return cur;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    // удаление: пересобираем дерево без ключа
    @Override
    public String remove(Object key) {
        if (!containsKey(key)) return null;
        String old = get(key);                       // get попутно сделает splay
        MySplayMap temp = new MySplayMap();          // новое пустое дерево
        copyWithout(root, (Integer) key, temp);      // копируем всё, кроме уд
        this.root = temp.root;
        this.size = temp.size;
        return old;
    }

    // рекурсивно копируем всё, кроме заданного ключа
    private void copyWithout(Node n, Integer key, MySplayMap temp) {
        if (n == null) return;                             // вышли за лист
        copyWithout(n.left, key, temp);                    // сначала левое поддерево
        if (!n.key.equals(key)) temp.put(n.key, n.value);  // ключ не совпадает с уд — вставляю в temp
        copyWithout(n.right, key, temp);                   // правое поддерево
    }

    @Override public boolean containsKey(Object key) { return find((Integer) key) != null; }

    // есть ли такое значение (обход всего дерева)
    @Override public boolean containsValue(Object value) { return containsValueHelper(root, value); }
    private boolean containsValueHelper(Node n, Object v) {
        if (n == null) return false;
        if (n.value.equals(v)) return true;                // нашли совпадение
        // иначе ищу в левом или правом поддереве
        return containsValueHelper(n.left, v) || containsValueHelper(n.right, v);
    }

    @Override public boolean isEmpty() { return size == 0; }
    @Override public int size() { return size; }
    @Override public void clear() { root = null; size = 0; }

    // мин ключ (влево до конца) + splay
    @Override public Integer firstKey()
    {
        Node n = root;
        while (n.left != null) n = n.left;
        splay(n);
        return n.key;
    }
    // макс ключ (вправо до конца) + splay
    @Override public Integer lastKey()
    {
        Node n = root;
        while (n.right != null) n = n.right;
        splay(n);
        return n.key; }

    // все ключи меньше/равные toKey (если inclusive)
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap res = new MySplayMap();
        headHelper(root, toKey, inclusive, res); // запускаю обход
        return res;
    }
    private void headHelper(Node n, Integer key, boolean inc, MySplayMap res) {
        if (n == null) return;
        int cmp = n.key.compareTo(key);
        if (cmp < 0 || (inc && cmp == 0)) {     // ключ подходит
            res.put(n.key, n.value);            // в рез
            headHelper(n.left, key, inc, res);  // и в левое, и в правое поддерево
            headHelper(n.right, key, inc, res);
        } else headHelper(n.left, key, inc, res); // ключ больше — смотрим только влево
    }

    // все ключи больше/равные fromKey (если inclusive)
    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap res = new MySplayMap();
        tailHelper(root, fromKey, inclusive, res);
        return res;
    }
    private void tailHelper(Node n, Integer key, boolean inc, MySplayMap res) {
        if (n == null) return;
        int cmp = n.key.compareTo(key);
        if (cmp > 0 || (inc && cmp == 0)) {     // ключ подходит
            res.put(n.key, n.value);
            tailHelper(n.left, key, inc, res);
            tailHelper(n.right, key, inc, res);
        } else tailHelper(n.right, key, inc, res); // ключ меньше — смотрим только вправо
    }

    // ================== МЕТОДЫ NAVIGABLEMAP (поиск соседей) ==================
    @Override public Integer lowerKey(Integer key) { return getNeighbor(key, -1, false); }  // строго меньше
    @Override public Integer floorKey(Integer key) { return getNeighbor(key, -1, true); }   // меньше или равно
    @Override public Integer ceilingKey(Integer key) { return getNeighbor(key, 1, true); }  // больше или равно
    @Override public Integer higherKey(Integer key) { return getNeighbor(key, 1, false); } // строго больше

    // dir = -1 (ищем меньше), dir = 1 (ищем больше); inclusive — включать ли равный ключ
    private Integer getNeighbor(Integer key, int dir, boolean inclusive) {
        Node cur = root;
        Node best = null;                    // лучший найденный кандидат
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0 && inclusive) return cur.key; // совпало и inclusive — это ответ
            if (dir < 0) {
                // ищем меньше: узел меньше искомого — кандидат, идём вправо за ещё меньшим
                if (cmp > 0) { best = cur; cur = cur.right; } else cur = cur.left;
            } else {
                // ищем больше: узел больше — кандидат, идём влево за меньшим из больших
                if (cmp < 0) { best = cur; cur = cur.left; } else cur = cur.right;
            }
        }
        return best == null ? null : best.key;
    }

    // Обход "левый-корень-правый" выводит ключи отсортированными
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

    // --- заглушки ---
    @Override public Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> firstEntry() { return null; }
    @Override public Entry<Integer, String> lastEntry() { return null; }
    @Override public Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public NavigableMap<Integer, String> subMap(Integer from, boolean fromInc, Integer to, boolean toInc) { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer from, Integer to) { return null; }
    // эти два делегируют в версии с inclusive:
    @Override public SortedMap<Integer, String> headMap(Integer toKey) { return headMap(toKey, false); }
    @Override public SortedMap<Integer, String> tailMap(Integer fromKey) { return tailMap(fromKey, true); }
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> entry : m.entrySet()) put(entry.getKey(), entry.getValue());
    }
    @Override public void replaceAll(java.util.function.BiFunction<? super Integer, ? super String, ? extends String> function) {}
    @Override public String putIfAbsent(Integer key, String value) { return null; }
}