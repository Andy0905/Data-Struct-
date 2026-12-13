# Data-Structure Reasoning and Complexity - Lab 5

## 1. How the two structures are laid out in memory

### ArrayStack (LIFO)

```
 data:  [ 10 | 20 | 30 |  0 |  0 ]      capacity = 5
 index:    0    1    2    3    4
                  ^
                 top = 2                 push -> ++top ; pop -> top--

 top -> bottom : 30, 20, 10
```

* Only `top` moves. Nothing is ever shifted.
* `push` = `data[++top] = x`, `pop` = `value = data[top]; top--`.
* Empty: `top == -1`. Full: `top == capacity - 1`.

### ArrayQueue (FIFO, circular)

```
 data:  [ 20 | 30 | 40 |  0 |  0 ]      capacity = 5
 index:    0    1    2    3    4
            ^         ^
          rear=0    front=1              order served: 20, 30, 40

 enqueue: rear  = (rear  + 1) % capacity ; data[rear] = x
 dequeue: value = data[front]            ; front = (front + 1) % capacity
```

* `front` is the oldest element, `rear` is the newest element.
* When `rear` reaches the end of the array it wraps to slot 0, so the slots that
  were freed by earlier dequeues are reused.
* `size` distinguishes full from empty. Without it, `front == rear` is ambiguous:
  it is true both when the ring is empty and when exactly `capacity` elements are
  stored after a wrap.

## 2. Complexity

| Operation | ArrayStack | ArrayQueue | Why |
|---|---|---|---|
| `push` / `enqueue` | O(1) | O(1) | one index update + one write, no loop |
| `pop` / `dequeue` | O(1) | O(1) | one index update + one read, no shift |
| `peek` | O(1) | O(1) | reads one slot |
| `isEmpty` / `isFull` / `size` | O(1) | O(1) | one comparison |
| `display` | O(n) | O(n) | must print every element |
| `clear` | O(n) | O(n) | resets every slot |
| Memory | O(n) | O(n) | one fixed `int[]` of capacity n |

Amortised cost is O(1) per operation. Both structures are **fixed capacity**; the
alternative (`ArrayList` / `ArrayDeque`) grows by copying into a bigger array,
which makes a single push O(n) but still O(1) amortised, at the cost of up to 2x
the memory.

## 3. Stack vs queue - which fits which problem

| | Stack (LIFO) | Queue (FIFO) |
|---|---|---|
| Remove order | last in, first out | first in, first out |
| Pointer(s) | `top` | `front` + `rear` |
| Typical use | Undo, back button, call stack, expression evaluation | print jobs, help desk, BFS, buffering |
| Lab simulation | Note-taking app Undo | Help-desk customer service |

## 4. Viva answer: why does a circular queue prevent wasted array space after dequeues?

In a plain (linear) array queue, `front` and `rear` only ever move forward. After
`dequeue()` the slot in front of `front` is logically free, but `rear` cannot use
it because `rear + 1` is already outside the array. So the queue reports "full"
while most of the array is unused, and the only fixes are to shift every element
down (O(n) per dequeue) or to reallocate.

A circular queue connects the end of the array back to its beginning with
`(index + 1) % capacity`. After a few dequeues, the next `enqueue` writes into a
slot that a previous `dequeue` freed, so the same array is reused indefinitely
with **no shifting** and **no reallocation**. That keeps `enqueue` and `dequeue`
at O(1) and the memory use at exactly `capacity` slots.

The trade-off is that the wrap makes `front == rear` ambiguous (it can mean empty
or full), so the implementation either keeps a `size` counter (chosen here) or
deliberately leaves one slot unused.

## 5. Correctness invariants used while testing

* Stack: `size() == top + 1`, and `0 <= top + 1 <= capacity`.
* Queue: `0 <= size <= capacity`, `front` and `rear` are always inside the array,
  and `toArray()` returns elements in increasing arrival order.
* Every operation preserves those invariants; the randomized tests compare the
  results against `java.util.ArrayDeque` used purely as an oracle.
