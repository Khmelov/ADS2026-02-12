package by.it.group510902.vinnichuk.lesson14;

import java.util.*;

//объединить все связанные пары сайтов в кластеры
//вывести их количество в каждом кластере по возрастанию
//у каждого сайта свой ID
public class SitesB {
    static class DSU{
        //массив родителей
        int[] parent;
        int[] size;

        public DSU(int n){
            parent=new int[n];
            size=new int[n];
            for (int i=0; i<n; i++){
                parent[i]=i; //каждый сам себе начальник
                size[i]=1;
            }
        }

        public int find(int i){
            if (parent[i]==i){
                return i;
            }
            return parent[i]=find(parent[i]);
        }

        public void union(int i, int j){
            int rootI=find(i);
            int rootJ=find(j);

            if (rootI != rootJ){
                if (size[rootI]<size[rootJ]){
                    parent[rootI]=rootJ;
                    size[rootJ] +=size[rootI];
                } else {
                    parent[rootJ]=rootI;
                    size[rootI] +=size[rootJ];
                }
            }
        }
    }

    public static void main(String[] args){
        Scanner scanner=new Scanner(System.in);
        //складываем все прочитанные пары сайтов
        List<String[]> edges=new ArrayList<>();
        //название сайта и его номер
        Map<String, Integer> siteToId=new HashMap<>();
        int idCounter=0; //счетчик для новых номеров сайтам

        while(scanner.hasNextLine()){
            String line=scanner.nextLine().trim();
            if (line.equals("end")){
                break;
            }
            if (line.isEmpty()){
                continue;
            }

            String[] sites=line.split("\\+"); //разрезаем по символу +
            if (sites.length==2){
                String siteA=sites[0].trim(); //первый сайт
                String siteB=sites[1].trim(); //второй

                //если не встречали первый - записываем в словарь
                if (!siteToId.containsKey(siteA)){
                    siteToId.put(siteA, idCounter++); //даем ID
                }
                if (!siteToId.containsKey(siteB)){
                    siteToId.put(siteB, idCounter++);
                }

                edges.add(new String[]{siteA, siteB}); //сохраняем в список связей
            }
        }

        DSU dsu=new DSU(idCounter); //число уникальных сайтов -> система
        for (String[] edge:edges){
            int idA=siteToId.get(edge[0]);
            int idB= siteToId.get(edge[1]);
            dsu.union(idA, idB); //объединяем первый и второй
        }

        //список размеров кластеров
        List<Integer> clusterSizes=new ArrayList<>();
        for (int i=0; i<idCounter; i++){
            //если сам себе родитель -> корень и у него берем число
            if (dsu.parent[i]==i){
                clusterSizes.add(dsu.size[i]);
            }
        }
        Collections.sort(clusterSizes);
        Collections.sort(clusterSizes, Collections.reverseOrder());
        for (int i=0; i<clusterSizes.size(); i++){
            System.out.print(clusterSizes.get(i));
            if (i<clusterSizes.size()-1){
                System.out.print(" ");
            }
        }
        System.out.println();
        scanner.close();
    }
}
