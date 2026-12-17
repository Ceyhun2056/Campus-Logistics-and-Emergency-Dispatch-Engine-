package Models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UndirectedWeightedGraph {
    private Integer Vertices;
    private Integer[][] AdjacencyMatrix;
    
    public UndirectedWeightedGraph(Integer vertices) {
        if (vertices == null || vertices <= 0) {
            throw new IllegalArgumentException("Number of vertices must be positive.");
        }

        this.Vertices = vertices;
        this.AdjacencyMatrix = new Integer[vertices][vertices];

        for (int i = 0; i < this.Vertices; i++) {
            for (int j = 0; j < this.Vertices; j++) {
                //Null means no road
                this.AdjacencyMatrix[i][j] = (i == j) ? 0 : null;
            }
        }
    }

    public void AddEdge(Integer from, Integer to, Integer weight) {
        validateVertex(from);
        validateVertex(to);

        if (weight == null || weight < 0) {
            throw new IllegalArgumentException("Road weight must be a non-negative integer.");
        }
        
        this.AdjacencyMatrix[from][to] = weight;
        this.AdjacencyMatrix[to][from] = weight;
    }

    public Integer[][] GetAdjacencyMatrix() {
        return this.AdjacencyMatrix;
    }

    // Validation of vertex
    private void validateVertex(Integer vertex) {
        if (vertex == null || vertex < 0 || vertex >= Vertices) {
            throw new IllegalArgumentException("Vertex must be between 0 and " + (Vertices - 1) + ".");
        }
    }

    public Integer Dijkstra(Integer start, Integer end) {
        validateVertex(start);
        validateVertex(end);
        
        Integer[] distance = new Integer[this.Vertices];
        boolean[] visited = new boolean[this.Vertices];

        Arrays.fill(distance, Integer.MAX_VALUE);
        distance[start] = 0;

        for (int i = 0; i < this.Vertices - 1; i++) {
            int u = -1;

            for (int v = 0; v < this.Vertices; v++) {
                if (!visited[v] && (u == -1 || distance[v] < distance[u])) {
                    u = v;
                }
            }

            if (u == -1 || distance[u] == Integer.MAX_VALUE || u == end) {
                break;
            }

            visited[u] = true;

            for (int v = 0; v < this.Vertices; v++) {
                Integer weight = this.AdjacencyMatrix[u][v];
                if (!visited[v] && weight != null && distance[u] + weight < distance[v]) {
                    distance[v] = distance[u] + weight;
                }
            }
        }

        if (distance[end] == Integer.MAX_VALUE) {
            return -1; //No route exists.
        }

        return distance[end];
    }

    public List<Integer> DijkstraPath(Integer start, Integer end) {
        validateVertex(start);
        validateVertex(end);
        
        Integer[] distance = new Integer[this.Vertices];
        Integer[] parent = new Integer[this.Vertices];
        boolean[] visited = new boolean[this.Vertices];

        Arrays.fill(distance, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);

        distance[start] = 0;

        for (int i = 0; i < this.Vertices - 1; i++) {
            int u = -1;

            for (int v = 0; v < this.Vertices; v++) {
                if (!visited[v] && (u == -1 || distance[v] < distance[u])) {
                    u = v;
                }
            }

            if (u == -1 || distance[u] == Integer.MAX_VALUE || u == end) {
                break;
            }

            visited[u] = true;

            for (int v = 0; v < this.Vertices; v++) {
                Integer weight = this.AdjacencyMatrix[u][v];
                if (!visited[v] && weight != null && distance[u] + weight < distance[v]) {
                    distance[v] = distance[u] + weight;
                    parent[v] = u;
                }
            }
        }

        List<Integer> path = new ArrayList<>();

        if (distance[end] == Integer.MAX_VALUE) {
            return path;
        }

        for (int at = end; at != -1; at = parent[at]) {
            path.add(at);
        }

        Collections.reverse(path);
        return path;
    }
}