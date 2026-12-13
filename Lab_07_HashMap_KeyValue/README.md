# Lab 07 - HashMap and Key-Value Structures

Complete Java 17+ solution for the DSA Lab 07 workbook (student directory +
frequency counter), with a plain-Java acceptance suite, a demonstration
program, and a measurement harness.

## Quick start (Windows)

```bat
run-tests.bat
```

## Quick start (macOS / Linux)

```bash
./run-tests.sh
```

## Manual commands

```bat
javac -d out src\*.java test\*.java
java -ea -cp out LabTestRunner
java -cp out Lab07Demo
java -cp out Benchmark
```

`-ea` enables assertions. `LabTestRunner` refuses to run if assertions are
disabled, so a green result cannot come from a silently skipped run.

## Project layout

```text
Lab_07_HashMap_KeyValue/
|-- src/
|   |-- Student.java             immutable ID/name/grade value object
|   |-- StudentDirectory.java    HashMap<String, Student> with snapshots
|   |-- FrequencyCounter.java    HashMap<Character, Integer> letter counter
|   |-- ProductInventory.java    Task 4 mini application
|   |-- Library.java             Practice Problem 2
|   |-- Lab07Demo.java           Part A tasks 1-4 + practice problems
|   `-- Benchmark.java           complexity measurements
|-- test/
|   `-- LabTestRunner.java       156 plain-Java checks, no JUnit
|-- run-tests.bat
|-- run-tests.sh
|-- RUN_OUTPUT.txt               full passing test log
|-- TEST_FIRST_FAILURE.txt       test-first run against the unimplemented stub
|-- DEMO_OUTPUT.txt              demonstration output
|-- BENCHMARK_OUTPUT.txt         measurement output
|-- AGENT_LOG.md                 plan, checkpoints, accepted/rejected audits
|-- REFLECTION.md                reflection answers
|-- REPORT.md                    submission-format report
`-- README.md
```

The workbook's suggested path (`starter-kit/labs/07-hashmap-key-value/`) maps
one-to-one onto this folder: `src/` and `test/` are unchanged, and
`test/LabTestRunner.java` is still the acceptance runner.

## Behaviour

`StudentDirectory`

| Operation | Signature | Behaviour |
|---|---|---|
| Add | `boolean addStudent(Student)` | rejects null, rejects duplicate ID (case/space-insensitive), returns false |
| Retrieve | `Student findById(String)` | O(1) average hash lookup, null when absent |
| Update | `boolean updateGrade(String, double)` | replaces the immutable record; invalid grade throws before mutation |
| Remove | `boolean removeById(String)` | returns false when absent |
| Snapshot | `Map<String, Student> snapshot()` | new read-only map keyed by canonical ID, unaffected by later changes |
| Listing | `List<Student> getStudents()` | new read-only list, sorted by ID |
| Statistics | `OptionalDouble averageGrade()`, `List<Student> topStudents(int)` | empty/bounded results |

IDs are canonicalised with `trim().toUpperCase(Locale.ROOT)` before hashing, so
`"s-1"`, `"S-1"` and `" S-1 "` address the same bucket while the stored record
keeps its original spelling.

`FrequencyCounter.letterFrequency` ignores case and non-letters and returns a
fresh `HashMap<Character, Integer>`.

## Required test matrix

| Required case | Test section | Example assertion |
|---|---|---|
| Empty map | `Empty map` | `size()==0`, `findById` null, `averageGrade().isEmpty()` |
| Duplicate key | `Duplicate key` | duplicate `S-1` (also `s-1`, padded) rejected and original preserved |
| Missing key | `Missing key` | absent lookup null, update/remove return false and leave size unchanged |
| Record update | `Record update` | grade changes, name/ID preserved, invalid grades leave old value |
| Removal | `Removal` | removed record is gone, second removal false, other record untouched |
| Repeated characters | `Frequency counter` | `"Hello, World!"`, `"AAAA"`, case and punctuation handling |

Extra coverage: null/blank validation, grade boundaries 0 and 100, NaN and
infinity, snapshot independence after add/update, unmodifiable views,
inventory oversell, library borrow/return limits.

## Complexity summary

| Operation | Average | Worst | Evidence |
|---|---|---|---|
| `put` / `get` / `remove` | O(1) | O(n) | get ~72-104 ns/op from 1k to 100k; ArrayList grew to 129,159 ns/op; full-pass put/get/remove at 100k: 58.2 / 66.3 / 19.3 ns/op |
| `snapshot()` | O(n) | O(n) | copies entries without sorting; 0.720 ms at 10k and 8.357 ms at 100k (~72-84 ns/entry) |
| `getStudents()` | O(n log n) | O(n log n) | copy plus ID sort |
| letter frequency | O(n) | O(n^2) pathological | ~15-18 ns/char at 1k, 10k and 100k |
| colliding keys | O(1) expected | O(n) here | all keys hash to 0 and are non-Comparable; 16k probe was 67,995 ns/op |

The collision probe is deliberately pathological: Java 8+ treeifies the bin,
but `TreeNode.find` cannot choose a branch when all full hashes are equal and
the keys are not `Comparable`, so the scan remains linear. Tree bins help when
hashes or `Comparable` keys provide direction; spread-out hashes already keep
buckets short. See `AGENT_LOG.md` for the audit that corrected the first,
too-general claim.

## Integrity notes

- No supplied test was deleted or weakened; this project started from an
  unimplemented stub and added tests first.
- `TEST_FIRST_FAILURE.txt` is the real output of the suite before
  `StudentDirectory` was implemented (89 passed, 50 failed).
- Generated `out/` bytecode is not part of the submission.
