import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lab 2 tests. Every public method whose name starts with {@code test} is picked
 * up by {@link LabTestRunner} through reflection — no external framework.
 *
 * <p>Coverage map:
 * <ul>
 *   <li>representation: null rejection, auto-add, duplicates, conflict, self-loop;</li>
 *   <li>BFS: empty, singleton, missing target, disconnected, shortest path, tie-break,
 *       mark-on-enqueue, documented trace, no mutation;</li>
 *   <li>DFS: path order, validity, non-shortest, unreachable, trace;</li>
 *   <li>cycles: self-loop, undirected tree parent edge, undirected cycle, directed
 *       3-cycle, directed DAG cross edges, every component;</li>
 *   <li>audit: snapshot identity, E/V/adjacency-entry counts, O(V+E) work.</li>
 * </ul>
 */
public final class GraphTests extends Assert {

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    /** The lab graph: A-B, A-C, B-D, C-D, C-E, D-F, E-F (all bidirectional). */
    private static Graph labGraph() {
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

    /** Undirected tree: the parent edge must NOT be reported as a cycle. */
    private static Graph undirectedTree() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        g.addEdge("A", "C", true);
        g.addEdge("B", "D", true);
        return g;
    }

    private static Graph undirectedCycle() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        g.addEdge("B", "C", true);
        g.addEdge("C", "D", true);
        g.addEdge("D", "A", true);
        return g;
    }

    private static Graph directedThreeCycle() {
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        g.addEdge("B", "C", false);
        g.addEdge("C", "A", false);
        return g;
    }

    /** Directed diamond: D is reached twice; the edge C->D goes to a BLACK vertex. */
    private static Graph directedDiamond() {
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        g.addEdge("A", "C", false);
        g.addEdge("B", "D", false);
        g.addEdge("C", "D", false);
        return g;
    }

    private static Graph chain(int vertices) {
        Graph g = new Graph();
        for (int i = 0; i < vertices - 1; i++) {
            g.addEdge("v" + i, "v" + (i + 1), true);
        }
        return g;
    }

    private static void assertValidPath(Graph graph, List<String> path) {
        assertEquals(path.size(), new HashSet<>(path).size(), "path must not repeat a vertex");
        for (int i = 0; i + 1 < path.size(); i++) {
            assertTrue(graph.hasEdge(path.get(i), path.get(i + 1)),
                    "missing edge " + path.get(i) + " -> " + path.get(i + 1));
        }
    }

    // ------------------------------------------------------------------
    // Representation and mutation
    // ------------------------------------------------------------------

    public void testAddVertexRejectsNull() {
        Graph g = new Graph();
        Assert.assertThrows(NullPointerException.class, () -> g.addVertex(null),
                "addVertex(null) must be rejected");
        assertEquals(0, g.vertexCount(), "rejected call must not mutate the graph");
    }

    public void testAddVertexDuplicateIsHarmless() {
        Graph g = new Graph();
        assertTrue(g.addVertex("A"), "first addVertex must report a new vertex");
        assertFalse(g.addVertex("A"), "duplicate addVertex must be harmless");
        assertEquals(1, g.vertexCount(), "duplicate must not create a second vertex");
        assertEquals(List.of("A"), new ArrayList<>(g.vertices()), "vertex order must be stable");
    }

    public void testVertexOrderFollowsInsertion() {
        Graph g = new Graph();
        g.addVertex("B");
        g.addVertex("A");
        g.addVertex("C");
        assertEquals(List.of("B", "A", "C"), new ArrayList<>(g.vertices()),
                "vertices() must preserve insertion order (DFS/BFS tie-breaking depends on it)");
    }

    public void testAddEdgeRejectsNullEndpoints() {
        Graph g = new Graph();
        Assert.assertThrows(NullPointerException.class, () -> g.addEdge(null, "A", true),
                "addEdge(null, A) must be rejected");
        Assert.assertThrows(NullPointerException.class, () -> g.addEdge("A", null, true),
                "addEdge(A, null) must be rejected");
        assertEquals(0, g.vertexCount(), "rejected calls must not auto-add vertices");
        assertEquals(0, g.edgeCount(), "rejected calls must not create edges");
    }

    public void testAddEdgeAutoAddsEndpoints() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        assertEquals(2, g.vertexCount(), "both undirected endpoints must be auto-added");
        assertEquals(List.of("B"), g.neighbors("A"), "A must point at B");
        assertEquals(List.of("A"), g.neighbors("B"), "B must point at A");

        Graph directed = new Graph();
        directed.addEdge("X", "Y", false);
        assertEquals(2, directed.vertexCount(), "directed endpoint must be auto-added");
        assertEquals(List.of("Y"), directed.neighbors("X"), "X -> Y must exist");
        assertEquals(List.of(), directed.neighbors("Y"),
                "a directed edge must not create the reverse adjacency entry");
    }

    public void testUndirectedEdgeStoresBothArcsAndOneMetadataEntry() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        assertTrue(g.isUndirectedEdge("A", "B"), "pair A,B must be undirected");
        assertTrue(g.isUndirectedEdge("B", "A"), "pair lookup is order-independent");
        assertEquals(List.of("{A,B}"), g.undirectedPairs(), "one metadata entry per physical edge");
        assertEquals(2, g.adjacencyEntryCount(), "one undirected edge stores two adjacency entries");
    }

    public void testDuplicateUndirectedEdgeIsIdempotent() {
        Graph g = labGraph();
        String before = g.snapshot();
        g.addEdge("A", "B", true);
        assertEquals(before, g.snapshot(), "re-adding the same undirected edge must not change state");
        assertEquals(1L, g.neighbors("A").stream().filter("B"::equals).count(),
                "adjacency must not contain a duplicate B entry");
    }

    public void testDuplicateDirectedEdgeIsIdempotent() {
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        String before = g.snapshot();
        g.addEdge("A", "B", false);
        assertEquals(before, g.snapshot(), "re-adding the same directed arc must not change state");
    }

    public void testOppositeDirectedEdgeIsRejected() {
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        String before = g.snapshot();
        Assert.assertThrows(IllegalArgumentException.class, () -> g.addEdge("B", "A", false),
                "B -> A conflicts with the existing direction A -> B");
        assertEquals(before, g.snapshot(), "a rejected edge must leave the graph unchanged");
    }

    public void testUndirectedThenDirectedIsRejected() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        String before = g.snapshot();
        Assert.assertThrows(IllegalArgumentException.class, () -> g.addEdge("A", "B", false),
                "a directed request conflicts with the declared undirected pair");
        assertEquals(before, g.snapshot(), "conflict must be detected before any mutation");
    }

    public void testDirectedThenUndirectedIsRejected() {
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        String before = g.snapshot();
        Assert.assertThrows(IllegalArgumentException.class, () -> g.addEdge("A", "B", true),
                "an undirected request would add the missing reverse arc to a directed pair");
        assertEquals(before, g.snapshot(), "conflict must be detected before any mutation");
    }

    public void testSelfLoopIsIdempotentAndDetected() {
        Graph g = new Graph();
        g.addEdge("A", "A", false);
        g.addEdge("A", "A", true); // same relation: direction is meaningless for u == u
        assertEquals(1, g.vertexCount(), "self-loop must not add a second vertex");
        assertEquals(1, g.edgeCount(), "self-loop counts as one physical edge");
        assertEquals(List.of("A"), g.neighbors("A"), "self-loop must be stored exactly once");
        assertTrue(g.hasCycle(), "a self-loop is a cycle");
    }

    public void testNeighborsOfUnknownVertexIsRejected() {
        Graph g = new Graph();
        Assert.assertThrows(IllegalArgumentException.class, () -> g.neighbors("ghost"),
                "neighbors() of an unknown vertex must be rejected, not silently empty");
    }

    // ------------------------------------------------------------------
    // BFS
    // ------------------------------------------------------------------

    public void testBfsEmptyGraph() {
        assertEmpty(new Graph().breadthFirstSearch("A", "B"),
                "BFS on an empty graph must return an empty path");
        assertEmpty(new Graph().depthFirstSearch("A", "B"),
                "DFS on an empty graph must return an empty path");
        assertFalse(new Graph().hasCycle(), "an empty graph is acyclic");
    }

    public void testBfsSingleton() {
        Graph g = new Graph();
        g.addVertex("A");
        assertEquals(List.of("A"), g.breadthFirstSearch("A", "A"),
                "start == target must return the inclusive singleton path");
        assertEmpty(g.breadthFirstSearch("A", "B"),
                "a missing target must return an empty path, not [A]");
    }

    public void testBfsDisconnectedTargetReturnsEmpty() {
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        g.addEdge("C", "D", true);
        assertEmpty(g.breadthFirstSearch("A", "D"),
                "an unreachable target in another component must return an empty path");
    }

    public void testBfsShortestPathOnLabGraph() {
        Graph g = labGraph();
        assertEquals(List.of("A", "B", "D", "F"), g.breadthFirstSearch("A", "F"),
                "A->F must use the 3-edge route discovered through B first");
        assertEquals(List.of("A", "C", "E"), g.breadthFirstSearch("A", "E"),
                "A->E must be the 2-edge route through C");
        assertValidPath(g, g.breadthFirstSearch("A", "F"));
    }

    public void testBfsTieBreakingFollowsInsertionOrder() {
        // Two equal-length routes A-C-D and A-B-D; A's neighbour order decides.
        Graph cFirst = new Graph();
        cFirst.addEdge("A", "C", true);
        cFirst.addEdge("A", "B", true);
        cFirst.addEdge("C", "D", true);
        cFirst.addEdge("B", "D", true);
        assertEquals(List.of("A", "C", "D"), cFirst.breadthFirstSearch("A", "D"),
                "with A:[C,B] the C route must win the tie");

        Graph bFirst = new Graph();
        bFirst.addEdge("A", "B", true);
        bFirst.addEdge("A", "C", true);
        bFirst.addEdge("B", "D", true);
        bFirst.addEdge("C", "D", true);
        assertEquals(List.of("A", "B", "D"), bFirst.breadthFirstSearch("A", "D"),
                "with A:[B,C] the B route must win the tie");
    }

    public void testBfsMarksVisitedOnEnqueue() {
        // Diamond: D is reachable from both B and C. Marking on dequeue would
        // enqueue D twice and could overwrite parent[D] with C.
        Graph g = new Graph();
        g.addEdge("A", "B", true);
        g.addEdge("A", "C", true);
        g.addEdge("B", "D", true);
        g.addEdge("C", "D", true);

        Graph.BfsTrace trace = g.breadthFirstSearchTrace("A", "D");
        long dDiscoveries = trace.steps().stream()
                .flatMap(step -> step.discovered().stream())
                .filter("D"::equals)
                .count();
        assertEquals(1L, dDiscoveries, "D must be discovered exactly once");
        assertEquals(Map.of("D", "B"), trace.steps().get(1).parentUpdates(),
                "D's parent must be fixed at first discovery (B), not overwritten by C");
        for (Graph.BfsStep step : trace.steps()) {
            assertEquals(step.queueAfter().size(), new HashSet<>(step.queueAfter()).size(),
                    "the queue must never contain a duplicate (mark on enqueue)");
        }
    }

    public void testBfsTraceMatchesDocumentedLabTrace() {
        Graph.BfsTrace trace = labGraph().breadthFirstSearchTrace("A", "F");

        assertEquals(6, trace.steps().size(), "the lab trace has one step per dequeue");
        assertEquals(List.of("A", "B", "C", "D", "E", "F"),
                trace.steps().stream().map(Graph.BfsStep::dequeued).toList(),
                "dequeue order must match the documented trace");

        assertEquals(List.of("B", "C"), trace.steps().get(0).discovered(), "step 1 discoveries");
        assertEquals(List.of("B", "C"), trace.steps().get(0).queueAfter(), "step 1 queue");
        assertEquals(Map.of("B", "A", "C", "A"), trace.steps().get(0).parentUpdates(), "step 1 parents");
        assertEquals(List.of("D"), trace.steps().get(1).discovered(), "step 2 discoveries");
        assertEquals(List.of("C", "D"), trace.steps().get(1).queueAfter(), "step 2 queue");
        assertEquals(Map.of("D", "B"), trace.steps().get(1).parentUpdates(), "step 2 parent");
        assertEquals(Map.of("D", 2), trace.steps().get(1).distanceUpdates(), "step 2 distance");
        assertEquals(List.of("E"), trace.steps().get(2).discovered(), "step 3 discoveries");
        assertEquals(List.of("D", "E"), trace.steps().get(2).queueAfter(), "step 3 queue");
        assertEquals(List.of("F"), trace.steps().get(3).discovered(), "step 4 discoveries");
        assertEquals(List.of("E", "F"), trace.steps().get(3).queueAfter(), "step 4 queue");
        assertEquals(Map.of("F", 3), trace.steps().get(3).distanceUpdates(), "step 4 distance");
        assertEquals(List.of(), trace.steps().get(4).discovered(), "step 5 finds F already visited");
        assertEquals(List.of("F"), trace.steps().get(4).queueAfter(), "step 5 queue");
        assertTrue(trace.steps().get(5).targetDequeued(), "step 6 dequeues the target");
        assertEquals(List.of("A", "B", "D", "F"), trace.path(), "reconstructed shortest path");
    }

    public void testBfsDoesNotMutateGraph() {
        Graph g = labGraph();
        String before = g.snapshot();
        assertEquals(List.of("A", "B", "D", "F"), g.breadthFirstSearch("A", "F"), "path check");
        assertEquals(before, g.snapshot(), "BFS must not change adjacency or edge metadata");
    }

    // ------------------------------------------------------------------
    // DFS
    // ------------------------------------------------------------------

    public void testDfsFirstPathOnLabGraph() {
        assertEquals(List.of("A", "B", "D", "C", "E", "F"),
                labGraph().depthFirstSearch("A", "F"),
                "DFS must follow neighbour insertion order, not the shortest route");
    }

    public void testDfsPathIsValidButNotShortest() {
        Graph g = labGraph();
        List<String> dfs = g.depthFirstSearch("A", "F");
        List<String> bfs = g.breadthFirstSearch("A", "F");
        assertValidPath(g, dfs);
        assertEquals(5, dfs.size() - 1, "DFS route from A to F has 5 edges in this graph");
        assertEquals(3, bfs.size() - 1, "BFS route from A to F has 3 edges");
        assertTrue(dfs.size() > bfs.size(), "DFS must not be advertised as shortest");
    }

    public void testDfsUnreachableTargetReturnsEmpty() {
        Graph g = new Graph();
        g.addEdge("A", "B", false);
        g.addEdge("C", "D", false);
        assertEmpty(g.depthFirstSearch("A", "C"),
                "DFS must return an empty path when the target is unreachable");
    }

    public void testDfsSingleton() {
        Graph g = new Graph();
        g.addVertex("A");
        assertEquals(List.of("A"), g.depthFirstSearch("A", "A"),
                "start == target must return the inclusive singleton path");
    }

    public void testDfsTraceShowsRecursionStackAndBacktracking() {
        Graph.DfsTrace trace = labGraph().depthFirstSearchTrace("A", "F");
        assertEquals(6, trace.steps().size(), "one enter step per vertex on the DFS path");
        assertEquals(List.of("A", "B", "D"), trace.steps().get(2).path(),
                "when D is entered the recursion stack is A,B,D");
        assertEquals(List.of("A", "B", "D"), trace.steps().get(2).visited(),
                "visited at that moment is A,B,D");
        assertEquals(List.of("A", "B", "D", "C", "E", "F"),
                trace.steps().get(5).path(), "F is found with a 6-vertex recursion stack");
        assertEquals(List.of("A", "B", "D", "C", "E", "F"), trace.path(),
                "the returned path equals the stack at the moment the target is entered");
    }

    public void testDfsDoesNotMutateGraph() {
        Graph g = labGraph();
        String before = g.snapshot();
        g.depthFirstSearch("A", "F");
        assertEquals(before, g.snapshot(), "DFS must not change adjacency or edge metadata");
    }

    // ------------------------------------------------------------------
    // Cycle detection
    // ------------------------------------------------------------------

    /**
     * Student-authored test (written before the Build phase): an undirected tree
     * contains a reverse link to the parent at every non-root vertex. That reverse
     * link is the SAME physical edge and must not be counted as a cycle.
     */
    public void testStudentAuthoredUndirectedTreeParentEdgeIsNotACycle() {
        Graph tree = undirectedTree();
        assertFalse(tree.hasCycle(),
                "A-B, A-C, B-D is a tree: the A->B/A->C/B->D reverse links are parent edges");
    }

    public void testUndirectedSquareHasCycle() {
        assertTrue(undirectedCycle().hasCycle(),
                "A-B-C-D-A closes an undirected cycle");
    }

    public void testDirectedThreeCycleDetected() {
        assertTrue(directedThreeCycle().hasCycle(), "A->B->C->A is a directed back edge");
    }

    public void testDirectedAcyclicDiamondHasNoCycle() {
        assertFalse(directedDiamond().hasCycle(),
                "in a directed DAG an edge to a BLACK vertex is a cross edge, not a cycle");
    }

    public void testSelfLoopIsCycleDirectedAndUndirected() {
        Graph directed = new Graph();
        directed.addEdge("S", "S", false);
        assertTrue(directed.hasCycle(), "directed self-loop S->S is a cycle");

        Graph undirected = new Graph();
        undirected.addEdge("T", "T", true);
        assertTrue(undirected.hasCycle(), "undirected self-loop T-T is a cycle");
    }

    public void testCycleDetectionInspectsEveryComponent() {
        Graph allTrees = new Graph();
        allTrees.addEdge("A", "B", true);
        allTrees.addEdge("C", "D", true);
        allTrees.addVertex("E"); // isolated vertex
        assertFalse(allTrees.hasCycle(), "two separate trees plus an isolated vertex are acyclic");

        Graph firstTreeSecondCycle = new Graph();
        firstTreeSecondCycle.addEdge("A", "B", true);
        firstTreeSecondCycle.addEdge("C", "D", true);
        firstTreeSecondCycle.addEdge("D", "E", true);
        firstTreeSecondCycle.addEdge("E", "C", true);
        assertTrue(firstTreeSecondCycle.hasCycle(),
                "the cycle lives in the second component; detection must not stop after the first");
    }

    public void testCycleCheckDoesNotMutateGraph() {
        Graph g = undirectedCycle();
        String before = g.snapshot();
        g.hasCycle();
        assertEquals(before, g.snapshot(), "cycle detection must not change the graph");
    }

    /**
     * Falsifiability check: the rejected "any visited neighbour is a cycle" rule
     * really does fail on the student-authored tree. This proves the test above
     * discriminates between the correct and the naive rule.
     */
    public void testNaiveVisitedNeighbourRuleFailsOnTree() {
        assertTrue(NaiveCycleCheck.hasCycle(undirectedTree()),
                "naive rule must wrongly report the tree as cyclic");
        assertFalse(undirectedTree().hasCycle(),
                "the implemented rule must disagree with the naive rule here");
    }

    // ------------------------------------------------------------------
    // Audit: counts, complexity, snapshot
    // ------------------------------------------------------------------

    public void testLabGraphMatchesMutationLedger() {
        Graph g = labGraph();
        assertEquals(6, g.vertexCount(), "V must be 6");
        assertEquals(7, g.edgeCount(), "E must be 7");
        assertEquals(14, g.adjacencyEntryCount(), "7 undirected edges give 14 adjacency entries");

        assertEquals(List.of("B", "C"), g.neighbors("A"), "A");
        assertEquals(List.of("A", "D"), g.neighbors("B"), "B");
        assertEquals(List.of("A", "D", "E"), g.neighbors("C"), "C");
        assertEquals(List.of("B", "C", "F"), g.neighbors("D"), "D");
        assertEquals(List.of("C", "F"), g.neighbors("E"), "E");
        assertEquals(List.of("D", "E"), g.neighbors("F"), "F");

        assertEquals(List.of("{A,B}", "{A,C}", "{B,D}", "{C,D}", "{C,E}", "{D,F}", "{E,F}"),
                g.undirectedPairs(), "the seven physical edges must match the ledger");
        assertEquals(List.of(), g.directedArcs(), "the lab graph has no directed arcs");
    }

    public void testTraversalWorkIsProportionalToVPlusE() {
        int n = 1000;
        Graph g = chain(n);
        Graph.BfsTrace trace = g.breadthFirstSearchTrace("v0", "v" + (n - 1));

        assertEquals(n, trace.steps().size(), "every vertex is dequeued exactly once: O(V)");
        assertEquals(n, trace.path().size(), "the path visits all 1000 vertices");

        int scanned = 0;
        for (Graph.BfsStep step : trace.steps()) {
            scanned += g.neighbors(step.dequeued()).size();
        }
        assertEquals(2 * g.edgeCount(), scanned,
                "each adjacency entry is scanned once: total work is 2E, hence O(V + E)");
        assertEquals(1998, scanned, "2 * 999 edges must be scanned");
    }

    public void testLargeChainIsAcyclicAndSearchable() {
        Graph g = chain(500);
        assertFalse(g.hasCycle(), "a chain has no cycle");
        assertEquals(500, g.breadthFirstSearch("v0", "v499").size(),
                "BFS must reach the far end of the chain");
    }

    // ------------------------------------------------------------------
    // Rejected-rule reference implementation (test-only, never used by Graph)
    // ------------------------------------------------------------------

    /**
     * Deliberately wrong rule kept only to prove the tree test is falsifiable:
     * it treats every already-visited neighbour as a cycle and ignores whether the
     * link is the same physical undirected edge back to the parent.
     */
    private static final class NaiveCycleCheck {
        static boolean hasCycle(Graph graph) {
            Set<String> visited = new HashSet<>();
            for (String v : graph.vertices()) {
                if (!visited.contains(v) && visit(graph, v, visited)) {
                    return true;
                }
            }
            return false;
        }

        private static boolean visit(Graph graph, String current, Set<String> visited) {
            visited.add(current);
            for (String next : graph.neighbors(current)) {
                if (next.equals(current)) {
                    return true;
                }
                if (visited.contains(next)) {
                    return true; // BUG: no parent-edge / colour distinction
                }
                if (visit(graph, next, visited)) {
                    return true;
                }
            }
            return false;
        }
    }
}
