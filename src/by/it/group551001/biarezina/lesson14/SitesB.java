package by.it.group551001.biarezina.lesson14;

//Создайте класс SitesB с методом main.
//
//Пусть у нас есть набор связанных через взаимные гиперссылки сайтов,
//и мы хотим разбить их на кластеры в которых можно по ссылкам дойти
//до любого сайта этого кластера.
//
//Цель: объединение связанных сайтов в кластеры.
//
//Для кластеризации используем структуру данных DSU,
//причем эвристик должно быть две:
//1. по рангу или размеру поддерева
//2. по сокращению пути поддерева
//
//С консоли вводится в каждой новой строке пара связанных сайтов.
//Допускается связь сайта с самим собой. Направление ссылок для простоты не учитывается.
//Пара объединяется символом "+", а весь ввод завершается строкой "end"
//Нужно вывести на консоль число сайтов в полученных кластерах (в порядке возрастания).
//Сложность DSU должна быть не выше, чем N log*(N), где log*(N) - итерированный логарифм.
//
//Пример:
//
//Ввод:
//java.mobile+science.org
//test.ru+application.info
//hello.info+world.org
//hello.mobile+java.mobile
//course.mobile+computer.net
//application.org+application.net
//application.info+test.app
//application.org+hello.mobile
//course.io+test.io
//computer.app+course.com
//end
//
//Вывод:
//5 3 2 2 2 2
//
//Объяснение:
//Группа (5): [application.org, java.mobile, science.org, hello.mobile, application.net]
//Группа (3): [test.app, application.info, test.ru]
//Группа (2): [hello.info, world.org]
//Группа (2): [computer.net, course.mobile]
//Группа (2): [test.io, course.io]
//Группа (2): [computer.app, course.com]


import java.util.*;

public class SitesB {

    // Структура данных DSU с двумя эвристиками:
    // 1. По рангу (union by rank)
    // 2. По сокращению пути (path compression)
    static class DSU {
        int[] parent;
        int[] rank;

        public DSU(int size) {
            parent = new int[size];
            rank = new int[size];
            for (int i = 0; i < size; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        // Эвристика 2: Сокращение пути (сжатие путей)
        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]);
        }

        // Эвристика 1: Объединение по рангу
        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootJ] = rootI;
                    rank[rootI]++;
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteToId = new HashMap<>();
        List<String[]> edges = new ArrayList<>();

        // Считываем входные данные до строки "end"
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            String[] parts = line.split("\\+");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();
                edges.add(new String[]{u, v});

                // Регистрируем сайты и назначаем им уникальные ID
                if (!siteToId.containsKey(u)) {
                    siteToId.put(u, siteToId.size());
                }
                if (!siteToId.containsKey(v)) {
                    siteToId.put(v, siteToId.size());
                }
            }
        }

        int n = siteToId.size();
        DSU dsu = new DSU(n);

        // Объединяем сайты в кластеры по гиперссылкам
        for (String[] edge : edges) {
            int id1 = siteToId.get(edge[0]);
            int id2 = siteToId.get(edge[1]);
            dsu.union(id1, id2);
        }

        // Подсчитываем размеры кластеров по их корневым элементам
        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1);
        }

        // Собираем размеры и сортируем их в порядке убывания
        List<Integer> sizes = new ArrayList<>(clusterSizes.values());
        sizes.sort(Collections.reverseOrder());

        // Вывод результатов через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            sb.append(sizes.get(i));
            if (i < sizes.size() - 1) {
                sb.append(" ");
            }
        }
        System.out.println(sb.toString());
    }
}
