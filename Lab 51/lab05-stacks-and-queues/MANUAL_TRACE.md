# Manual Trace - Lab 5 (Stacks and Queues)

Two traces as required by the lab sheet, plus one extra wrap-around trace that
explains the circular queue. All indexes are the real values printed by the
program (`top`, `front`, `rear`, `size`).

---

## 1. Stack trace: PUSH 10, PUSH 20, POP

Container: `ArrayStack(5)` - `data` has 5 slots, `top = -1` means empty.

| Step | Operation | `top` before | What happens inside | `top` after | Contents (top -> bottom) | Returned |
|---|---|---|---|---|---|---|
| 0 | `new ArrayStack(5)` | -1 | array allocated, all slots 0 | -1 | `[]` | - |
| 1 | `push(10)` | -1 | `data[++top] = 10`, so `data[0] = 10` | 0 | `[10]` | - |
| 2 | `push(20)` | 0 | `data[++top] = 20`, so `data[1] = 20` | 1 | `[20, 10]` | - |
| 3 | `pop()` | 1 | read `data[1]` (=20), clear slot 1, `top--` | 0 | `[10]` | **20** |
| 4 | `peek()` | 0 | read `data[0]`, no change | 0 | `[10]` | **10** |

Key points:

* `push` writes **after** incrementing `top`; `pop` reads **before** decrementing it.
* `pop` returned 20, not 10, because the stack is **LIFO**: the last item in is the first item out.
* `isFull()` is true when `top == capacity - 1`; `isEmpty()` is true when `top == -1`.

Program output (from `out/console-log.txt`):

```
new ArrayStack(5)       Stack top -> bottom: []  size=0/5, top=-1
push(10)                Stack top -> bottom: [10]  size=1/5, top=0
push(20)                Stack top -> bottom: [20, 10]  size=2/5, top=1
peek() -> 20            Stack top -> bottom: [20, 10]  size=2/5, top=1
pop()  -> 20            Stack top -> bottom: [10]  size=1/5, top=0
```

---

## 2. Queue trace: ENQUEUE A, ENQUEUE B, DEQUEUE

Container: `ArrayQueue(5)` - circular ring, `front = 0`, `rear = -1`, `size = 0`.
The required `enqueue(int x)` signature stores ticket numbers, so customer **A**
is ticket **1** and customer **B** is ticket **2**.

| Step | Operation | `front` | `rear` | What happens inside | `size` | Contents (front -> rear) | Returned |
|---|---|---|---|---|---|---|---|
| 0 | `new ArrayQueue(5)` | 0 | -1 | array allocated | 0 | `[]` | - |
| 1 | `enqueue(1)` = A | 0 | 0 | `rear = (-1+1)%5 = 0`, `data[0] = 1` | 1 | `[A]` | - |
| 2 | `enqueue(2)` = B | 0 | 1 | `rear = (0+1)%5 = 1`, `data[1] = 2` | 2 | `[A, B]` | - |
| 3 | `dequeue()` | 1 | 1 | read `data[0]` (=1), clear slot 0, `front = (0+1)%5` | 1 | `[B]` | **A** |
| 4 | `peek()` | 1 | 1 | read `data[1]` (=2), no change | 1 | `[B]` | **B** |

Key points:

* `dequeue` returned **A**, the item that arrived **first**: the queue is **FIFO**.
* `rear` is where the next `enqueue` writes; `front` is where the next `dequeue` reads.
* `size` is the only reliable full/empty test once the ring wraps (see trace 3).

Program output:

```
new ArrayQueue(5)       Queue front -> rear: []  size=0/5, front=0, rear=-1
enqueue(A) -> id 1      Queue front -> rear: [1]  size=1/5, front=0, rear=0
enqueue(B) -> id 2      Queue front -> rear: [1, 2]  size=2/5, front=0, rear=1
peek() -> id 1 (A)      Queue front -> rear: [1, 2]  size=2/5, front=0, rear=1
dequeue() -> id 1 (A)   Queue front -> rear: [2]  size=1/5, front=1, rear=1
```

---

## 3. Extra trace: why the queue must be circular

Container: `ArrayQueue(3)`.

| Step | Operation | `front` | `rear` | `size` | Contents (front -> rear) |
|---|---|---|---|---|---|
| 0 | `new ArrayQueue(3)` | 0 | -1 | 0 | `[]` |
| 1 | `enqueue(10)` | 0 | 0 | 1 | `[10]` |
| 2 | `enqueue(20)` | 0 | 1 | 2 | `[10, 20]` |
| 3 | `enqueue(30)` | 0 | 2 | 3 | `[10, 20, 30]` (full) |
| 4 | `dequeue()` -> 10 | 1 | 2 | 2 | `[20, 30]` |
| 5 | `enqueue(40)` | 1 | **0** (wrapped) | 3 | `[20, 30, 40]` (full again) |
| 6 | `dequeue()` -> 20 | 2 | 0 | 2 | `[30, 40]` |
| 7 | `enqueue(50)` | 2 | **1** (wrapped) | 3 | `[30, 40, 50]` |

With a **linear** array queue, step 5 would report "full" even though slots 0 and
1 are free, because `rear` already sits on the last array slot. The modulo
arithmetic `(rear + 1) % capacity` recycles those slots, so capacity is never
wasted and no element has to be shifted (which would cost O(n) per dequeue).

Note step 5: `front = 1` and `rear = 0`, yet the queue is **full**. In an array
without a `size` counter, a full ring can look exactly like an empty ring
(`front == rear`). That is why this implementation keeps `size`.
