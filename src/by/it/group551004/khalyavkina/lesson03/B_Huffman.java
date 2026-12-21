package by.it.group551004.khalyavkina.lesson03;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

// Lesson 3. B_Huffman.
// Восстановите строку по её коду и беспрефиксному коду символов.

// В первой строке входного файла заданы два целых числа
// kk и ll через пробел — количество различных букв, встречающихся в строке,
// и размер получившейся закодированной строки, соответственно.
//
// В следующих kk строках записаны коды букв в формате "letter: code".
// Ни один код не является префиксом другого.
// Буквы могут быть перечислены в любом порядке.
// В качестве букв могут встречаться лишь строчные буквы латинского алфавита;
// каждая из этих букв встречается в строке хотя бы один раз.
// Наконец, в последней строке записана закодированная строка.
// Исходная строка и коды всех букв непусты.
// Заданный код таков, что закодированная строка имеет минимальный возможный размер.
//
//        Sample Input 1:
//        1 1
//        a: 0
//        0

//        Sample Output 1:
//        a


//        Sample Input 2:
//        4 14
//        a: 0
//        b: 10
//        c: 110
//        d: 111
//        01001100100111

//        Sample Output 2:
//        abacabad

public class B_Huffman {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream inputStream = B_Huffman.class.getResourceAsStream("dataB.txt");
        B_Huffman instance = new B_Huffman();
        String result = instance.decode(inputStream);
        System.out.println(result);
    }

    String decode(InputStream inputStream) throws FileNotFoundException {
        // Резервное чтение, если ресурс отсутствует в каталоге сборки.
        if (inputStream == null) {
            inputStream = new FileInputStream(
                    "src/by/it/group551004/khalyavkina/lesson03/dataB.txt");
        }

        try (Scanner scanner = new Scanner(inputStream)) {
            int count = scanner.nextInt();
            int length = scanner.nextInt();

            // Ключ — двоичный код, значение — соответствующая буква.
            Map<String, Character> codes = new HashMap<>();
            for (int i = 0; i < count; i++) {
                char symbol = scanner.next().charAt(0);
                String code = scanner.next();
                codes.put(code, symbol);
            }

            String encoded = scanner.next();
            if (encoded.length() != length) {
                throw new IllegalArgumentException("Некорректная длина кода");
            }

            StringBuilder result = new StringBuilder();
            StringBuilder current = new StringBuilder();
            for (int i = 0; i < length; i++) {
                current.append(encoded.charAt(i));
                Character symbol = codes.get(current.toString());
                if (symbol != null) {
                    result.append(symbol);
                    current.setLength(0);
                }
            }

            if (current.length() != 0) {
                throw new IllegalArgumentException("Неполный код символа");
            }
            return result.toString();
        }
    }


}