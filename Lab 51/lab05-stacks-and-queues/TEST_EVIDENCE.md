# Test Evidence - Lab 5

Two layers of evidence:

1. the lab-sheet table below (test case / input / expected / actual), and
2. the automated suite in `test/LabTestRunner.java` whose real output is saved in
   `out/test-log.txt`.

Environment: Java 21 (Temurin), Windows, compiled with `javac -Xlint:all`.

---

## 1. Lab-sheet test table

| # | Test case | Input / action | Expected | Actual result |
|---|---|---|---|---|
| 1 | Normal stack trace | `push(10)`, `push(20)`, `pop()` | pop returns **20**, stack is `[10]` | PASS - `pop() -> 20`, `Stack top -> bottom: [10] size=1/5, top=0` |
| 2 | Normal queue trace | `enqueue(1)`=A, `enqueue(2)`=B, `dequeue()` | dequeue returns **A** (ticket 1), queue is `[B]` | PASS - `dequeue() -> id 1 (A)`, `Queue front -> rear: [2] size=1/5, front=1, rear=1` |
| 3 | Pop from empty stack | `pop()` on `new ArrayStack(3)` | underflow error, no value returned | PASS - caught `IllegalStateException: Stack underflow: cannot pop an empty stack` |
| 4 | Peek from empty stack | `peek()` on empty stack | underflow error | PASS - caught `IllegalStateException: Stack underflow: cannot peek an empty stack` |
| 5 | Dequeue from empty queue | `dequeue()` on `new ArrayQueue(3)` | underflow error | PASS - caught `IllegalStateException: Queue underflow: cannot dequeue an empty queue` |
| 6 | Peek from empty queue | `peek()` on empty queue | underflow error | PASS - caught `IllegalStateException: Queue underflow: cannot peek an empty queue` |
| 7 | Fill stack to capacity | 3 pushes into `ArrayStack(3)` | `isFull() == true`, `size == 3` | PASS - `size=3/3, top=2`, `isFull() = true` |
| 8 | Push into full stack | `push(4)` on full capacity-3 stack | overflow error, contents unchanged | PASS - caught `IllegalStateException: Stack overflow: capacity 3 already reached`; contents still `[3, 2, 1]` |
| 9 | Fill queue to capacity | 3 enqueues into `ArrayQueue(3)` | `isFull() == true`, `size == 3` | PASS - `size=3/3, front=0, rear=2`, `isFull() = true` |
| 10 | Enqueue into full queue | `enqueue(4)` on full capacity-3 queue | overflow error, contents unchanged | PASS - caught `IllegalStateException: Queue overflow: capacity 3 already reached` |
| 11 | Push then inspect | `push(10)`, `peek()` twice | peek returns 10 both times, size stays 1 | PASS - `peek does not remove` check passes |
| 12 | Enqueue then inspect | `enqueue(10)`, `peek()` | peek returns 10, front index 0 | PASS - `peek does not remove` check passes |
| 13 | Remove all stack items | 3 pushes then `pop()` until empty | 3, 2, 1 (LIFO), then `isEmpty()` | PASS - `popped: 3 2 1`, `isEmpty=true` |
| 14 | Serve all queue items | 3 enqueues then `dequeue()` until empty | 1, 2, 3 (FIFO), then `isEmpty()` | PASS - `served: 1 2 3`, `isEmpty=true` |
| 15 | Wrap-around reuse | cap 3: enq 10,20,30; deq; enq 40 | 40 goes to slot 0, order `[20, 30, 40]` | PASS - `rear wrapped to slot 0`, `front still points at slot 1`, toArray `[20, 30, 40]` |
| 16 | Capacity of one | `ArrayStack(1)` / `ArrayQueue(1)` | one element only, then full; works after emptying | PASS - `capacity 1 can hold one item`, `capacity 1 dequeue works` |
| 17 | Invalid capacity | `new ArrayStack(0)`, `new ArrayQueue(-2)` | `IllegalArgumentException` | PASS - caught `Capacity must be > 0, got 0` / `got -2` |
| 18 | Clear / reuse | `clear()` then push again | structure empty, then usable | PASS - `stack reusable after clear`, `queue reusable after clear` |
| 19 | Undo simulation | type "Stacks", "and", undo, undo | note returns to "Stacks", then "" | PASS - `undo removes the last edit only`, `undo twice restores the empty note` |
| 20 | Undo on empty history | `undo()` at depth 0 | returns false, no crash | PASS - `undo on empty history returns false and does not crash` |
| 21 | Overflowing undo history | 3 edits into capacity-2 history | third edit refused, note unchanged | PASS - `edit refused when undo history is full` (note stays "one two") |
| 22 | Help desk FIFO + full room | A, B, C arrive (cap 3), D arrives, serve all | D refused while full; A, B, C served in arrival order | PASS - `arrival refused while the waiting room is full`, FIFO order printed in `out/console-log.txt` |
| 23 | Serve empty line | `serve()` with nobody waiting | message, no crash | PASS - `serving an empty line does not crash` |
| 24 | Randomized stack oracle | 2000 random push/pop/peek vs `ArrayDeque` | identical results and sizes | PASS - `random pushes/pops/peeks match java.util.ArrayDeque oracle` |
| 25 | Randomized queue oracle | 2000 random enqueue/dequeue/peek vs `ArrayDeque` | identical results, contents and sizes | PASS - `random enqueues/dequeues/peeks match java.util.ArrayDeque oracle` |

---

## 2. Automated suite summary

`java -ea -cp out LabTestRunner` - **84 checks, 0 failures** (see `out/test-log.txt`
for the full PASS list). The runner calls `System.exit(1)` when any check fails, so
`run-tests.bat` cannot silently report success on a regression.

Coverage of the areas the rubric asks for:

* normal behaviour of every required method,
* underflow on `pop` / `dequeue` / `peek`,
* overflow on `push` / `enqueue`,
* fill to capacity and drain completely,
* capacity 1 and default capacity 5 boundaries,
* invalid constructor arguments,
* circular wrap-around including `front`/`rear` indexes and slot reuse,
* 100 enqueue/dequeue cycles in a capacity-4 ring,
* 2000 randomized operations compared against a `java.util.ArrayDeque` oracle,
* both simulations (undo depth, refused edit, full waiting room, service order).

## 3. Reproduce the evidence

```
cd lab05-stacks-and-queues
run-tests.bat        :: writes the PASS list to the console; copy into out/test-log.txt
run-demo.bat         :: writes out/console-log.txt and prints it
```

The logs in `out/` are the exact output of these commands on this machine.
