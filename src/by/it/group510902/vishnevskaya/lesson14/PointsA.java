package by.it.group510902.vishnevskaya.lesson14;

import java.util.*;

public class PointsA {

    // Класс для объединения точек в группы
    static class DSU {

        // Массив родителей каждой точки
        private final int[] parent;

        // Массив размеров групп
        private final int[] size;

        // Конструктор принимает количество точек
        public DSU(int n) {

            // Создаем массивы на n элементов
            parent = new int[n];
            size = new int[n];

            for (int i = 0; i < n; i++) {

                // Изначально каждая точка сама себе родитель
                parent[i] = i;

                // В каждой группе пока одна точка
                size[i] = 1;
            }
        }

        // Метод поиска главного родителя (корня группы)
        public int find(int x) {

            // Если точка не является своим родителем
            if (parent[x] != x) {

                // Ищем ее корень через рекурсию
                // И сразу сохраняем найденный корень
                parent[x] = find(parent[x]);
            }

            // Возвращаем корень группы
            return parent[x];
        }

        // Метод объединения двух точек и их групп
        public void union(int a, int b) {

            // Находим корень первой точки
            int ra = find(a);

            // Находим корень второй точки
            int rb = find(b);

            // Если корни одинаковые, точки уже в одной группе
            if (ra == rb) return;

            // Если первая группа меньше второй
            if (size[ra] < size[rb]) {

                // Меняем корни местами
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }

            // Присоединяем меньшую группу к большей
            parent[rb] = ra;

            // Увеличиваем размер общей группы
            size[ra] += size[rb];
        }

        // Метод получения размера группы по номеру точки
        public int getSize(int x) {

            // Находим корень и возвращаем размер его группы
            return size[find(x)];
        }
    }

    // Класс для хранения координат одной точки
    static class Point {

        // Координаты точки, которые нельзя изменить
        final long x, y, z;

        // Конструктор точки
        Point(long x, long y, long z) {

            // Записываем переданные координаты в поля объекта
            this.x = x;
            this.y = y;
            this.z = z;
        }

        // Метод вычисления квадрата расстояния до другой точки
        long distSq(Point other) {

            // Находим разницу между координатами
            long dx = x - other.x;
            long dy = y - other.y;
            long dz = z - other.z;

            // Возвращаем сумму квадратов разностей
            // Корень не извлекаем, чтобы упростить вычисления
            return dx * dx + dy * dy + dz * dz;
        }
    }

    // Главный метод программы
    public static void main(String[] args) {

        // Создаем объект для ввода данных
        Scanner scanner = new Scanner(System.in);

        // Если на входе нет целого числа, завершаем программу
        if (!scanner.hasNextLong()) {
            return;
        }

        // Считываем максимально допустимое расстояние
        long D = scanner.nextLong();

        // Считываем количество точек
        int N = scanner.nextInt();

        // Создаем массив для хранения всех точек
        Point[] points = new Point[N];

        // Считываем координаты каждой точки
        for (int i = 0; i < N; i++) {

            long x = scanner.nextLong();
            long y = scanner.nextLong();
            long z = scanner.nextLong();

            // Создаем объект точки и добавляем его в массив
            points[i] = new Point(x, y, z);
        }

        // Возводим допустимое расстояние в квадрат
        long Dsq = D * D;

        // Создаем DSU для всех точек
        DSU dsu = new DSU(N);

        // Перебираем все точки
        for (int i = 0; i < N; i++) {

            // Сравниваем текущую точку со всеми следующими
            // Начинаем с i + 1, чтобы не повторять сравнения
            for (int j = i + 1; j < N; j++) {

                // Проверяем, меньше ли расстояние заданного
                if (points[i].distSq(points[j]) < Dsq) {

                    // Если меньше, объединяем точки в группу
                    dsu.union(i, j);
                }
            }
        }

        // Создаем словарь для подсчета размеров групп
        // Ключ — номер корня группы
        // Значение — количество точек в группе
        Map<Integer, Integer> clusterSizes = new HashMap<>();

        // Перебираем все точки
        for (int i = 0; i < N; i++) {

            // Определяем, к какой группе относится точка
            int root = dsu.find(i);

            // Получаем текущее количество точек в группе
            // Если группы еще нет в словаре, берем 0
            // Прибавляем 1 и сохраняем результат
            clusterSizes.put(root,
                    clusterSizes.getOrDefault(root, 0) + 1);
        }

        // Переносим размеры всех групп из словаря в список
        List<Integer> sizes = new ArrayList<>(clusterSizes.values());

        // Сортируем размеры групп от большего к меньшему
        sizes.sort(Collections.reverseOrder());

        // Создаем объект для формирования строки результата
        StringBuilder sb = new StringBuilder();

        // Перебираем размеры групп
        for (int i = 0; i < sizes.size(); i++) {

            // Добавляем пробел перед каждым числом, кроме первого
            if (i > 0) sb.append(' ');

            // Добавляем размер очередной группы
            sb.append(sizes.get(i));
        }

        // Выводим результат на экран
        System.out.println(sb);

        // Закрываем объект для ввода данных
        scanner.close();
    }
}