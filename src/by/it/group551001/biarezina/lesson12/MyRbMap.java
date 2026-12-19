package by.it.group551001.biarezina.lesson12;
//    Задание на уровень B
//
//    Создайте class MyRbMap, который реализует интерфейс SortedMap<Integer, String>
//    и работает на основе красно-черного дерева
//    БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ
//
//    Метод toString() должен выводить элементы в порядке возрастания ключей
//    Формат вывода: скобки (фигурные) и разделители
//    (знак равенства и запятая с пробелом) должны
//    быть такими же как в методе toString() обычной коллекции
//
//    /////////////////////////////////////////////////////////////////////////
//    //////               Обязательные к реализации методы             ///////
//    /////////////////////////////////////////////////////////////////////////
//
//                toString()
//                put(Integer,String)
//                remove(Integer)
//                get(Integer)
//                containsKey(Integer)
//                containsValue(String)
//
//                size()
//                clear()
//                isEmpty()
//
//                headMap(Integer)
//                tailMap(Integer)
//                firstKey()
//                lastKey()


import java.util.*;


public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root = null;
    private int size = 0;


    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node curr = root;
        while (curr.left != null) curr = curr.left;
        return curr.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node curr = root;
        while (curr.right != null) curr = curr.right;
        return curr.key;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueRecursive(root, value);
    }

    private boolean containsValueRecursive(Node node, Object value) {
        if (node == null) { return false; }
        if (Objects.equals(value, node.value)) { return true; }
        return containsValueRecursive(node.left, value) || containsValueRecursive(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Integer k = (Integer) key;
        Node current = root;
        while (current != null) {
            int cmp = k.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                return current.value;
            }
        }
        return null;
    }

    private boolean isRed(Node node) {
        if (node == null) return false;
        return node.color == RED;
    }

    private void rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        if (x.left != null) x.left.parent = h;
        x.parent = h.parent;
        if (h.parent == null) root = x;
        else if (h == h.parent.left) h.parent.left = x;
        else h.parent.right = x;
        x.left = h;
        h.parent = x;

        x.color = h.color;
        h.color = RED;
    }

    private void rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        if (x.right != null) x.right.parent = h;
        x.parent = h.parent;
        if (h.parent == null) root = x;
        else if (h == h.parent.left) h.parent.left = x;
        else h.parent.right = x;
        x.right = h;
        h.parent = x;

        x.color = h.color;
        h.color = RED;
    }

    private void flipColors(Node h) {
        h.color = RED;
        if (h.left != null) h.left.color = BLACK;
        if (h.right != null) h.right.color = BLACK;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        String oldValue = get(key);
        root = insert(root, null, key, value);
        if (root != null) {
            root.color = BLACK; // Корень всегда черный
        }
        if (oldValue == null) {
            size++;
        }
        return oldValue;
    }

    // Left-Leaning Red-Black
    private Node insert(Node h, Node parent, Integer key, String value) {
        if (h == null) {
            Node node = new Node(key, value, RED);
            node.parent = parent;
            return node;
        }

        int cmp = key.compareTo(h.key);
        if (cmp < 0) {
            h.left = insert(h.left, h, key, value);
        } else if (cmp > 0) {
            h.right = insert(h.right, h, key, value);
        } else {
            h.value = value; // Перезапись
        }

        // Исправления для LLRB-дерева (проверка инвариантов на подъеме)
        if (isRed(h.right) && !isRed(h.left)) {
            rotateLeft(h);
            h = h.parent;
        }
        if (isRed(h.left) && isRed(h.left.left)) {
            rotateRight(h);
            h = h.parent;
        }
        if (isRed(h.left) && isRed(h.right)) {
            flipColors(h);
        }

        return h;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Integer k = (Integer) key;
        String oldValue = get(k);
        if (oldValue != null) {
            root = deleteSimple(root, k);
            if (root != null) {
                root.color = BLACK;
            }
            size--;
        }
        return oldValue;
    }

    private Node deleteSimple(Node h, Integer key) {
        if (h == null) return null;

        int cmp = key.compareTo(h.key);
        if (cmp < 0) {
            h.left = deleteSimple(h.left, key);
            if (h.left != null) h.left.parent = h;
        } else if (cmp > 0) {
            h.right = deleteSimple(h.right, key);
            if (h.right != null) h.right.parent = h;
        } else {
            // Узел найден
            if (h.left == null) {
                if (h.right != null) h.right.parent = h.parent;
                return h.right;
            }
            if (h.right == null) {
                if (h.left != null) h.left.parent = h.parent;
                return h.left;
            }

            // Если оба ребенка на месте, находим преемника (минимальный в правом поддереве)
            Node min = findMin(h.right);
            // Копируем данные преемника в текущий узел, но безопасно удаляем преемника снизу
            h.key = min.key;
            h.value = min.value;
            h.right = deleteSimple(h.right, min.key);
            if (h.right != null) h.right.parent = h;
        }

        // Восстановление LLRB свойств на обратном пути из рекурсии
        if (isRed(h.right) && !isRed(h.left)) {
            rotateLeft(h);
            h = h.parent; // обновляем ссылку на новый корень после поворота
        }
        if (isRed(h.left) && isRed(h.left.left)) {
            rotateRight(h);
            h = h.parent;
        }
        if (isRed(h.left) && isRed(h.right)) {
            flipColors(h);
        }

        return h;
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    @Override
    public String toString() {
        if (isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node != null) {
            inOrder(node.left, sb);
            if (sb.length() > 1) sb.append(", ");
            sb.append(node.key).append("=").append(node.value);
            inOrder(node.right, sb);
        }
    }


    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap subMap = new MyRbMap();
        addHeadMap(root, toKey, subMap);
        return subMap;
    }

    private void addHeadMap(Node node, Integer toKey, MyRbMap subMap) {
        if (node == null) return;
        // Если ключ узла меньше toKey, он и всё его левое поддерево потенциально подходит,
        // но нужно строго проверять по условию SortedMap.headMap (ключи < toKey)
        int cmp = node.key.compareTo(toKey);
        if (cmp < 0) {
            subMap.put(node.key, node.value);
            addHeadMap(node.left, toKey, subMap);
            addHeadMap(node.right, toKey, subMap); // в правом могут быть ключи меньше toKey
        } else {
            // Если ключ больше или равен, идем только влево
            addHeadMap(node.left, toKey, subMap);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap subMap = new MyRbMap();
        addTailMap(root, fromKey, subMap);
        return subMap;
    }

    private void addTailMap(Node node, Integer fromKey, MyRbMap subMap) {
        if (node == null) return;
        int cmp = node.key.compareTo(fromKey);
        if (cmp >= 0) {
            // Если ключ больше или равен fromKey, он подходит.
            // Также проверяем левое поддерево, но там тоже могут быть элементы >= fromKey
            subMap.put(node.key, node.value);
            addTailMap(node.left, fromKey, subMap);
            addTailMap(node.right, fromKey, subMap);
        } else {
            // Если ключ меньше fromKey, то в левом поддереве точно ничего нет, идем вправо
            addTailMap(node.right, fromKey, subMap);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        SortedMap<Integer, String> map = tailMap(fromKey);
        return ((MyRbMap) map).headMap(toKey);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {

    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Set<Integer> keySet() {
        return Set.of();
    }

    @Override
    public Collection<String> values() {
        return List.of();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }
}