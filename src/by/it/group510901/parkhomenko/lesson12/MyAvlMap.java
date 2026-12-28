package by.it.group510901.parkhomenko.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

// Словарь на АВЛ-дереве с разницей высот ветвей не больше 1.
public class MyAvlMap implements Map<Integer, String> {

    // Узел хранит пару, высоту и ссылки на детей.
    private static class Node {
        int key;
        String value;
        int height = 1;
        Node left;
        Node right;

        // Создаём лист высотой 1.
        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    // это корень дерева
    private Node root;
    // количество элементов в словаре
    private int size;

    // Возвращаем высоту узла или 0 для пустой ветки.
    private static int height(Node node) {
        return node == null ? 0 : node.height;
    }

    // Высота узла равна высоте большей ветки плюс 1.
    private static void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    // Баланс равен высоте слева минус высота справа.
    private static int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    // Правый поворот поднимает левого ребёнка.
    private static Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    // Левый поворот поднимает правого ребёнка.
    private static Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    // Исправляем перекос одинарным или двойным поворотом.
    private static Node balance(Node node) {
        updateHeight(node);
        int factor = balanceFactor(node);
        if (factor > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (factor < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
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

    // Вставляем лист и балансируем дерево на обратном пути.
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

    // Удаляем узел и восстанавливаем баланс ветки.
    private static Node delete(Node node, int key) {
        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            // При двух детях заменяем узел минимумом справа.
            Node next = node.right;
            while (next.left != null) {
                next = next.left;
            }
            node.key = next.key;
            node.value = next.value;
            node.right = delete(node.right, next.key);
        }
        return balance(node);
    }

    // Добавляем пару или меняем значение по ключу.
    @Override
    public String put(Integer key, String value) {
        Node node = find(key);
        if (node != null) {
            String previous = node.value;
            node.value = value;
            return previous;
        }
        root = insert(root, key, value);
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
        root = delete(root, number);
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

    // Заглушки вне задания A.
    // Поиск по значению.
    @Override
    public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }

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
