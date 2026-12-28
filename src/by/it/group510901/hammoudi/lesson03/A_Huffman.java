package by.it.group510901.hammoudi.lesson03;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.*;

//Lesson 3. A_Huffman.
//Разработайте метод encode(File file) для кодирования строки (код Хаффмана)

// По данным файла (непустой строке ss длины не более 104104),
// состоящей из строчных букв латинского алфавита,
// постройте оптимальный по суммарной длине беспрефиксный код.

// Используйте Алгоритм Хаффмана — жадный алгоритм оптимального
// безпрефиксного кодирования алфавита с минимальной избыточностью.

// В первой строке выведите количество различных букв kk,
// встречающихся в строке, и размер получившейся закодированной строки.
// В следующих kk строках запишите коды букв в формате "letter: code".
// В последней строке выведите закодированную строку. Примеры ниже

//        Sample Input 1:
//        a
//
//        Sample Output 1:
//        1 1
//        a: 0
//        0

//        Sample Input 2:
//        abacabad
//
//        Sample Output 2:
//        4 14
//        a: 0
//        b: 10
//        c: 110
//        d: 111
//        01001100100111

public class A_Huffman {

    //индекс данных из листьев
    static private final Map<Character, String> codes = new TreeMap<>();

    public static void main(String[] args) throws FileNotFoundException {
        InputStream inputStream = A_Huffman.class.getResourceAsStream("dataA.txt");
        A_Huffman instance = new A_Huffman();
        long startTime = System.currentTimeMillis();
        String result = instance.encode(inputStream);
        long finishTime = System.currentTimeMillis();
        System.out.printf("%d %d\n", codes.size(), result.length());
        for (Map.Entry<Character, String> entry : codes.entrySet()) {
            System.out.printf("%s: %s\n", entry.getKey(), entry.getValue());
        }
        System.out.println(result);
    }

    //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
    // Основной метод кодирования строки алгоритмом Хаффмана.
    // @param inputStream поток, из которого читается строка
    // @return закодированная строка (последовательность битов в виде строки из '0' и '1')
    // @throws FileNotFoundException если файл не найден

    String encode(InputStream inputStream) throws FileNotFoundException {
        //прочитаем строку для кодирования из тестового файла
        Scanner scanner = new Scanner(inputStream);
        String s = scanner.next();
        // очищаем карту кодов (на случай повторного вызова)
        codes.clear();

        //все комментарии от тестового решения были оставлены т.к. это задание A.
        //если они вам мешают их можно удалить
        // 1. подсчёт частот символов
        Map<Character, Integer> count = new HashMap<>();
        //переберем все символы по очереди и рассчитаем их частоту в Map count
        //Проходим по каждому символу строки, для каждого символа добавим 1 если его в карте еще нет или инкремент если есть.
        for (char c : s.toCharArray()) {
            // Увеличиваем счётчик для символа: если символа нет, используем 0 по умолчанию, затем +1
            count.put(c, count.getOrDefault(c, 0) + 1);
        }

        //2. перенесем все символы в приоритетную очередь в виде листьев, создаём приоритетную очередь и помещаем в неё листья
        // В очереди будут храниться узлы дерева, упорядоченные по частоте (меньшая частота — выше приоритет)
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : count.entrySet()) {
            priorityQueue.add(new LeafNode(entry.getValue(), entry.getKey()));
        }

        //3. вынимая по два узла из очереди (для сборки родителя)
        //и возвращая этого родителя обратно в очередь, достаём два наименьших, создаём внутренний узел-родителя,
        //построим дерево кодирования Хаффмана.
        //кладём его обратно в очередь
        // Пока в очереди больше одного узла, объединяем два самых маленьких
        //У родителя частоты детей складываются.
        while (priorityQueue.size() > 1) {
            // Извлекаем два узла с наименьшей частотой
            Node left = priorityQueue.poll();  // левый ребёнок (меньший или равный)
            Node right = priorityQueue.poll(); // правый ребёнок
            // Создаём внутренний узел, сумма частот которого равна сумме частот детей
            Node parent = new InternalNode(left, right);
            // Возвращаем родителя обратно в очередь
            priorityQueue.add(parent);
        }

        //4. последний из родителей будет корнем этого дерева
        //получаем корень дерева и генерируем коды
        //это будет последний и единственный элемент оставшийся в очереди priorityQueue.
        // После цикла в очереди остался один узел — корень дерева
        if (!priorityQueue.isEmpty()) {
            Node root = priorityQueue.poll();
            //особый случай: строка из одного уникального символа
            // Тогда в очереди будет только один лист (без внутренних узлов).
            // По правилам Хаффмана такому символу нужно присвоить код "0" (или "1").
            if (root instanceof LeafNode) {
                root.fillCodes("0");
            } else {
                // Обычный случай: начинаем с пустого префикса
                root.fillCodes("");
            }
        }
        // 5. кодируем исходную строку, собирая результат
        StringBuilder sb = new StringBuilder();
        //.....
        for (char c : s.toCharArray()) {
            // Для каждого символа берём его код из карты и добавляем в результат
            sb.append(codes.get(c));
        }
        // Возвращаем закодированную строку (например, "01001100100111")
        return sb.toString();
        //01001100100111
        //01001100100111
    }

    //Изучите классы Node InternalNode LeafNode
    abstract class Node implements Comparable<Node> {
        //абстрактный класс элемент дерева
        //(сделан abstract, чтобы нельзя было использовать его напрямую)
        //а только через его версии InternalNode и LeafNode
        private final int frequence; //частота символов

        //конструктор по умолчанию
        private Node(int frequence) {
            this.frequence = frequence;
        }

        //генерация кодов (вызывается на корневом узле
        //один раз в конце, т.е. после построения дерева)
        abstract void fillCodes(String code);

        //метод нужен для корректной работы узла в приоритетной очереди
        //или для сортировок
        @Override
        public int compareTo(Node o) {
            return Integer.compare(frequence, o.frequence);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////
    //расширение базового класса до внутреннего узла дерева
    private class InternalNode extends Node {
        //внутренный узел дерева
        Node left;  //левый ребенок бинарного дерева
        Node right; //правый ребенок бинарного дерева

        //для этого дерева не существует внутренних узлов без обоих детей
        //поэтому вот такого конструктора будет достаточно
        InternalNode(Node left, Node right) {
            super(left.frequence + right.frequence);
            this.left = left;
            this.right = right;
        }

        @Override
        void fillCodes(String code) {
            left.fillCodes(code + "0");
            right.fillCodes(code + "1");
        }

    }
    //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!

    ////////////////////////////////////////////////////////////////////////////////////
    //расширение базового класса до листа дерева
    private class LeafNode extends Node {
        //лист
        char symbol; //символы хранятся только в листах

        LeafNode(int frequence, char symbol) {
            super(frequence);
            this.symbol = symbol;
        }

        @Override
        void fillCodes(String code) {
            //добрались до листа, значит рекурсия закончена, код уже готов
            //и можно запомнить его в индексе для поиска кода по символу.
            codes.put(this.symbol, code);
        }
    }

}
