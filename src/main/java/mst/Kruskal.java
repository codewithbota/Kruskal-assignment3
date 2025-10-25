package mst;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Kruskal {

    public static class Result {
        public List<Edge> mstEdges = new ArrayList<>();
        public int totalCost;
        public int operationCount;
    }

    public static Result runKruskal(Graph graph) {
        Result result = new Result();
        DisjointSet ds = new DisjointSet();

        for (Edge e : graph.edges) {
            ds.makeSet(e.from);
            ds.makeSet(e.to);
        }

        List<Edge> sortedEdges = new ArrayList<>(graph.edges);
        Collections.sort(sortedEdges);

        for (Edge e : sortedEdges) {
            String root1 = ds.find(e.from);
            String root2 = ds.find(e.to);
            if (!root1.equals(root2)) {
                ds.union(e.from, e.to);
                result.mstEdges.add(e);
                result.totalCost += e.weight;
            }
            result.operationCount = ds.operationCount;
        }

        return result;
    }
}
