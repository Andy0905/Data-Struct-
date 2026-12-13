# Lab 6 — ArrayList for Object Data Storage

**Course:** CpE 211 — Computer Engineering  
**Activity:** StudentManager using `ArrayList<Student>`

## Files

| File | Purpose |
|---|---|
| `Student.java` | Student record: ID, name, grade; validation; natural name order |
| `StudentManager.java` | ArrayList CRUD + sorting methods |
| `StudentManagerDemo.java` | Console demonstration / manual trace |
| `StudentManagerTest.java` | 33 automated checks (no JUnit needed) |
| `RUN_OUTPUT.txt` | Saved console output from both programs |
| `Lab_06_StudentManager_Report.docx` | Submission-ready report with trace, tests, code, and viva answer |

## Compile and run

From this folder:

```bash
javac *.java
java StudentManagerDemo
java StudentManagerTest
```

Expected test summary: `RESULT: 33 passed, 0 failed`

## Required methods

```java
public boolean addStudent(Student student)
public Student findById(String id)
public boolean updateGrade(String id, double grade)
public boolean removeById(String id)
public void displayAll()
public void sortByName()
public void sortByGrade()
```

`addStudent`, `updateGrade`, and `removeById` return a boolean so the caller can
tell whether the operation succeeded. `findById` returns `null` when no record
matches.

## Data-structure visualization

`ArrayList<Student>` uses a resizable array of **references**:

```text
ArrayList object
  elementData ──> [ ref0 ][ ref1 ][ ref2 ][ ref3 ][ ref4 ][ null ][ null ] ...
                     │       │       │       │       │
                     ▼       ▼       ▼       ▼       ▼
                  Student Student Student Student Student
size = 5
```

- `get(index)` is O(1): the reference is read directly from the array slot.
- Adding at the end is amortized O(1); occasionally the array is resized and copied.
- Inserting/removing in the middle is O(n) because later references shift.
- `findById` is O(n) because the list is searched from index 0.
- `Collections.sort` is O(n log n) and is stable.

## Manual trace

### After adding six students

| Index | ID | Name | Grade |
|---:|---|---|---:|
| 0 | S-1001 | Maria Santos | 88.50 |
| 1 | S-1002 | Aaron Reyes | 91.00 |
| 2 | S-1003 | Bea Cruz | 88.50 |
| 3 | S-1004 | Carlo Dela Cruz | 91.00 |
| 4 | S-1005 | Dana Lim | 79.00 |
| 5 | S-1006 | Aaron Reyes | 91.00 |

Adding `S-1003` again returns `false`; the list is unchanged.

### After `updateGrade("S-1001", 95.0)`

| Index | ID | Name | Grade |
|---:|---|---|---:|
| 0 | S-1001 | Maria Santos | **95.00** |
| 1 | S-1002 | Aaron Reyes | 91.00 |
| 2 | S-1003 | Bea Cruz | 88.50 |
| 3 | S-1004 | Carlo Dela Cruz | 91.00 |
| 4 | S-1005 | Dana Lim | 79.00 |
| 5 | S-1006 | Aaron Reyes | 91.00 |

The `Student` object is found by ID and mutated with `setGrade`; no element moves.

### After `removeById("S-1005")`

| Index | ID | Name | Grade |
|---:|---|---|---:|
| 0 | S-1001 | Maria Santos | 95.00 |
| 1 | S-1002 | Aaron Reyes | 91.00 |
| 2 | S-1003 | Bea Cruz | 88.50 |
| 3 | S-1004 | Carlo Dela Cruz | 91.00 |
| 4 | S-1006 | Aaron Reyes | 91.00 |

`S-1006` shifts from index 5 to index 4, showing why removal is O(n).

### After `sortByGrade()` — high to low, then name, then ID

| Index | ID | Name | Grade |
|---:|---|---|---:|
| 0 | S-1001 | Maria Santos | 95.00 |
| 1 | S-1002 | Aaron Reyes | 91.00 |
| 2 | S-1006 | Aaron Reyes | 91.00 |
| 3 | S-1004 | Carlo Dela Cruz | 91.00 |
| 4 | S-1003 | Bea Cruz | 88.50 |

The three 91.00 records are ordered by name (`Aaron`, `Aaron`, `Carlo`), then by
ID (`S-1002` before `S-1006`).

### After `sortByName()`

| Index | ID | Name | Grade |
|---:|---|---|---:|
| 0 | S-1002 | Aaron Reyes | 91.00 |
| 1 | S-1006 | Aaron Reyes | 91.00 |
| 2 | S-1003 | Bea Cruz | 88.50 |
| 3 | S-1004 | Carlo Dela Cruz | 91.00 |
| 4 | S-1001 | Maria Santos | 95.00 |

Equal names are broken by ID, so the result is deterministic.

## Test-evidence table

| # | Test case | Input / action | Expected | Actual |
|---:|---|---|---|---|
| 1 | Add six students | `addStudent` × 6 | `true`, size 6 | PASS |
| 2 | Duplicate ID | add `S-1003` again | `false`, size stays 6 | PASS |
| 3 | Find existing ID | `findById("S-1003")` | Bea Cruz record | PASS |
| 4 | Find missing ID | `findById(" s-9999 ")` | `null` | PASS |
| 5 | Update existing | `updateGrade("S-1001", 95.0)` | `true`, grade 95.0 | PASS |
| 6 | Update missing | `updateGrade("S-9999", 90.0)` | `false` | PASS |
| 7 | Remove existing | `removeById("S-1005")` | `true`, size 5 | PASS |
| 8 | Remove missing | `removeById("S-9999")` | `false` | PASS |
| 9 | Sort by name | `sortByName()` | Aaron, Aaron, Bea, Carlo, Maria | PASS |
| 10 | Sort by grade | `sortByGrade()` | Maria 95; 91s tie-broken correctly | PASS |
| 11 | Equal grades | three students at 91.0 | name then ID order | PASS |
| 12 | Equal names | two `Aaron Reyes` records | ID order | PASS |
| 13 | Grade below range | `updateGrade("S-1001", -5)` | `IllegalArgumentException` | PASS |
| 14 | Grade above range | `new Student(..., 101)` | `IllegalArgumentException` | PASS |
| 15 | NaN grade | `updateGrade("S-1001", NaN)` | `IllegalArgumentException` | PASS |
| 16 | Null student | `addStudent(null)` | `IllegalArgumentException` | PASS |
| 17 | Blank ID | `new Student("  ", ...)` | `IllegalArgumentException` | PASS |
| 18 | Null/blank search | `findById(null)`, `findById("  ")` | `null` / `null` | PASS |
| 19 | Read-only view | `getStudents().clear()` | `UnsupportedOperationException` | PASS |
| 20 | Full automated suite | `java StudentManagerTest` | 33 passed, 0 failed | PASS |

## Algorithm (pseudocode)

```text
addStudent(s):
    if s is null: reject
    if findById(s.id) is not null: return false
    append s to the ArrayList
    return true

findById(id):
    if id is null or blank: return null
    for each student in ArrayList:
        if student.id equals id (ignore case): return student
    return null

updateGrade(id, grade):
    student = findById(id)
    if student is null: return false
    if grade is outside 0..100: reject
    student.grade = grade
    return true

removeById(id):
    find index of matching student
    if not found: return false
    remove that index (later elements shift left)
    return true

sortByName():
    Collections.sort(list)         // Student.compareTo: name, then ID

sortByGrade():
    sort by grade descending
    then by name ascending
    then by ID ascending
```

## Viva answer

`ArrayList` stores references in a backing array. `get(index)` can calculate the
address of that slot directly, so it takes constant time, **O(1)**. Inserting in
the middle requires opening a gap: every element from that index to the end must
shift right by one, which is **O(n)** in the worst case (inserting at index 0).
Removing from the middle has the same shifting cost. The list is fast for random
access and appending, but slower for middle insertion/removal than a linked list.

## AI-use declaration (edit to match your actual session)

- **Instructor-approved model/tool:** [model name] via OpenCode
- **Prompt 1:** “Act as a Java tutor. Help me design pseudocode for ArrayList for
  Object Data Storage. Do not write full code until I explain the algorithm back
  to you.”
- **Prompt 2:** [your follow-up prompt about CRUD / sorting / edge cases]
- **AI suggestions adopted:** `ArrayList<Student>`, linear `findById`, duplicate-ID
  rejection, `Collections.sort` with `Comparator`, tie-breakers by name and ID.
- **AI suggestions corrected or rejected:** [state any change you made, e.g. changed
  grade sort to descending, added validation, fixed a duplicate check].
- **Verification:** compiled with `javac`; `StudentManagerTest` reports 33 passed,
  0 failed; manual trace above; every method explained in the viva section.

> Academic integrity note: replace the bracketed placeholders with your real
> prompt log and be ready to explain every line you submit.
