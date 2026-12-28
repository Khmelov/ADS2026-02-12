package by.it.group510902.vishnevskaya.lesson14;

import java.util.*;

public class SitesB {

    // Класс для объединения сайтов в группы
    static class DSU {

        // Ключ — название сайта, значение — его родитель
        private final Map<String, String> parent;

        // Ключ — корень группы, значение — размер группы
        private final Map<String, Integer> size;

        // Конструктор DSU
        public DSU() {

            // Создаем два пустых словаря
            parent = new HashMap<>();
            size = new HashMap<>();
        }

        // Метод добавления нового сайта
        public void add(String x) {

            // Проверяем, существует ли сайт в словаре
            if (!parent.containsKey(x)) {

                // Новый сайт сам себе родитель
                parent.put(x, x);

                // Изначально в его группе один сайт
                size.put(x, 1);
            }
        }

        // Метод поиска корня группы
        public String find(String x) {

            // Получаем родителя сайта
            String p = parent.get(x);

            // Если сайт не является своим родителем
            if (!p.equals(x)) {

                // Рекурсивно ищем главного родителя
                String root = find(p);

                // Сохраняем найденный корень
                // Это называется сжатием путей
                parent.put(x, root);

                // Возвращаем корень группы
                return root;
            }

            // Если сайт сам себе родитель, он является корнем
            return x;
        }

        // Метод объединения двух сайтов и их групп
        public void union(String a, String b) {

            // Добавляем сайты, если их еще нет
            add(a);
            add(b);

            // Находим корень первого сайта
            String ra = find(a);

            // Находим корень второго сайта
            String rb = find(b);

            // Если корни совпадают, сайты уже в одной группе
            if (ra.equals(rb)) return;

            // Получаем размер первой группы
            int sa = size.get(ra);

            // Получаем размер второй группы
            int sb = size.get(rb);

            // Если первая группа меньше второй
            if (sa < sb) {

                // Меняем корни местами
                String tmp = ra;
                ra = rb;
                rb = tmp;
            }

            // Делаем корень большей группы родителем меньшей
            parent.put(rb, ra);

            // Складываем размеры двух групп
            size.put(ra, size.get(ra) + size.get(rb));
        }

        // Метод получения размеров всех групп
        public Map<String, Integer> getClusterSizes() {

            // Создаем словарь для хранения итоговых размеров
            Map<String, Integer> rootSizes = new HashMap<>();

            // Перебираем названия всех сайтов
            for (String x : parent.keySet()) {

                // Находим корень группы текущего сайта
                String root = find(x);

                // Проверяем, записывали ли мы эту группу ранее
                if (!rootSizes.containsKey(root)) {

                    // Записываем корень и размер его группы
                    rootSizes.put(root, size.get(root));
                }
            }

            // Возвращаем словарь с размерами групп
            return rootSizes;
        }
    }

    // Главный метод программы
    public static void main(String[] args) {

        // Создаем объект для ввода данных
        Scanner scanner = new Scanner(System.in);

        // Создаем объект DSU
        DSU dsu = new DSU();

        // Пока есть строки для считывания
        while (scanner.hasNextLine()) {

            // Считываем строку и удаляем пробелы по краям
            String line = scanner.nextLine().trim();

            // Если строка пустая, пропускаем ее
            if (line.isEmpty()) continue;

            // Если введено слово end, завершаем цикл
            if (line.equals("end")) break;

            // Находим индекс символа '+'
            int plusIdx = line.indexOf('+');

            // Если символа '+' нет, пропускаем строку
            if (plusIdx < 0) continue;

            // Получаем название сайта до символа '+'
            String a = line.substring(0, plusIdx).trim();

            // Получаем название сайта после символа '+'
            String b = line.substring(plusIdx + 1).trim();

            // Добавляем первый сайт
            dsu.add(a);

            // Добавляем второй сайт
            dsu.add(b);

            // Проверяем, что сайты разные
            if (!a.equals(b)) {

                // Объединяем сайты в одну группу
                dsu.union(a, b);
            }
        }

        // Закрываем объект для ввода данных
        scanner.close();

        // Получаем только размеры групп без названий корней
        Collection<Integer> sizes = dsu.getClusterSizes().values();

        // Переносим размеры групп в список
        List<Integer> sorted = new ArrayList<>(sizes);

        // Сортируем список по убыванию
        sorted.sort(Collections.reverseOrder());

        // Создаем объект для формирования строки результата
        StringBuilder sb = new StringBuilder();

        // Перебираем все размеры групп
        for (int i = 0; i < sorted.size(); i++) {

            // Добавляем пробел перед каждым числом, кроме первого
            if (i > 0) sb.append(' ');

            // Добавляем размер очередной группы
            sb.append(sorted.get(i));
        }

        // Выводим результат на экран
        System.out.println(sb);
    }
}