# Lab 5 - Stacks and Queues Using Arrays and Objects

**Course:** CpE 211 - Computer Engineering, Cor Jesu College
**Student:** ____________________  **Section:** ________  **Date:** ____________

Fixed-capacity, array-backed implementations of a LIFO **stack** and a circular
FIFO **queue**, plus the two simulations the lab asks for:

* `NoteUndoDemo` - a note-taking app whose Undo button is an `ArrayStack`.
* `HelpDeskSimulation` - a help desk that serves customers in arrival order with an
  `ArrayQueue`.

No library collections are used inside `ArrayStack` / `ArrayQueue`; they are plain
`int[]` classes, as required.

---

## Files

| File | Purpose |
|---|---|
| `src/ArrayStack.java` | `push`, `pop`, `peek`, `isEmpty`, `isFull`, `display` (+ `size`, `clear`, `toArray`, `describe`) |
| `src/ArrayQueue.java` | `enqueue`, `dequeue`, `peek`, `isEmpty`, `isFull`, `display` (+ `size`, `clear`, `toArray`, `describe`), circular ring with `front`/`rear`/`size` |
| `src/NoteUndoDemo.java` | Simulation A - note-taking app with stack-based Undo |
| `src/HelpDeskSimulation.java` | Simulation B - customer service line with queue-based FIFO |
| `src/Lab05Demo.java` | Console evidence: both manual traces, edge cases, wrap-around, both simulations |
| `test/LabTestRunner.java` | 84 acceptance checks, no JUnit needed, exits 1 on failure |
| `MANUAL_TRACE.md` | Required traces (PUSH 10/20/POP, ENQUEUE A/B/DEQUEUE) + wrap-around trace |
| `ALGORITHM_FLOWCHARTS.md` | Flowcharts for `push`, `pop`, `enqueue`, `dequeue` and both simulations |
| `TEST_EVIDENCE.md` | Lab-sheet test table (test case / input / expected / actual) |
| `COMPLEXITY.md` | Data-structure reasoning, complexity table, viva answer on circular queues |
| `AI_USE_DECLARATION.md` | Prompt log, adopted/rejected suggestions, verification evidence |
| `REFLECTION.md` | Reflection answers + one-minute viva script |
| `out/console-log.txt` | Real console output of `Lab05Demo` (the "screenshot/console log" deliverable) |
| `out/test-log.txt` | Real console output of `LabTestRunner` |
| `out/console-log.png` | The same console log rendered as an image, for submission systems that want a screenshot |

## Build and run

Requirement: a JDK 17 or newer on your `PATH` (`java -version` must work). If
`javac` is not found, install Temurin 21 from <https://adoptium.net> and reopen the
terminal.

Windows (from this folder):

```
run-tests.bat
run-demo.bat
```

macOS / Linux:

```
chmod +x run-tests.sh run-demo.sh
./run-tests.sh
./run-demo.sh
```

Manual, any platform (Java 17 or newer):

```
javac -Xlint:all -d out src/*.java test/*.java
java -ea -cp out LabTestRunner
java -cp out Lab05Demo
```

Class files go to `out/`, so the folder can be deleted and rebuilt at any time.

---

## Lab requirement check-list

| Lab requirement | Where |
|---|---|
| `push(int x)`, `pop()`, `peek()`, `isEmpty()`, `isFull()` | `src/ArrayStack.java` |
| `enqueue(int x)`, `dequeue()`, `peek()`, `isEmpty()`, `isFull()` | `src/ArrayQueue.java` |
| `display()` for both structures | `ArrayStack.display()`, `ArrayQueue.display()` (also `describe()` for tests) |
| Overflow handling | `IllegalStateException("Stack overflow ...")` / `"Queue overflow ..."` |
| Underflow handling | `IllegalStateException("... underflow ...")` on `pop`/`dequeue`/`peek` |
| Empty-state checks | `isEmpty()` used by every simulation |
| Undo simulation | `src/NoteUndoDemo.java` (section 5 of the demo log) |
| Customer-service simulation | `src/HelpDeskSimulation.java` (section 6 of the demo log) |
| Manual trace | `MANUAL_TRACE.md` |
| Test cases incl. edge cases | `TEST_EVIDENCE.md` + `test/LabTestRunner.java` |
| Console log / screenshot | `out/console-log.txt`, `out/console-log.png`, `out/test-log.txt` |
| AI-use declaration | `AI_USE_DECLARATION.md` |
| Viva answer (circular queue) | `COMPLEXITY.md` section 4, `REFLECTION.md` section 6 |

## Design decisions worth defending in the viva

1. **Exceptions instead of sentinel values.** `pop()` on an empty stack throws
   `IllegalStateException` rather than returning `-1`, because `-1` is a legal
   stored value and would hide the error.
2. **`size` counter in the queue.** `front == rear` cannot distinguish a full ring
   from an empty one; `size` removes the ambiguity without wasting a slot.
3. **Names outside the queue.** The required signature is `enqueue(int x)`, so the
   help desk stores ticket numbers and keeps customer names in a side map.
4. **Undo stores a length, not a copy.** O(1) memory per edit instead of O(n);
   the limitation (append-only undo) is stated in `REFLECTION.md`.
