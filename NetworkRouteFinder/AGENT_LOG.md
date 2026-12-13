# AGENT_LOG.md - Lab 2 Network Route Finder

**Date:** 2026-12-13  
**Agent:** Big Pickle (OpenCode)  
**Student owner of invariants:** ____________________  
**Task:** complete `addVertex`/`addEdge`/BFS/DFS/`hasCycle` per the lab contract,
with Plan -> Test -> Build -> Audit evidence.

## Ground rules used for the whole session

1. The agent may review, question, or draft a narrow helper; it does not decide
   the state model.
2. No `src/` edit during Plan or Test.
3. Every accepted suggestion needs a trace or a failing-then-passing test.
4. Permanent state = `adjacency`, `edgeIndex` (the `undirectedEdges` metadata).
   Temporary state = `visited`, `parent`, `distance`, `queue`, `path`/stack,
   `color`/`inStack`. A traversal may only touch temporary state.
5. Rejected suggestions stay in this log with the counterexample that killed them.

---

## Phase 0 - Frame (before prompting)

State table written first:

| State | Lifetime | Changed by | Used by |
| --- | --- | --- | --- |
| `adjacency` | whole graph | `addVertex`, `addEdge` | every operation |
| `edgeIndex` (undirected/directed per pair) | whole graph | `addEdge` | conflict detection, parent-edge check |
| `visited` / `color` | one traversal | first discovery / finish | BFS, DFS, cycle check |
| `parent` | one traversal | first discovery | path rebuild, undirected parent skip |
| `distance` | one BFS | enqueue | trace and shortest-path argument |
| `queue` | one BFS | enqueue/dequeue | BFS frontier |
| `path` (recursion stack) | one DFS | enter/backtrack | DFS route and cycle state |
| `inStack` (GRAY) | one cycle check | enter/finish | directed back-edge test |

Invariant candidates the agent challenged:

- "Adjacency and metadata must agree at all times" -> enforced by inserting both
  in one method and checking conflicts first.
- "A pair has exactly one declared relation" -> this is what makes duplicate and
  conflict handling testable.
- "No traversal writes permanent state" -> proven by snapshot equality.

**Gate passed:** the permanent/temporary split above is answerable without the
agent.

---

## Phase 1 - Plan

### Prompt 1 (verbatim)

> Review my plan; do not write code. Name one missing edge case and one invariant
> I could violate. Plan: adjacency lists, BFS with parent links, DFS in neighbour
> order, colour DFS for cycles. Lab graph A-B, A-C, B-D, C-D, C-E, D-F, E-F.

**Agent findings**

1. Missing edge case: **two shortest A-to-F routes exist** (`A-B-D-F` and
   `A-C-D-F`, both 3 edges). A single "expected path" test would be
   under-specified; add an insertion-order tie-break test.
2. Invariant at risk: **metadata/adjacency agreement** if `addEdge` appends
   adjacency entries before checking a conflicting relation. Check first, mutate
   second.
3. Observation: under "conflicting direction for a pair is rejected", A->B plus
   B->A is not representable, so a directed cycle test needs a 3-cycle or a
   self-loop. (Student decision: accept; record as a scope note.)

**Decision:** accepted findings 1-3; the plan was extended before any `src/`
edit. Resulting plan evidence is `LAB_REPORT.md` sections A-C.

### Prompt 2 (verbatim)

> Quote the exact state that would change. Before suggesting code, restate:
> 1. which fields are permanent, 2. which fields are local to BFS, 3. the
> queue/visited/parent state after each dequeue.

**Agent restatement:** `adjacency`/`edgeIndex` never change during a search.
BFS locals: `queue`, `visited`, `parent`, `distance`. After dequeuing A:
`queue=[B,C]`, `visited={A,B,C}`, `parent={B:A,C:A}`. After B: `queue=[C,D]`,
`visited={A,B,C,D}`, `parent[D]=B`. This restatement matches the final trace in
`LAB_REPORT.md` and `testBfsTraceMatchesDocumentedLabTrace`.

---

## Phase 2 - Test (before Build)

Student-authored test (written before any Build edit):

```java
public void testStudentAuthoredUndirectedTreeParentEdgeIsNotACycle() {
    Graph tree = undirectedTree();          // A-B, A-C, B-D (all undirected)
    assertFalse(tree.hasCycle(),
            "A-B, A-C, B-D is a tree: the A->B/A->C/B->D reverse links are parent edges");
}
```

Falsifiability check: the same test was run against the pre-Build TODO rule
("any visited neighbour is a cycle") in a scratch copy of `Graph.java`; that copy
is not part of the submission. Recorded output `docs/pre-build-failure.txt`:

```text
FAIL  testStudentAuthoredUndirectedTreeParentEdgeIsNotACycle
      AssertionError: A-B, A-C, B-D is a tree: the A->B/A->C/B->D reverse links are parent edges
Result: 0 passed, 1 failed, 1 total
```

The failure is an assertion failure, not a compile error, and it is the intended
reason: B sees its parent A as "visited". Gate passed.

Additional boundary tests authored before Build: empty graph, singleton,
`start == target`, missing target, disconnected target, self-loop, directed
3-cycle, directed DAG cross edge, two components.

---

## Phase 3 - Build

### Suggestion log

| # | Suggestion | Decision | Evidence |
| --- | --- | --- | --- |
| 1 | "Two shortest A-F routes tie; use insertion order as the documented tie-break." | **Accepted** | `testBfsTieBreakingFollowsInsertionOrder` (C-first -> A-C-D, B-first -> A-B-D) |
| 2 | "A directed 2-cycle is rejected by the per-pair conflict rule; test cycles with A->B->C->A and self-loops." | **Accepted** | `testDirectedThreeCycleDetected`, `testSelfLoopIsCycleDirectedAndUndirected` |
| 3 | "Use `LinkedHashMap` + `ArrayList` so neighbour order is stable; don't iterate a `HashSet`." | **Accepted** | `testDfsFirstPathOnLabGraph` expects A,B,D,C,E,F; unstable order would break it |
| 4 | "Mark visited on enqueue, not dequeue; set parent only on first discovery." | **Accepted** | Diamond test: D discovered once, parent D=B, no duplicate in any queue snapshot |
| 5 | "Replace the colour/undirected-parent logic with `if (visited.contains(next)) return true;` - it is 30 lines shorter." | **Rejected** | `docs/pre-build-failure.txt`: the tree is reported cyclic. Counterexample: A-B, A-C, B-D |
| 6 | "Store neighbours in a `HashSet` for O(1) `contains`." | **Rejected** | `hasEdge` is not on the hot path; iteration order would become unspecified, so BFS tie-breaks and the first DFS path would differ run to run (`testBfsTieBreakingFollowsInsertionOrder`, `testDfsFirstPathOnLabGraph`) |
| 7 | "`hasCycle()` can stop after the first connected component; most graphs are connected." | **Rejected** | `testCycleDetectionInspectsEveryComponent`: first component is a tree, cycle lives in the second -> must return true |
| 8 | "Validate conflicts before appending to adjacency so a rejected edge cannot half-mutate the graph." | **Accepted** | `testOppositeDirectedEdgeIsRejected`, `testUndirectedThenDirectedIsRejected`, `testDirectedThenUndirectedIsRejected`: snapshot identical after the throw |
| 9 | "Return as soon as the target is discovered, not when it is dequeued; the path is already shortest." | **Rejected (for the trace)** | The path would be identical, but it omits the target's dequeue step and the steps still queued behind it. The lab table has 6 steps (E, then F dequeued), asserted by `testBfsTraceMatchesDocumentedLabTrace`. |

### Suggestion 5 in detail (the important rejection)

Proposed rule:

```java
if (visited.contains(next)) {
    return true;   // "any visited neighbour is a cycle"
}
```

Why it is wrong: in an undirected graph every tree edge is stored twice. When
DFS reaches B (child of A), B's neighbour list still contains A. A is visited but
is B's **parent**, and the pair is the same physical edge A-B. The rule reports a
cycle for a tree.

The implemented rule checks the metadata before treating a reverse entry as an
edge: if the pair is undirected and `next == parent`, it is skipped; if it is
directed and `next` is GRAY, it is a real back edge. The rejected rule is kept
only inside the test class as `NaiveCycleCheck`, so the red test can be
reproduced without changing production code.

### Build result

```text
Result: 38 passed, 0 failed, 38 total
All selected tests passed.        (docs/test-run.txt)
```

Demo proof that traversal did not mutate the graph (`docs/demo-output.txt`,
section 7): `snapshot before == snapshot after : true`.

---

## Phase 4 - Audit

### Prompt 3 (verbatim)

> Act as an adversarial reviewer. Find a graph where my hasCycle() returns the
> wrong answer. Explain the state transition. Do not patch it.

**Counterexample proposed:** mixed graph with an undirected edge C-D whose
endpoints finish in different DFS subtrees. `C` is BLACK when `D` scans it, so
the "undirected visited non-parent -> cycle" rule fires even though a directed
walk back to D may not exist.

**Audit conclusion:** this is a genuine limit of applying the lab's undirected
rule to mixed graphs, but it is the rule the lab specifies ("undirected visited
non-parent -> cycle") and is correct for the in-scope cases: for a purely
undirected graph, a non-tree undirected edge always reaches a GRAY ancestor, and
the only BLACK neighbour is the parent, which is skipped. Rather than special-case
mixed graphs, the contract is documented in `README.md` / `LAB_REPORT.md`, and
directed-cycle tests cover the directed rule (`testDirectedAcyclicDiamondHasNoCycle`,
`testDirectedThreeCycleDetected`). No production patch was made from this
suggestion.

### Audit checks

| Check | Method | Result |
| --- | --- | --- |
| Every component inspected | tree + cycle in second component | PASS (`testCycleDetectionInspectsEveryComponent`) |
| No mutation | before/after snapshot around BFS, DFS, cycle check | PASS (3 tests + demo section 7) |
| Work is O(V+E) | 1000-vertex chain: 1000 dequeues, 1998 scans = 2E | PASS (`testTraversalWorkIsProportionalToVPlusE`) |
| Auxiliary O(V) | visited/parent/distance/colour, queue/recursion stack | documented, no extra matrices |
| Honest output | recorded runner and demo files | `docs/test-run.txt`, `docs/demo-output.txt` |

Final gate: 38/38 tests pass, the lab trace matches the documented table, and the
snapshot proof is recorded.

---

## Prompts used (pattern reference)

- "Review my plan; do not write code. Name one missing edge case and one
  invariant I could violate."
- "Quote the exact state that would change. Restate which fields are permanent,
  which are local to BFS, and the queue/visited/parent state after each dequeue."
- "You are the reviewer: give me one graph where this cycle rule fails and
  explain the state transition. Do not patch it."
- "Before accepting this suggestion, name the test that would fail if it is
  wrong."

## Accepted vs rejected summary

- Accepted: 1, 2, 3, 4, 8.
- Rejected: 5 (naive cycle rule), 6 (unordered neighbour set), 7 (stop after one
  component), 9 (early return on discovery; breaks the documented trace).
- Deferred/documented: mixed-graph undirected-to-BLACK case (audit counterexample).
