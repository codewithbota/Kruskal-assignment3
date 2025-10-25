package mst;

import org.json.JSONObject;
import org.json.JSONArray;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        try {
            // Чтение входного JSON
            String inputPath = "src/main/resources/input_graphs.json";
            String outputPath = "src/main/resources/output_kruskal.json";
            String content = new String(Files.readAllBytes(Paths.get(inputPath)));
            JSONObject inputJson = new JSONObject(content);

            JSONArray graphs = inputJson.getJSONArray("graphs");
            JSONObject params = inputJson.optJSONObject("params");

            JSONArray results = new JSONArray();

            for (int i = 0; i < graphs.length(); i++) {
                JSONObject graphJson = graphs.getJSONObject(i);
                int graphId = graphJson.getInt("id");
                JSONArray nodes = graphJson.getJSONArray("nodes");
                JSONArray edges = graphJson.getJSONArray("edges");

                Graph graph = new Graph();

                for (int j = 0; j < edges.length(); j++) {
                    JSONObject e = edges.getJSONObject(j);
                    graph.addEdge(e.getString("from"), e.getString("to"), e.getInt("weight"));
                }

                long start = System.nanoTime();
                Kruskal.Result result = Kruskal.runKruskal(graph);
                long end = System.nanoTime();
                double execTimeMs = (end - start) / 1_000_000.0;

                JSONObject resultJson = new JSONObject();
                resultJson.put("graph_id", graphId);
                resultJson.put("input_stats", new JSONObject()
                        .put("vertices", nodes.length())
                        .put("edges", edges.length()));

                JSONObject kruskalJson = new JSONObject();
                JSONArray mstEdges = new JSONArray();
                for (Edge e : result.mstEdges) {
                    mstEdges.put(new JSONObject()
                            .put("from", e.from)
                            .put("to", e.to)
                            .put("weight", e.weight));
                }
                kruskalJson.put("mst_edges", mstEdges);
                kruskalJson.put("total_cost", result.totalCost);
                kruskalJson.put("operations_count", result.operationCount);
                kruskalJson.put("execution_time_ms", execTimeMs);

                resultJson.put("kruskal", kruskalJson);

                // Проверка параметров от преподавателя
                if (params != null && params.has("check_total_cost")) {
                    int expected = params.getInt("check_total_cost");
                    String check = (expected == result.totalCost)
                            ? "✅ total_cost matches expected value"
                            : "❌ total_cost mismatch (expected " + expected + ")";
                    resultJson.put("check", check);
                }

                if (params != null && params.optBoolean("print_steps", false)) {
                    System.out.println("\nGraph ID: " + graphId);
                    System.out.println("MST edges:");
                    for (Edge e : result.mstEdges) {
                        System.out.println(e.from + " - " + e.to + " (" + e.weight + ")");
                    }
                    System.out.println("Total cost: " + result.totalCost);
                    System.out.println("Operations: " + result.operationCount);
                    System.out.printf("Execution time: %.4f ms%n", execTimeMs);
                }

                results.put(resultJson);
            }

            JSONObject output = new JSONObject();
            output.put("results", results);
            Files.writeString(Paths.get(outputPath), output.toString(4));

            System.out.println("\n✅ Results saved to: " + outputPath);

        } catch (IOException e) {
            System.err.println("Error reading/writing files: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Runtime error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
