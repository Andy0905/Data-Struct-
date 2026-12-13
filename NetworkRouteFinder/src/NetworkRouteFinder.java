import java.util.List;
import java.util.Map;

/**
 * Console walkthrough that produces the evidence required by the lab report:
 * mutation ledger, final representation, BFS queue/parent trace, DFS stack trace,
 * BFS-vs-DFS comparison, the cycle case table, and the no-mutation snapshot proof.
 */
public final class NetworkRouteFinder {

    public static void main(String[] args) {
        System.out.println("Lab 2 - Network Route Finder | BFS, DFS, cycle detection");
        System.out.println("Unweighted graph: A-B, A-C, B-D, C-D, C-E, D-F, E-F");

        Graph graph = buildLabGraph();
        mutationLedger();
        finalRepresentation(graph);
        bfsTrace(graph);
        dfsTrace(graph);
        comparison(graph);
        cycleCases();
        immutabilityProof(graph);
        directedReverse();
        complexity(graph);
    }

    private static Graph buildLabGraph() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        g.addEdge("A", "C", true);
        g.addEdge("B", "D", true);
        g.addEdge("C", "D", true);
        g.addEdge("C", "E", true);
        g.addEdge("D", "F", true);
        g.addEdge("E", "F", true);
        return g;
    }

    private static void mutationLedger() {
        section("1. Mutation ledger (permanent state changes)");
        Graph g = new Graph();
        addAndShow(g, "A", "B", true);
        addAndShow(g, "A", "C", true);
        addAndShow(g, "B", "D", true);
        addAndShow(g, "C", "D", true);
        addAndShow(g, "C", "E", true);
        addAndShow(g, "D", "F", true);
        addAndShow(g, "E", "F", true);
    }

    private static void addAndShow(Graph g, String u, String v, boolean bidirectional) {
        g.addEdge(u, v, bidirectional);
        System.out.printf("%-20s V=%d E=%d entries=%2d  %s=%-14s %s=%-14s undirected=%s%n",
                "addEdge(" + u + "," + v + "," + bidirectional + ")",
                g.vertexCount(), g.edgeCount(), g.adjacencyEntryCount(),
                u, g.neighbors(u), v, g.neighbors(v), g.undirectedPairs());
    }

    private static void finalRepresentation(Graph graph) {
        section("2. Final representation: V=6, E=7, 14 adjacency entries");
        System.out.println(graph.snapshot());
    }

    private static void bfsTrace(Graph graph) {
        section("3. BFS trace A -> F (mark visited on enqueue)");
        Graph.BfsTrace trace = graph.breadthFirstSearchTrace("A", "F");

        System.out.printf("%-5s %-8s %-12s %-12s %s%n", "Step", "Dequeue", "Discover", "Queue after", "Parent / distance");
        System.out.println("-----------------------------------------------------------------------");
        for (Graph.BfsStep step : trace.steps()) {
            System.out.printf("%-5d %-8s %-12s %-12s %s%s%n",
                    step.step(), step.dequeued(), step.discovered(), step.queueAfter(),
                    parentUpdates(step),
                    step.targetDequeued() ? "  <- target" : "");
        }

        List<String> path = trace.path();
        System.out.println();
        System.out.println("parent links: F <- D <- B <- A   (reverse them)");
        System.out.println("path: " + String.join(" -> ", path)
                + "  (" + (path.size() - 1) + " edges, fewest edges in an unweighted graph)");
    }

    private static String parentUpdates(Graph.BfsStep step) {
        if (step.parentUpdates().isEmpty()) {
            return "-";
        }
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> entry : step.parentUpdates().entrySet()) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(entry.getKey()).append("<-").append(entry.getValue())
                    .append(" (d=").append(step.distanceUpdates().get(entry.getKey())).append(')');
        }
        return text.toString();
    }

    private static void dfsTrace(Graph graph) {
        section("4. DFS trace A -> F (first path by neighbour insertion order)");
        Graph.DfsTrace trace = graph.depthFirstSearchTrace("A", "F");

        System.out.printf("%-5s %-8s %-26s %s%n", "Step", "Enter", "Path / recursion stack", "Visited");
        System.out.println("-----------------------------------------------------------------------");
        for (int i = 0; i < trace.steps().size(); i++) {
            Graph.DfsStep step = trace.steps().get(i);
            System.out.printf("%-5d %-8s %-26s %s%n",
                    i + 1, step.entered(), step.path(), step.visited());
        }

        List<String> path = trace.path();
        System.out.println();
        System.out.println("path: " + String.join(" -> ", path)
                + "  (" + (path.size() - 1) + " edges; valid route, NOT promised shortest)");

        // A dead end forces a real backtrack: X is popped from the path but stays visited.
        Graph deadEnd = new Graph();
        deadEnd.addEdge("A", "B", true);
        deadEnd.addEdge("B", "X", true);
        deadEnd.addEdge("A", "C", true);
        deadEnd.addEdge("C", "F", true);

        System.out.println();
        System.out.println("Backtracking example (A-B-X dead end, then A-C-F):");
        System.out.printf("%-5s %-8s %-26s %s%n", "Step", "Enter", "Path / recursion stack", "Visited");
        System.out.println("-----------------------------------------------------------------------");
        Graph.DfsTrace deadTrace = deadEnd.depthFirstSearchTrace("A", "F");
        for (int i = 0; i < deadTrace.steps().size(); i++) {
            Graph.DfsStep step = deadTrace.steps().get(i);
            System.out.printf("%-5d %-8s %-26s %s%n",
                    i + 1, step.entered(), step.path(), step.visited());
        }
        System.out.println("X and B leave the stack after the dead end but remain in visited.");
    }

    private static void comparison(Graph graph) {
        section("5. BFS vs DFS on the same graph");
        List<String> bfs = graph.breadthFirstSearch("A", "F");
        List<String> dfs = graph.depthFirstSearch("A", "F");
        System.out.printf("%-7s %-27s %-7s %s%n", "Search", "Route A -> F", "Edges", "Guarantee");
        System.out.println("-----------------------------------------------------------------------");
        System.out.printf("%-7s %-27s %-7d %s%n", "BFS", String.join(", ", bfs),
                bfs.size() - 1, "fewest edges (unweighted)");
        System.out.printf("%-7s %-27s %-7d %s%n", "DFS", String.join(", ", dfs),
                dfs.size() - 1, "first DFS path, not shortest");
    }

    private static void cycleCases() {
        section("6. Cycle detection: one case per state rule");

        Graph tree = new Graph();
        tree.addEdge("A", "B", true);
        tree.addEdge("A", "C", true);
        tree.addEdge("B", "D", true);

        Graph square = new Graph();
        square.addEdge("A", "B", true);
        square.addEdge("B", "C", true);
        square.addEdge("C", "D", true);
        square.addEdge("D", "A", true);

        Graph undirectedLoop = new Graph();
        undirectedLoop.addEdge("S", "S", true);

        Graph directedLoop = new Graph();
        directedLoop.addEdge("S", "S", false);

        Graph directedCycle = new Graph();
        directedCycle.addEdge("A", "B", false);
        directedCycle.addEdge("B", "C", false);
        directedCycle.addEdge("C", "A", false);

        Graph dag = new Graph();
        dag.addEdge("A", "B", false);
        dag.addEdge("A", "C", false);
        dag.addEdge("B", "D", false);
        dag.addEdge("C", "D", false);

        Graph twoComponents = new Graph();
        twoComponents.addEdge("A", "B", true);
        twoComponents.addEdge("C", "D", true);
        twoComponents.addEdge("D", "E", true);
        twoComponents.addEdge("E", "C", true);

        System.out.printf("%-42s %-9s %s%n", "Case", "Detected", "Expected");
        System.out.println("-----------------------------------------------------------------------");
        caseRow("undirected tree (parent edge skipped)", tree, false);
        caseRow("undirected square", square, true);
        caseRow("undirected self-loop", undirectedLoop, true);
        caseRow("directed self-loop", directedLoop, true);
        caseRow("directed 3-cycle A->B->C->A", directedCycle, true);
        caseRow("directed DAG (edge to BLACK vertex)", dag, false);
        caseRow("cycle only in 2nd component", twoComponents, true);

        System.out.println();
        System.out.println("Rule that is NOT used: 'any visited neighbour is a cycle' would");
        System.out.println("report the tree as cyclic, because B sees its parent A again.");
    }

    private static void caseRow(String name, Graph graph, boolean expected) {
        boolean actual = graph.hasCycle();
        System.out.printf("%-42s %-9s %s%s%n", name, actual, expected,
                actual == expected ? "" : "  MISMATCH");
    }

    private static void immutabilityProof(Graph graph) {
        section("7. Proof: traversal does not mutate the graph");
        String before = graph.snapshot();
        graph.breadthFirstSearch("A", "F");
        graph.depthFirstSearch("A", "F");
        graph.hasCycle();
        String after = graph.snapshot();
        System.out.println("snapshot before == snapshot after : " + before.equals(after));
        if (!before.equals(after)) {
            System.out.println("BEFORE:\n" + before);
            System.out.println("AFTER:\n" + after);
        } else {
            System.out.println("(only local queue/visited/parent/distance/colour/stack state changed)");
        }
    }

    private static void directedReverse() {
        section("8. Direction check: a directed edge does not create a reverse route");
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        System.out.println("addEdge(A,B,false) -> A=" + g.neighbors("A") + "  B=" + g.neighbors("B"));
        System.out.println("BFS A -> B : " + g.breadthFirstSearch("A", "B"));
        System.out.println("BFS B -> A : " + g.breadthFirstSearch("B", "A") + "   (no reverse entry)");
        System.out.println("DFS B -> A : " + g.depthFirstSearch("B", "A"));
    }

    private static void complexity(Graph graph) {
        section("9. Complexity audit");
        System.out.println("V=" + graph.vertexCount()
                + "  E=" + graph.edgeCount()
                + "  adjacency entries=" + graph.adjacencyEntryCount()
                + "  (= 2E for an undirected graph)");

        Graph.BfsTrace trace = graph.breadthFirstSearchTrace("A", "F");
        int scanned = 0;
        for (Graph.BfsStep step : trace.steps()) {
            scanned += graph.neighbors(step.dequeued()).size();
        }
        System.out.println("BFS to F : " + trace.steps().size() + " dequeues, "
                + scanned + " neighbour scans -> O(V + E) time");
        System.out.println("Aux state: visited + parent + distance + queue = O(V)");
        System.out.println("Cycle check: each vertex enters/leaves once, each adjacency");
        System.out.println("entry is scanned once -> O(V + E) time, O(V) colours");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
