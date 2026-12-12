package Models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UndirectedWeightedGraph {
    private Integer Vertices;
    private Integer[][] AdjacencyMatrix;
    
    public UndirectedWeightedGraph(Integer vertices) {
        this.Vertices = vertices;
        this.AdjacencyMatrix = new Integer[vertices][vertices];

        for (int i = 0; i < this.Vertices; i++) {
            for (int j = 0; j < this.Vertices; j++) {
                this.AdjacencyMatrix[i][j] = 0;
            }
        }
    }

    public void AddEdge(Integer from, Integer to, Integer weight) {
        this.AdjacencyMatrix[from][to] = weight;
        this.AdjacencyMatrix[to][from] = weight;
    }

    public Integer[][] GetAdjacencyMatrix() {
        return this.AdjacencyMatrix;
    }

    public void PrintAdjacencyMatrix() {
        for (int i = 0; i < this.Vertices; i++) {
            for (int j = 0; j < this.Vertices; j++) {
                System.out.printf("%2d ", AdjacencyMatrix[i][j]);
            }
            System.out.println();
        }
    }

    public Integer Dijkstra(Integer start, Integer end) {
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
                int weight = this.AdjacencyMatrix[u][v];
                if (!visited[v] && weight > 0 && distance[u] + weight < distance[v]) {
                    distance[v] = distance[u] + weight;
                }
            }
        }

        return distance[end] == Integer.MAX_VALUE ? -1 : distance[end];
    }

    public List<Integer> DijkstraPath(Integer start, Integer end) {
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
                int weight = this.AdjacencyMatrix[u][v];
                if (!visited[v] && weight > 0 && distance[u] + weight < distance[v]) {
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