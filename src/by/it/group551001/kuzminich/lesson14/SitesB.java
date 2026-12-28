package by.it.group551001.kuzminich.lesson14;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Кластеры сайтов по взаимным ссылкам (DSU).
 *
 * Вход: строки вида "site1+site2", ввод завершается строкой "end".
 * Выход: размеры кластеров через пробел.
 *
 * Эвристики DSU: 1) по размеру поддерева, 2) сжатие путей.
 * Вместе они дают сложность O(N * log*(N)) (на практике почти O(N)).
 */
public class SitesB {

    static final boolean ASCENDING = false;

    static int[] parent;
    static int[] size;

    static HashMap<String, Integer> ids = new HashMap<>();

    static int getId(String name) {
        // HashMap.get(key) - возвращает значение по ключу или null, если ключа нет
        Integer id = ids.get(name);
        if (id == null) {
            id = ids.size();      // size() - сколько пар сейчас хранится; это и есть новый номер
            ids.put(name, id);    // put(key, value) - добавляет пару ключ -> значение
        }
        return id;
    }

    static int find(int x) {
        int root = x;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) {
            return;               // уже в одном кластере (в том числе связь сайта с самим собой)
        }
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    public static void main(String[] args) {
        ids.clear();

        Scanner sc = new Scanner(System.in);

        ArrayList<String> lines = new ArrayList<>();   // ArrayList - список с изменяемой длиной
        while (sc.hasNextLine()) {                     // hasNextLine() - есть ли ещё строка (boolean)
            String line = sc.nextLine().trim();        // nextLine() - читает строку целиком; trim() - убирает пробелы по краям
            if (line.equals("end")) {                  // equals(s) - сравнение строк по содержимому
                break;
            }
            if (line.isEmpty()) {                      // isEmpty() - true, если строка пустая
                continue;
            }
            lines.add(line);                           // add(x) - добавляет элемент в конец списка
        }

        // 2) превращаем адреса в номера
        int m = lines.size();
        int[] ea = new int[m];
        int[] eb = new int[m];
        int used = 0;
        for (int k = 0; k < m; k++) {
            String line = lines.get(k);
            int plus = line.indexOf('+');
            if (plus < 0) {
                continue;                              // строка без "+" пропускаем
            }
            String a = line.substring(0, plus).trim(); // substring(from, to) - часть строки [from, to)
            String b = line.substring(plus + 1).trim();// substring(from) - часть строки от from до конца
            ea[used] = getId(a);
            eb[used] = getId(b);
            used++;
        }

        int n = ids.size();
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        for (int k = 0; k < used; k++) {
            union(ea[k], eb[k]);
        }

        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) {
                sizes[count] = size[i];
                count++;
            }
        }
        Arrays.sort(sizes, 0, count);                  // сортировка по возрастанию

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            int value = ASCENDING ? sizes[i] : sizes[count - 1 - i];
            if (i > 0) {
                out.append(' ');
            }
            out.append(value);
        }
        System.out.println(out.toString());
    }
}