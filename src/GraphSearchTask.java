import java.util.*;

public class GraphSearchTask {

    private static final String[] NAMES = {"a1","a2","a3","a4","a5","a6","a7","a8"};
    private final List<List<Integer>> adj; // adjacency list
    private final int[] values;            // value per node

    public GraphSearchTask(int[] values) {
        if (values == null || values.length != 8) throw new IllegalArgumentException("Expect exactly 8 node values.");
        this.values = Arrays.copyOf(values, 8);
        this.adj = new ArrayList<>(8);
        for (int i = 0; i < 8; i++) adj.add(new ArrayList<>());
    }

    // Undirected edge helper
    public void addEdgeUndirected(int u, int v) {
        adj.get(u).add(v);
        adj.get(v).add(u);
    }

    // Print adjacency and node values
    public void printGraph() {
        System.out.println("Graph adjacency (undirected) and node values:");
        for (int i = 0; i < adj.size(); i++) {
            System.out.print(NAMES[i] + "(" + values[i] + ") -> ");
            List<Integer> nbrs = adj.get(i);
            if (nbrs.isEmpty()) {
                System.out.println("[]");
            } else {
                for (int j = 0; j < nbrs.size(); j++) {
                    int nb = nbrs.get(j);
                    System.out.print(NAMES[nb] + "(" + values[nb] + ")");
                    if (j < nbrs.size() - 1) System.out.print(", ");
                }
                System.out.println();
            }
        }
        System.out.println();
    }

    /* ================= DFS ================= */
    public SearchResult dfsSearch(int startIndex, int targetValue) {
        boolean[] visited = new boolean[8];
        List<Integer> visitedOrder = new ArrayList<>();
        List<String> steps = new ArrayList<>();
        steps.add("Start DFS at " + NAMES[startIndex] + " (value=" + values[startIndex] + ")");
        boolean found = dfsRec(startIndex, targetValue, visited, visitedOrder, steps);
        if (found) steps.add("Result: value " + targetValue + " FOUND.");
        else steps.add("Result: value " + targetValue + " NOT FOUND.");
        return new SearchResult(found, visitedOrder, steps);
    }

    private boolean dfsRec(int u, int targetValue, boolean[] visited, List<Integer> visitedOrder, List<String> steps) {
        visited[u] = true;
        visitedOrder.add(u);
        steps.add("Visit " + NAMES[u] + " (value=" + values[u] + ")");
        if (values[u] == targetValue) {
            steps.add("Match at " + NAMES[u] + "!");
            return true;
        }
        // traverse neighbors in stored order
        for (int v : adj.get(u)) {
            if (!visited[v]) {
                steps.add("Go deeper: " + NAMES[u] + " -> " + NAMES[v]);
                boolean found = dfsRec(v, targetValue, visited, visitedOrder, steps);
                if (found) {
                    steps.add("Backtrack from " + NAMES[v] + " to " + NAMES[u] + " (propagate found)");
                    return true; // stop early when found
                } else {
                    steps.add("Backtrack from " + NAMES[v] + " to " + NAMES[u] + " (not found in subtree)");
                }
            } else {
                steps.add("Skip neighbor " + NAMES[v] + " (already visited)");
            }
        }
        return false;
    }

    /* ================= BFS ================= */
    public SearchResult bfsSearch(int startIndex, int targetValue) {
        boolean[] visited = new boolean[8];
        Queue<Integer> q = new LinkedList<>();
        List<Integer> visitedOrder = new ArrayList<>();
        List<String> steps = new ArrayList<>();

        steps.add("Start BFS at " + NAMES[startIndex] + " (value=" + values[startIndex] + ")");
        visited[startIndex] = true;
        q.add(startIndex);

        while (!q.isEmpty()) {
            int u = q.remove();
            steps.add("Dequeue " + NAMES[u] + " (value=" + values[u] + ")");
            visitedOrder.add(u);
            if (values[u] == targetValue) {
                steps.add("Match at " + NAMES[u] + "!");
                steps.add("Result: value " + targetValue + " FOUND.");
                return new SearchResult(true, visitedOrder, steps);
            }
            for (int v : adj.get(u)) {
                if (!visited[v]) {
                    visited[v] = true;
                    q.add(v);
                    steps.add("Enqueue neighbor " + NAMES[v] + " (from " + NAMES[u] + ")");
                } else {
                    steps.add("Skip neighbor " + NAMES[v] + " (already visited)");
                }
            }
        }
        steps.add("Queue empty. Result: value " + targetValue + " NOT FOUND.");
        return new SearchResult(false, visitedOrder, steps);
    }

    private static void printResult(String title, SearchResult res) {
        System.out.println("---- " + title + " ----");
        System.out.println("Visited order: " + namesFromIndices(res.visitedOrder));
        System.out.println("Found: " + res.found);
        System.out.println("Step-by-step:");
        for (String s : res.steps) System.out.println("  " + s);
        System.out.println();
    }

    private static String namesFromIndices(List<Integer> indices) {
        List<String> out = new ArrayList<>();
        for (int idx : indices) out.add(NAMES[idx]);
        return out.toString();
    }

    // container for search results
    public static class SearchResult {
        public final boolean found;
        public final List<Integer> visitedOrder;
        public final List<String> steps;
        public SearchResult(boolean found, List<Integer> visitedOrder, List<String> steps) {
            this.found = found;
            this.visitedOrder = visitedOrder;
            this.steps = steps;
        }
    }

    static void main() {
        // a1=11, a2=22, a3=33, a4=44, a5=55, a6=66, a7=77, a8=88
        int[] values = {11, 22, 33, 44, 55, 66, 77, 88};
        GraphSearchTask g = new GraphSearchTask(values);

        g.addEdgeUndirected(0, 1); // a1 - a2
        g.addEdgeUndirected(0, 2); // a1 - a3
        g.addEdgeUndirected(1, 3); // a2 - a4
        g.addEdgeUndirected(1, 4); // a2 - a5
        g.addEdgeUndirected(2, 5); // a3 - a6
        g.addEdgeUndirected(4, 6); // a5 - a7
        g.addEdgeUndirected(5, 7); // a6 - a8
        g.addEdgeUndirected(3, 6); // a4 - a7 (extra link)

        g.printGraph();

        int startIndex = 0;
        int targetValue = 77;

        // DFS
        SearchResult dfsRes = g.dfsSearch(startIndex, targetValue);
        printResult("DFS search for " + targetValue + " (start " + NAMES[startIndex] + ")", dfsRes);

        // BFS
        SearchResult bfsRes = g.bfsSearch(startIndex, targetValue);
        printResult("BFS search for " + targetValue + " (start " + NAMES[startIndex] + ")", bfsRes);
    }
}
