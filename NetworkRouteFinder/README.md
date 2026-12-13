# Lab 2 - Network Route Finder (CpE 211, Module 2)

Unweighted graph lab: adjacency lists, BFS fewest-hop path, DFS path, and cycle
detection for directed and undirected graphs. No external dependencies - plain
Java 21 plus a reflection-based test runner.

The attached `.docx` describes starter `src/` files containing TODOs, but no
starter archive was supplied. This project therefore provides the complete
implementation of the same contract from scratch; there are no TODO stubs left.

## Run

```bat
run-tests.bat          :: compiles src/ + test/ and runs all 38 tests
run-demo.bat           :: compiles and prints the full worked trace
```

Manual equivalent:

```bat
javac -d out src\*.java test\*.java
java -cp out LabTestRunner
java -cp out LabTestRunner Cycle     :: optional name filter
java -cp out NetworkRouteFinder
```

`run-tests.bat` exits with code 0 only when every test passes.

## Files

| Path | Purpose |
| --- | --- |
| `src/Graph.java` | Complete implementation: representation, BFS, DFS, cycle detection, snapshots, trace records |
| `src/LabTestRunner.java` | Dependency-free runner (reflection over `test*` methods) |
| `src/NetworkRouteFinder.java` | Console demo: mutation ledger, BFS/DFS traces, cycle cases, audit |
| `test/GraphTests.java` | 38 tests (representation, BFS, DFS, cycles, audit) |
| `test/Assert.java` | Tiny assertion helpers (no JUnit) |
| `AGENT_LOG.md` | Plan -> Test -> Build -> Audit log with accepted/rejected suggestions |
| `LAB_REPORT.md` | Filled lab worksheet: traces, tables, complexity, reflection |
| `docs/test-run.txt` | Recorded passing run (38/38) |
| `docs/demo-output.txt` | Recorded demo output |
| `docs/pre-build-failure.txt` | Recorded red test before the Build phase (naive cycle rule) |

## Contract and design decisions

### Representation

- `adjacency`: `LinkedHashMap<String, List<String>>`, neighbors in insertion order.
  Insertion order is part of the contract because it determines BFS tie-breaking
  and the first DFS path.
- `edgeIndex`: one metadata entry per **unordered pair** {u,v}, recording whether
  that pair is undirected or directed u->v. This is the `undirectedEdges` state
  from the lab, with the direction attached.

Both fields are permanent state. BFS/DFS/`hasCycle()` only build local state
(`visited`, `parent`, `distance`, queue, recursion path, colours), so they never
mutate the graph. `Graph.snapshot()` exposes all permanent state as a string and
is used by tests and the demo to prove that.

### Edge rules

`addVertex(v)` rejects `null` and returns `false` for a duplicate.

`addEdge(u, v, bidirectional)` rejects `null`, auto-adds missing endpoints, and
enforces **one declared relation per unordered pair**:

| Existing pair | Request | Result |
| --- | --- | --- |
| none | either | insert (undirected stores both arcs, directed stores u->v only) |
| undirected | undirected | no-op (idempotent) |
| undirected | directed, either way | `IllegalArgumentException` (kind conflict) |
| directed u->v | directed u->v | no-op (idempotent) |
| directed u->v | directed v->u | `IllegalArgumentException` (direction conflict) |
| directed u->v | undirected | `IllegalArgumentException` (would add the reverse arc) |

Self-loop exception: for `u == v` both flags describe the same relation u->u, so
re-adding is always idempotent and the first declaration keeps its kind.

Consequence: an edge pair cannot hold both u->v and v->u. A directed 2-cycle is
therefore not expressible; directed cycle tests use a 3-cycle (A->B->C->A) or a
self-loop. This matches the lab's rule that a conflicting direction for a pair is
rejected.

All conflict checks happen before any mutation, so a rejected call leaves the
snapshot identical. That is asserted by three tests.

### BFS

- Source/target must exist; otherwise the result is `[]` (`[s]` when `s == t`).
- `visited.add(next)` happens when a neighbor is **enqueued**, never on dequeue.
- `parent`/`distance` are assigned only on first discovery.
- The search stops when the target is **dequeued**; the trace therefore matches
  the lab table, which shows the target's dequeue step.
- Path reconstruction walks parent links backwards and reverses them.
- On an unweighted graph, the first discovery of a vertex is always at minimum
  edge distance, which is why the reconstructed path is a fewest-edge path.

### DFS

- Recursive, neighbors scanned in insertion order, returns the first path found.
- The current `path` is the recursion stack; `visited` is permanent for the whole
  DFS. Backtracking pops from `path` but never from `visited`.
- DFS is explicitly **not** a shortest-path algorithm (the demo shows 5 edges vs
  BFS's 3 on the same graph).

### Cycle detection

Colour DFS (WHITE/GRAY/BLACK) over **every** component:

| Observation | Decision |
| --- | --- |
| self-loop `u -> u` | cycle |
| undirected neighbor == DFS parent | skip (same physical edge) |
| undirected neighbor already visited, not parent | cycle |
| directed neighbor is GRAY (in stack) | cycle (back edge) |
| directed neighbor is BLACK (finished) | not a cycle (cross/forward edge) |

`edgeIndex` is what makes the parent rule safe: a reverse adjacency entry can be
the second half of an undirected edge or a real directed arc, and only the
metadata distinguishes them.

### Complexity

- Storage: V vertices, E physical edges, 2E adjacency entries for an undirected
  graph -> O(V + E).
- BFS/DFS: every vertex is visited once and every adjacency entry scanned once ->
  O(V + E) time, O(V) auxiliary state (queue or recursion depth, visited, parent,
  distance/colour).
- Cycle detection: same bound; colours are O(V).
- `Graph.neighbors`/`vertices` are O(1) views/copies of stored lists; lookups rely
  on `HashMap`/`LinkedHashMap` O(1) average.

Measured evidence: on a 1000-vertex chain, BFS performs 1000 dequeues and 1998
adjacency scans (= 2 * 999 edges), asserted by
`testTraversalWorkIsProportionalToVPlusE`.

## Test coverage (38 tests)

- Representation: null rejection, duplicate vertices, auto-added endpoints,
  insertion order, undirected vs directed storage, idempotency, all conflict
  directions, rejected calls leaving state unchanged, self-loops, unknown vertex.
- BFS: empty, singleton, `s == t`, missing target, disconnected, shortest path on
  the lab graph, insertion-order tie-breaking, mark-on-enqueue (diamond), exact
  documented trace, no mutation.
- DFS: first path by neighbor order, valid path, longer than BFS, unreachable,
  singleton, stack/visited trace, no mutation.
- Cycles: undirected tree (parent edge), undirected square, directed 3-cycle,
  directed DAG cross edge, directed and undirected self-loops, every component,
  no mutation, falsifiability of the rejected naive rule.
- Audit: mutation-ledger counts (V=6, E=7, 14 entries), 1000-vertex O(V+E) work,
  large acyclic chain.

## Evidence

- `docs/test-run.txt` - 38 passed, 0 failed.
- `docs/pre-build-failure.txt` - the student-authored tree test fails against the
  naive "any visited neighbor is a cycle" rule, proving the test is falsifiable.
- `docs/demo-output.txt` - full BFS/DFS/cycle walkthrough.
- `LAB_REPORT.md` - the worked worksheet.
- `AGENT_LOG.md` - prompts, accepted/rejected suggestions, evidence.
