package by.it.group510901.krot.lesson12;

import java.util.Map;
import java.util.Set;
import java.util.Collection;
import java.util.Comparator;
import java.util.SortedMap;
import java.util.NavigableMap;
import java.util.NavigableSet;

public class MySplayMap implements NavigableMap<Integer, String> {

    // Узел Splay-дерева
    private static class Node {
        Integer key;
        String value;

        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    // Левый поворот
    private void rotateLeft(Node node) {
        Node right = node.right;

        node.right = right.left;

        if (right.left != null) {
            right.left.parent = node;
        }

        right.parent = node.parent;

        if (node.parent == null) {
            root = right;
        } else if (node == node.parent.left) {
            node.parent.left = right;
        } else {
            node.parent.right = right;
        }

        right.left = node;
        node.parent = right;
    }

    // Правый поворот
    private void rotateRight(Node node) {
        Node left = node.left;

        node.left = left.right;

        if (left.right != null) {
            left.right.parent = node;
        }

        left.parent = node.parent;

        if (node.parent == null) {
            root = left;
        } else if (node == node.parent.left) {
            node.parent.left = left;
        } else {
            node.parent.right = left;
        }

        left.right = node;
        node.parent = left;
    }

    // Перемещение узла в корень дерева
    private void splay(Node node) {
        if (node == null) {
            return;
        }

        while (node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;

            // Zig — один поворот
            if (grandparent == null) {
                if (node == parent.left) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            }

            // Zig-Zig — два правых поворота
            else if (node == parent.left &&
                    parent == grandparent.left) {

                rotateRight(grandparent);
                rotateRight(parent);
            }

            // Zig-Zig — два левых поворота
            else if (node == parent.right &&
                    parent == grandparent.right) {

                rotateLeft(grandparent);
                rotateLeft(parent);
            }

            // Zig-Zag — левый и правый повороты
            else if (node == parent.right &&
                    parent == grandparent.left) {

                rotateLeft(parent);
                rotateRight(grandparent);
            }

            // Zig-Zag — правый и левый повороты
            else {
                rotateRight(parent);
                rotateLeft(grandparent);
            }
        }

        root = node;
    }

    // Поиск узла по ключу
    private Node findNode(Integer key) {
        Node current = root;
        Node last = null;

        while (current != null) {
            last = current;

            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                splay(current);
                return current;
            }
        }

        // Если элемент не найден,
        // перемещаем последний посещённый узел в корень
        if (last != null) {
            splay(last);
        }

        return null;
    }

    // Добавление элемента
    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        // Добавление первого элемента
        if (root == null) {
            root = new Node(key, value, null);
            size++;

            return null;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;

            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {

                // Ключ уже существует
                String oldValue = current.value;

                current.value = value;

                splay(current);

                return oldValue;
            }
        }

        Node newNode = new Node(key, value, parent);

        if (key < parent.key) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        size++;

        // Новый элемент перемещается в корень
        splay(newNode);

        return null;
    }

    // Поиск минимального узла
    private Node findMin(Node node) {
        if (node == null) {
            return null;
        }

        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    // Поиск максимального узла
    private Node findMax(Node node) {
        if (node == null) {
            return null;
        }

        while (node.right != null) {
            node = node.right;
        }

        return node;
    }

    // Удаление элемента
    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = findNode((Integer) key);

        if (node == null) {
            return null;
        }

        String oldValue = node.value;

        // После findNode удаляемый узел находится в корне
        Node left = root.left;
        Node right = root.right;

        // Отсоединяем левое поддерево
        if (left != null) {
            left.parent = null;
        }

        // Отсоединяем правое поддерево
        if (right != null) {
            right.parent = null;
        }

        node.left = null;
        node.right = null;

        // Если левого поддерева нет
        if (left == null) {
            root = right;
        } else {

            root = left;

            // Максимальный элемент левого поддерева
            Node max = findMax(left);

            // Перемещаем его в корень
            splay(max);

            // Присоединяем правое поддерево
            root.right = right;

            if (right != null) {
                right.parent = root;
            }
        }

        size--;

        return oldValue;
    }

    // Получение значения по ключу
    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = findNode((Integer) key);

        return node == null ? null : node.value;
    }

    // Проверка наличия ключа
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }

        return findNode((Integer) key) != null;
    }

    // Поиск узла по значению
    // Нерекурсивный обход с использованием parent
    private Node findValue(Object value) {
        Node current = findMin(root);

        while (current != null) {

            if (value == null
                    ? current.value == null
                    : value.equals(current.value)) {

                return current;
            }

            current = successor(current);
        }

        return null;
    }

    // Следующий узел в порядке возрастания ключей
    private Node successor(Node node) {
        if (node.right != null) {
            return findMin(node.right);
        }

        Node parent = node.parent;

        while (parent != null && node == parent.right) {
            node = parent;
            parent = parent.parent;
        }

        return parent;
    }

    // Проверка наличия значения
    @Override
    public boolean containsValue(Object value) {
        Node node = findValue(value);

        if (node == null) {
            return false;
        }

        splay(node);

        return true;
    }

    // Вывод элементов по возрастанию ключей
    @Override
    public String toString() {
        String result = "{";

        Node current = findMin(root);

        while (current != null) {
            result += current.key + "=" + current.value;

            current = successor(current);

            if (current != null) {
                result += ", ";
            }
        }

        return result + "}";
    }

    // Количество элементов
    @Override
    public int size() {
        return size;
    }

    // Очистка дерева
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // Проверка дерева на пустоту
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Все элементы с ключами меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException();
        }

        MySplayMap result = new MySplayMap();

        Node current = findMin(root);

        while (current != null && current.key < toKey) {

            result.put(current.key, current.value);

            current = successor(current);
        }

        return result;
    }

    // Все элементы с ключами не меньше fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }

        MySplayMap result = new MySplayMap();

        Node current = findMin(root);

        while (current != null) {

            if (current.key >= fromKey) {
                result.put(current.key, current.value);
            }

            current = successor(current);
        }

        return result;
    }

    // Наименьший ключ
    @Override
    public Integer firstKey() {
        Node min = findMin(root);

        if (min == null) {
            throw new java.util.NoSuchElementException();
        }

        splay(min);

        return min.key;
    }

    // Наибольший ключ
    @Override
    public Integer lastKey() {
        Node max = findMax(root);

        if (max == null) {
            throw new java.util.NoSuchElementException();
        }

        splay(max);

        return max.key;
    }

    // Наибольший ключ, строго меньший заданного
    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node current = root;
        Node result = null;
        Node last = null;

        while (current != null) {
            last = current;

            if (current.key < key) {
                result = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }

        splay(result != null ? result : last);

        return result == null ? null : result.key;
    }

    // Наибольший ключ, меньший или равный заданному
    @Override
    public Integer floorKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node current = root;
        Node result = null;
        Node last = null;

        while (current != null) {
            last = current;

            if (current.key < key) {
                result = current;
                current = current.right;
            } else if (current.key > key) {
                current = current.left;
            } else {
                result = current;
                break;
            }
        }

        splay(result != null ? result : last);

        return result == null ? null : result.key;
    }

    // Наименьший ключ, больший или равный заданному
    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node current = root;
        Node result = null;
        Node last = null;

        while (current != null) {
            last = current;

            if (current.key > key) {
                result = current;
                current = current.left;
            } else if (current.key < key) {
                current = current.right;
            } else {
                result = current;
                break;
            }
        }

        splay(result != null ? result : last);

        return result == null ? null : result.key;
    }

    // Наименьший ключ, строго больший заданного
    @Override
    public Integer higherKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node current = root;
        Node result = null;
        Node last = null;

        while (current != null) {
            last = current;

            if (current.key > key) {
                result = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }

        splay(result != null ? result : last);

        return result == null ? null : result.key;
    }

    // ==========================================
    // Остальные методы интерфейса NavigableMap
    // ==========================================

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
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
    public NavigableMap<Integer, String> subMap(
            Integer fromKey, boolean fromInclusive,
            Integer toKey, boolean toInclusive) {

        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> headMap(
            Integer toKey, boolean inclusive) {

        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> tailMap(
            Integer fromKey, boolean inclusive) {

        throw new UnsupportedOperationException();
    }

    @Override
    public SortedMap<Integer, String> subMap(
            Integer fromKey, Integer toKey) {

        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(
            Map<? extends Integer, ? extends String> m) {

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
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}