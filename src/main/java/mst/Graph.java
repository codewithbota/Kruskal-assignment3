package mst;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    public List<Edge> edges = new ArrayList<>();

    public void addEdge(String from, String to, int weight) {
        edges.add(new Edge(from, to, weight));
    }
}
