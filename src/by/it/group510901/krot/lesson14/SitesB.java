package by.it.group510901.krot.lesson14;


import java.util.*;

public class SitesB {


    // 1. КЛАСС DSU (Disjoint Set Union)


    static class DSU {

        // Список родителей элементов.
        // Если parent.get(i) == i, элемент является корнем.
        List<Integer> parent = new ArrayList<>();

        // Список размеров множеств.
        // Актуальный размер множества хранится у его корня.
        List<Integer> size = new ArrayList<>();



        // 2. ДОБАВЛЕНИЕ НОВОГО ЭЛЕМЕНТА В DSU


        int add() {

            // Индекс нового элемента равен текущему
            // количеству элементов в DSU.
            int index = parent.size();

            // Изначально элемент является своим родителем.
            parent.add(index);

            // Размер нового множества равен единице.
            size.add(1);

            // Возвращаем индекс добавленного элемента.
            return index;
        }



        // 3. FIND — ПОИСК КОРНЯ СО СЖАТИЕМ ПУТЕЙ


        int find(int x) {

            // Если элемент является своим родителем,
            // значит мы нашли корень множества.
            if (parent.get(x) == x) {
                return x;
            }

            // Рекурсивно ищем корень множества.
            int root = find(parent.get(x));

            // Эвристика сжатия путей:
            // напрямую связываем текущий элемент с корнем.
            parent.set(x, root);

            // Возвращаем найденный корень.
            return root;
        }



        // 4. UNION — ОБЪЕДИНЕНИЕ ПО РАЗМЕРУ


        void union(int a, int b) {

            // Находим корни множеств двух элементов.
            int rootA = find(a);
            int rootB = find(b);

            // Если корни совпадают, элементы уже находятся
            // в одном множестве.
            //
            // Это условие также обрабатывает ситуацию,
            // когда сайт связан сам с собой.
            if (rootA == rootB) {
                return;
            }

            // Эвристика объединения по размеру:
            // меньшее множество присоединяем к большему.
            if (size.get(rootA) < size.get(rootB)) {

                // Меняем корни местами, чтобы rootA
                // обозначал большее множество.
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            // Присоединяем корень меньшего множества
            // к корню большего множества.
            parent.set(rootB, rootA);

            // Увеличиваем размер объединённого множества.
            size.set(rootA, size.get(rootA) + size.get(rootB));
        }
    }



    // 5. ГЛАВНЫЙ МЕТОД MAIN


    public static void main(String[] args) {

        // Создаём Scanner для считывания строк из консоли.
        Scanner sc = new Scanner(System.in);

        // Создаём структуру DSU.
        DSU dsu = new DSU();

        // HashMap хранит соответствие между названием
        // сайта и его числовым индексом в DSU.
        //
        // Например:
        // java.mobile -> 0
        // science.org -> 1
        // test.ru     -> 2
        Map<String, Integer> sites = new HashMap<>();



        // 6. СЧИТЫВАНИЕ И ОБРАБОТКА СВЯЗЕЙ


        // Продолжаем работу, пока есть строки для чтения.
        while (sc.hasNextLine()) {

            // Считываем очередную строку.
            String line = sc.nextLine().trim();

            // Если введено слово end,
            // завершаем считывание данных.
            if (line.equals("end")) {
                break;
            }

            // Пропускаем пустые строки.
            if (line.isEmpty()) {
                continue;
            }

            // Разделяем строку по символу "+".
            //
            // Два обратных слеша нужны, поскольку "+"
            // является специальным символом
            // в регулярных выражениях.
            String[] pair = line.split("\\+");

            // Получаем названия двух связанных сайтов.
            String siteA = pair[0];
            String siteB = pair[1];



            // 7. РЕГИСТРАЦИЯ САЙТОВ В DSU


            // Проверяем, встречался ли первый сайт ранее.
            if (!sites.containsKey(siteA)) {

                // Добавляем новый элемент в DSU
                // и сохраняем его индекс в HashMap.
                sites.put(siteA, dsu.add());
            }

            // Аналогично проверяем второй сайт.
            if (!sites.containsKey(siteB)) {
                sites.put(siteB, dsu.add());
            }

            // Получаем числовые индексы обоих сайтов.
            int indexA = sites.get(siteA);
            int indexB = sites.get(siteB);



            // 8. ОБЪЕДИНЕНИЕ СВЯЗАННЫХ САЙТОВ


            // Поскольку между сайтами существует связь,
            // объединяем их множества через DSU.
            dsu.union(indexA, indexB);
        }



        // 9. ПОЛУЧЕНИЕ РАЗМЕРОВ КЛАСТЕРОВ


        // Создаём список размеров найденных кластеров.
        List<Integer> clusters = new ArrayList<>();

        // Перебираем все зарегистрированные сайты.
        for (int i = 0; i < dsu.parent.size(); i++) {

            // Если элемент является корнем множества,
            // добавляем размер этого множества в список.
            //
            // Таким образом, каждый кластер учитывается
            // ровно один раз.
            if (dsu.find(i) == i) {
                clusters.add(dsu.size.get(i));
            }
        }



        // 10. СОРТИРОВКА И ВЫВОД РЕЗУЛЬТАТА


        // Сортируем размеры кластеров по убыванию,
        // ориентируясь на пример из условия задания.
        clusters.sort(Collections.reverseOrder());

        // Выводим размеры кластеров через пробел.
        for (int i = 0; i < clusters.size(); i++) {

            // Перед каждым числом, кроме первого,
            // выводим пробел.
            if (i > 0) {
                System.out.print(" ");
            }

            System.out.print(clusters.get(i));
        }

        // Закрываем Scanner.
        sc.close();
    }
}

