# AGENT_LOG — Ordered Inventory Index (BST)

**Course:** CpE 211  
**Lab:** Module 1 — Ordered Inventory Index  
**Workflow:** Plan → Test → Build → Audit

## Scope and honesty note

The attached `01_BST_Ordered_Inventory_Lab.docx` describes starter Java files with
`TODO`s, but no starter zip or Java files were present in the Downloads folder.
The project below was therefore built directly from the technical contract in the
lab sheet. The required public names and behavior are preserved. The test-first
evidence uses contract-faithful `TODO` stubs created for this project: the tests
were run and recorded as failing before the implementation was written.

## Phase 0 — PLAN (before Build)

### Contract extracted from the lab sheet

- `BSTNode<K,V>`: comparable key, value, left/right references.
- `put`: reject nulls; equal key replaces value; size unchanged on replacement.
- `get`: reject null key; return `null` when absent.
- `rangeSearch(min,max)`: inclusive, ascending, inverted range returns empty.
- `delete`: return found/not-found; leaf, one-child, two-child successor cases.
- Traversals: values in named order.
- `height`: empty `-1`, leaf `0`.

### Planned tree for 40, 20, 70, 10, 30, 55, 85, 60

```
            40
          /    \
        20      70
       /  \    /  \
     10   30  55   85
                \
                 60
```

Height is `3`; leaves are `10, 30, 60, 85`.

### Planned delete of root 40

Successor is the minimum of the right subtree: `70 → 55`, so **55**. That
successor has right child **60**. Copy `55` into the root, remove the old `55`
node, and reattach `60` as the left child of `70`. Final in-order:
`10, 20, 30, 55, 60, 70, 85`.

### Planned tests

1. Student-authored tests written before `src/` implementation:
   - inclusive range endpoints `20..40`;
   - range on an empty tree;
   - root deletion where the successor has a right child.
2. Acceptance suite: empty/missing, nulls, four traversals, duplicate replacement,
   inclusive/inverted ranges, all deletion cases, missing delete, degenerate sorted
   insertion, generic string keys, and `clear()`.

## Phase 1 — TEST (before Build edits)

Created contract-faithful stubs that throw
`UnsupportedOperationException("TODO: ...")`, then compiled and ran the tests.

Command summary:

```powershell
javac -d out (Get-ChildItem src,test -Recurse -Filter *.java).FullName
java -cp out test.StudentAuthoredTest
java -cp out test.LabTestRunner
```

Recorded result: `evidence/01_test_before_build.txt`

- Student-authored tests: **0 passed, 3 failed**
- Acceptance tests: **0 passed, 14 failed**

This is the intentionally failing baseline. No assertion was weakened afterward.

## Phase 2 — BUILD

### Agent use (narrow prompts and review decisions)

| Request to agent | Decision after review |
|---|---|
| Suggest a `minNode` helper for the right subtree and explain the two-child delete pointer repair. | Accepted the helper idea. Added `deleteMin` as a separate helper so the successor's right child is returned and the size counter is decremented exactly once. |
| Suggest pruning conditions for an inclusive range search. | Accepted the two pruning conditions (`min < key` for the left subtree, `key < max` for the right). Added an early inverted-range check so `min > max` returns empty without traversal. |
| Consider an iterative delete with an explicit parent pointer. | Rejected. Recursive delete keeps the three cases and size bookkeeping easier to audit. |
| Generate a complete solution in one pass. | Rejected. The implementation was written after the tests and baseline; every file was reviewed and compiled locally. |

### Implemented files

- `src/inventory/BSTNode.java` — key/value/child storage, null-key guard.
- `src/inventory/BinarySearchTree.java` — recursive `put`/`get`, pruned
  `rangeSearch`, recursive delete with `minNode`/`deleteMin`, four traversals,
  height, min/max, invariant checker.
- `src/inventory/Product.java` — product record with integer-cent pricing.
- `src/inventory/InventoryIndex.java` — price-keyed inventory wrapper.
- `src/inventory/InventoryLabMain.java` — small demo.

### Important implementation choice

In the two-child case:

1. find `successor = minNode(node.right)`;
2. copy the successor's key and value into the node being deleted;
3. set `node.right = deleteMin(node.right)`.

`deleteMin` returns `node.right` when it reaches the successor (which has no left
child). That returned right child is the successor's former right subtree, and it
is reattached at the successor's old position. This avoids dropping the right
child and avoids leaving a duplicate successor key in the tree.

## Phase 3 — AUDIT

Commands:

```powershell
java -cp out test.StudentAuthoredTest
java -cp out test.LabTestRunner
java -cp out inventory.InventoryLabMain
```

Recorded result: `evidence/02_test_after_build.txt`

- Student-authored tests: **3 passed, 0 failed**
- Acceptance tests: **14 passed, 0 failed**

Demo output: `evidence/03_demo_output.txt`

Extra randomized property check: `evidence/04_randomized_property_test.txt` —
20,000 mixed `put`/`get`/`delete`/`rangeSearch` operations compared against
`java.util.TreeMap`; size, in-order contents, range results, and the BST invariant
all matched. Final size 56, height 9, invariant valid.

### Complexity evidence

- Balanced sample: 8 keys, height `3`, longest lookup path has 4 nodes.
- Ascending insertion `1..10`: height `9` (`n - 1`), deepest lookup visits 10 nodes.
- Descending insertion `10..1`: height `9`.
- `rangeSearch(25,60)`: 6 visited nodes, 4 results (`30,40,55,60`); subtrees
  rooted at `10` and `85` are pruned.
- After deleting root `40` from the sample: size `7`, height `2`, invariant valid.

### Limitations disclosed

- The tree is not self-balancing. Sorted input degrades to a chain, giving
  `O(n)` operations in the worst case. An AVL or red-black tree would be needed
  to guarantee `O(log n)`.
- The inventory is keyed only by price, so a second product at the same price
  replaces the first, exactly as the duplicate-key contract requires.
- The starter kit was not available; this is a contract-faithful implementation,
  not a diff against the missing starter files.
