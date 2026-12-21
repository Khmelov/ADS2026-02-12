package by.it.group510901.parkhomenko.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// Задание B. Группировка сайтов по прямым и косвенным связям.
public class SitesB {
    // Читаем пары сайтов и выводим размеры групп по убыванию.
    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        // Создание словаря сайтов где Каждому сайту соответствует свой индекс в DSU.
        Map<String, Integer> sites = new HashMap<>();
        DisjointSets clusters = new DisjointSets(16);
        // чтение строк до end
        String line;
        while ((line = input.readLine()) != null) {
            line = line.strip();
            if (line.equals("end")) {
                break;
            }
            // Разделяем имена сайтов по знаку +.
            int separator = line.indexOf('+');
            if (separator <= 0 || separator == line.length() - 1) {
                continue;
            }
            String first = line.substring(0, separator).strip();
            String second = line.substring(separator + 1).strip();
            // проверяем существует ли сайт в словаре и если отсутствует, создает новый элемент в dsu и сохраняем его индекс
            int firstId = sites.computeIfAbsent(first, site -> clusters.add());
            int secondId = sites.computeIfAbsent(second, site -> clusters.add());
            // Объединяем группы двух связанных сайтов.
            clusters.union(firstId, secondId);
        }
        System.out.println(clusters.formatSizes(false));
    }
}
