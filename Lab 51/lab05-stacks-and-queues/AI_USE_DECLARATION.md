# AI-Use Declaration - Lab 5: Stacks and Queues

**Student:** ____________________  **Section:** ________  **Date:** ____________

**AI tool used:** OpenCode coding agent (model: Big Pickle, provider `opencode`),
session on 2026-11-10.
**Instructor-approved model:** Yes - the model above was the one demonstrated in class.
*(Replace this line if your instructor approved a different model before you started.)*

**Statement:** AI was used as a tutor and pair-programmer, not as a source of
untested code. Every method below was read line by line, traced by hand, and
executed by the acceptance tests in `test/LabTestRunner.java`. Nothing is submitted
that I cannot explain in the viva.

---

## 1. Prompt log

| # | My prompt (summary) | What the agent replied | Decision | Why |
|---|---|---|---|---|
| 1 | "Act as a Java tutor. Help me design pseudocode for Stacks and Queues Using Arrays and Objects. Do not write full code until I explain the algorithm back to you." | Gave pseudocode for push/pop/peek and enqueue/dequeue, with `top`, `front`, `rear` definitions | **Adopted** | Matched the lab's required operations; good basis for the manual trace |
| 2 | "Show me the array layout while pushing 10, 20 and popping." | Step table with `top` before/after | **Adopted** | Reproduced by hand and by the printed console log |
| 3 | "Should an array queue shift elements after dequeue?" | Initially suggested shifting (`System.arraycopy`) to keep `front` at 0 | **Rejected** | Shifting is O(n) per dequeue; the lab's viva question is about avoiding wasted space. Implemented a circular queue instead |
| 4 | "How do I detect full vs empty in a circular queue?" | First draft used `front == rear` for full | **Rejected after testing** | `front == rear` is true when empty too. Replaced with an explicit `size` counter (see section 3) |
| 5 | "Add overflow and underflow handling." | Suggested returning `-1` as a sentinel on `pop()`/`dequeue()` of an empty structure | **Partly rejected** | A sentinel is indistinguishable from a stored `-1` and silently hides bugs. Used `IllegalStateException` with a message instead; the demo shows the caught message |
| 6 | "Write the acceptance tests for the edge cases in the lab sheet." | Produced test list; missed the wrap-around-of-a-full-ring case | **Adopted + extended** | Added `rearIndex()` checks, 100 enqueue/dequeue cycles, and randomized comparison against `java.util.ArrayDeque` |
| 7 | "Review my ArrayQueue for bugs." | Pointed at `front == rear`, and at `display()` printing bottom-to-top | **Adopted** | Both were real; fixed and re-tested |
| 8 | "Explain `(rear + 1) % capacity` in one sentence for the viva." | Explained wrap-around in terms of reusing freed slots | **Adopted** | Reworded into my own words in `COMPLEXITY.md` section 4 |

---

## 2. What I changed after inspecting the suggestions

1. **`front == rear` full-check replaced by `size`.**
   The agent's first circular-queue draft could not tell a full ring from an empty
   one. I traced `enqueue 10, 20, 30` then `dequeue` twice on a capacity-3 queue and
   saw `front == rear == 0` on a *full* queue, which the draft would have reported as
   empty. Added `size`, updated `isEmpty()`/`isFull()`, and added
   `testQueueWrapAround` to lock the behaviour.
2. **Sentinel return values replaced by exceptions.**
   Returning `-1` would make `pop()` on an empty stack look like a successful pop of
   the value `-1`. Exceptions keep the "invalid operation" case visible, and the demo
   prints the caught message as evidence.
3. **`display()` direction fixed.**
   The draft printed the stack bottom-to-top, which hides the element that `pop()`
   will return. It now prints top-to-bottom and also shows `size`, `top`, `front`,
   `rear`, so the output can be used directly as trace evidence.
4. **Queue demo labels kept separate from the queue.**
   The lab requires `enqueue(int x)`, so the queue stores ticket numbers; customer
   names live in a `HashMap` inside the simulation. This keeps the required `int`
   API while the trace still reads "ENQUEUE A, ENQUEUE B".
5. **Undo implementation simplified to lengths.**
   The agent proposed storing full copies of the note in the stack (O(n) memory per
   edit). I store the note length before each edit (O(1) memory per edit) and
   truncate on undo. The limitation is documented in `REFLECTION.md`.

---

## 3. How I verified the AI output (independent evidence)

| Verification step | Command / artefact | Result |
|---|---|---|
| Compiles with all lint warnings on | `javac -Xlint:all -d out src/*.java test/*.java` | 0 errors, 0 warnings |
| Acceptance tests | `java -ea -cp out LabTestRunner` | see `TEST_EVIDENCE.md` (all PASS) |
| Randomized oracle test | same runner, `ArrayDeque` as reference | 2000 stack + 2000 queue operations matched |
| Hand trace vs program output | `MANUAL_TRACE.md` vs `out/console-log.txt` | indexes and return values agree |
| Bug found by testing, not by reading | `testQueueWrapAround` | caught the full/empty bug described above |

---

## 4. Honest limitations

* The agent never ran the code on this machine by itself in a way I accepted
  blindly; every reported result in `TEST_EVIDENCE.md` comes from the run whose log
  is saved in `out/console-log.txt` and `out/test-log.txt`.
* The AI cannot sit the viva. Sections 4-6 of `COMPLEXITY.md` and the answers in
  `REFLECTION.md` are written so they can be defended without notes.
