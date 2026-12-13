package by.it.group510901.dremluk.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DSU {
        int[] parent;
        int[] size;   // размер группы, если i является корнем

        DSU(int n) {
            parent = new int[n];
            size = new int[n]; // создаём массив размеров размера n
            // Сначала каждый шаг — в собственной отдельной группе.
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            while (parent[x] != x) { // пока x не корень
                parent[x] = parent[parent[x]]; // сжатие путей: перевешиваем x к «деду»
                x = parent[x]; // поднимаемся на уровень выше
            }
            return x;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b); // находим корень группы b
            if (ra == rb) return; // уже в одной группе

            if (size[ra] < size[rb]) { // меньшую группу подвешиваем к большей
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }

            parent[rb] = ra; // корень меньшей группы становится потомком корня большей
            size[ra] += size[rb]; // обновляем размер новой объединённой группы
        }
    }

    // towers[стержень][позиция] = размер диска, heights[стержень] = сколько дисков на стержне.
    static int[][] towers;
    static int[] heights;

    // Перекладываем верхний диск со стержня from на стержень to.
    static void move(int from, int to) {
        int disk = towers[from][heights[from] - 1]; // берём верхний диск
        heights[from]--;                    // убираем со старого стержня
        towers[to][heights[to]] = disk;     // кладём на новый
        heights[to]++;                      // увеличиваем высоту нового
    }

    // Рекурсивно моделирует все ходы; после каждого хода пишет в stepKeys макс. высоту.
    static int solve(int n, int from, int to, int aux, int stepIndex, int[] stepKeys) {
        if (n == 0) return stepIndex;

        // 1) Перемещаем n-1 дисков с from на aux.
        stepIndex = solve(n - 1, from, aux, to, stepIndex, stepKeys);

        // 2) Перемещаем самый большой диск с from на to.
        move(from, to);

        // 3) Запоминаем максимальную высоту среди трёх стержней — это «состояние» шага.
        stepKeys[stepIndex] = Math.max(heights[0], Math.max(heights[1], heights[2]));
        stepIndex++; // увеличиваем номер шага

        // 4) Перемещаем n-1 дисков с aux на to.
        stepIndex = solve(n - 1, aux, to, from, stepIndex, stepKeys);

        return stepIndex;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt(); // количество дисков
        scanner.close(); // закрываем сканер

        if (N <= 0) { // при некорректном N ничего не делаем
            System.out.println();
            return;
        }

        // Количество ходов в Ханойской башне = 2^N - 1.
        long stepsLong = (1L << N) - 1;
        if (stepsLong > Integer.MAX_VALUE - 8) { // не влезает в int — отказываемся
            System.out.println("N слишком велико");
            return;
        }
        int steps = (int) stepsLong; // приводим количество шагов к int

        // Инициализация стержней: на первом — N дисков (снизу больший), остальные пустые.
        towers = new int[3][N]; // три стержня по N позиций
        heights = new int[3];
        for (int i = 0; i < N; i++) { // заполняем первый стержень
            towers[0][i] = N - i; // снизу больший диск, сверху меньший
        }
        heights[0] = N; // на первом стержне N дисков
        heights[1] = 0;
        heights[2] = 0;

        // Симулируем все ходы и заполняем ключ (макс. высоту) для каждого.
        int[] stepKeys = new int[steps]; // массив ключей для каждого хода
        solve(N, 0, 1, 2, 0, stepKeys);

        // Каждый ход — отдельный элемент DSU.
        DSU dsu = new DSU(steps);

        // Для каждого ключа храним номер первого хода с таким ключом.
        int[] firstStepOfKey = new int[N + 2]; // ключи от 1 до N, размер N+2 — с запасом
        for (int k = 0; k <= N + 1; k++) firstStepOfKey[k] = -1; // -1 = ещё не встречался

        for (int i = 0; i < steps; i++) { // проходим по всем шагам
            int key = stepKeys[i]; // ключ текущего шага
            if (firstStepOfKey[key] == -1) { // ключ встречается впервые
                firstStepOfKey[key] = i; // запоминаем первый шаг с этим ключом
            } else { // ключ уже встречался
                dsu.union(i, firstStepOfKey[key]); // объединяем с первым шагом того же ключа
            }
        }

        // Собираем размеры получившихся групп.
        int[] rootSizes = new int[steps]; // массив размеров групп
        int countRoots = 0; // сколько корней (групп) нашли

        // Отмечаем, какие элементы являются корнями.
        boolean[] isRoot = new boolean[steps];
        for (int i = 0; i < steps; i++) {
            isRoot[dsu.find(i)] = true; // корень шага i — точно корень группы
        }

        // Для каждого корня сохраняем размер его группы.
        for (int i = 0; i < steps; i++) {
            if (isRoot[i]) { // если i — корень
                rootSizes[countRoots++] = dsu.size[i]; // записываем размер его группы
            }
        }

        // Сортируем размеры по возрастанию (сортировка вставками).
        for (int i = 1; i < countRoots; i++) {
            int key = rootSizes[i];
            int j = i - 1;
            while (j >= 0 && rootSizes[j] > key) { // сдвигаем элементы вправо
                rootSizes[j + 1] = rootSizes[j];
                j--;
            }
            rootSizes[j + 1] = key; // вставляем key на его место
        }

        // Формируем строку ответа через пробел.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < countRoots; i++) {
            if (i > 0) sb.append(' '); // пробел перед каждым элементом, кроме первого
            sb.append(rootSizes[i]); // добавляем очередной размер группы
        }
        System.out.println(sb); // печатаем размеры групп через пробел
    }
}