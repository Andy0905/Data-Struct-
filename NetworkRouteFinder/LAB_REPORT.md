# LAB 2 · MODULE 2 - Network Route Finder

**Course:** CpE 211  
**Lecturer:** Engr. Jamie Eduardo Rosal, MSCpE  
**Workflow:** Plan -> Test -> Build -> Audit  
**Student:** ____________________  **Section:** ____________  **Date:** ____________

Scenario: the network is modelled as an unweighted graph. BFS returns a fewest-hop
route, DFS returns a valid route in neighbour order, and cycle detection inspects
every component while distinguishing an undirected parent edge from a directed
back edge. Code: `src/Graph.java`; evidence: `docs/test-run.txt`,
`docs/pre-build-failure.txt`, `docs/demo-output.txt`.

---

## A · Model the network

### 1. Adjacency list and edge types

Lab graph edges: A-B, A-C, B-D, C-D, C-E, D-F, E-F. **All seven are
bidirectional** (undirected). Each undirected pair is stored once in
`undirectedEdges` and twice in the adjacency lists.

Final snapshot after the seven `addEdge(..., true)` calls:

```text
V=6  E=7  adjacencyEntries=14
adjacency = { A=[B, C], B=[A, D], C=[A, D, E], D=[B, C, F], E=[C, F], F=[D, E] }
undirectedEdges = [{A,B}, {A,C}, {B,D}, {C,D}, {C,E}, {D,F}, {E,F}]
directedEdges   = []
```

### Mutation ledger (permanent state only)

| Call | adjacency delta | undirectedEdges delta | V | E |
| --- | --- | --- | --- | --- |
| `addEdge(A,B,true)` | A:[B], B:[A] | +{A,B} | 2 | 1 |
| `addEdge(A,C,true)` | A:[B,C], C:[A] | +{A,C} | 3 | 2 |
| `addEdge(B,D,true)` | B:[A,D], D:[B] | +{B,D} | 4 | 3 |
| `addEdge(C,D,true)` | C:[A,D], D:[B,C] | +{C,D} | 4 | 4 |
| `addEdge(C,E,true)` | C:[A,D,E], E:[C] | +{C,E} | 5 | 5 |
| `addEdge(D,F,true)` | D:[B,C,F], F:[D] | +{D,F} | 6 | 6 |
| `addEdge(E,F,true)` | E:[C,F], F:[D,E] | +{E,F} | 6 | 7 |

Duplicate and conflict behaviour (`edgeIndex` holds one relation per unordered
pair; a self-loop is the only exception because direction is meaningless):

| Case | Result |
| --- | --- |
| add the same undirected pair twice | no-op; snapshot unchanged; no duplicate adjacency entry |
| add the same directed arc u->v twice | no-op |
| directed A->B then directed B->A | `IllegalArgumentException` (conflicting direction), graph unchanged |
| undirected A-B then directed A->B | `IllegalArgumentException` (conflicting kind) |
| directed A->B then undirected A-B | `IllegalArgumentException` (would add the reverse arc) |
| self-loop A->A repeated with either flag | idempotent, one edge, still a cycle |

Because both directions of one pair cannot coexist, a directed edge is
auto-added without a reverse entry, and a directed 2-cycle is not representable.
Cycle tests therefore use a self-loop or a 3-cycle.

### 2. Predicted shortest A-to-F route

There are **two** 3-edge routes: `A-B-D-F` and `A-C-D-F`. BFS returns
`A -> B -> D -> F` because of insertion order:

- `A`'s neighbour list is `[B, C]`, so B is dequeued before C.
- B dequeues first and discovers D, fixing `parent[D] = B`.
- C then dequeues; D is already visited, so its parent is not overwritten.
- D discovers F, so `parent[F] = D` and the path is A-B-D-F.

If A's neighbour insertion order were `[C, B]`, the tie would resolve to
`A -> C -> D -> F`. `testBfsTieBreakingFollowsInsertionOrder` proves both
directions of this rule on a four-vertex diamond.

---

## B · BFS trace (the graph stays unchanged)

A vertex is marked visited **when enqueued**; parent and distance are assigned on
first discovery. The search stops when the target is dequeued.

| Step | Dequeue | Discover | Queue after | New parent / distance |
| --- | --- | --- | --- | --- |
| 1 | A | B, C | [B, C] | B<-A (1), C<-A (1) |
| 2 | B | D | [C, D] | D<-B (2) |
| 3 | C | E | [D, E] | E<-C (2) |
| 4 | D | F | [E, F] | F<-D (3) |
| 5 | E | - | [F] | F already discovered |
| 6 | F | - | [] | target reached |

Parent map: `{A:null, B:A, C:A, D:B, E:C, F:D}`

```text
F -> D -> B -> A        (follow parent links)
A -> B -> D -> F        (reverse)
3 edges - minimum for this unweighted graph
```

Before/after snapshot of the whole call is identical. Only the local queue,
visited set, parent map, and distance map change.

### B · Student-authored test (written before Build edits `src/`)

| Input / setup | Expected behaviour | Why this case |
| --- | --- | --- |
| `A-B, A-C, B-D` all undirected; call `hasCycle()` | `false` | A tree contains a reverse link to the parent at B and D. That reverse link is the **same physical edge**; a naive "any visited neighbour is a cycle" rule wrongly returns `true`. |
| Same tree run against the pre-Build TODO rule | `true` under the naive rule, so the test fails | Proves the test is falsifiable for the intended reason, not a compile error (`docs/pre-build-failure.txt`). |
| Path `A-B-D-F` vs `A-C-D-F` in a diamond | insertion order decides | Pins BFS tie-breaking, so a later switch to an unordered set is caught. |
| Directed diamond `A->B, A->C, B->D, C->D` | `false` | An edge to a BLACK/finished vertex is a cross edge, not a directed cycle. |

### BFS acceptance results

| Case | Check | Test | Result |
| --- | --- | --- | --- |
| Empty graph | `[]` | `testBfsEmptyGraph` | PASS |
| One vertex, start == target | `[s]` | `testBfsSingleton` | PASS |
| Missing target | `[]` | `testBfsSingleton` | PASS |
| Disconnected target | `[]` | `testBfsDisconnectedTargetReturnsEmpty` | PASS |
| Shortest path | `[A,B,D,F]` (3 edges) | `testBfsShortestPathOnLabGraph` | PASS |
| Tie-breaking | insertion order wins | `testBfsTieBreakingFollowsInsertionOrder` | PASS |
| Mark on enqueue | D discovered once, parent B | `testBfsMarksVisitedOnEnqueue` | PASS |
| Documented trace | 6 steps match exactly | `testBfsTraceMatchesDocumentedLabTrace` | PASS |
| No mutation | snapshot unchanged | `testBfsDoesNotMutateGraph` | PASS |

---

## C · DFS trace: valid, not shortest

| Step | Enter | Path / recursion stack | Visited | Next decision |
| --- | --- | --- | --- | --- |
| 1 | A | [A] | {A} | B is first unvisited neighbour |
| 2 | B | [A,B] | {A,B} | A visited; go to D |
| 3 | D | [A,B,D] | {A,B,D} | B visited; go to C |
| 4 | C | [A,B,D,C] | {A,B,C,D} | A, D visited; go to E |
| 5 | E | [A,B,D,C,E] | {A,B,C,D,E} | C visited; go to F |
| 6 | F | [A,B,D,C,E,F] | all | target found; 5 edges |

| Traversal | Route from A to F | Edges | Guarantee |
| --- | --- | --- | --- |
| BFS | A, B, D, F | 3 | fewest edges on an unweighted graph |
| DFS | A, B, D, C, E, F | 5 | a valid path; **not** promised shortest |

Backtracking evidence (dead-end branch X, demo section 4):

```text
enter A  path [A]          visited [A]
enter B  path [A, B]       visited [A, B]
enter X  path [A, B, X]    visited [A, B, X]     dead end
enter C  path [A, C]       visited [A, B, C, X]  X and B popped, still visited
enter F  path [A, C, F]    visited [A, B, C, F, X]
```

The current path is not the visited set: a vertex stays visited after it is
popped from the recursion stack.

### Cycle detection case table

| Case | State observation | Decision |
| --- | --- | --- |
| Self-loop u -> u | neighbour equals current vertex | cycle |
| Undirected reverse to parent | `neighbour == parent[current]` and the pair is in `undirectedEdges` | skip; same physical edge |
| Undirected visited non-parent | visited neighbour is not the parent | cycle |
| Directed edge to GRAY | neighbour is in the in-progress set | cycle (back edge) |
| Directed edge to BLACK | neighbour is finished | not a cycle |
| Disconnected component | outer loop over every WHITE vertex | all components inspected |

Verified cases: undirected tree -> false; undirected square -> true; directed and
undirected self-loop -> true; directed 3-cycle -> true; directed DAG diamond ->
false; cycle only in the second component -> true. Test names:
`testStudentAuthoredUndirectedTreeParentEdgeIsNotACycle`,
`testUndirectedSquareHasCycle`, `testSelfLoopIsCycleDirectedAndUndirected`,
`testDirectedThreeCycleDetected`, `testDirectedAcyclicDiamondHasNoCycle`,
`testCycleDetectionInspectsEveryComponent`.

**Why store `undirectedEdges`?** A reverse adjacency entry can be the second half
of one undirected physical edge or a real directed arc. The metadata lets
`hasCycle()` skip the former without hiding the latter.

**Why a visited neighbour is not always a directed cycle:** in an undirected
graph every tree edge is stored in both directions, so a child always sees its
parent as "visited". Only the direction of a **directed** arc plus GRAY colour
proves a back edge; for undirected arcs the test is "visited and not my parent".
A directed edge to a BLACK vertex is a cross/forward edge in a DAG and closes no
cycle.

**Scope note:** the pair rule forbids A->B together with B->A, so a directed
2-cycle cannot be built. That is consistent with the lab's "conflicting direction
for a pair is rejected" rule; 3-cycles and self-loops cover directed cycles.

---

## Audit

### Acceptance matrix

| Case | Evidence to verify | Test(s) | Result |
| --- | --- | --- | --- |
| Empty / single | empty graph; one vertex; start == target | `testBfsEmptyGraph`, `testBfsSingleton`, `testDfsSingleton` | PASS |
| Path | BFS 3 edges; DFS valid but 5 edges | `testBfsShortestPathOnLabGraph`, `testDfsPathIsValidButNotShortest` | PASS |
| Disconnected | unreachable target returns `[]` | `testBfsDisconnectedTargetReturnsEmpty`, `testDfsUnreachableTargetReturnsEmpty` | PASS |
| Cycle | self-loop, undirected cycle, directed cycle, acyclic | cycle test group (8 tests) | PASS |
| Direction | directed edge creates no reverse route | `testDirectedAcyclicDiamondHasNoCycle`, `testAddEdgeAutoAddsEndpoints`, demo section 8 | PASS |

### Complexity audit

| Operation | Typical / expected | Worst case | Evidence collected |
| --- | --- | --- | --- |
| Adjacency storage | O(V + E) | - | undirected links stored at both endpoints; lab graph: 14 entries = 2 x 7 |
| BFS / DFS | O(V + E) | O(V) auxiliary | 1000-vertex chain: 1000 dequeues + 1998 scans = 2E, V+E = 1999 |
| Cycle detection | O(V + E) | O(V) colours | each vertex enters/leaves once; each adjacency entry scanned once |
| Vertex map lookup | O(1) average | O(1) | `LinkedHashMap` / `HashMap` |

Snapshot proof: `docs/demo-output.txt`, section 7 prints
`snapshot before == snapshot after : true` after BFS, DFS, and `hasCycle()`.

### Plan -> Test -> Build -> Audit

| Phase | What was done | Evidence |
| --- | --- | --- |
| Plan | adjacency snapshot, BFS queue/parent trace, DFS stack, cycle cases written before coding | this report, sections A-C |
| Test | tree parent-edge test authored before Build; naive rule fails it | `docs/pre-build-failure.txt` |
| Build | permanent vs temporary state; visited on enqueue; colours + undirected metadata | `src/Graph.java`, 38/38 tests |
| Audit | all components, no-mutation snapshots, measured O(V+E) work | `docs/test-run.txt`, `testTraversalWorkIsProportionalToVPlusE` |

Full prompts and accepted/rejected suggestions: `AGENT_LOG.md`.

---

## Reflection

**Why does BFS return a shortest path here, and what changes with weights?**
Every edge costs one hop, so BFS finishes all distance-1 vertices before any
distance-2 vertex, all distance-2 before distance-3, and so on. The first time a
vertex is enqueued is therefore at its minimum hop count, and parent links form a
shortest-path tree; stopping when the target is dequeued is still optimal.
With weights, queue order is no longer cost order: a 2-hop route can be cheaper
than a 1-hop route, so BFS can return a path that is not minimum-cost. Dijkstra's
algorithm (non-negative weights) or Bellman-Ford (negative weights) is needed,
and the state becomes a priority queue of tentative costs.

**How did the cycle logic distinguish an undirected parent edge from a directed
back-edge?**
Each unordered pair carries metadata (`undirected` vs `directed u->v`). While
scanning `u`'s neighbours:

- if the pair is undirected and `v` is `parent[u]`, the entry is the second half
  of the tree edge we arrived on -> skip;
- if the pair is undirected and `v` is any other visited vertex -> cycle;
- if the pair is directed and `v` is GRAY (on the recursion stack) -> back edge,
  cycle;
- if the pair is directed and `v` is BLACK (finished) -> cross/forward edge, not
  a cycle.

GRAY vs BLACK is the in-progress vs finished distinction; the metadata is what
prevents a plain reverse arc from being misread as a cycle.

---

## Submission checklist

- [x] `src/` contains the completed implementation; no TODO behaviour remains.
- [x] `test/` contains a student-authored test plus acceptance cases; no test weakened or removed.
- [x] `AGENT_LOG.md` records Plan before Build, prompts, accepted and rejected suggestions.
- [x] Compilation and runner output recorded honestly (`docs/test-run.txt`): 38 passed, 0 failed.
- [x] Complexity claims tied to graph visits and adjacency-entry counts (1000-vertex chain evidence).
- [x] Implementation can be explained and modified from the trace tables and comments.
