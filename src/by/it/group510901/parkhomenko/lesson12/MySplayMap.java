package by.it.group510901.parkhomenko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

// Словарь на splay-дереве
// самоорганизующееся бинарное дерево поиска.
public class MySplayMap implements NavigableMap<Integer, String> {

    // Узел хранит пару и ссылки на детей и родителя.
    private static class Node {
        final int key;
        String value;
        Node parent;
        Node left;
        Node right;

        // Создаём узел с ключом и значением.
        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    // Корень дерева.
    private Node root;
    // Число записей в словаре.
    private int size;

    // Одним поворотом поднимаем узел на место родителя.
    private void rotateUp(Node node) {
        Node parent = node.parent;
        Node grandparent = parent.parent;
        if (node == parent.left) {
            parent.left = node.right;
            if (parent.left != null) {
                parent.left.parent = parent;
            }
            node.right = parent;
        } else {
            parent.right = node.left;
            if (parent.right != null) {
                parent.right.parent = parent;
            }
            node.left = parent;
        }
        parent.parent = node;
        node.parent = grandparent;
        if (grandparent == null) {
            root = node;
        } else if (grandparent.left == parent) {
            grandparent.left = node;
        } else {
            grandparent.right = node;
        }
    }

    // Поднимаем узел в корень поворотами Zig, Zig-Zig или Zig-Zag.
    private void splay(Node node) {
        while (node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;
            if (grandparent != null) {
                if ((parent.left == node) == (grandparent.left == parent)) {
                    rotateUp(parent);
                } else {
                    rotateUp(node);
                }
            }
            rotateUp(node);
        }
    }

    // обычный поиск по бинарному дереву дополнен операцией Splay
    private Node find(int key) {
        Node node = root;
        Node last = null;
        while (node != null) {
            last = node;
            if (key == node.key) {
                splay(node);
                return node;
            }
            node = key < node.key ? node.left : node.right;
        }
        if (last != null) {
            splay(last);
        }
        return null;
    }

    // Обновляем значение или вставляем новый узел в корень.
    @Override
    public String put(Integer key, String value) {
        int number = key;
        Node existing = find(number);
        if (existing != null) {
            String previous = existing.value;
            existing.value = value;
            return previous;
        }
        Node node = new Node(number, value);
        if (root != null) {
            if (number < root.key) {
                node.left = root.left;
                node.right = root;
                root.left = null;
                if (node.left != null) {
                    node.left.parent = node;
                }
            } else {
                node.right = root.right;
                node.left = root;
                root.right = null;
                if (node.right != null) {
                    node.right.parent = node;
                }
            }
            root.parent = node;
        }
        root = node;
        size++;
        return null;
    }

    // Удаляем узел из корня и соединяем поддеревья.
    @Override
    public String remove(Object key) {
        Node removed = find((Integer) key);
        if (removed == null) {
            return null;
        }
        Node left = removed.left;
        Node right = removed.right;
        if (right != null) {
            right.parent = null;
        }
        if (left == null) {
            root = right;
        } else {
            // У максимума левой ветки свободна правая ссылка.
            left.parent = null;
            root = left;
            splay(maximum(left));
            root.right = right;
            if (right != null) {
                right.parent = root;
            }
        }
        size--;
        return removed.value;
    }

    // Возвращаем значение по ключу или null.
    @Override
    public String get(Object key) {
        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    // Проверяем наличие ключа через find.
    @Override
    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    // Ищем значение, обходя узлы по возрастанию ключей.
    @Override
    public boolean containsValue(Object value) {
        for (Node node = minimum(root); node != null; node = next(node)) {
            if (Objects.equals(value, node.value)) {
                return true;
            }
        }
        return false;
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

    // Находим минимум в крайнем левом узле.
    private static Node minimum(Node node) {
        while (node != null && node.left != null) {
            node = node.left;
        }
        return node;
    }

    // Находим максимум в крайнем правом узле.
    private static Node maximum(Node node) {
        while (node != null && node.right != null) {
            node = node.right;
        }
        return node;
    }

    // Находим следующий узел по возрастанию ключей.
    private static Node next(Node node) {
        if (node.right != null) {
            return minimum(node.right);
        }
        while (node.parent != null && node.parent.right == node) {
            node = node.parent;
        }
        return node.parent;
    }

    // Поднимаем минимум в корень и возвращаем его ключ.
    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = minimum(root);
        splay(node);
        return node.key;
    }

    // Поднимаем максимум в корень и возвращаем его ключ.
    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = maximum(root);
        splay(node);
        return node.key;
    }

    // Ищем ближайший ключ снизу или сверху с учётом равенства.
    private Node findNeighbor(int key, boolean lower, boolean inclusive) {
        Node best = null;
        Node last = null;
        Node node = root;
        while (node != null) {
            last = node;
            if (inclusive && node.key == key) {
                best = node;
                break;
            }
            if (lower) {
                if (node.key < key) {
                    best = node;
                    node = node.right;
                } else {
                    node = node.left;
                }
            } else if (node.key > key) {
                best = node;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        if (last != null) {
            splay(last);
        }
        return best;
    }

    // Возвращаем ключ узла или null.
    private static Integer keyOf(Node node) {
        return node == null ? null : node.key;
    }

    // Наибольший ключ < key.
    @Override
    public Integer lowerKey(Integer key) {
        return keyOf(findNeighbor(key, true, false));
    }

    // Наибольший ключ ≤ key.
    @Override
    public Integer floorKey(Integer key) {
        return keyOf(findNeighbor(key, true, true));
    }

    // Наименьший ключ ≥ key.
    @Override
    public Integer ceilingKey(Integer key) {
        return keyOf(findNeighbor(key, false, true));
    }

    // Наименьший ключ > key.
    @Override
    public Integer higherKey(Integer key) {
        return keyOf(findNeighbor(key, false, false));
    }

    // Копируем пары с ключами < toKey.
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        int limit = toKey;
        MySplayMap result = new MySplayMap();
        for (Node node = minimum(root); node != null && node.key < limit; node = next(node)) {
            result.put(node.key, node.value);
        }
        return result;
    }

    // Копируем пары с ключами ≥ fromKey.
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        for (Node node = findNeighbor(fromKey, false, true); node != null; node = next(node)) {
            result.put(node.key, node.value);
        }
        return result;
    }

    // Выводим пары по возрастанию ключей через next.
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("{");
        for (Node node = minimum(root); node != null; node = next(node)) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(node.key).append('=').append(node.value);
        }
        return text.append('}').toString();
    }

    // null означает естественный порядок ключей.
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    // Заглушки вне задания C.
    // Пара с наибольшим ключом < key.
    @Override
    public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }

    // Пара с наибольшим ключом ≤ key.
    @Override
    public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }

    // Пара с наименьшим ключом ≥ key.
    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }

    // Пара с наименьшим ключом > key.
    @Override
    public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }

    // Пара с минимальным ключом.
    @Override
    public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }

    // Пара с максимальным ключом.
    @Override
    public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }

    // Удаление и возврат минимальной пары.
    @Override
    public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }

    // Удаление и возврат максимальной пары.
    @Override
    public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }

    // Словарь в обратном порядке.
    @Override
    public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }

    // Множество ключей с поиском соседей.
    @Override
    public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }

    // Ключи по убыванию.
    @Override
    public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }

    // Диапазон с настраиваемыми границами.
    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException();
    }

    // Верхняя граница с учётом inclusive.
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { throw new UnsupportedOperationException(); }

    // Нижняя граница с учётом inclusive.
    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { throw new UnsupportedOperationException(); }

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
