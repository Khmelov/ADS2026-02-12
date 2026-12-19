package by.it.group551001.bolbas.lesson14;

public class StatesHanoiTowerC {

    // ==================== DSU с двумя эвристиками ====================
    static class DSU {
        int[] parent;
        int[] size;   // размер поддерева

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Поиск корня с сжатием путей
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // сжатие пути
            }
            return parent[x];
        }

        // Объединение по размеру поддерева
        void union(int x, int y) {
            int rx = find(x);
            int ry = find(y);
            if (rx == ry) return;

            // Меньшее дерево подвешиваем к большему
            if (size[rx] < size[ry]) {
                parent[rx] = ry;
                size[ry] += size[rx];
            } else {
                parent[ry] = rx;
                size[rx] += size[ry];
            }
        }
    }

    // ==================== Счётчики высот пирамид ====================
    static int sizeA, sizeB, sizeC;

    // Список шагов: для каждого шага — его maxHeight
    // Будем хранить в массиве (без коллекций)
    static int[] stepMaxHeight;
    static int stepIndex;

    // ==================== Ханойская башня ====================
    // Перемещаем n дисков со стержня from на стержень to (via — вспомогательный)
    static void hanoi(int n, char from, char to, char via) {
        if (n == 0) return;

        // Шаг 1: переместить n-1 диск с from на via
        hanoi(n - 1, from, via, to);

        // Шаг 2: переместить диск n с from на to
        moveDisk(from, to);

        // Шаг 3: переместить n-1 диск с via на to
        hanoi(n - 1, via, to, from);
    }

    // Выполняем один ход: снимаем диск со стержня from, кладём на to
    static void moveDisk(char from, char to) {
        // Уменьшаем высоту стержня from
        if (from == 'A') sizeA--;
        else if (from == 'B') sizeB--;
        else sizeC--;

        // Увеличиваем высоту стержня to
        if (to == 'A') sizeA++;
        else if (to == 'B') sizeB++;
        else sizeC++;

        // Вычисляем наибольшую высоту среди трёх пирамид
        int maxH = Math.max(sizeA, Math.max(sizeB, sizeC));

        // Записываем в массив шагов
        stepMaxHeight[stepIndex++] = maxH;
    }

    // ==================== main ====================
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        int N = scanner.nextInt();

        // Общее число шагов = 2^N - 1
        int totalSteps = (1 << N) - 1;

        // Инициализация: все диски на стержне A
        sizeA = N;
        sizeB = 0;
        sizeC = 0;

        stepMaxHeight = new int[totalSteps];
        stepIndex = 0;

        // Запускаем решение Ханойской башни: A → B, C — вспомогательный
        hanoi(N, 'A', 'B', 'C');

        // ==================== Группировка шагов через DSU ====================
        // Для каждого возможного значения maxHeight (1..N) — свой "представитель"
        // Шаги с одинаковым maxHeight объединяем

        DSU dsu = new DSU(totalSteps);

        // lastStep[h] — индекс последнего шага с maxHeight = h
        // (если такого не было — -1)
        int[] lastStep = new int[N + 1];
        for (int h = 0; h <= N; h++) {
            lastStep[h] = -1;
        }

        for (int i = 0; i < totalSteps; i++) {
            int h = stepMaxHeight[i];
            if (lastStep[h] != -1) {
                // Объединяем текущий шаг с предыдущим шагом той же высоты
                dsu.union(lastStep[h], i);
            }
            lastStep[h] = i;
        }

        // ==================== Подсчёт размеров кластеров ====================
        // Для каждого корня считаем размер
        // Используем массив размеров, индексированный по корню

        int[] clusterSize = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            int root = dsu.find(i);
            clusterSize[root]++;
        }

        // Собираем ненулевые размеры
        int[] sizes = new int[totalSteps];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (clusterSize[i] > 0) {
                sizes[count++] = clusterSize[i];
            }
        }

        // Сортируем размеры по возрастанию (пузырьковая сортировка — без коллекций)
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (sizes[j] > sizes[j + 1]) {
                    int temp = sizes[j];
                    sizes[j] = sizes[j + 1];
                    sizes[j + 1] = temp;
                }
            }
        }

        // Вывод через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(" ");
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}
