package by.it.group510902.vinnichuk.lesson14;

import java.util.Scanner;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
//объединить в кластеры и посчитать сколько там элементов, от меньшего к большему
//строго меньше допустимого расстояния
public class PointsA {
    static class Point{
        double x,y,z;

        //описание одной точки
        Point(double x, double y, double z){
            this.x=x;
            this.y=y;
            this.z=z;
        }

        //расчет расстояния от одной точки до другой
        double distanceTo(Point other){
            return Math.sqrt(Math.pow(this.x-other.x, 2) +
                    Math.pow(this.y-other.y, 2)+
                    Math.pow(this.z-other.z, 2));
        }
    }

    //класс для объединения точек в группы
    //система непересекающихся множеств
    static class DSU{
        int [] parent; //номер родителя
        int[] size;//количество точек

        DSU(int n){
            parent = new int[n];
            size=new int[n];
            //проходимся по всем точкам
            for (int i=0; i<n; i++){
                parent[i]=i; //каждая точка сама себе родитель
                size[i]=1;
            }
        }

        //поиск родителя для точки i
        int find(int i){
            //точка сама и есть родитель
            if (parent[i]==i){
                return i;
            }
            //родитель-другая точка
            //для него также спрашиваем ее родителя
            return parent[i]=find(parent[i]);
        }

        //объединяем 2 точки в 1 группу
        void union(int i, int j){
            //находим родителей у этих точек
            int rootI=find(i);
            int rootJ=find(j);

            //если в разных группах
            if (rootI != rootJ){
                //сравниваем размеры групп
                //меньшую к большей
                if (size[rootI] < size[rootJ]){
                    //родитель меньшей подчиняется
                    parent[rootI]=rootJ;
                    size[rootJ] +=size[rootI]; //увеличиваем размер
                } else {
                    //другая группа больше
                    parent[rootJ]=rootI;
                    size[rootI] += size[rootJ];
                }
            }
        }
    }

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextDouble()) return;
        //максимально допустимое расстояние
        double d=scanner.nextDouble();

        if(!scanner.hasNextInt()) return;
        int n=scanner.nextInt(); //общее число точек

        //массив для точек
        Point[] points=new Point[n];
        for (int i=0; i<n; i++){
            double x=scanner.nextDouble();
            double y=scanner.nextDouble();
            double z=scanner.nextDouble();
            points[i]=new Point(x,y,z);
            //читаем все числа у точки и тоже записываем
        }
        scanner.close();

        //система групп для всех точек
        DSU dsu=new DSU(n);

        //цикл прохода по парам и проверка расстояния между ними
        for (int i=0; i<n; i++){
            for (int j=i+1; j<n; j++){
                if (points[i].distanceTo(points[j]) < d){
                    dsu.union(i, j);
                }
            }
        }

        //табличка для хранения родителя и кол-во его точек
        Map<Integer, Integer> clusterSizes=new HashMap<>();
        for(int i=0; i<n; i++){
            int root=dsu.find(i);
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) +1);
        }

        //массив только для чисел размера кластеров
        int[] result=new int[clusterSizes.size()];
        int idx=0;
        for (int size : clusterSizes.values()){
            result[idx++]=size;
        }
        Arrays.sort(result);

        StringBuilder sb=new StringBuilder();
        for (int i=result.length -1; i>=0; i--){
            sb.append(result[i]);
            if (i>0){
                sb.append(" ");
            }
        }
        System.out.println(sb.toString());
    }
}
