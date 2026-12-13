# Reflection and Viva Preparation - Lab 5

## 1. Which invariant or edge case caused the most difficult failure? Cite the failing test.

The full/empty ambiguity in the circular queue. The first version tested
`front == rear` to decide whether the queue was full. On a capacity-3 queue,
`enqueue 10`, `enqueue 20`, `enqueue 30`, `dequeue`, `dequeue` leaves
`front == rear == 0` while two elements are still stored - and after exactly three
enqueues followed by three dequeues the same condition means *empty*. The failing
check was `wrapped queue is full again` in `testQueueWrapAround` (expected
`isFull() == true`, got `false` because `enqueue` refused a legal insert and
`size` drifted). Fixing it required an explicit `size` field used by both
`isEmpty()` and `isFull()`; no index comparison is used for that decision anymore.

## 2. How did the measured behaviour compare with your complexity prediction?

Predicted O(1) for push/pop/peek/enqueue/dequeue; the 100-cycle ring test and the
2000-operation randomized tests complete instantly and `size` never exceeds
capacity, which is consistent with constant-time index updates and no shifting.
The only O(n) operations are `display()`/`clear()`, exactly as predicted. Memory is
one `int[]` of length `capacity` in both classes - fixed, not growing.

## 3. Which agent recommendation did you verify independently, and how?

The suggestion to use `front == rear` as the full condition. I traced the capacity-3
example by hand on paper, then wrote `testQueueWrapAround`, which failed. I replaced
the check with `size == capacity` and the test passed. The same test also proves the
second rejected suggestion (shifting elements on dequeue) would be unnecessary: the
wrapped queue stays full at `front = 1, rear = 0`.

## 4. What implementation choice would you change for a much larger workload?

Keep the same algorithms but remove the fixed capacity: grow the array by doubling
(`Arrays.copyOf`) which gives O(1) amortised push/enqueue with O(n) extra space only
during the copy, or use a linked structure when the maximum size is unknown. For
concurrent producers/consumers, a ring buffer with `size` is already the standard
pattern, but the index updates would need atomics or a lock.

## 5. Identify one limitation that remains in your submitted solution.

`NoteUndoDemo` implements undo by remembering only the note *length* before each
edit, so it can undo appends but not an arbitrary edit in the middle of the text
(deleting or replacing a word would need the removed characters to be stored on the
stack). A second limitation: `ArrayStack`/`ArrayQueue` store only `int`, as the lab
requires, so the help-desk simulation keeps customer names in a side map instead of
in the queue itself.

---

## 6. One-minute viva explanation (script I can say out loud)

> "My stack is an `int[]` plus a `top` index. `top = -1` means empty, and
> `top = capacity - 1` means full. Push increments `top` and writes; pop reads and
> decrements, so the last item pushed is the first returned - that is LIFO, which
> is exactly what Undo needs.
>
> My queue is the same array used as a ring: `front` is the next customer to serve,
> `rear` is where the next customer is added, and both move with
> `(index + 1) % capacity`. That modulo is what stops the array from being wasted:
> after a dequeue, the freed slot at the front is reused when `rear` wraps around,
> so no element is ever shifted and enqueue stays O(1). Because a wrapped ring can
> have `front == rear` both when it is empty and when it is full, I keep a `size`
> counter instead of comparing the two indexes.
>
> I tested underflow, overflow, capacity 1, filling to capacity, draining in the
> correct order, 100 wrap cycles, and a randomized comparison against
> `java.util.ArrayDeque`. The one real bug I hit was exactly the `front == rear`
> ambiguity, and the wrap-around test caught it."

---

## 7. What I would do differently next time

Write the wrap-around test before the implementation. The bug was not a typo, it was
a design flaw that only a boundary test exposes, and it would have cost less time
than debugging it afterwards. I would also print `front`, `rear` and `size` from the
very first version, because that output is what made the flaw obvious.
