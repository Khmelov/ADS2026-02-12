package by.it.group510901.filimonova.lesson01.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

// словарь (ключ -> значение) на основе АВЛ-дерева.
// АВЛ-дерево - это дерево поиска, в котором у каждого узла
// высоты левого и правого поддеревьев отличаются не больше чем на 1.
public class MyAvlMap implements Map<Integer, String> {

    // узел дерева
    private static class Node {
        Integer key;
        String value;
        Node left;   // поддерево с ключами меньше key
        Node right;  // поддерево с ключами больше key
        int height;  // высота поддерева с корнем в этом узле (лист имеет высоту 1)

        Node(Integer key, String value) { //присваивание значения полю класса
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;  // корень дерева (null, если словарь пуст)
    private int size;   // количество пар ключ-значение

    /////////////////////////////////////////////////////////////////////////
    //////                Вспомогательные методы АВЛ-дерева            ///////
    /////////////////////////////////////////////////////////////////////////

    // высота поддерева. у пустого поддерева высота 0
    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return node.height;
    }

    // пересчитать высоту узла по высотам его детей
    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    // баланс-фактор: высота левого минус высота правого.
    // в сбалансированном АВЛ-дереве он равен -1, 0 или 1.
    private int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    // Правый поворот вокруг node
        private Node rotateRight(Node node) {
        Node x = node.left;
        node.left = x.right;   // поддерево переходит к node
        x.right = node;        // node становится правым ребёнком x
        updateHeight(node);    // node теперь ниже
        updateHeight(x);
        return x;              // x новый корень этого поддерева
    }

    // левый поворот зеркальный правому
    private Node rotateLeft(Node node) {
        Node x = node.right;
        node.right = x.left;
        x.left = node;
        updateHeight(node);
        updateHeight(x);
        return x;
    }

    // восстановить баланс узла после вставки или удаления в его поддереве.
    // возвращает новый корень этого поддерева.
    private Node balance(Node node) {
        updateHeight(node);
        int bf = balanceFactor(node);

        if (bf > 1) {                              // перевес влево
            if (balanceFactor(node.left) < 0) {    // случай "лево-право":
                node.left = rotateLeft(node.left); // сначала малый поворот левого ребёнка
            }
            return rotateRight(node);              // затем правый поворот
        }
        if (bf < -1) {                               // перевес вправо
            if (balanceFactor(node.right) > 0) {     // случай "право-лево"
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node; // баланс в порядке, поворот не нужен
    }

    // Найти узел с данным ключом обычным спуском по дереву поиска
    private Node findNode(Integer key) {
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                return current;
            } else if (cmp < 0) {
                current = current.left;   // искомый ключ меньше - идём влево
            } else {
                current = current.right;  // больше - вправо
            }
        }
        return null;
    }

    // Рекурсивная вставка НОВОГО ключа (что ключа нет, проверено заранее)
    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            return new Node(key, value); // дошли до пустого места - здесь новый лист
        }
        if (key.compareTo(node.key) < 0) {
            node.left = insert(node.left, key, value);
        } else {
            node.right = insert(node.right, key, value);
        }
        return balance(node); // на обратном пути рекурсии балансируем каждый узел
    }

    // Узел с минимальным ключом в поддереве (самый левый)
    private Node minNode(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    // Рекурсивное удаление ключа (что ключ есть, проверено заранее)
    private Node delete(Node node, Integer key) {
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            // Нашли удаляемый узел
            if (node.left == null) {
                return node.right;  // нет левого ребёнка - ставим на место правого
            }
            if (node.right == null) {
                return node.left;   // нет правого - ставим левого
            }
            // Два ребёнка: копируем сюда минимальный узел правого поддерева
            // (следующий по порядку ключ), а сам тот узел удаляем справа
            Node min = minNode(node.right);
            node.key = min.key;
            node.value = min.value;
            node.right = delete(node.right, min.key);
        }
        return balance(node); // после удаления тоже балансируем
    }

    // Обход дерева в порядке возрастания ключей: левое, узел, правое
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);
        if (sb.length() > 1) {
            sb.append(", ");  // перед всеми элементами, кроме первого, ставим разделитель
        }
        sb.append(node.key).append('=').append(node.value);
        inOrder(node.right, sb);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    @Override
    public String put(Integer key, String value) {
        Node found = findNode(key);
        if (found != null) {
            String old = found.value;  // ключ уже есть - просто заменяем значение
            found.value = value;
            return old;                // и возвращаем старое значение
        }
        root = insert(root, key, value); // ключа нет - вставляем новый узел
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node found = findNode((Integer) key);
        if (found == null) {
            return null;               // удалять нечего
        }
        String old = found.value;      // запоминаем ДО удаления: узел может быть перезаписан
        root = delete(root, (Integer) key);
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        Node found = findNode((Integer) key);
        if (found == null) {
            return null;
        }
        return found.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null; // узлы без ссылок удалит сборщик мусора
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса Map (не требуются по заданию)  //////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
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
}
