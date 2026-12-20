package by.it.group510902.vinnichuk.lesson14;
import java.util.Scanner;
//перенести кольца с 1 башни на другую
//записываем высоту самой высокой башни
//и поэтому признаку потом объединяем шаги
public class StatesHanoiTowerC {
    //количество колец
    private static int[] towerA;
    private static int[] towerB;
    private static int[] towerC;

    //текущая высота
    private static int sizeA;
    private static int sizeB;
    private static int sizeC;

    private static int[] maxHeights;
    private static int stepCounter;

    private static int[] parent; //родитель для шага i
    private static int[] rank; //размер группы (сколько шагов объединилось под началом этого родителя)

    public static void main(String[] args){
        Scanner scanner=new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n=scanner.nextInt(); //считываем высоту башни
      stepCounter=0;
        int totalSteps=(1<<n)-1; //общее число ходов

        //память под стержни
        towerA=new int[n+1];
        towerB=new int[n+1];
        towerC=new int[n+1];
        //надеваем на башню A, вниз самое большое-n, наверх-1
        for (int i=0; i<n; i++){
            towerA[i]=n-i;
        }
        //стартовые высоты
        sizeA=n;
        sizeB=0;
        sizeC=0;
        maxHeights=new int[totalSteps]; //массив для макс высот каждого шага
        solveHanoi(n, 'A', 'B', 'C');
        parent=new int[totalSteps];
        rank=new int[totalSteps];
        for (int i=0; i<totalSteps; i++){
            parent[i]=i; //в начале каждый шаг сам себе начальник
            rank[i]=1; //размер каждой группы 1
        }

        //массив: индекс ячейки=высота
        //внутрь записывается номер шага, где последний раз была эта высота
        int[] lastSeenStepWithHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            lastSeenStepWithHeight[i] = -1;
        }

        //соединение шагов с одинаковой высотой
        for (int i = 0; i < totalSteps; i++) {
            //рекордная высота на каждом шаге
            int h = maxHeights[i];
            //встречали ли ее уже? да-объединяем эти шаги
            if (lastSeenStepWithHeight[h] != -1) {
                union(i, lastSeenStepWithHeight[h]);
            }
            lastSeenStepWithHeight[h] = i; //обновляем: высоту h видели на шаге i
        }

        int[] rootSizes = new int[totalSteps]; //размеры всех групп
        int uniqueRootsCount = 0; //счетчик всех групп

        for (int i = 0; i < totalSteps; i++) {
            //если шаг себе родитель, то это группа
            if (parent[i] == i) {
                rootSizes[uniqueRootsCount++] = rank[i];
            }
        }

        //сортировка размеров по возрастанию
        for (int i = 0; i < uniqueRootsCount - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < uniqueRootsCount; j++) {
                if (rootSizes[j] < rootSizes[minIdx]) {
                    minIdx = j;
                }
            }
            int temp = rootSizes[minIdx];
            rootSizes[minIdx] = rootSizes[i];
            rootSizes[i] = temp;
        }

        for (int i = 0; i < uniqueRootsCount; i++) {
            System.out.print(rootSizes[i] + (i == uniqueRootsCount - 1 ? "" : " "));
        }
        System.out.println();
    }

    private static void solveHanoi(int n, char from, char to, char aux){
        if (n==0) return;

        //переносим все кроме самого нижнего на запасную
        solveHanoi(n-1, from, aux, to);
        //это самое нижнее на нужный стержень
        int disk=pop(from);
        push(to,disk);
        //запись максимальной высоты для каждого шага
        int currentMax=sizeA;
        if (sizeB>currentMax) currentMax=sizeB;
        if (sizeC>currentMax) currentMax=sizeC;
        maxHeights[stepCounter++]=currentMax;
        //переносим остальные на нужную
        solveHanoi(n-1, aux, to, from);
    }

    //снятие верхнего кольца со стержня
    private static int pop(char tower){
        if (tower=='A') return towerA[--sizeA];
        if (tower=='B') return towerB[--sizeB];
        return towerC[--sizeC];
    }

    //надевает кольцо на другой стержень
    private static void push(char tower, int disk){
        if (tower=='A') towerA[sizeA++]=disk;
        else if (tower=='B') towerB[sizeB++]=disk;
        else towerC[sizeC++]=disk;
    }

    //поиск самого главного
    //идем от подчиненного к начальнику
    private static int find(int i){
        if (parent[i]==i){
            return i;
        }
        //перепривязываем подчиненного напрямую к самому главному начальнику
        return parent[i]=find(parent[i]);
    }

    //соединить два шага, если совпала высота
    private static void union(int i, int j){
        //проверить их родителей
        int rootI=find(i);
        int rootJ=find(j);

        if (rootI != rootJ){
            //у кого команда(rank) меньше, делаем подчиненным для того, у кого больше
            if (rank[rootI]<rank[rootJ]){
                parent[rootI]=rootJ;
                rank[rootJ] += rank[rootI]; //прибавляем размер присоединенной команды
            } else {
                parent[rootJ]=rootI;
                rank[rootI] +=rank[rootJ];
            }
        }
    }
}
