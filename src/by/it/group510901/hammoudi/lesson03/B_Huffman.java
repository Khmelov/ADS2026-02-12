package by.it.group510901.hammoudi.lesson03;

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
        StringBuilder result = new StringBuilder();
        //прочитаем строку для кодирования из тестового файла
        Scanner scanner = new Scanner(inputStream);
        Integer count = scanner.nextInt();
        Integer length = scanner.nextInt();
        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
        //тут запишите ваше решение
        // Карта: код (строка из '0' и '1') -> соответствующий символ
        Map<String, Character> codeToChar = new HashMap<>();
        // Считываем k строк с кодами символов
        for (int i = 0; i < count; i++) {
            // scanner.nextLine() может вернуть пустую строку из-за того, что после nextInt() остался символ новой строки.
            String line = scanner.nextLine();
            // Пропускаем пустые строки, пока не найдём непустую
            while (line.trim().isEmpty()) {
                line = scanner.nextLine();
            }
            // Формат каждой строки: "a: 0" или "b: 10"
            String[] parts = line.split(": ");  // делим по ": " (двоеточие с пробелом)
            char ch = parts[0].charAt(0);   // извлекаем символ (первый символ левой части)
            String code = parts[1];   // извлекаем код (правую часть)
            codeToChar.put(code, ch);   // сохраняем соответствие код -> символ
        }

        // Считываем саму закодированную строку (последовательность битов)
        String encoded = scanner.next();

        // Декодирование: идём по битам, накапливаем текущий префикс,
        // и как только он совпадает с каким-либо кодом, записываем символ и сбрасываем префикс.
        StringBuilder decoded = new StringBuilder();  // восстановленная строка
        StringBuilder current = new StringBuilder();  // текущий накопленный префикс
        // Проходим по каждому символу (биту) закодированной строки
        for (int i = 0; i < encoded.length(); i++) {
            current.append(encoded.charAt(i));   // добавляем очередной бит
            Character ch = codeToChar.get(current.toString()); // ищем, есть ли такой код в карте
            // если код найден
            if (ch != null) {
                decoded.append(ch);  // добавляем соответствующий символ в результат
                current.setLength(0);  // сбрасываем текущий префикс (начинаем новый)
            }
        }
        // Сохраняем результат (можно было вернуть decoded.toString(), но в коде используется result)
        result = decoded;

        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! КОНЕЦ ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
        return result.toString(); //01001100100111
    }


}
