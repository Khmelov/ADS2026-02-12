package by.it.group510901.dremluk.lesson12;

import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.SortedMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Comparator;
import java.util.Set;
import java.util.Collection;

public class MySplayMap implements NavigableMap<Integer, String> {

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
    public boolean containsKey(Object key) { //есть ли ключ
        if (root == null) return false;
        root = splay(root, (Integer) key); //поднимаем ключ к корню
        return root.key.equals(key);       //если он в корне — есть
    }

    @Override
    public boolean containsValue(Object value) { //есть ли значение
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) { //рекурсивный поиск значения
        if (node == null) return false;
        if (node.value == null ? value == null : node.value.equals(value)) return true; //нашли
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value); //в поддеревьях
    }

    @Override
    public String get(Object key) {
        if (root == null) return null;
        root = splay(root, (Integer) key); //поднимаем ключ к корню
        if (root.key.equals(key)) return root.value; //нашли
        return null;
    }

    @Override
    public String put(Integer key, String value) { //вставка
        if (root == null) {                        //пустое дерево
            root = new Node(key, value);
            size++;
            return null;
        }
        root = splay(root, key);
        int cmp = key.compareTo(root.key);
        if (cmp == 0) {                            //ключ уже есть — обновляем
            String old = root.value;
            root.value = value;
            return old;
        }
        Node newNode = new Node(key, value);       //новый узел станет корнем
        if (cmp < 0) {                             //новый ключ меньше корня
            newNode.left = root.left;
            newNode.right = root;
            root.left = null;
        } else {                                   //новый ключ больше корня
            newNode.right = root.right;
            newNode.left = root;
            root.right = null;
        }
        root = newNode;                            //новый узел — корень
        size++;
        return null;
    }

    @Override
    public String remove(Object key) { //удаление
        if (root == null) return null;
        root = splay(root, (Integer) key);         //поднимаем ключ к корню
        if (!root.key.equals(key)) return null;    //такого ключа нет
        String oldValue = root.value;
        if (root.left == null) {                   //нет левого поддерева
            root = root.right;
        } else {
            Node rightSubtree = root.right;        //запоминаем правое
            root = splay(root.left, (Integer) key); //максимум левого — в корень
            root.right = rightSubtree;             //присоединяем правое
        }
        size--;
        return oldValue;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) { //часть < toKey
        MySplayMap map = new MySplayMap();
        addToMap(root, map, null, toKey, true); //head = true
        return map;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) { //часть >= fromKey
        MySplayMap map = new MySplayMap();
        addToMap(root, map, fromKey, null, false); //head = false
        return map;
    }

    private void addToMap(Node node, MySplayMap map, Integer fromKey, Integer toKey, boolean head) { //копирование подходящих
        if (node == null) return;
        addToMap(node.left, map, fromKey, toKey, head);
        boolean include = true;
        if (head && toKey != null) {               //headMap: key < toKey
            if (node.key.compareTo(toKey) >= 0) include = false;
        }
        if (!head && fromKey != null) {            //tailMap: key >= fromKey
            if (node.key.compareTo(fromKey) < 0) include = false;
        }
        if (include) map.put(node.key, node.value);
        addToMap(node.right, map, fromKey, toKey, head);
    }

    @Override
    public Integer firstKey() { //наименьший ключ
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.key;
    }

    @Override
    public Integer lastKey() { //наибольший ключ
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public Integer lowerKey(Integer key) { //наибольший ключ < key
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) < 0) { //подходит
                result = cur.key;
                cur = cur.right;              //ищем ближе
            } else cur = cur.left;
        }
        return result;
    }

    @Override
    public Integer floorKey(Integer key) { //наибольший ключ <= key
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) <= 0) { //подходит
                result = cur.key;
                cur = cur.right;
            } else cur = cur.left;
        }
        return result;
    }

    @Override
    public Integer ceilingKey(Integer key) { //наименьший ключ >= key
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) >= 0) { //подходит
                result = cur.key;
                cur = cur.left;                //ищем ближе
            } else cur = cur.right;
        }
        return result;
    }

    @Override
    public Integer higherKey(Integer key) { //наименьший ключ > key
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) > 0) {
                result = cur.key;
                cur = cur.left;
            } else cur = cur.right;
        }
        return result;
    }

    @Override
    public String toString() { //строка {k=v, ...}
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);  //симметричный обход — по возрастанию
        if (size > 0) sb.setLength(sb.length() - 2); //убираем ", "
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) { //симметричный обход
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    /**
     * Основная операция splay: поднимает узел с ключом key к корню.
     * Итеративная реализация через два «хвоста»: leftTree (всё меньше key) и rightTree (всё больше).
     * Идея: при спуске накапливаем левую и правую части, потом собираем обратно.
     */
    private Node splay(Node root, Integer key) {
        if (root == null) return null;
        Node header = new Node(null, null); //фиктивный узел-«буфер»
        Node leftTreeMax = header;          //хвост левой части (максимум)
        Node rightTreeMin = header;         //голова правой части (минимум)

        while (true) {
            int cmp = key.compareTo(root.key);
            if (cmp < 0) {                              //искомый меньше — идём влево
                if (root.left == null) break;           //дошли до края
                if (key.compareTo(root.left.key) < 0) { //зиг-зиг: двойной поворот
                    Node temp = root.left;
                    root.left = temp.right;
                    temp.right = root;
                    root = temp;
                    if (root.left == null) break;
                }
                rightTreeMin.left = root;               //присоединяем root к правой части
                rightTreeMin = root;
                root = root.left;
            } else if (cmp > 0) {                       //искомый больше — идём вправо
                if (root.right == null) break;
                if (key.compareTo(root.right.key) > 0) { //зиг-зиг справа
                    Node temp = root.right;
                    root.right = temp.left;
                    temp.left = root;
                    root = temp;
                    if (root.right == null) break;
                }
                leftTreeMax.right = root;               //присоединяем root к левой части
                leftTreeMax = root;
                root = root.right;
            } else {
                break;                                  //нашли ключ
            }
        }
        leftTreeMax.right = root.left;  //собираем левую часть
        rightTreeMin.left = root.right; //собираем правую часть
        root.left = header.right;       //левое поддерево — накопленное слева
        root.right = header.left;       //правое — накопленное справа
        return root;                    //root теперь корень
    }

    // ================== Заглушки для остальных методов ==================

    @Override
    public Comparator<? super Integer> comparator() { //натуральный порядок
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { //не реализовано
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { //не реализовано
        throw new UnsupportedOperationException();
    }
}