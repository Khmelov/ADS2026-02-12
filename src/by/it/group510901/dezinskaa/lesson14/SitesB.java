package by.it.group510901.dezinskaa.lesson14;
//объедин связ сайтов в кластеры и вывод размер эт групп в поряд убыв
import java.util.*;

public class SitesB {
    static int[] parent, size; //DSU: родитель, размер кластера

    static int find(int x) { //наход кор с сжатием путей
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) { //объедин два кластера
        a = find(a);
        b = find(b);
        if (a == b) return; //уже в одном кластере
        if (size[a] < size[b]) { int t = a; a = b; b = t; } //a мен с больш размером
        parent[b] = a; //меньший подвеш к большему
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Map<String, Integer> id = new HashMap<>(); //имя сайта - числовой ID
        List<int[]> edges = new ArrayList<>(); //список рёбер (пары ID)

        while (sc.hasNextLine()) { //чит строки до end
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue; //пустая - пропуск
            if (line.equals("end")) break; //конец ввода

            int plus = line.indexOf('+'); //ищем разделитель
            if (plus < 0) continue; //нет кривая строка
            String a = line.substring(0, plus).trim();
            String b = line.substring(plus + 1).trim();

            int ia = id.computeIfAbsent(a, k -> id.size()); //ID для a (или новый)
            int ib = id.computeIfAbsent(b, k -> id.size()); //ID для b

            if (ia != ib) edges.add(new int[]{ia, ib}); //запомнили ребро (без петель)
        }

        int n = id.size(); //сколько всего сайтов
        parent = new int[n]; //иниц DSU
        size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; } //кажд - свой кластер

        for (int[] e : edges) union(e[0], e[1]); //объедин по всем рёбрам

        int[] ans = new int[n]; //размеры кластеров
        int cnt = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) ans[cnt++] = size[i]; //i - корень - это кластер
        }
        Arrays.sort(ans, 0, cnt); //сортируем по возраст
        for (int i = 0; i < cnt / 2; i++) { //разворач в убывание
            int t = ans[i];
            ans[i] = ans[cnt - 1 - i];
            ans[cnt - 1 - i] = t;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) { //вывод
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}