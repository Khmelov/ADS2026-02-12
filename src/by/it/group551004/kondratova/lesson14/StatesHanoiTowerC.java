package by.it.group551004.kondratova.lesson14;

public class StatesHanoiTowerC {

    // DSU с эвристиками по размеру и сокращению пути
    static int[] parent;
    static int[] sz;

    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]); // path compression
        return parent[x];
    }

    static void union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return;
        if (sz[ra] < sz[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        sz[ra] += sz[rb];
    }

    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        int n = sc.nextInt();
        sc.close();

        // Считаем количество ходов: 2^n - 1
        int moves = (1 << n) - 1;

        // Состояние стержней — размеры (высота) каждой пирамиды
        // Используем массивы как стеки. n <= 20 -> хватит.
        int[] A = new int[n], B = new int[n], C = new int[n];
        int ha = n, hb = 0, hc = 0;
        for (int i = 0; i < n; i++) A[i] = n - i; // A: [n, n-1, ..., 1]

        // Метка каждого шага — max(ha, hb, hc) после хода
        int[] label = new int[moves];
        int step = 0;

        // Определяем порядок пар стержней в зависимости от чётности n:
        // Для чётного n: (A,C), (A,B), (B,C)
        // Для нечётного n: (A,B), (A,C), (B,C)
        int[][] pairs = (n % 2 == 0)
                ? new int[][]{{0, 2}, {0, 1}, {1, 2}}
                : new int[][]{{0, 1}, {0, 2}, {1, 2}};

        // Ссылки на стержни и их высоты
        int[] stackA = new int[n], stackB = new int[n], stackC = new int[n];
        int[] heights = {0, 0, 0};
        int[][] stacks = {stackA, stackB, stackC};
        // заполняем A
        for (int i = 0; i < n; i++) stackA[i] = n - i;
        heights[0] = n;
        heights[1] = 0;
        heights[2] = 0;

        // Ссылка на «виртуальные» стержни, чтобы не путаться
        // Каждый ход — берём пару, смотрим верхушки (последний элемент стека),
        // перекладываем меньший на больший (или на пустой).

        int p = 0;
        while (step < moves) {
            int[] pr = pairs[p % 3];
            int i = pr[0], j = pr[1];
            int[] si = stacks[i], sj = stacks[j];
            int hi = heights[i], hj = heights[j];

            int topI = (hi > 0) ? si[hi - 1] : Integer.MAX_VALUE;
            int topJ = (hj > 0) ? sj[hj - 1] : Integer.MAX_VALUE;

            // Перекладываем меньший диск
            if (topI < topJ) {
                // i -> j
                sj[hj++] = si[--hi];
            } else {
                // j -> i
                si[hi++] = sj[--hj];
            }
            heights[i] = hi;
            heights[j] = hj;

            int maxH = Math.max(heights[0], Math.max(heights[1], heights[2]));
            label[step] = maxH;
            step++;
            p++;
        }

        // DSU
        parent = new int[moves];
        sz = new int[moves];
        for (int i = 0; i < moves; i++) { parent[i] = i; sz[i] = 1; }

        // Группируем шаги по метке: для каждой метки объединяем все шаги с ней
        // Используем массив «первый шаг с такой меткой»: размер метки <= n
        int[] firstWithLabel = new int[n + 2];
        for (int i = 0; i < firstWithLabel.length; i++) firstWithLabel[i] = -1;
        for (int i = 0; i < moves; i++) {
            int lb = label[i];
            if (firstWithLabel[lb] == -1) firstWithLabel[lb] = i;
            else union(firstWithLabel[lb], i);
        }

        // Собираем размеры корней (по одному на группу), сортируем по возрастанию
        // Коллекциями пользоваться нельзя — используем массивы.
        int[] sizes = new int[n + 2];
        int cnt = 0;
        for (int lb = 0; lb <= n; lb++) {
            if (firstWithLabel[lb] != -1) {
                int root = find(firstWithLabel[lb]);
                sizes[cnt++] = sz[root];
            }
        }
        // сортировка вставками (коллекции запрещены)
        for (int i = 1; i < cnt; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > key) { sizes[j + 1] = sizes[j]; j--; }
            sizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}