package by.it.group510901.filimonova.lesson01.lesson14;

import java.util.HashMap;
import java.util.Scanner;

// каждая строка - пара сайтов, связанных ссылкой
// нужно разбить сайты на группы, внутри которых по ссылкам можно дойти от сайта до сайта
public class SitesB {

    // начальный размер массивов; если сайтов окажется больше - массивы увеличатся (см. grow)
    static final int START_CAPACITY = 16;

    // parent[i] - родитель сайта i в дереве DSU; корень: parent[i] == i
    static int[] parent;
    // size[i] - число сайтов в дереве с корнем i
    static int[] size;
    // сопоставление имя сайта -> его номер (номера идут 0)
    static HashMap<String, Integer> indexOf;
    // сколько разных сайтов уже встретилось
    static int siteCount;

    // Возвращает номер сайта; если сайт встречается впервые - создаёт для него новое множество
    static int getIndex(String site) {
        Integer index = indexOf.get(site);
        if (index == null) {
            if (siteCount == parent.length) {
                grow(); // массивы заполнены - увеличиваем их в 2 раза
            }
            index = siteCount;
            indexOf.put(site, index);
            parent[index] = index; // новый сайт - сам себе корень
            size[index] = 1;
            siteCount++;
        }
        return index;
    }

    // Увеличивает массивы parent и size в 2 раза, копируя старые значения
    static void grow() {
        int[] newParent = new int[parent.length * 2];
        int[] newSize = new int[size.length * 2];
        for (int i = 0; i < siteCount; i++) {
            newParent[i] = parent[i];
            newSize[i] = size[i];
        }
        parent = newParent;
        size = newSize;
    }

    // Поиск корня с эвристикой сжатия пути
    static int find(int x) {
        if (parent[x] == x) {
            return x; // x - корень
        }
        // рекурсивно находим корень и сразу подвешиваем x прямо к нему,
        // чтобы следующие поиски шли быстрее
        parent[x] = find(parent[x]);
        return parent[x];
    }

    // Объединение с эвристикой по размеру поддерева
    static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return; // уже в одном кластере (в том числе случай "сайт сам с собой")
        }
        // меньшее дерево подвешиваем к большему
        if (size[rootA] < size[rootB]) {
            parent[rootA] = rootB;
            size[rootB] += size[rootA];
        } else {
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // создаём структуры заново при каждом запуске main
        // (тест вызывает main много раз подряд, старые данные не должны остаться)
        parent = new int[START_CAPACITY];
        size = new int[START_CAPACITY];
        indexOf = new HashMap<>();
        siteCount = 0;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break; // конец ввода
            }
            if (line.isEmpty()) {
                continue; // пустые строки пропускаем
            }
            // делим строку "siteA+siteB" по символу '+'
            int plus = line.indexOf('+');
            String first = line.substring(0, plus);
            String second = line.substring(plus + 1);

            union(getIndex(first), getIndex(second)); // связанные сайты - в один кластер
        }

        // собираем размеры кластеров (по одному числу на каждый корень)
        int[] sizes = new int[siteCount];
        int count = 0;
        for (int i = 0; i < siteCount; i++) {
            if (find(i) == i) {
                sizes[count] = size[i];
                count++;
            }
        }

        // сортировка вставками по УБЫВАНИЮ (так ожидает тест и пример из условия)
        for (int i = 1; i < count; i++) {
            int current = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < current) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = current;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}
