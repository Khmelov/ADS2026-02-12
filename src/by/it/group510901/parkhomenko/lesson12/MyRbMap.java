package by.it.group510901.parkhomenko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

// Словарь на красно-чёрном дереве с левым наклоном красных связей.
public class MyRbMap implements SortedMap<Integer, String> {

    // Узел хранит пару, цвет и ссылки на детей.
    private static class Node {
        int key;
        String value;
        boolean red = true;
        Node left;
        Node right;

        // Создаём красный лист.
        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    // Корень дерева.
    private Node root;
    // Число записей в словаре.
    private int size;

    // Проверяем цвет узла. null считаем чёрным.
    private static boolean isRed(Node node) {
        return node != null && node.red;
    }

    // Проверяем, красный ли левый ребёнок.
    private static boolean hasRedLeft(Node node) {
        return node != null && isRed(node.left);
    }

    // Левый поворот передаёт цвет корня правому ребёнку.
    private static Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        newRoot.red = node.red;
        node.red = true;
        return newRoot;
    }

    // Правый поворот передаёт цвет корня левому ребёнку.
    private static Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        newRoot.red = node.red;
        node.red = true;
        return newRoot;
    }

    // Меняем цвета узла и обоих детей на противоположные.
    private static void flipColors(Node node) {
        node.red = !node.red;
        node.left.red = !node.left.red;
        node.right.red = !node.right.red;
    }

    // Восстанавливаем баланс поворотами и перекрашиванием.
    private static Node balance(Node node) {
        if (isRed(node.right) && !isRed(node.left)) {
            node = rotateLeft(node);
        }
        if (isRed(node.left) && hasRedLeft(node.left)) {
            node = rotateRight(node);
        }
        if (isRed(node.left) && isRed(node.right)) {
            flipColors(node);
        }
        return node;
    }

    // Ищем ключ в бинарном дереве поиска.
    private Node find(int key) {
        Node node = root;
        while (node != null && key != node.key) {
            node = key < node.key ? node.left : node.right;
        }
        return node;
    }

    // Вставляем красный лист и балансируем ветку.
    private static Node insert(Node node, int key, String value) {
        if (node == null) {
            return new Node(key, value);
        }
        if (key < node.key) {
            node.left = insert(node.left, key, value);
        } else {
            node.right = insert(node.right, key, value);
        }
        return balance(node);
    }

    // Перед удалением переносим красную связь влево.
    private static Node moveRedLeft(Node node) {
        flipColors(node);
        if (hasRedLeft(node.right)) {
            node.right = rotateRight(node.right);
            node = rotateLeft(node);
            flipColors(node);
        }
        return node;
    }

    // Перед удалением переносим красную связь вправо.
    private static Node moveRedRight(Node node) {
        flipColors(node);
        if (hasRedLeft(node.left)) {
            node = rotateRight(node);
            flipColors(node);
        }
        return node;
    }

    // Находим минимум в крайнем левом узле.
    private static Node minimum(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    // Удаляем минимум и восстанавливаем баланс.
    private static Node deleteMinimum(Node node) {
        if (node.left == null) {
            return null;
        }
        if (!isRed(node.left) && !hasRedLeft(node.left)) {
            node = moveRedLeft(node);
        }
        node.left = deleteMinimum(node.left);
        return balance(node);
    }

    // Удаляем узел с сохранением правил красно-чёрного дерева.
    private static Node delete(Node node, int key) {
        if (key < node.key) {
            if (!isRed(node.left) && !hasRedLeft(node.left)) {
                node = moveRedLeft(node);
            }
            node.left = delete(node.left, key);
        } else {
            if (isRed(node.left)) {
                node = rotateRight(node);
            }
            if (key == node.key && node.right == null) {
                return null;
            }
            if (!isRed(node.right) && !hasRedLeft(node.right)) {
                node = moveRedRight(node);
            }
            if (key == node.key) {
                Node next = minimum(node.right);
                node.key = next.key;
                node.value = next.value;
                node.right = deleteMinimum(node.right);
            } else {
                node.right = delete(node.right, key);
            }
        }
        return balance(node);
    }

    // Добавляем или обновляем пару. После вставки красим корень в чёрный.
    @Override
    public String put(Integer key, String value) {
        Node node = find(key);
        if (node != null) {
            String previous = node.value;
            node.value = value;
            return previous;
        }
        root = insert(root, key, value);
        root.red = false;
        size++;
        return null;
    }

    // Удаляем пару по ключу и возвращаем старое значение.
    @Override
    public String remove(Object key) {
        int number = (Integer) key;
        Node node = find(number);
        if (node == null) {
            return null;
        }
        String previous = node.value;
        if (!isRed(root.left) && !isRed(root.right)) {
            root.red = true;
        }
        root = delete(root, number);
        if (root != null) {
            root.red = false;
        }
        size--;
        return previous;
    }

    // Возвращаем значение по ключу или null.
    @Override
    public String get(Object key) {
        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    // Проверяем наличие ключа.
    @Override
    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    // Рекурсивно ищем значение в обеих ветках.
    private static boolean hasValue(Node node, Object value) {
        return node != null && (Objects.equals(node.value, value)
                || hasValue(node.left, value) || hasValue(node.right, value));
    }

    // Проверяем наличие значения в словаре.
    @Override
    public boolean containsValue(Object value) {
        return hasValue(root, value);
    }

    // Возвращаем число записей.
    @Override
    public int size() {
        return size;
    }

    // Проверяем, пуст ли словарь.
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Обнуляем корень и размер.
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // Возвращаем минимальный ключ.
    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        return minimum(root).key;
    }

    // Возвращаем максимальный ключ.
    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.key;
    }

    // Копируем пары с ключами from ≤ key < to.
    private static void copyRange(Node node, long from, long to, MyRbMap result) {
        if (node == null) {
            return;
        }
        if (node.key > from) {
            copyRange(node.left, from, to, result);
        }
        if (from <= node.key && node.key < to) {
            result.put(node.key, node.value);
        }
        if (node.key < to) {
            copyRange(node.right, from, to, result);
        }
    }

    // Копируем пары с ключами < toKey.
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        copyRange(root, Long.MIN_VALUE, toKey, result);
        return result;
    }

    // Копируем пары с ключами ≥ fromKey.
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        copyRange(root, fromKey, Long.MAX_VALUE, result);
        return result;
    }

    // Симметричный обход — левое поддерево, узел, правое поддерево.
    private static void appendEntries(Node node, StringBuilder text) {
        if (node == null) {
            return;
        }
        appendEntries(node.left, text);
        if (text.length() > 1) {
            text.append(", ");
        }
        text.append(node.key).append('=').append(node.value);
        appendEntries(node.right, text);
    }

    // Выводим пары по возрастанию ключей.
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("{");
        appendEntries(root, text);
        return text.append('}').toString();
    }

    // null означает естественный порядок ключей.
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    // Заглушки вне задания B.
    // Выбор диапазона ключей.
    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }

    // Добавление всех пар из другого словаря.
    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) { throw new UnsupportedOperationException(); }

    // Множество ключей.
    @Override
    public Set<Integer> keySet() { throw new UnsupportedOperationException(); }

    // Коллекция значений.
    @Override
    public Collection<String> values() { throw new UnsupportedOperationException(); }

    // Множество пар ключ–значение.
    @Override
    public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
