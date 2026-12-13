import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Unweighted graph stored as adjacency lists, with explicit metadata for every
 * physical edge (undirected pair, or one directed arc).
 *
 * <p>Contract implemented (Lab 2 – Module 2):
 * <ul>
 *   <li>{@link #addVertex(String)} rejects null; a duplicate addition is harmless.</li>
 *   <li>{@link #addEdge(String, String, boolean)} rejects null endpoints, auto-adds
 *       endpoints, {@code true} adds an undirected link, {@code false} adds u -&gt; v.</li>
 *   <li>A pair {u,v} declares exactly one relation. Repeating the identical relation
 *       is idempotent; any different relation for that pair is rejected.</li>
 *   <li>{@link #breadthFirstSearch(String, String)} returns the inclusive fewest-edge
 *       path, or an empty list when absent/unreachable.</li>
 *   <li>{@link #depthFirstSearch(String, String)} returns the first DFS path in
 *       neighbor insertion order (valid, not promised shortest).</li>
 *   <li>{@link #hasCycle()} inspects every component and distinguishes an undirected
 *       parent edge from a directed back edge.</li>
 * </ul>
 *
 * <p>Permanent state (survives calls): {@code adjacency} and {@code edgeIndex}.
 * Temporary state (one traversal only): visited/color, parent, distance, queue,
 * recursion path. No traversal method writes to the permanent state.
 */
public final class Graph {

    /** DFS colour used by cycle detection. */
    private enum Color { WHITE, GRAY, BLACK }

    /**
     * Metadata for one unordered pair {u,v}.
     * <p>For an undirected pair both arcs exist in the adjacency lists.
     * For a directed pair only {@code from -> to} exists.
     */
    private static final class EdgeMeta {
        final boolean undirected;
        final String from;
        final String to;

        EdgeMeta(boolean undirected, String from, String to) {
            this.undirected = undirected;
            this.from = from;
            this.to = to;
        }

        String describe() {
            return undirected
                    ? "{" + from + ", " + to + "} (undirected)"
                    : from + " -> " + to + " (directed)";
        }
    }

    /** Permanent state #1: neighbour lists in insertion order. */
    private final Map<String, List<String>> adjacency = new LinkedHashMap<>();

    /** Permanent state #2: one metadata entry per unordered pair. */
    private final Map<String, EdgeMeta> edgeIndex = new LinkedHashMap<>();

    // ------------------------------------------------------------------
    // Representation
    // ------------------------------------------------------------------

    /**
     * Adds a vertex with an empty neighbour list.
     *
     * @return {@code true} if the vertex was new, {@code false} if it already existed
     * @throws NullPointerException if {@code v} is null
     */
    public boolean addVertex(String v) {
        Objects.requireNonNull(v, "vertex must not be null");
        if (adjacency.containsKey(v)) {
            return false;
        }
        adjacency.put(v, new ArrayList<>());
        return true;
    }

    /**
     * Adds one physical edge and auto-adds any endpoint that is missing.
     *
     * <p>Relation rules for a pair {u,v}:
     * <ul>
     *   <li>no entry yet: insert the requested relation;</li>
     *   <li>undirected + undirected: idempotent;</li>
     *   <li>directed u-&gt;v + directed u-&gt;v: idempotent;</li>
     *   <li>directed u-&gt;v + directed v-&gt;u: rejected (conflicting direction);</li>
     *   <li>undirected + directed (either direction): rejected (conflicting kind);</li>
     *   <li>directed + undirected: rejected (would add a reverse arc).</li>
     * </ul>
     * A self-loop (u == v) is the one exception: both flags describe the same
     * relation u -&gt; u, so repeating it is always idempotent.
     *
     * @throws NullPointerException     if {@code u} or {@code v} is null
     * @throws IllegalArgumentException if the request conflicts with the pair's
     *                                  existing relation; the graph is unchanged
     */
    public void addEdge(String u, String v, boolean bidirectional) {
        Objects.requireNonNull(u, "u must not be null");
        Objects.requireNonNull(v, "v must not be null");

        String key = pairKey(u, v);
        EdgeMeta existing = edgeIndex.get(key);

        if (u.equals(v)) {
            addVertex(u);
            if (existing == null) {
                adjacency.get(u).add(u);
                edgeIndex.put(key, new EdgeMeta(bidirectional, u, u));
            }
            // Both flags mean the same self-loop relation: idempotent.
            return;
        }

        if (existing == null) {
            addVertex(u);
            addVertex(v);
            adjacency.get(u).add(v);
            if (bidirectional) {
                adjacency.get(v).add(u);
            }
            edgeIndex.put(key, new EdgeMeta(bidirectional, u, v));
            return;
        }

        if (existing.undirected) {
            if (!bidirectional) {
                throw new IllegalArgumentException(
                        "conflicting kind for pair {" + u + ", " + v + "}: already "
                                + existing.describe());
            }
            return; // same undirected relation: idempotent, no mutation
        }

        if (bidirectional) {
            throw new IllegalArgumentException(
                    "conflicting kind for pair {" + u + ", " + v + "}: already "
                            + existing.describe());
        }
        if (!existing.from.equals(u)) {
            throw new IllegalArgumentException(
                    "conflicting direction for pair {" + u + ", " + v + "}: already "
                            + existing.describe());
        }
        // Same directed arc: idempotent, no mutation.
    }

    /** Ordered, unmodifiable view of the vertices (insertion order). */
    public Set<String> vertices() {
        return Collections.unmodifiableSet(adjacency.keySet());
    }

    /**
     * Ordered, unmodifiable copy of one vertex's neighbours.
     *
     * @throws IllegalArgumentException if the vertex is unknown
     */
    public List<String> neighbors(String v) {
        Objects.requireNonNull(v, "vertex must not be null");
        List<String> list = adjacency.get(v);
        if (list == null) {
            throw new IllegalArgumentException("unknown vertex: " + v);
        }
        return List.copyOf(list);
    }

    /** Number of vertices, V. */
    public int vertexCount() {
        return adjacency.size();
    }

    /** Number of physical edges, E (one per unordered pair). */
    public int edgeCount() {
        return edgeIndex.size();
    }

    /** Number of adjacency-list entries; a normal edge contributes 2, a directed one 1. */
    public int adjacencyEntryCount() {
        int total = 0;
        for (List<String> list : adjacency.values()) {
            total += list.size();
        }
        return total;
    }

    /** True when the pair {u,v} is stored as one undirected physical edge. */
    public boolean isUndirectedEdge(String u, String v) {
        Objects.requireNonNull(u, "u must not be null");
        Objects.requireNonNull(v, "v must not be null");
        EdgeMeta meta = edgeIndex.get(pairKey(u, v));
        return meta != null && meta.undirected;
    }

    /** True when the adjacency list of {@code u} contains {@code v}. */
    public boolean hasEdge(String u, String v) {
        Objects.requireNonNull(u, "u must not be null");
        Objects.requireNonNull(v, "v must not be null");
        List<String> list = adjacency.get(u);
        return list != null && list.contains(v);
    }

    /** Sorted display form of the undirected pairs, e.g. {@code [{A,B}, {C,D}]}. */
    public List<String> undirectedPairs() {
        List<String> pairs = new ArrayList<>();
        for (EdgeMeta meta : edgeIndex.values()) {
            if (meta.undirected) {
                pairs.add("{" + meta.from + "," + meta.to + "}");
            }
        }
        Collections.sort(pairs);
        return List.copyOf(pairs);
    }

    /** Sorted display form of the directed arcs, e.g. {@code [A->B, B->C]}. */
    public List<String> directedArcs() {
        List<String> arcs = new ArrayList<>();
        for (EdgeMeta meta : edgeIndex.values()) {
            if (!meta.undirected) {
                arcs.add(meta.from + "->" + meta.to);
            }
        }
        Collections.sort(arcs);
        return List.copyOf(arcs);
    }

    /**
     * Deterministic snapshot of all permanent state. Traversals must not change it;
     * comparing before/after snapshots is the proof that the graph is read-only.
     */
    public String snapshot() {
        StringBuilder out = new StringBuilder();
        out.append("V=").append(vertexCount())
                .append("  E=").append(edgeCount())
                .append("  adjacencyEntries=").append(adjacencyEntryCount())
                .append('\n');
        out.append("adjacency=").append(adjacency).append('\n');
        out.append("undirectedEdges=").append(undirectedPairs()).append('\n');
        out.append("directedEdges=").append(directedArcs());
        return out.toString();
    }

    // ------------------------------------------------------------------
    // Breadth-first search
    // ------------------------------------------------------------------

    /** Fewest-edge path from source to target, inclusive; empty if unreachable. */
    public List<String> breadthFirstSearch(String source, String target) {
        return breadthFirstSearchTrace(source, target).path();
    }

    /**
     * BFS with a full step trace (used by the demo and by the trace tests).
     * A vertex is marked visited when it is <em>enqueued</em>, and its parent is
     * assigned only on first discovery. The search stops when the target is
     * dequeued, which is still the shortest-path guarantee point.
     */
    public BfsTrace breadthFirstSearchTrace(String source, String target) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");

        List<BfsStep> steps = new ArrayList<>();
        if (!adjacency.containsKey(source) || !adjacency.containsKey(target)) {
            return new BfsTrace(List.of(), List.copyOf(steps));
        }
        if (source.equals(target)) {
            return new BfsTrace(List.of(source), List.copyOf(steps));
        }

        Map<String, String> parent = new LinkedHashMap<>();
        Map<String, Integer> distance = new LinkedHashMap<>();
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();

        visited.add(source);
        parent.put(source, null);
        distance.put(source, 0);
        queue.addLast(source);

        int step = 0;
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            List<String> discovered = new ArrayList<>();
            Map<String, String> parentUpdates = new LinkedHashMap<>();
            Map<String, Integer> distanceUpdates = new LinkedHashMap<>();

            for (String next : adjacency.get(current)) {
                if (visited.add(next)) { // mark on enqueue, not on dequeue
                    parent.put(next, current);
                    distance.put(next, distance.get(current) + 1);
                    discovered.add(next);
                    parentUpdates.put(next, current);
                    distanceUpdates.put(next, distance.get(next));
                    queue.addLast(next);
                }
            }

            boolean targetDequeued = current.equals(target);
            steps.add(new BfsStep(++step, current, List.copyOf(discovered),
                    List.copyOf(queue), immutableOrdered(parentUpdates),
                    immutableOrdered(distanceUpdates), targetDequeued));

            if (targetDequeued) {
                return new BfsTrace(reconstruct(parent, target), List.copyOf(steps));
            }
        }
        return new BfsTrace(List.of(), List.copyOf(steps));
    }

    // ------------------------------------------------------------------
    // Depth-first search
    // ------------------------------------------------------------------

    /** First DFS path in neighbour insertion order; valid but not promised shortest. */
    public List<String> depthFirstSearch(String source, String target) {
        return depthFirstSearchTrace(source, target).path();
    }

    /** DFS with a full enter/backtrack trace (path == current recursion stack). */
    public DfsTrace depthFirstSearchTrace(String source, String target) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");

        if (!adjacency.containsKey(source) || !adjacency.containsKey(target)) {
            return new DfsTrace(List.of(), List.of());
        }

        List<DfsStep> steps = new ArrayList<>();
        List<String> path = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        boolean found = dfs(source, target, visited, path, steps);
        return new DfsTrace(found ? List.copyOf(path) : List.of(), List.copyOf(steps));
    }

    private boolean dfs(String current, String target, Set<String> visited,
                        List<String> path, List<DfsStep> trace) {
        visited.add(current);
        path.add(current);
        trace.add(new DfsStep(current, List.copyOf(path), sorted(visited)));

        if (current.equals(target)) {
            return true;
        }
        for (String next : adjacency.get(current)) {
            if (!visited.contains(next) && dfs(next, target, visited, path, trace)) {
                return true;
            }
        }
        path.remove(path.size() - 1); // backtrack: visited stays permanent for this DFS
        return false;
    }

    // ------------------------------------------------------------------
    // Cycle detection
    // ------------------------------------------------------------------

    /**
     * True when any component contains a cycle.
     *
     * <p>State rules, applied to every component:
     * <ul>
     *   <li>self-loop: neighbour equals the current vertex -&gt; cycle;</li>
     *   <li>undirected edge back to the DFS parent -&gt; same physical edge, skip;</li>
     *   <li>undirected edge to any other visited vertex -&gt; cycle;</li>
     *   <li>directed edge to a GRAY (in-stack) vertex -&gt; back edge, cycle;</li>
     *   <li>directed edge to a BLACK (finished) vertex -&gt; cross/forward edge, not a cycle.</li>
     * </ul>
     */
    public boolean hasCycle() {
        Map<String, Color> color = new HashMap<>();
        for (String v : adjacency.keySet()) {
            color.put(v, Color.WHITE);
        }
        for (String v : adjacency.keySet()) {
            if (color.get(v) == Color.WHITE && hasCycleFrom(v, null, color)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCycleFrom(String current, String parent, Map<String, Color> color) {
        color.put(current, Color.GRAY);

        for (String next : adjacency.get(current)) {
            EdgeMeta meta = edgeIndex.get(pairKey(current, next));
            if (meta == null) {
                throw new IllegalStateException(
                        "invariant broken: no metadata for " + current + " - " + next);
            }

            if (current.equals(next)) {
                return true; // self-loop
            }

            if (meta.undirected) {
                if (next.equals(parent)) {
                    continue; // reverse of the tree edge we arrived on
                }
                if (color.get(next) != Color.WHITE) {
                    return true; // undirected edge to an already visited non-parent
                }
                if (hasCycleFrom(next, current, color)) {
                    return true;
                }
            } else {
                if (color.get(next) == Color.GRAY) {
                    return true; // directed back edge
                }
                if (color.get(next) == Color.WHITE && hasCycleFrom(next, current, color)) {
                    return true;
                }
                // BLACK: finished vertex, a cross/forward edge cannot close a cycle.
            }
        }

        color.put(current, Color.BLACK);
        return false;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static String pairKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + '\u0000' + b : b + '\u0000' + a;
    }

    private static List<String> reconstruct(Map<String, String> parent, String target) {
        List<String> path = new ArrayList<>();
        String current = target;
        while (current != null) {
            path.add(current);
            current = parent.get(current);
        }
        Collections.reverse(path);
        return List.copyOf(path);
    }

    private static List<String> sorted(Set<String> values) {
        List<String> copy = new ArrayList<>(new LinkedHashSet<>(values));
        Collections.sort(copy);
        return List.copyOf(copy);
    }

    private static <K, V> Map<K, V> immutableOrdered(Map<K, V> source) {
        return Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }

    // ------------------------------------------------------------------
    // Trace records
    // ------------------------------------------------------------------

    /** One dequeue step of a BFS trace. */
    public record BfsStep(
            int step,
            String dequeued,
            List<String> discovered,
            List<String> queueAfter,
            Map<String, String> parentUpdates,
            Map<String, Integer> distanceUpdates,
            boolean targetDequeued) {
    }

    /** BFS result: reconstructed path plus every dequeue step. */
    public record BfsTrace(List<String> path, List<BfsStep> steps) {
    }

    /** One DFS enter step; {@code path} is the current recursion stack. */
    public record DfsStep(String entered, List<String> path, List<String> visited) {
    }

    /** DFS result: path plus every recursion step. */
    public record DfsTrace(List<String> path, List<DfsStep> steps) {
    }
}
