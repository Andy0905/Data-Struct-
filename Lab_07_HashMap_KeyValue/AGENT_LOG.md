# AGENT_LOG - Lab 07: HashMap and Key-Value Structures

**Student:** __________________________
**ID / Section:** _____________________
**Date:** 13 December 2026
**Environment:** OpenCode / VS Code, Java 21.0.13 (Eclipse Adoptium), Windows

> Evidence rule: every command and output quoted below was actually run in this
> workspace. Full logs: `RUN_OUTPUT.txt`, `TEST_FIRST_FAILURE.txt`,
> `DEMO_OUTPUT.txt`, `BENCHMARK_OUTPUT.txt`. No output is hand-written.

---

## 1. Student plan (recorded before Build)

### 1.1 Goal and expected behaviour

Build `StudentDirectory` on `HashMap<String, Student>` and `FrequencyCounter` on
`HashMap<Character, Integer>`.

| Operation | Expected result |
|---|---|
| `addStudent(Student)` | true if the ID is new; false for a duplicate; null student is rejected |
| `findById(String)` | matching record in one hash lookup; null for missing/invalid ID |
| `updateGrade(String, double)` | true and a new record when found; false when missing; invalid grade rejected without changing the map |
| `removeById(String)` | true when removed; false when missing |
| `snapshot()` | new read-only map, keyed by canonical ID, unaffected by later changes |
| `getStudents()` / `getIds()` | new read-only, ID-sorted lists |
| `letterFrequency(String)` | case-insensitive letter counts, non-letters ignored |
| duplicate ID | never creates a second entry; original value/record is preserved |

### 1.2 Pseudocode

```text
addStudent(student):
    require student != null
    key = trim(upper(student.id))
    if byId.containsKey(key): return false
    byId.put(key, student); return true

findById(id):
    key = trim(upper(id))
    return key.isEmpty() ? null : byId.get(key)

updateGrade(id, grade):
    current = findById(id)
    if current == null: return false
    byId.put(key(id), current.withGrade(grade))   // validates before replacing
    return true

removeById(id):
    key = trim(upper(id))
    return !key.isEmpty() && byId.remove(key) != null

snapshot():
    copy = new LinkedHashMap
    for (key, student) in byId: copy.put(key, student)
    return unmodifiableMap(copy)

letterFrequency(text):
    require text != null
    counts = new HashMap
    for c in text:
        if letter(c): counts.merge(upper(c), 1, sum)
    return counts
```

### 1.3 Boundary and invalid cases

- Empty directory: size 0, lookup null, average empty, snapshot empty.
- Duplicate ID in a different case (`s-1`) or with spaces (`  S-1 `).
- Missing ID: find null, update false, remove false; no record created.
- Grade 0 and 100 accepted; -0.1, 100.1, NaN, +Infinity rejected atomically.
- Null/blank ID or name; null student; null text; negative inventory/limit.
- Snapshot taken before an update must keep the old grade.
- Empty string, punctuation-only string, repeated letters, equal-frequency ties.
- Inventory oversell; library borrow at zero copies; unknown titles.

### 1.4 Predicted complexity

| Operation | Average | Worst | Reason |
|---|---|---|---|
| `put` / `get` / `remove` | O(1) | O(n) | one bucket; collisions chain/tree |
| `snapshot` | O(n) | O(n) | copy one entry per record |
| `getStudents` | O(n log n) | O(n log n) | copy + sort by ID |
| `letterFrequency` | O(n) | O(n^2) | one map update per character; worst case if every update scans a chain |

### 1.5 Plan-review challenges (before editing src/)

1. **"HashMap keeps insertion order, so display is stable."**
   Rejected. `HashMap` gives no order guarantee. The plan uses sorted lists for
   display and accepts unspecified snapshot iteration order.
2. **"A shallow snapshot copy is enough."**
   Rejected after checking aliasing: a mutable `Student` would let a later
   update change a snapshot. Values are immutable and `updateGrade` replaces.
3. **"Look up IDs case-sensitively; simpler."**
   Rejected to preserve Lab 06 behaviour. Canonicalise the map key, keep the
   original ID in the record.
4. **"Duplicates can overwrite silently."**
   Rejected. `put` would replace; `addStudent` checks first and returns false.
5. **"Measure only get; the contract also mentions put/remove."**
   Accepted. The audit added put/get/remove and snapshot measurements.

---

## 2. Test-first checkpoint

Tests were authored before the directory implementation, then run against a
stub where every directory method returned an empty/false value.

### 2.1 Student-authored assertions (beyond the supplied matrix)

- `lower-case duplicate is rejected` and `space-padded duplicate is rejected`
  prove canonical keys, not just exact-string uniqueness.
- `snapshot value is unchanged by a later update` proves the snapshot is not
  aliasing mutable values.
- `failed updates leave grade unchanged` proves validation happens before the
  map is touched.
- `equal counts are ordered A-Z` exercises the comparator tie-break.
- `snapshot key is canonical` proves `"s-77"` is stored under `"S-77"` while the
  record keeps its original spelling.

### 2.2 Observed failure (real run, saved)

Command:

```bat
javac -d out src\*.java test\*.java
java -ea -cp out LabTestRunner
```

Output excerpt from `TEST_FIRST_FAILURE.txt`:

```text
RESULT: 89 passed, 50 failed
FAIL  first add succeeds (condition was false)
FAIL  size after first add (expected 1, got 0)
FAIL  directory is no longer empty (condition was false)
FAIL  second add succeeds (condition was false)
FAIL  record is found (condition was false)
...
```

Interpretation: the stub has the right API but no storage, so every add,
snapshot, update, and removal assertion fails while construction/validation
tests still pass. That is the expected red state before Build. The file predates
the audit additions below, so it records the original 139-check suite; the final
suite contains 156 checks.

---

## 3. Controlled Build log

| # | Step / mode | What changed | Verification |
|---|---|---|---|
| 1 | Plan | Wrote behaviour, pseudocode, edge cases, complexity in this log | Plan recorded before src/ |
| 2 | Test | Added `test/LabTestRunner.java` with matrix + extra assertions | Stub run: 89 pass / 50 fail (`TEST_FIRST_FAILURE.txt`) |
| 3 | Build | `Student` + `StudentDirectory` (canonical keys, immutable values, copied views) | Suite progressed; 2 failures traced to a wrong test ID |
| 4 | Fix test | Duplicate test mixed `s-1` with a directory holding `2025-001`; changed the fixture to `S-1` | 139/139 passed at that stage |
| 5 | Build | `FrequencyCounter`, `ProductInventory`, `Library`, `Lab07Demo` | Demo output inspected (`DEMO_OUTPUT.txt`) |
| 6 | Measure | Added `Benchmark`; first version reported tree bins as O(log n) | Measurement contradicted the claim; corrected (Section 5) |
| 7 | Audit fix | `snapshot()` changed from sorted copy to O(n) copy; tests strengthened | 156/156 passed |
| 8 | Measure | Added put/get/remove and snapshot timings; median of 5, sums as sink | Final benchmark saved |

The two failures in step 3 were a **test defect**, not an implementation defect:
the test added `2025-001` but then expected `s-1` to be a duplicate. The failure
message `still only one record (expected 1, got 2)` made the mismatch obvious.
Changing the fixture to `S-1` made the intended case testable.

---

## 4. Verification

### 4.1 Compile and acceptance suite

```bat
javac -Xlint:all -d out src\*.java test\*.java
java -ea -cp out LabTestRunner
```

Final output:

```text
RESULT: 156 passed, 0 failed
All acceptance tests passed.
```

`-Xlint:all` produced no warnings. The runner verifies that assertions are
enabled and exits with code 2 if they are not.

### 4.2 Demonstration and benchmark

```bat
java -cp out Lab07Demo      > DEMO_OUTPUT.txt
java -cp out Benchmark      > BENCHMARK_OUTPUT.txt
```

Demo shows Tasks 1-4, Practice Problems 1-3, and the challenge answer.
Benchmark output (13 Dec 2026, this machine):

```text
1) get: HashMap 72.2 / 75.6 / 103.8 ns/op at 1k / 10k / 100k
        ArrayList 1,504 / 14,287 / 129,159 ns/op (21x -> 1,245x slower)
2) put/get/remove at 100k: 58.2 / 66.3 / 19.3 ns/op
3) snapshot: 0.720 ms at 10k, 8.357 ms at 100k (72 / 84 ns per entry)
4) frequency: 15.1 / 18.1 / 16.8 ns per character
5) colliding keys: 1,821 / 12,203 / 67,995 ns/op at 1k / 4k / 16k
```

---

## 5. Read-only audits

Two independent review passes were run against this project after the first
green suite. Their concrete findings and my decisions are below.

### 5.1 Test-reviewer recommendations

| # | Recommendation (severity) | Decision | Reason / evidence |
|---|---|---|---|
| 1 | `updated != original` checks object identity and passes vacuously if null (MEDIUM) | Accepted | Identity is an implementation detail. Replaced with a snapshot taken before the update that must still hold the old grade; also covered in `snapshot value is unchanged by a later update`. |
| 2 | `sortedByCount` tie-break order is never exercised (MEDIUM) | Accepted | Added `"BA"` (equal counts) asserting `A,B`, plus full order `C,B,A` for `"AABBBCCCC"`. |
| 3 | Snapshot key canonicalisation and `entrySet()/keySet()` mutation are untested (MEDIUM) | Accepted | `snapshot()` now copies canonical map keys directly; tests assert `snapshot().containsKey("S-77")`, absence of `"s-77"`, and that entry `setValue` / key-set removal throw. |
| 4 | `getStudents/getIds/topStudents` are tested for read-only but not for being copies (MEDIUM) | Accepted | Capture a list, add a record, assert the captured size is unchanged; top-list copy does not gain the new record. |
| 5 | Catch only `RuntimeException`, so an `AssertionError` aborts the run (LOW) | Accepted | `run()` now catches `RuntimeException` or `AssertionError`, attributes the failure, and continues. |
| 6 | Removal and duplicate tests do not re-check `contains` / snapshot after the operation | Accepted | Added `contains` and `getIds().isEmpty()` after final removal, and snapshot size after duplicate rejection. |

### 5.2 Complexity-auditor recommendations

| # | Recommendation (severity) | Decision | Reason / evidence |
|---|---|---|---|
| 1 | `snapshot()` calls `getStudents()` and sorts, so it is O(n log n), not O(n) (HIGH) | Accepted | Changed `snapshot()` to iterate `byId.entrySet()` into an unmodifiable `LinkedHashMap` (O(n), no sort). Added a snapshot benchmark: 0.720 ms / 8.357 ms for 10k / 100k, i.e. linear. `getStudents()` remains O(n log n) and is now stated separately. |
| 2 | Tree bins do not guarantee O(log n) for non-Comparable, equal-hash keys (HIGH) | Accepted | Already measured: 1,821 -> 67,995 ns/op for 16x n. Corrected README/report/demo wording: tree bins give O(log n) only when full hashes or `Comparable` keys provide direction; this probe scans both subtrees. |
| 3 | Frequency benchmark sinks only `.size()` (always 26), so the map build could be optimised away (HIGH) | Accepted | Warm-up and measurement now sum all count values (`sumCounts`), so every value is read. Re-measured: ~15-18 ns/char. |
| 4 | `put` and `remove` are claimed O(1) but not measured (MEDIUM) | Accepted | Added section 2 of the benchmark: put/get/remove at 10k and 100k (58.2 / 66.3 / 19.3 ns/op at 100k). |
| 5 | Weak JIT methodology: 3 warm-ups, best-of-3, mismatched collision sizes (MEDIUM) | Partly accepted | Now 5 warm-ups, median of 5, per-operation units. Collision sizes stay 1k/4k/16k because building the all-colliding map is O(n^2) and 100k is impractical; this is stated in the output and report. A full JMH harness is out of scope and noted as a limitation. |
| 6 | "Comparable keys with spread-out hashes" is imprecise (part of HIGH #2) | Accepted | Spread-out hashes already give O(1); tree bins matter when a bucket collides. Wording now says: tree search is O(log n) when full hashes or comparable keys give direction. |
| 7 | The statement "every miss scans the list" is wrong because all lookup targets exist (MEDIUM) | Accepted | Note now says lookups are hits and average n/2 comparisons. |

### 5.3 Agent limitation or error (required)

**The error:** the first benchmark explanation claimed that Java 8+ tree bins
turn the worst case into O(log n) unconditionally. That was an overgeneralisation
imported from textbook summaries.

**How it was checked:** a reflection probe (`--add-opens java.base/java.util`)
confirmed the 20k-entry bin really is `java.util.HashMap$TreeNode`, so the bin
did treeify. The timing, however, grew from 1,821 to 67,995 ns/op when n grew
16x. Reading `TreeNode.find` explains it: with one full hash and keys that do
not implement `Comparable`, the search cannot choose a branch and examines both
subtrees. Treeification happened, yet lookup remained effectively linear.

**Correction:** benchmark notes, demo output, README, and report now state the
conditional guarantee and cite the measurement. This is the independently
evaluated agent error required by the workbook: a plausible claim that survived
until evidence contradicted it.

**Second, smaller error (mine, not the agent's):** the first duplicate-key test
used `s-1` against a directory holding `2025-001`, so it expected a duplicate
that did not exist. The red output identified it; the fixture was corrected.

---

## 6. Final state and submission

- [x] `src/` complete; no TODO or stub code remains.
- [x] `test/` has 156 assertions covering normal, boundary, and invalid cases.
- [x] Suite passes with assertions enabled (`156 passed, 0 failed`).
- [x] Plan was recorded before implementation; test-first failure is preserved.
- [x] Accepted and rejected audit recommendations have written reasons.
- [x] Predictions are compared with measurements; the contradiction is explained.
- [x] `out/` is generated only; it is not part of the submission.
- [ ] I can explain and modify every line during the live check.

The student must fill in the name/section/date at the top and be ready to
re-run the commands in Section 4.1 without notes.
