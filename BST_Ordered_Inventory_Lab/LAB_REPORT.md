# Lab 1 — Module 1: Ordered Inventory Index

**Course:** CpE 211  
**Lecturer:** Engr. Jamie Eduardo Rosal, MSCpE  
**Workflow:** Plan → Test → Build → Audit

**Student:** ________________________________  
**Section:** ____________  
**Date:** ____________

---

## A — Draw and validate

### A.1 Insert 40, 20, 70, 10, 30, 55, 85, 60

Height convention used here: **empty tree = −1, leaf = 0**, and each parent is one
more than its taller child.

| Step | Inserted key | Comparison path / link | Tree after step (`key(left,right)`) |
|---:|---:|---|---|
| 1 | 40 | empty tree → new root | `40` |
| 2 | 20 | 20 < 40 → left of 40 | `40(20,-)` |
| 3 | 70 | 70 > 40 → right of 40 | `40(20,70)` |
| 4 | 10 | 10 < 40, 10 < 20 → left of 20 | `40(20(10,-),70)` |
| 5 | 30 | 30 < 40, 30 > 20 → right of 20 | `40(20(10,30),70)` |
| 6 | 55 | 55 > 40, 55 < 70 → left of 70 | `40(20(10,30),70(55,-))` |
| 7 | 85 | 85 > 40, 85 > 70 → right of 70 | `40(20(10,30),70(55,85))` |
| 8 | 60 | 60 > 40, 60 < 70, 60 > 55 → right of 55 | `40(20(10,30),70(55(-,60),85))` |

Final tree:

```
            40
          /    \
        20      70
       /  \    /  \
     10   30  55   85
                \
                 60
```

- **Root:** 40
- **Leaves:** 10, 30, 60, 85
- **Height:** 3 (longest path 40 → 70 → 55 → 60 has 3 edges)
- **Size:** 8

**Invariants to preserve**

1. Every key in a node's left subtree is strictly less than that node's key.
2. Every key in a node's right subtree is strictly greater than that node's key.
3. The same rule holds for every subtree, not just the root.
4. Equal keys replace the value; they do not create a second node.
5. `size` counts nodes, not insert calls.

### A.2 Delete 40 by hand

**Find the successor.** The in-order successor is the minimum key in the right
subtree of 40. Start at 70, move left to 55, and 55 has no left child. Therefore
the successor is **55**.

**Successor's right child.** 55 has right child **60**.

**Pointer repair.**

1. Copy 55's key/value into the root node (the node that currently holds 40).
2. Remove the old 55 node from the right subtree.
3. Since the old 55 node has no left child, its right child 60 takes its place:
   set `70.left = 60`.
4. Discard the old root's key 40. The node count drops from 8 to 7.

Before deletion:

```
            40
          /    \
        20      70
       /  \    /  \
     10   30  55   85
                \
                 60
```

After deletion:

```
            55
          /    \
        20      70
       /  \    /  \
     10   30  60   85
```

- **In-order after deletion:** 10, 20, 30, 55, 60, 70, 85
- **Size:** 7
- **Height:** 2 (60 moved up one level when 55 was promoted)
- **Invariant check:** valid; every subtree is ordered correctly.

The careful part is step 3. If 60 is not reattached, the right child is lost. If
the old 55 node is not unlinked, the tree contains 55 twice.

---

## B — Implement and test

### B.1 Student-authored test (written before Build edits to `src/`)

| Input / setup | Expected behavior | Why this case |
|---|---|---|
| Keys 10,20,30,40,50; `rangeSearch(20,40)` | `[20,30,40]` | Proves both endpoints are inclusive; an exclusive or off-by-one bound will fail. |
| Empty tree; `rangeSearch(25,60)` | `[]` | Proves range search handles the empty-tree base case without throwing. |
| Keys 40,60,50,55; `delete(40)` | In-order `[50,55,60]`, size 3, valid BST | Root deletion promotes successor 50, whose right child 55 must be reattached; tests the pointer repair directly. |

The authored test file is `test/StudentAuthoredTest.java`.

### B.2 Completed implementation

| File | Responsibility |
|---|---|
| `src/inventory/BSTNode.java` | Key, value, left/right child references; null-key guard. |
| `src/inventory/BinarySearchTree.java` | `put`, `get`, `rangeSearch`, `delete`, traversals, `height`, min/max, invariant checker. |
| `src/inventory/Product.java` | Product record with SKU, name, and integer-cent price. |
| `src/inventory/InventoryIndex.java` | Inventory wrapper keyed by price. |
| `src/inventory/InventoryLabMain.java` | Demo of ordered listing, range query, and deletion. |

### B.3 Test evidence

`evidence/01_test_before_build.txt` — before implementation:

- Student-authored tests: **0 passed, 3 failed**
- Acceptance tests: **0 passed, 14 failed**

`evidence/02_test_after_build.txt` — after implementation:

- Student-authored tests: **3 passed, 0 failed**
- Acceptance tests: **14 passed, 0 failed**

`evidence/03_demo_output.txt` — demo output confirms ascending order, inclusive
range results, and successful root deletion.

`evidence/04_randomized_property_test.txt` — an additional 20,000-operation
randomized check compared `put`, `get`, `delete`, and `rangeSearch` against
`java.util.TreeMap`; size, in-order contents, range results, and the BST
invariant all matched.

`evidence/05_full_suite_output.txt` — one clean end-to-end run of compilation,
the 3 student-authored tests, the 14 acceptance tests, the randomized check, and
the inventory demo.

Run command:

```powershell
.\run_tests.ps1
```

---

## C — Query and audit

### C.1 Trace `rangeSearch(25, 60)`

The tree is the 8-key sample from Part A.

```
                      40
                    /    \
                  20      70
                 /  \    /  \
               10   30  55   85
                          \
                           60
```

Pruned subtrees are marked `[PRUNE]`. A subtree is pruned only when every key in
it is guaranteed to be outside `[25,60]`.

| Visit | Key | Reason / action | In-order contribution |
|---:|---:|---|---|
| 1 | 40 | 25 ≤ 40 ≤ 60 → include; recurse left first, then output 40, then recurse right | 40 |
| 2 | 20 | 20 < 25 → exclude; its left subtree (10) is `[PRUNE]`; go right | — |
| 3 | 30 | 25 ≤ 30 ≤ 60 → include; no children to visit | 30 |
| 4 | 70 | 70 > 60 → exclude; its right subtree (85) is `[PRUNE]`; go left | — |
| 5 | 55 | 25 ≤ 55 ≤ 60 → include; go right | 55 |
| 6 | 60 | 25 ≤ 60 ≤ 60 → include; right side cannot contain ≤60 | 60 |

**Pruned branches:** the subtree rooted at **10** and the subtree rooted at **85**.
The node **20** is visited but not included; the node **70** is visited but not
included because it is above the upper bound.

**Expected values in ascending order:** **30, 40, 55, 60**

**Work count:** 6 nodes visited, 4 results. The two pruned subtrees are never
entered.

### C.2 Height after balanced vs sorted insertion

| Insertion order | Keys | Height | Longest lookup path (nodes) |
|---|---:|---:|---:|
| Balanced sample | 40,20,70,10,30,55,85,60 | 3 | 4 (40 → 70 → 55 → 60) |
| Ascending | 1,2,3,4,5,6,7,8,9,10 | 9 | 10 (1 → 2 → … → 10) |
| Descending | 10,9,8,7,6,5,4,3,2,1 | 9 | 10 (10 → 9 → … → 1) |
| After deleting root 40 from sample | 7 remaining keys | 2 | 3 (55 → 70 → 60) |

**Interpretation.** The BST operations cost `O(h)`, where `h` is the height.
For a balanced shape, `h ≈ log₂ n`, so the typical cost is `O(log n)`. Sorted
insertion produces a chain with `h = n − 1`, so the worst case is `O(n)`.

**Balancing as a limitation, not a hidden requirement.** The lab contract only
requires a correct BST. An AVL or red-black tree would add rotations to keep the
height logarithmic, but that is an extension. The implementation deliberately does
not hide a balancing step: the degenerate test exposes the chain height.

---

## Acceptance-test matrix

| Case | Evidence to verify | Result |
|---|---|---|
| Empty/missing | Empty size 0, height −1, missing `get` returns null, delete missing returns false, empty traversals/ranges | PASS |
| Ordering | Pre-order, in-order, post-order, level-order on the 8-key sample; duplicate replacement keeps size 2 | PASS |
| Range | Inclusive `20..40` and `40..40`; inverted `60..25` empty; gap `56..59` empty; full range equals in-order | PASS |
| Deletion | Leaf 10; one-child 30; two-child root 40; root with one child; only node; successor 55 with right child 60; missing key | PASS |
| Degenerate | Ascending and descending 10-key insertions both have height 9 | PASS |
| Generic type | String keys `apple`, `banana`, `cherry` order correctly | PASS |
| Cleanup | `clear()` leaves size 0 and height −1; `minKey`/`maxKey` throw on empty | PASS |

**Acceptance totals:** 14/14 acceptance tests and 3/3 student-authored tests pass.

---

## Complexity audit

| Operation | Typical / expected | Worst case | Evidence collected |
|---|---|---|---|
| `put` / `get` / `delete` | `O(h)`; balanced typical `O(log n)` | `O(n)` | Sample height 3 vs sorted height 9; one comparison per level. |
| Traversal | `O(n)` | `O(n)` | Each node is visited exactly once by pre/in/post/level order. |
| Range search | `O(h + k)` with pruning, `k` results | `O(n)` | `rangeSearch(25,60)` visited 6 nodes for 4 results; pruned subtrees at 10 and 85. |
| Recursive stack | `O(h)` | `O(n)` | A 10-key sorted tree recurses 10 levels deep. |

### Why these bounds are honest

- A lookup does one key comparison per level; the number of levels is `height + 1`.
- The balanced sample has 8 keys and height 3, close to `log₂ 8 = 3`.
- The sorted sample has 10 keys and height 9, exactly `n − 1`.
- Range search does **not** scan the whole tree when a subtree is outside the
  bounds. The trace shows two entire subtrees skipped.
- The recursion depth is bounded by the height, not by the number of keys, for a
  balanced tree.

---

## Reflection

**Which deletion case required the most careful pointer repair?**  
The two-child delete where the in-order successor has its own right child. In the
sample, deleting 40 promotes 55, but 55 has right child 60. The safe sequence is
to copy 55 into the root, then delete the old 55 from 70's left subtree and return
55's right child (60) so it becomes 70's new left child. Forgetting that return
drops 60; forgetting to unlink the old 55 leaves a duplicate key.

**What evidence showed the sorted-input tree was linear-height?**  
Inserting 1 through 10 in ascending order produced height `9 = n − 1`; the deepest
lookup `get(10)` follows all 10 nodes. Descending insertion produced the same
height. This is the observable signature of a chain, so the worst-case bound is
`O(n)`, not `O(log n)`.

---

## Submission checklist

- [x] `src/` contains the completed implementation; no TODO stub behavior remains.
- [x] `test/` contains a student-authored test plus 14 acceptance cases; no test was weakened or removed.
- [x] `AGENT_LOG.md` records Plan before Build and the meaningful prompt decisions.
- [x] Compilation and runner output are in `evidence/` and reported honestly.
- [x] Complexity claims are tied to height, visited nodes, and comparison counts.
- [x] The implementation can be explained and modified without relying on the agent.

**Unresolved issue / disclosure:** the starter-kit Java files were not present in
the provided materials, so this implementation was written from the technical
contract. No balancing is included; sorted input is intentionally allowed to
degrade to a chain and is reported as `O(n)` worst case.
