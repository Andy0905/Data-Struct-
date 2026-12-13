# REFLECTION - Lab 07: HashMap and Key-Value Structures

**Name:** __________________________  **Section:** ________________

---

## Guide questions

### 1. How is a HashMap more efficient than an ArrayList or LinkedList?

An `ArrayList` or `LinkedList` finds a key by comparing elements one at a time.
That is O(n) per lookup, and for a linked list the scattered nodes also hurt CPU
cache locality. A `HashMap` hashes the key, computes a bucket index, and goes
almost directly to the entry: O(1) average.

The measurements make the gap concrete. Looking up 2,000 existing keys took
about 72.2 ns/op in the map at n = 1,000 and 103.8 ns/op at n = 100,000, while
`ArrayList.indexOf` grew from 1,504 to 129,159 ns/op. At 100,000 entries the map
was roughly 1,245x faster for this workload.

The trade-off is memory and assumptions: the map allocates a table and needs a
good `hashCode()`/`equals()` pair. It also gives up ordering; when sorted output
is required, this solution explicitly sorts a snapshot (O(n log n)).

### 2. What types of problems are best solved with key-value data structures?

Problems whose main question is "given this identifier, what is the value?":

- Student ID -> student record (this lab).
- Product code -> stock quantity (this lab).
- Book title -> available copies (this lab).
- Letter/word -> frequency (this lab).
- Username -> session, cache key -> response, configuration key -> value.
- Deduplication and membership tests (`HashSet` is a `HashMap` with dummy values).

They are a poor fit for ordered traversal, range queries ("all grades from 80
to 90"), or nearest-neighbour searches. Those need a sorted structure, a tree,
or a database index.

### 3. What are the potential issues of hash collisions, and how can they be avoided?

A collision occurs when two different keys land in the same bucket. Lookup then
has to compare multiple entries; if many keys collide, O(1) degrades toward O(n).
A deliberately bad hash function can be used as a denial-of-service attack
(hash flooding).

Mitigations:

- Implement `hashCode()` and `equals()` consistently and distribute keys well.
- Keep the load factor reasonable (Java's default 0.75 triggers growth).
- Pre-size the map when the expected size is known, to avoid repeated resizing.
- Use immutable keys so the hash cannot change after insertion (this solution's
  `Student` is immutable, and IDs are stored as `String` keys).
- Prefer library types with well-tested hashes (`String`, `Integer`, `Character`).
- On Java 8+, long bins can treeify, but that is a damage limiter, not a licence
  to ignore hash quality; the lab's non-Comparable collision probe still scanned.
- For hostile input, use randomised hashing or a structure with a guaranteed
  worst case.

Collisions cannot be eliminated, only made rare and handled predictably.

---

## Technical reflection

### 1. Which invariant or edge case caused the most difficult failure? Cite the failing test.

The snapshot invariant. A map copy is shallow: it copies references to `Student`
objects. If `Student` had setters, updating a grade through the live directory
would also change the "snapshot" that was supposed to be frozen. The failing
behaviour is pinned by `snapshot value is unchanged by a later update` in
`test/LabTestRunner.java`. The fix was to make `Student` immutable and make
`updateGrade` replace the map value with a new record (`withGrade`), which also
made failed validation atomic.

### 2. How did measured operations compare with your complexity prediction?

Predictions: O(1) average for put/get/remove, O(n) for snapshot, O(n) for
frequency counting, O(n) worst case under collision.

Measurements (median of 5, 5 warm-ups):

| n | HashMap get | ArrayList indexOf | snapshot |
|---|---|---|---|
| 1,000 | 72.2 ns | 1,504 ns | - |
| 10,000 | 75.6 ns | 14,287 ns | 0.720 ms |
| 100,000 | 103.8 ns | 129,159 ns | 8.357 ms |

Get stayed flat while the list grew linearly, and snapshot time grew with n
(79-86 ns per entry), matching the predictions. Frequency counting was
~15-18 ns/char across 1k, 10k, and 100k, also linear.

The surprise was the collision probe: 1,821 ns/op at 1k, 12,203 at 4k, 67,995 at
16k. I had initially written that Java 8+ tree bins give O(log n) worst case.
Reflection confirmed the bin was a `HashMap$TreeNode`, yet time still grew
roughly linearly, because equal hashes plus non-`Comparable` keys prevent the
tree search from choosing a branch. The claim was corrected rather than hidden;
that is the most useful lesson of the lab.

### 3. Which agent recommendation did you verify independently, and what evidence determined your decision?

The complexity audit recommended changing `snapshot()` because it called the
sorting `getStudents()` and was therefore O(n log n), not the claimed O(n). I
read the call chain, confirmed the sort, rewrote `snapshot()` to iterate the map
entries directly, and added a benchmark. The measured 10x increase in n produced
a 11.6x increase in time (0.720 -> 8.357 ms), which supports O(n). I also kept
`getStudents()` sorting and labelled it O(n log n) instead of pretending it was
linear.

I rejected the same auditor's implicit suggestion that the lab needed a full JMH
harness: it is outside the course scope, and the report states the measurement
limits instead.

### 4. What implementation choice would you change for a much larger dataset?

- Pre-size the `HashMap` to the expected record count to avoid repeated resizing.
- Consider primitive-specialised maps (for example a char-to-int table) for the
  frequency counter, avoiding `Character`/`Integer` boxing and reducing memory.
- Store only what is needed per record; measure memory as well as time.
- If many records are added/removed concurrently, use `ConcurrentHashMap` or
  external partitioning.
- If sorted/range queries dominate, use a `TreeMap`/B-tree or a database index
  instead of repeatedly sorting snapshots.
- For persistence, a real database would replace the in-memory map.

### 5. What limitation remains in the submitted solution?

- It is in-memory and not thread-safe; concurrent modification is unsupported.
- IDs are canonicalised to upper-case, so `"s-1"` and `"S-1"` are intentionally
  the same key even though the stored record keeps its original spelling.
- `snapshot()` is an O(n) copy; callers who take snapshots in a hot loop pay for
  that copy every time.
- The benchmark is a local microbenchmark: JIT, GC, and machine noise remain,
  and only single-threaded behaviour on one JVM was measured.
- The frequency counter is letter-only and ASCII-oriented in its examples;
  `Character.isLetter` handles Unicode, but the output formatting and tests focus
  on A-Z.
