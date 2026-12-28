package by.it.group510901.maizervenia58.lesson14;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;

public class SitesB {

    static int[] parent;
    static int[] size;

    // найти корень + сжатие пути
    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    // объединить по размеру
    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int t = a; a = b; b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        HashMap<String, Integer> id = new HashMap<>(); // сайт -> номер
        parent = new int[1000];
        size = new int[1000];
        int n = 0; // сколько разных сайтов

        while (true) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) break;

            String[] two = line.split("\\+");
            int[] nums = new int[2];
            for (int k = 0; k < 2; k++) {
                String site = two[k];
                if (!id.containsKey(site)) {
                    if (n == parent.length) { // массив кончился - увеличиваем
                        parent = Arrays.copyOf(parent, n * 2);
                        size = Arrays.copyOf(size, n * 2);
                    }
                    id.put(site, n);
                    parent[n] = n;
                    size[n] = 1;
                    n++;
                }
                nums[k] = id.get(site);
            }
            union(nums[0], nums[1]);
        }

        // размеры кластеров = размеры у корней
        int count = 0;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) {
                res[count++] = size[i];
            }
        }
        Arrays.sort(res, 0, count);

        for (int i = count - 1; i >= 0; i--) { // по убыванию, как в тестах
            System.out.print(res[i] + " ");
        }
    }
}
