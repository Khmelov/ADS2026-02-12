package by.it.group510901.dremluk.lesson14;

import java.util.*;
public class SitesB {
    static class DSU {
        private final Map<String, String> parent;
        private final Map<String, Integer> size;

        public DSU() {
            parent = new HashMap<>(); // создаём пустую карту родителей
            size = new HashMap<>();
        }

        public void add(String x) {

            if (!parent.containsKey(x)) { // нет в карте
                parent.put(x, x); // сам себе родитель
                size.put(x, 1); // размер начальной группы равен 1
            }
        }

        public String find(String x) {
            String p = parent.get(x); // получаем родителя x
            if (!p.equals(x)) { // не корень
                // Сжатие путей: сразу подвешиваем x к корню.
                String root = find(p); // рекурсивно ищем корень для родителя
                parent.put(x, root); // теперь x напрямую ссылается на корень
                return root;
            }
            return x;
        }

        public void union(String a, String b) {
            add(a);
            add(b);

            String ra = find(a);
            String rb = find(b); // находим корень группы b
            if (ra.equals(rb)) return; // уже в одной группе — выходим

            int sa = size.get(ra);
            int sb = size.get(rb); // размер группы b

            if (sa < sb) {
                String tmp = ra; // сохраняем ra
                ra = rb; // в ra кладём rb
                rb = tmp; // в rb кладём старое значение ra; теперь ra — корень большей группы
            }

            parent.put(rb, ra); // корень меньшей группы становится потомком корня большей
            size.put(ra, size.get(ra) + size.get(rb)); // обновляем размер новой объединённой группы
        }

        public Map<String, Integer> getClusterSizes() { // метод возвращает карту
            Map<String, Integer> rootSizes = new HashMap<>(); // карта для результата
            for (String x : parent.keySet()) { // проходим по всем известным сайтам
                String root = find(x); // находим корень группы сайта x
                if (!rootSizes.containsKey(root)) { // если корень ещё не записан
                    rootSizes.put(root, size.get(root)); // размер уже поддерживался в union — берём его
                }
            }
            return rootSizes;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim(); // читаем строку и убираем пробелы по краям
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            int plusIdx = line.indexOf('+'); // ищем разделитель '+'
            if (plusIdx < 0) continue; // нет '+' — некорректная строка, пропускаем

            String a = line.substring(0, plusIdx).trim(); // первая вершина — всё до '+'
            String b = line.substring(plusIdx + 1).trim(); // вторая вершина — всё после '+'

            dsu.add(a);
            dsu.add(b); // добавляем вершину b

            // Объединяем только если это разные сайты.
            if (!a.equals(b)) { // если a и b — разные вершины
                dsu.union(a, b); // объединяем их группы
            }
        }
        scanner.close(); // закрываем сканер

        // Достаём размеры всех групп и сортируем по убыванию.
        Collection<Integer> sizes = dsu.getClusterSizes().values(); // все размеры групп
        List<Integer> sorted = new ArrayList<>(sizes); // копируем в список для сортировки
        sorted.sort(Collections.reverseOrder()); // сортируем по убыванию

        // Формируем строку ответа через пробел.
        StringBuilder sb = new StringBuilder(); // создаём для эффективной сборки строки вывода
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) sb.append(' '); // пробел перед каждым элементом, кроме первого
            sb.append(sorted.get(i)); // добавляем очередной размер группы
        }
        System.out.println(sb); // печатаем размеры групп через пробел и переводим строку
    }
}