# Lab 1 — Ordered Inventory Index (BST)

Course: **CpE 211**  
Lab: **Module 1 — Ordered Inventory Index**  
Workflow: **Plan → Test → Build → Audit**

A dependency-free Java 21 implementation of a generic binary search tree used as an
ordered product-price index. It supports exact lookup, inclusive range queries,
all common traversals, height measurement, and deletion with the leaf,
one-child, and two-child successor cases.

> Note: the attached lab `.docx` describes a starter kit with `TODO` files, but no
> starter zip/Java files were present in the Downloads folder. This project follows
> the lab's technical contract and keeps the same required API names
> (`BSTNode`, `BinarySearchTree`, `put`, `get`, `rangeSearch`, `delete`,
> traversals, `height`).

## Project layout

```
BST_Ordered_Inventory_Lab/
├─ src/inventory/
│  ├─ BSTNode.java
│  ├─ BinarySearchTree.java
│  ├─ Product.java
│  ├─ InventoryIndex.java
│  └─ InventoryLabMain.java
├─ test/
│  ├─ TestSupport.java
│  ├─ TestReporter.java
│  ├─ StudentAuthoredTest.java
│  ├─ LabTestRunner.java
│  └─ RandomizedPropertyTest.java
├─ evidence/
│  ├─ 01_test_before_build.txt
│  ├─ 02_test_after_build.txt
│  ├─ 03_demo_output.txt
│  ├─ 04_randomized_property_test.txt
│  └─ 05_full_suite_output.txt
├─ run_tests.ps1
├─ AGENT_LOG.md
├─ AI_USE_DECLARATION.md
├─ LAB_REPORT.md
├─ LAB_REPORT.docx
└─ README.md
```

## Run everything

From PowerShell in the project folder:

```powershell
.\run_tests.ps1
```

Or manually:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out (Get-ChildItem src,test -Recurse -Filter *.java).FullName
java -cp out test.StudentAuthoredTest
java -cp out test.LabTestRunner
java -cp out inventory.InventoryLabMain
```

Expected result:

- Student-authored tests: **3 passed, 0 failed**
- Acceptance tests: **14 passed, 0 failed**
- Extra randomized property check: **20,000 operations passed** against `TreeMap`
- Demo prints the products in ascending price order, the `$25.00..$60.00`
  range, and the result of deleting `$40.00`.

## Required behavior

| Operation | Behavior |
|---|---|
| `put(key, value)` | Rejects null key/value. Inserts, or replaces the value at an equal key. Replacement does not increase `size()`. |
| `get(key)` | Rejects a null key. Returns the value, or `null` if absent. |
| `rangeSearch(min, max)` | Inclusive bounds, ascending key order, empty list for an inverted range. |
| `delete(key)` | Returns `true` only when found. Handles leaf, one-child, and two-child successor cases. |
| `inOrder`, `preOrder`, `postOrder`, `levelOrder` | Return values in the named order. |
| `height()` | `-1` for empty, `0` for a leaf, otherwise edges on the longest root-to-leaf path. |

Extra audit helpers: `size()`, `isEmpty()`, `clear()`, `containsKey()`, `minKey()`,
`maxKey()`, and `isValidBst()`.

## Implementation notes

- The tree stores one value per key. Because the inventory is keyed by price,
  adding a second product at the same price replaces the first. This is the
  contract's duplicate-key rule.
- `Product` stores prices in integer cents (`long`) to avoid floating-point
  comparison problems.
- `rangeSearch` prunes a subtree only when it cannot contain an in-range key.
- The two-child delete copies the in-order successor into the removed node, then
  deletes the successor from the right subtree. `deleteMin` returns the
  successor's right child, which is reattached to the successor's parent. This is
  the pointer repair tested by the successor-with-right-child case.
- No balancing is implemented; that is stated as a limitation in `LAB_REPORT.md`.

## Complexity

| Operation | Typical / expected | Worst case |
|---|---|---|
| `put`, `get`, `delete` | `O(h)`; balanced `O(log n)` | `O(n)` |
| Traversals | `O(n)` | `O(n)` |
| `rangeSearch` | `O(h + k)` with pruning | `O(n)` |
| Recursive stack | `O(h)` | `O(n)` |

The sorted-insertion test produces height `n - 1`: 10 ascending keys give height
`9`, while the balanced sample of 8 keys gives height `3`.
