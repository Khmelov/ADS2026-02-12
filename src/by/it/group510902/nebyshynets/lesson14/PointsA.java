package by.it.group510902.nebyshynets.lesson14;

import java.util.*;

public class PointsA {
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
        if (!scanner.hasNextLine()) {
            return;
        }
        String firstLine = scanner.nextLine().trim();
        String[] firstParts = firstLine.split("\\s+");
        double distance = Double.parseDouble(firstParts[0]);
        int n = Integer.parseInt(firstParts[1]);
        List<double[]> points = new ArrayList<>();
        while (points.size() < n && scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] c = line.split("\\s+");
            points.add(new double[]{
                    Double.parseDouble(c[0]),
                    Double.parseDouble(c[1]),
                    Double.parseDouble(c[2])
            });
        }
        n = points.size();
        parent = new int[n];
        rank = new int[n];
        for(int i = 0; i<n; i++){
            parent[i] = i;
            rank[i] = 0;
        }
        for(int i = 0; i<n; i++){
            for(int j = i+1; j<n; j++){
                double[] p1 = points.get(i);
                double[] p2 = points.get(j);
                double x = p1[0]-p2[0];
                double y = p1[1]-p2[1];
                double z = p1[2]-p2[2];
                double d = Math.sqrt(x*x+y*y+z*z);
                if(d < distance){
                    union(i, j);
                }
            }
        }

        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for(int i = 0; i<n;i++){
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
