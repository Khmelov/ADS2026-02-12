package by.it.group510901.hammoudi.lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {

    // Узел splay-дерева.
    private static class Node {
        Integer key;
        String value;
        Node left, right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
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
    public boolean containsKey(Object key) {
        if (root == null) return false;
        // Поднимаем узел с данным ключом (или ближайший) в корень
        root = splay(root, (Integer) key);
        // После splay в корне может быть не точный ключ, поэтому проверяем равенство
        return root.key.equals(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    // Рекурсивный поиск значения в дереве.
    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (node.value == null ? value == null : node.value.equals(value)) return true;
        // Если значение найдено слева, справа уже не ищем
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (root == null) return null;
        // Поднимаем узел с данным ключом (или ближайший) в корень
        root = splay(root, (Integer) key);
        // Если в корне именно искомый ключ — возвращаем значение
        if (root.key.equals(key)) {
            return root.value;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        // Если дерево пустое — создаём корень
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        // Поднимаем узел с данным ключом (или ближайший) в корень
        root = splay(root, key);
        int cmp = key.compareTo(root.key);
        // Ключ уже существует: заменяем значение и возвращаем старое
        if (cmp == 0) {
            String old = root.value;
            root.value = value;
            return old;
        }
        // Создаём новый узел и делаем его корнем.
        Node newNode = new Node(key, value);
        if (cmp < 0) {
            // левое поддерево корня переходит к новому узлу,
            // сам старый корень становится правым потомком
            newNode.left = root.left;
            newNode.right = root;
            root.left = null;
        } else {
            // правое поддерево корня переходит к новому узлу,
            // сам старый корень становится левым потомком
            newNode.right = root.right;
            newNode.left = root;
            root.right = null;
        }
        root = newNode;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (root == null) return null;
        // Поднимаем узел с данным ключом (или ближайший) в корень
        root = splay(root, (Integer) key);
        // Если в корне не искомый ключ — удалять нечего
        if (!root.key.equals(key)) {
            return null;
        }
        String oldValue = root.value;
        // Удаляем корень: если нет левого поддерева, корнем становится правое
        if (root.left == null) {
            root = root.right;
        } else {
            // Запоминаем правое поддерево,
            // затем присоединяем правое поддерево справа
            Node rightSubtree = root.right;
            root = splay(root.left, (Integer) key);
            root.right = rightSubtree;
        }
        size--;
        return oldValue;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap map = new MySplayMap();
        // Собираем все ключи строго меньше toKey
        addToMap(root, map, null, toKey, true);
        return map;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap map = new MySplayMap();
        // Собираем все ключи, начиная с fromKey включительно
        addToMap(root, map, fromKey, null, false);
        return map;
    }

    // Симметричный обход дерева с копированием подходящих пар в новую map.
    private void addToMap(Node node, MySplayMap map, Integer fromKey, Integer toKey, boolean head) {
        if (node == null) return;
        addToMap(node.left, map, fromKey, toKey, head);
        boolean include = true;
        if (head && toKey != null) {
            if (node.key.compareTo(toKey) >= 0) include = false;
        }
        if (!head && fromKey != null) {
            if (node.key.compareTo(fromKey) < 0) include = false;
        }
        if (include) {
            map.put(node.key, node.value);
        }
        addToMap(node.right, map, fromKey, toKey, head);
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    // Наибольший ключ строго меньше заданного.
    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Integer result = null;

        while (cur != null) {
            if (cur.key.compareTo(key) < 0) {
                // Текущий ключ подходит, но может быть ещё больше подходящий справа
                result = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }

        return result;
    }

    // Наибольший ключ, не превышающий заданный
    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Integer result = null;

        while (cur != null) {
            if (cur.key.compareTo(key) <= 0) {
                // Текущий ключ подходит, ищем возможный больший подходящий справа
                result = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }

        return result;
    }

    // Наименьший ключ, не меньший заданного (>= key).
    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Integer result = null;

        while (cur != null) {
            if (cur.key.compareTo(key) >= 0) {
                // Текущий ключ подходит, ищем возможный меньший подходящий слева
                result = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }

        return result;
    }

    // Наименьший ключ строго больше заданного.
    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Integer result = null;

        while (cur != null) {
            if (cur.key.compareTo(key) > 0) {
                // Текущий ключ подходит, ищем возможный меньший подходящий слева
                result = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }

        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);

        // Убираем лишнюю запятую и пробел после последнего элемента
        if (size > 0) sb.setLength(sb.length() - 2);

        sb.append("}");
        return sb.toString();
    }

    // Симметричный обход: вывод пар key=value по возрастанию ключей.
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }


    // Splay-операция сверху вниз.
    // Поднимает ключ key (или ближайший к нему) в корень и возвращает новый корень.
    private Node splay(Node root, Integer key) {
        if (root == null) return null;

        // Фиктивный заголовок для сборки левого и правого деревьев
        Node header = new Node(null, null);
        Node leftTreeMax = header;   // максимум в левом собранном дереве
        Node rightTreeMin = header;  // минимум в правом собранном дереве

        while (true) {
            int cmp = key.compareTo(root.key);

            if (cmp < 0) {
                // Искомый ключ меньше текущего — идём влево
                if (root.left == null) break;

                // Двойной поворот (zig-zig) влево-влево
                if (key.compareTo(root.left.key) < 0) {
                    Node temp = root.left;
                    root.left = temp.right;
                    temp.right = root;
                    root = temp;

                    if (root.left == null) break;
                }

                // Присоединяем текущий узел к правому собранному дереву
                rightTreeMin.left = root;
                rightTreeMin = root;
                root = root.left;
            } else if (cmp > 0) {
                // Искомый ключ больше текущего — идём вправо
                if (root.right == null) break;

                // Двойной поворот (zig-zig) вправо-вправо
                if (key.compareTo(root.right.key) > 0) {
                    Node temp = root.right;
                    root.right = temp.left;
                    temp.left = root;
                    root = temp;

                    if (root.right == null) break;
                }

                // Присоединяем текущий узел к левому собранному дереву
                leftTreeMax.right = root;
                leftTreeMax = root;
                root = root.right;
            } else {
                // Ключ найден
                break;
            }
        }

        // Собираем дерево обратно: левое собранное + root + правое собранное
        leftTreeMax.right = root.left;
        rightTreeMin.left = root.right;
        root.left = header.right;
        root.right = header.left;

        return root;
    }

    // Для натурального порядка comparator() возвращает null.
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    // Ниже операции, которые в данной реализации не поддерживаются.

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }
}