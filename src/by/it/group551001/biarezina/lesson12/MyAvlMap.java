package by.it.group551001.biarezina.lesson12;

//    Задание на уровень А
//
//    Создайте class MyAvlMap, который реализует интерфейс Map<Integer, String>
//    и работает на основе АВЛ-дерева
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
//                put(Integer, String)
//                remove(Integer)
//                get(Integer)
//                containsKey(Integer)
//
//                size()
//                clear()
//                isEmpty()


import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map {

    private static class Node {
        Integer key;
        String value;
        int height;
        Node left;
        Node right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // Новый узел всегда создается как лист (высота = 1)
        }
    }

    private Node root = null;
    private int size = 0;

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
        if (!(key instanceof Integer)) {
            return false;
        }
        return findNode(root, (Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findNode(root, (Integer) key);
        return node == null ? null : node.value;
    }

    private Node findNode(Node node, Integer key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            return findNode(node.left, key);
        } else if (cmp > 0) {
            return findNode(node.right, key);
        } else {
            return node;
        }
    }

    @Override
    public Object put(Object key, Object value) {
        if (key == null) {
            System.out.println("Key cannot be null");
        }
        String oldValue = get(key);
        root = insert(root, (Integer) key, (String) value);
        return oldValue;
    }

    private Node insert(Node curr_node, Integer key, String value) {

        if (curr_node == null) {
            size++;
            return new Node(key, value);
        }

        int cmp = key.compareTo(curr_node.key);
        if (cmp < 0) {
            curr_node.left = insert(curr_node.left, key, value);
        } else if (cmp > 0){
            curr_node.right = insert(curr_node.right, key, value);
        } else {
            curr_node.value = value;
            return curr_node;
        }

        updateHeight(curr_node);
        int balance = getBalance(curr_node);

        if (balance > 1 && getBalance(curr_node.left) >= 0) {
            return right_rotate(curr_node);
        }
        if (balance < -1 && getBalance(curr_node.right) <= 0) {
            return left_rotate(curr_node);
        }

        if (balance > 1 && getBalance(curr_node.left) < 0) {
            curr_node.left = left_rotate(curr_node.left);
            return right_rotate(curr_node);
        }
        if (balance < -1 && getBalance(curr_node.right) > 0) {
            curr_node.right = right_rotate(curr_node.right);
            return left_rotate(curr_node);
        }

        return curr_node;

    }

    private Node right_rotate(Node node) {
        Node x1 = node.left;
        Node x2 = x1.right;

        x1.right = node;
        node.left = x2;

        updateHeight(node);
        updateHeight(x1);

        return x1;
    }

    private Node left_rotate(Node node) {
        Node x1 = node.right;
        Node x2 = x1.left;

        x1.left = node;
        node.right = x2;

        updateHeight(node);
        updateHeight(x1);

        return x1;
    }

    private void updateHeight(Node node) {
        node.height = Math.max(height(node.left), height(node.right)) + 1;
    }

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private Integer getBalance(Node node) {
        if (node == null) {
            return 0;
        }
        return height(node.left) - height(node.right);
    }


    @Override
    public Object remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        String oldValue = get(key);
        root = deleteNode(root, (Integer) key);
        return oldValue;
    }

    private Node deleteNode(Node node, Integer key) {
        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = deleteNode(node.left, key);
        } else if (cmp > 0) {
            node.right = deleteNode(node.right, key);
        } else {

            if (node.left == null || node.right == null) {
                Node temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    node = null;
                } else {
                    node = temp;
                }
                size--;
            } else {
                Node temp = findMin(node.right);
                node.key = temp.key;
                node.value = temp.value;
                node.right = deleteNode(node.right, temp.key);
            }
        }

        if (node == null) {
            return null;
        }

        updateHeight(node);

        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) {
            return right_rotate(node);
        }
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = left_rotate(node.left);
            return right_rotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) {
            return left_rotate(node);
        }
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = right_rotate(node.right);
            return left_rotate(node);
        }

        return node;
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderTraversal(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void inOrderTraversal(Node node, StringBuilder sb) {
        if (node != null) {
            inOrderTraversal(node.left, sb);
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(node.key).append("=").append(node.value);
            inOrderTraversal(node.right, sb);
        }
    }

    @Override
    public void putAll(Map m) {

    }

    @Override
    public void clear() {
        root = null;
        size = 0;

    }

    @Override
    public Set keySet() {
        return Set.of();
    }

    @Override
    public Collection values() {
        return List.of();
    }

    @Override
    public Set<Entry> entrySet() {
        return Set.of();
    }


    }

