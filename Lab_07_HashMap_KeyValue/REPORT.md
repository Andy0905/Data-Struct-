# Lab 07 - HashMap and Key-Value Structures

**Name:** __________________________
**Section:** ________________________
**Date submitted:** __________________
**Course:** Data Structures and Algorithms (Java)
**Instructor:** Engr. Jamie Eduardo Rosal, MSCpE

---

## 1. Objectives

1. Explain key-value storage and how hashing maps a key to a bucket.
2. Use Java's `HashMap` for insertion, retrieval, update, removal, and iteration.
3. Store objects (not just primitives) as map values and keep records consistent.
4. Build a small inventory application and a student directory.
5. Compare HashMap operations with linear structures and explain average versus
   worst-case complexity using measured evidence.

---

## 2. Discussion of Concepts

A **key-value pair** stores a value under a unique key. Unlike an array index,
the key can be a string or an object. A `HashMap<K,V>` hashes the key, reduces
the hash to a bucket index, and stores the entry there. On lookup the same path
is followed, so the average cost does not grow with the number of entries.

Key properties used in this lab:

- Keys are unique. `put()` with an existing key replaces the value; it does not
  create a second entry.
- `HashMap` permits one null key and many null values, but this solution rejects
  null/blank student data at the boundary so invalid records never enter the map.
- Iteration order is not guaranteed. Displays therefore sort the entries instead
  of relying on bucket order.
- Two different keys can share a hash. They land in the same bucket; `equals()`
  identifies the exact key. Java 8+ can turn a long chain into a red-black tree,
  but the guarantee is conditional (see Section 5).
- Load factor 0.75 and capacity doubling keep chains short in normal use.
- `HashMap` is not thread-safe; concurrent use would require `ConcurrentHashMap`.

Implemented classes:

| Class | Role |
|---|---|
| `Student` | Immutable ID/name/grade record; validation in the constructor |
| `StudentDirectory` | `HashMap<String, Student>`; add/find/update/remove/snapshot/statistics |
| `FrequencyCounter` | `HashMap<Character, Integer>` letter counter |
| `ProductInventory` | Task 4 product-code to quantity mini application |
| `Library` | Practice Problem 2 title to available-copies tracker |

Two design choices matter for correctness:

1. **Canonical keys.** IDs are trimmed and upper-cased before hashing, so
   `"s-1"`, `"S-1"` and `"  S-1 "` address the same entry. The stored `Student`
   keeps its original spelling.
2. **Immutable values + copied maps.** `Student` has no setters; `updateGrade`
   replaces the value. `snapshot()` copies the map and wraps it with
   `Collections.unmodifiableMap`. Both the map structure and the values are
   therefore independent of later directory changes.

---

## 3. Pseudocode / Implementation

### 3.1 Student directory

```text
class StudentDirectory
    byId : HashMap<String, Student>       // canonical ID -> immutable record

    addStudent(student):
        if student is null: throw IllegalArgumentException
        key = trim(upper(student.id))
        if byId.containsKey(key): return false      // duplicate rejected
        byId.put(key, student)
        return true

    findById(id):
        key = trim(upper(id))
        if key is empty: return null
        return byId.get(key)                        // one hash lookup

    updateGrade(id, grade):
        key = trim(upper(id))
        current = byId.get(key)
        if current is null: return false
        byId.put(key, current.withGrade(grade))     // validates before replacing
        return true

    removeById(id):
        key = trim(upper(id))
        return key is not empty and byId.remove(key) is not null

    snapshot():
        copy = new LinkedHashMap
        for student in sorted(byId.values): copy.put(student.id, student)
        return unmodifiableMap(copy)
```

### 3.2 Frequency counter

```text
procedure letterFrequency(text):
    if text is null: throw IllegalArgumentException
    counts = new HashMap<Character, Integer>
    for each character c in text:
        if c is not a letter: continue
        key = upper(c)
        counts[key] = counts.getOrDefault(key, 0) + 1
    return counts
```

### 3.3 Files

| File | Contents |
|---|---|
| `src/Student.java` | immutable record, validation, `withGrade`, equality |
| `src/StudentDirectory.java` | the required HashMap API and snapshots |
| `src/FrequencyCounter.java` | counting, sorting, formatting |
| `src/ProductInventory.java` | add/update/remove/display stock |
| `src/Library.java` | borrow/return/remove book copies |
| `src/Lab07Demo.java` | Tasks 1-4 and Practice Problems 1-3 |
| `src/Benchmark.java` | lookup, frequency, and collision measurements |
| `test/LabTestRunner.java` | 156 plain-Java acceptance checks |

Compilation and verification:

```bat
javac -Xlint:all -d out src\*.java test\*.java
java -ea -cp out LabTestRunner
```

`LabTestRunner` checks that `-ea` is active and exits with code 2 otherwise, so
the printed result cannot be produced with assertions silently disabled.

---

## 4. Output (Logs)

### 4.1 Acceptance suite

Full log: `RUN_OUTPUT.txt`.

```text
Lab 07 - HashMap and Key-Value Structures
Acceptance test runner (assertions enabled)
...
RESULT: 156 passed, 0 failed
All acceptance tests passed.
```

The suite covers the required matrix plus validation and snapshot safety:
empty map, duplicate key (including `s-1` and padded variants), missing key,
record update, removal, and repeated characters.

### 4.2 Demonstration (excerpt)

Full log: `DEMO_OUTPUT.txt`.

```text
TASK 3 - HashMap of Student objects
Duplicate 2025-001 accepted? false
Retrieved 2025-002: 2025-002  Ben                       94.00
ID         Name                       Grade
---------  -------------------------  -----
2025-001  Alice                     89.50
2025-002  Ben                       94.00
2025-003  Carla                     85.50

TASK 4 - Mini application: product inventory
Rejected oversell: Stock cannot go below zero.
P-100              9
P-200             15
P-300              0

PRACTICE 3 - Frequency counter
Input: "Hello, World!"
Alphabetical: D=1, E=1, H=1, L=3, O=2, R=1, W=1
By count:     L=3, O=2, D=1, E=1, H=1, R=1, W=1
Input: "AABBBCCCC"
Output: A=2, B=3, C=4
```

### 4.3 Test-first failure (checkpoint evidence)

Full log: `TEST_FIRST_FAILURE.txt`. The suite was run against the unimplemented
stub before the directory code was written:

```text
RESULT: 89 passed, 50 failed

FAIL  first add succeeds (condition was false)
FAIL  size after first add (expected 1, got 0)
FAIL  directory is no longer empty (condition was false)
...
```

That run is the required observed failure. The final run is green without
deleting or weakening any check.

---

## 5. Complexity Analysis

The benchmark is in `src/Benchmark.java`; raw output is in
`BENCHMARK_OUTPUT.txt`. It uses `System.nanoTime()`, performs five warm-up
rounds, runs five trials, and keeps only the measured operation inside the timed
region. The reported number is the median, in nanoseconds per operation.

### 5.1 Predictions versus measurements

| Operation | Prediction (average) | Prediction (worst) | Measured |
|---|---|---|---|
| `put` / `get` / `remove` | O(1) | O(n) | get 72.2 / 75.6 / 103.8 ns/op at n = 1k / 10k / 100k; at 100k put 58.2, get 66.3, remove 19.3 ns/op |
| `ArrayList` search (comparison) | O(n) | O(n) | 1,504 -> 14,287 -> 129,159 ns/op (21x to 1,245x slower than the map) |
| `snapshot()` | O(n) | O(n) | 0.720 ms at 10k and 8.357 ms at 100k (72 and 84 ns per entry) |
| letter frequency | O(n) | O(n^2) pathological | 15.1 / 18.1 / 16.8 ns per character |
| colliding-key probe | O(1) expected | O(n) here | 1,821 -> 12,203 -> 67,995 ns/op at 1k / 4k / 16k |

The first row's 100k get (103.8 ns) samples 2,000 keys; row 2 times all 100,000
keys in one pass, so those two numbers should not be compared directly.
Absolute values vary between runs; `BENCHMARK_OUTPUT.txt` is one representative run.

The HashMap numbers stay flat while the list grows linearly; at 100,000 entries
the hash lookup is about 1,245x faster. Frequency counting is linear in the
number of characters because each character performs one map update (amortised
O(1)). Snapshot time grows with the number of entries, confirming the O(n) copy.
The pathological bound is O(n^2) only if every update scans a chain of length
proportional to n; that case is not reachable with `Character` keys, which are
`Comparable` and well distributed, so it is stated as a bound and not measured.

### 5.2 Why the collision probe is still linear

All probe keys return `hashCode() = 0` and are **not** `Comparable`. Java 8+
treeifies a long bucket (verified: the bin class becomes `HashMap$TreeNode`),
but tree search needs a direction. With equal full hashes and no `Comparable`
implementation, `TreeNode.find` cannot choose left or right and searches both
subtrees, so lookup still scans. The measured cost therefore grows roughly
linearly with n: 67,995 ns/op at 16k versus 66 ns/op for well-distributed string
keys at the same size.

This corrected an earlier, too-general claim that tree bins make every worst
case O(log n). Tree bins help only inside a colliding bucket, and only when full
hashes or comparable keys give a direction. Spread-out hashes already keep
buckets short. Real-world keys (String, Integer) satisfy this, which is why
normal HashMap behaviour remains O(1) average.

### 5.3 Measurement limits

`nanoTime` has overhead; the JVM uses JIT, so warm-up runs are discarded; the
machine also runs other processes. Median-of-five reduces noise but does not
turn this into a formal microbenchmark. The colliding-key map is built with
smaller n because its construction is O(n^2). Only single-threaded behaviour on
this machine and this JVM is measured. A full JMH study is outside the lab scope.

---

## 6. Challenge Question

**If two different keys have the same hash code, how does HashMap handle it?**

Both keys map to the same bucket index. The bucket holds more than one entry:
initially a linked chain, where each node stores the hash, key, value, and a
`next` reference. A lookup hashes the key, finds the bucket, then compares hashes
and calls `equals()` along the chain until the matching key is found. `put()`
with a key that is already present replaces that entry's value rather than
adding a duplicate.

This is a collision, not an error. Performance degrades only when many keys share
a bucket. Java 8+ converts a sufficiently long chain into a red-black tree to
limit the damage, but as the benchmark shows, equal hashes plus non-Comparable
keys can still scan. Good practice is a well-distributed `hashCode()`, an
`equals()` consistent with it, and a sensible initial capacity/load factor.

---

## 7. Reflection (Learning Insights)

**How is a HashMap more efficient than an ArrayList or LinkedList?**
The list finds a key by checking elements one by one: O(n), and at 100,000
entries the measured search was ~1,245x slower. The map computes the bucket from
the key and jumps there: O(1) average. The map pays extra memory for the table
and hashing, but avoids the scan.

**What problems fit key-value structures?**
Direct lookups by a natural identifier: student ID to record, product code to
stock, book title to copies, word/letter to frequency, username to session,
cache key to result. They are weaker when order matters (use `TreeMap` or sort a
snapshot) or when many range queries are needed.

**What are the risks of collisions, and how can they be avoided?**
Collisions are unavoidable in principle because hashes are finite, but they can
be kept rare with a good `hashCode()`, an `equals()` consistent with it, and a
reasonable load factor. They cannot be "avoided" completely; they are handled by
chaining/tree bins. A deliberately bad hash (as in the probe) turns O(1) into
O(n). For adversarial input, use a hash with randomisation or a structure with a
guaranteed bound.

**Which invariant or edge case caused the most difficult failure?**
The snapshot invariant. A shallow copy still shares mutable `Student` objects;
changing a grade later would silently change the "snapshot". The fix was to make
`Student` immutable and replace values on update. The test
`snapshot value is unchanged by a later update` proves it.

**How did measurements compare with predictions?**
HashMap get stayed flat (~75 ns/op) and the list grew linearly, as predicted.
Frequency counting was linear (~14 ns/char). The collision probe contradicted
the initial "tree bins are O(log n)" claim and forced a corrected explanation.
That difference is the most valuable result of the lab.

**Which agent recommendation was verified independently?**
The suggestion to make `Student` immutable was verified by the snapshot test
and by reading the update path: `withGrade` returns a new object and the map
replaces the entry. The tree-bin claim was rejected after measurement and
reflection showed the probe bin was a `HashMap$TreeNode` yet still scanned.

**What would change for a much larger dataset?**
Pre-size the map to avoid repeated resizing, consider primitive-specialised maps
to avoid boxing, and if ordering or range queries dominate, use a `TreeMap` or
an indexed store. For concurrent access, use `ConcurrentHashMap`.

**What limitation remains?**
The map is in-memory only and not thread-safe. IDs are canonicalised to
upper-case, so two IDs that differ only by case are intentionally treated as the
same record. The benchmark is a local microbenchmark, not a production
performance proof.

See `REFLECTION.md` for the longer answers.

---

## Submission checklist

- [x] `src/` contains the completed implementation (no TODO stubs).
- [x] `test/` contains normal, boundary, and invalid-operation tests.
- [x] All tests compile and pass with `-ea` (156/156).
- [x] `AGENT_LOG.md` records the plan before Build edits.
- [x] Accepted and rejected agent suggestions include reasons.
- [x] Complexity predictions are compared with measured evidence.
- [x] No `out/`, credentials, or personal data are part of the submission.
- [ ] I can explain and modify the implementation during a live check.
