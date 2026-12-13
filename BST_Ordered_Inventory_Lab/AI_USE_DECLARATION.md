# AI Use Declaration — Ordered Inventory Index

**Course:** CpE 211  
**Lab:** Module 1 — Ordered Inventory Index

## Tool used

OpenCode coding agent (Big Pickle model) in the OpenCode desktop harness.

## How the agent was used

- Extracted the technical contract and question structure from the lab `.docx`.
- Suggested the `minNode` helper and explained the two-child successor pointer repair.
- Suggested the range-search pruning conditions.
- Helped scaffold the dependency-free test runner and the report layout.

## Human review / verification

- The student-authored test was written before the `src/` implementation.
- The tests were run against TODO stubs first and recorded as failing
  (`evidence/01_test_before_build.txt`).
- Every source file was compiled and reviewed; the implementation was then tested
  (`evidence/02_test_after_build.txt`).
- A 20,000-operation randomized comparison against `java.util.TreeMap` passed
  (`evidence/04_randomized_property_test.txt`).
- The lack of balancing is disclosed as a limitation, not hidden by the agent.
- The student should be able to explain and modify `put`, `get`, `rangeSearch`,
  `delete`, `deleteMin`, and the height convention without the agent.
