package by.it.group510902.nebyshynets.lesson14;

import java.util.*;

public class SitesB {

    private static int[] parent;
    private static int[] rank;

    private static int find(int x){
        if(parent[x] != x){
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    private static void union(int x, int y){
        int rootX = find(x);
        int rootY = find(y);
        if(rank[rootX] < rank[rootY]){
            parent[rootX] = rootY;
        } else if(rank[rootX] > rank[rootY]){
            parent[rootY] = rootX;
        }else{
            parent[rootY] = rootX;
            rank[rootX]++;
        }
    }

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> ids = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while(scanner.hasNextLine()){
            String line = scanner.nextLine().trim();
            if(line.equals("end")){
                break;
            }
            if(line.isEmpty()){
                continue;
            }
            String[] parts = line.split("\\+");
            String site1 = parts[0].trim();
            String site2 = parts[1].trim();
            if(!ids.containsKey(site1)){
                ids.put(site1, ids.size());
            }
            if(!ids.containsKey(site2)){
                ids.put(site2, ids.size());
            }

            edges.add(new int[]{ids.get(site1), ids.get(site2)});
        }

        int n = ids.size();
        parent = new int[n];
        rank = new int[n];
        for(int i = 0; i<n; i++){
            parent[i] = i;
            rank[i] = 0;
        }

        for(int[] edge : edges){
            union(edge[0], edge[1]);
        }

        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for(int i = 0; i<n; i++){
            int root = find(i);
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0)+1);
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values());
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes.get(i));
        }
        System.out.println(sb.toString());
    }

}
