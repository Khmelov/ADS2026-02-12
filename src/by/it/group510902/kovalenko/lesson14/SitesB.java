package by.it.group510902.kovalenko.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    //суть задания объединить связанные ссылками сайты в кластеры за сложность не выше н на итерированный
    //логарифм н, отличие от уровня а в добавлении 2 эвристики сокращения пути и динамическом расширении массивов
    //для строковых имен сайтов, в отличие от уровня ц здесь связи задаются явно на входе

    //система непересекающихся множеств на массивах, каждому сайту назначаем числовой номер
    private static int[] parent;
    private static int[] size;
    private static int n;

    //возвращаем номер сайта или регистрируем новый, при нехватке места увеличиваем массивы вдвое
    private static int id(Map<String, Integer> map, String site) {
        Integer x = map.get(site);
        if (x != null) {
            return x;
        }

        if (n == parent.length) {
            parent = Arrays.copyOf(parent, n * 2);
            size = Arrays.copyOf(size, n * 2);
        }
        parent[n] = n;
        size[n] = 1;
        map.put(site, n);
        return n++;
    }

    //поиск корня с сокращением пути, каждую пройденную вершину сразу подвешиваем напрямую к корню
    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    //объединение по размеру вместе с сокращением пути дает почти константное время на операцию, итоговая сложность не выше н
    //на итерированный логарифм н
    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> map = new HashMap<>();

        //начинаем с малых массивов размером 16, далее они автоматически растут
        parent = new int[16];
        size = new int[16];
        n = 0;

        //читаем пары сайтов до строки конца ввода, символ плюс в регулярном выражении экранируем,
        //связь сайта с самим собой объединение игнорирует
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            String[] parts = line.split("\\+");
            union(id(map, parts[0]), id(map, parts[1]));
        }

        //собираем размеры кластеров из корней
        int[] res = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) {
                res[count++] = size[i];
            }
        }

        //выводим по убыванию, как требует тест
        Arrays.sort(res, 0, count);
        StringBuilder sb = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) {
            sb.append(res[i]).append(" ");
        }
        System.out.println(sb.toString().trim());
    }
}