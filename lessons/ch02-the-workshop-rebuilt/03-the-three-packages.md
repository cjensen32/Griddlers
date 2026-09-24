# 2.3 — The three packages

End goal is to establish the grid, clue derivation, and rendering in `model` and `engine`, so the CLI has a tested foundation to build on.

**Where you are:** Parts 1 and 2 produced a working board with clues, a separate argument parser, and an enforced package boundary. Part 3 closes the existing unit tests and understanding questions; lesson 2.4 owns the application workflow, seeds, output/error behavior, and broader tests.

The checked boxes in Parts 1 and 2 record earlier checkpoints, not a claim that the current working tree is green. The review on 2026-09-23 ran 113 tests with two failures and three errors, all in the unfinished `CLIParserTest`; Spotless and Checkstyle passed, and the build stopped before checking coverage. Go straight to [Part 3](#part-3--finish-the-foundation) for the single current close-out checklist.

Each part ends with its relevant tests and `mvn -B verify` green, then the learner's work committed. The dependency direction remains `tools -> engine -> model`; `Main` is the composition root above those packages.

## Reach for

| Resource                                                                                             | What it's for                                                         |
|------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------|
| [`resources/l03/the-refit-handoff.md`](resources/l03/the-refit-handoff.md)                           | Evidence behind the remaining work and the boundary between 03 and 04 |
| [`resources/test-shapes.md`](resources/test-shapes.md)                                               | Test shape and meaningful behavior checks                             |
| [`resources/changing-code.md`](resources/changing-code.md)                                           | Reading failures and moving working code                              |
| [`TESTING_STANDARDS.md`](../TESTING_STANDARDS.md)                                                    | Test tiers, fixture ownership, and maintenance                        |
| [`ImportControl`](https://checkstyle.org/checks/imports/importcontrol.html)                          | Node matching and dependency boundaries                               |
| [`jacoco:check`](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html)                            | Coverage rules and exclusions                                         |
| [JUnit 5.11.3 guide](https://docs.junit.org/5.11.3/user-guide/index.html)                            | Parameterized arguments and temporary directories                     |
| [`java.util.List`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html) | Copies, mutability, and collection contracts                          |

## Part 1 — a grid you can see

### The work

1. [x] **Create `model/Cell.java`.**
   1. Three constants: `FILLED`, `EMPTY`, `UNKNOWN`.
   2. Each carries the glyph it renders as.
2. [x] **Reshape `Griddler` into a grid.**
   1. **Add** `List<List<Cell>>` and the dimensions the grid needs. *(Built as two: `width` and `height`.)*
   2. **Remove** `UUID` and `Long size`.
   3. Reject an empty or ragged shape.
   4. Copy on the way in and out.
   5. *(landed early)* Rectangles are accepted, not only squares. That was close-out question 7's decision, made here rather than in 2.5.
3. [x] **Build a deterministic 4x4.**
   1. The same grid on every run.
   2. **Remove** the `engineName` placeholder.
4. [x] **Render the grid to a string.**
   1. `#` filled, `.` empty, `x` unknown.
   2. Return the string rather than print it.
5. [x] **Print and save it from `tools`.**
   1. At this checkpoint, `TerminalGriddler` wrote to a supplied `Path` and `Main` printed.
   2. The wrapper has since been removed; `Main` now writes directly. Its old constructor and test requirements are retired.
   3. The user-facing save-failure contract and its evidence belong to lesson 2.4.
6. [x] *(optional)* **Watch the rule bite.**
   1. Reach across the boundary in `GriddlerEngine`.
   2. Run `mvn -B checkstyle:check`, read it, revert.

### Recorded checkpoint evidence

- [x] `Main` prints a grid to the terminal, and from Part 2 onward that grid carries its clue gutters
- [x] the renderer maps `#` to filled, `.` to empty and `x` to unknown, and a tier 1 test pins all three
- [x] the same text is written to a file, and two runs produce identical bytes
- [x] the rendered text comes back from a method that returns it, so a test reads it without capturing stdout
- [x] no class under `engine/` or `model/` names `System`, a file, a socket, or a stream
- [x] every class you added has a tier 1 test mirroring its package, per `lessons/TESTING_STANDARDS.md`
- [x] `mvn -B verify` is green and the coverage rule passes — `LINE` and `BRANCH`, both `0.9` at the recorded checkpoint
- [x] Part 1's work is committed, and `git status` is clean after it

## Part 2 — a nonogram

A grid is not yet a nonogram. The puzzle is the clues: for each row and each column, the lengths of the filled runs, in order. `##.#` is `2 1`. An empty row is one clue of `0`, or an empty list — that is your call, and the test you write for it is where you make the call stick.

*You made it: `deriveClueList` returns an empty list, and `cluesDerivesLineClues` holds the case that pins it.*

### The design that landed

One renderer remains in `GriddlerEngine`. It returns a string; clue derivation remains separate, and `Main` performs I/O. Returning text does not violate the engine's I/O boundary. Revisit presentation separation when another presentation actually needs it.

### The work

1. [x] **Derive the row clues.**
2. [x] **Derive the column clues.**
3. [x] **Add clue gutters to the render.**
   1. Column clues above, row clues to the left.
4. [x] **Take a size argument in `Main`.**
   1. `-s 10` renders a 10x10, not only the 4x4.
5. [x] **Green the build before you move anything.**
   1. The unused import first, then what the plain-render test is for.
6. [x] **Render unequal clue counts.**
   1. Rows with different clue counts are the ordinary case, not the edge.
7. [x] **Settle where rendering lives, and leave `Main` printing.**
   1. [x] `Main` prints the string it holds, rather than reading the file back.
   2. [x] One render path, in one place, named for what it does (in `GriddlerEngine`).
   3. [x] `engine` keeps the clue derivation for later solver work.
   4. [x] Clues read toward the grid — bottom-aligned above it, right-aligned beside it.
8. [x] **Move argument parsing out of the composition root.**
   1. [x] It landed in `tools`, which pulls 2.4's question about the `Main` exclusion forward.
   2. Output policy moves to lesson 2.4. Creating an unused temporary directory when `--out` is supplied is already fixed.

### Recorded checkpoint evidence

- [x] `GriddlerEngine` returns row clues and column clues for any grid it builds
- [x] the rendered output shows both gutters, and a hand-checked 4x4 matches what you expected
- [x] `Main` accepts a size argument and `10` prints a 10x10
- [x] a tier 1 test covers an empty row, a fully filled row, and a row with two separated runs
- [x] the clue methods are covered by assertions on returned values, not by a test that only runs them
- [x] a grid whose rows carry different clue counts renders instead of throwing, and a tier 1 test holds that grid
- [x] every class you moved or extracted meets the same coverage gate as the rest, or the POM says in one line why it does not
- [x] rendering has one home and one path, and you can say in one sentence why returning text allows that home to remain in `engine`
- [x] `mvn -B verify` is green and the coverage rule (`LINE` and `BRANCH`, both `0.9`) still passes
- [x] Part 2's work is committed, and `git status` is clean after it

## Part 3 — finish the foundation

### The work

1. **Finish the parser tests.** Separate successful parse cases from rejected arguments and check each case's expected value against its purpose.
2. **Complete the existing unit-test evidence.** Review the later null-row guard, the lower size boundary, and copying on input and output; cover behavior rather than chasing a percentage.
3. **Maintain the tests you already own.** Remove shared writable static fixtures, obsolete helpers, and redundant cases; make names and visibility consistent with the current classes.
4. **Close the understanding questions.** Answer the active questions below and revisit the marked journal definitions. No new CLI feature is required here.

### Must be true

- [x] `CLIParserTest` has passing success and rejection cases, with no parameter-conversion errors or stale expected diagnostics
- [ ] model and parser guards have evidence for a null row after the first row and a size below the permitted minimum
- [ ] the grid's copying contract is proved on input and output, including the distinction between an unmodifiable outer snapshot and detached mutable rows
- [ ] the existing suite has no shared writable static fixtures or obsolete helpers, and its names describe the behavior actually exercised
- [ ] active close-out questions 1–4 are answered or corrected, and the journal's marked 2.3 definitions have been revisited by the learner
- [ ] `mvn -B verify` passes, including the existing `LINE` and `BRANCH` thresholds of `0.9`; the current `Main` exclusion is recorded as temporary pending 2.4's application boundary
- [ ] the learner's lesson work is committed and the final working-tree state is reviewed before lesson 2.3 is marked green

### Handoff to 2.4

Open [The end-to-end harness](04-the-end-to-end-harness.md) after Part 3 closes. It starts with the model, engine, and parser you already have; it does not ask you to rebuild them.

| Work formerly assigned here                                                 | Where it now belongs                                     |
|-----------------------------------------------------------------------------|----------------------------------------------------------|
| Callable application workflow and the first tier 2 flow test                | 2.4 Parts 1–2, before the process tests                  |
| Print-only defaults, explicit saving, diagnostics, and exit codes           | 2.4 Part 1                                               |
| Caller-supplied seeds and replaying a random board                          | 2.4 Part 2                                               |
| Real JVM execution, coverage rationale, and executable JAR                  | 2.4 Parts 3–4                                            |
| Player state, `UNKNOWN` versus a marked empty cell, and solver presentation | Deferred design work; no new state or generator behavior |

`Cell.UNKNOWN` remains a model state exercised by fixtures; neither current generator produces it. That limitation is recorded here rather than turned into a requirement to add gameplay. The existing rectangular model and square CLI can also coexist without adding a rectangular CLI in this handoff.

These are transfers and deferrals, not completed implementation. Lesson 2.3 remains current until reviewed and committed; lesson 2.4 remains written ahead.

## Close out

### Understanding — still part of 03

Your answer text is preserved below. Update it yourself where a note identifies a gap.

1. Why may `Main` import `tools` when `engine` may not?

  A.

  **Review note:** Explain the composition root's permanent job, rather than describing a temporary exception for unfinished code.

2. `import-control.xml` declares the three subpackages before the root's `<file>` block. What breaks if you swap that order?

  A.

  **Review note:** Distinguish valid XML from the order in which nodes claim a test file. The earlier experiment concerned node precedence, not a prohibition on interleaving `file` and `subpackage` elements.

3. The engine cannot open a file. Name one thing that buys your test suite.

  A. engine not being allowed to use I/O, Files, and Net alllows the subpackage to focus on the core generation of the Nonograms/Cells which makes the tests purely about testing the generation, and not about delivery/distribution/consumption, just about generation (and printing)

  **Review note:** Revisit the final parenthesis: the engine returns text; the application prints it.

4. You removed `UUID` from `Griddler`. What would keeping it have cost the test you wrote in Part 1?

  A. UUID would have made the testing comparisons non-deterministic because UUID is randomly generated, and the way it was held meant generating a new one every time a new instance was made, making it impossible to compare them easily.

  **Review note:** Distinguish a randomly generated field from object identity and value equality. Keeping an identifier does not make equality impossible; explain which observations would become nondeterministic.

### Planning — settled or deferred at the handoff

The original answer fields remain below as your record. The planning notes record the agreed scope; these are not additional unanswered gates for lesson 03.

5. Should 2.4 assert a fixed command's output or add an interactive session?

  A.

  **Settled 2026-09-23:** Build a dependable one-shot CLI, with both default and seeded behavior. Interactive sessions are outside 2.4.

6. Keep ASCII through Chapter 2 or pull Unicode forward?

  A.

  **Handoff default:** Keep ASCII in the application. The harness's learner-written fixtures prove UTF-8 independently of the renderer's glyph choices.

7. Does the existing rectangular model require a rectangular CLI now?

  A.

  **Deferred:** `Griddler` already accepts rectangles. Keep the existing square CLI and generator interfaces through 2.4; no constructor change or new dimension flag is required here.

8. Does the distinction between a solution and a player's unfinished board need resolving now?

  A. the `Cell.UNKNOWN` status is there as a player marker status, not really important for the backend "solved" puzzles, but inclued for the states that cells can be in on a player Nonogram grid (player note value). I believe that a solved nonogram grid will consist of only the first two `Cell` values (`EMPTY` and `FILLED`) but explain if not or why it might be useful to have more?

  **Deferred:** A completed solution uses filled and empty cells. A player's unknown cell and a cell marked empty express different knowledge; how that knowledge and presentation are represented is later design work. Current clue derivation treats non-filled cells as gaps, so it is not proof that an unfinished player board is a valid solution.

### Your request about seeds

**[!?] On another note, we probably should have a lesson (either directly after this one or before the capstone) that goes over how to have "Seeded randomness" so that if I give a certain ID or Key or Hash, it will produce the same result. I don't quite get what exactly it will take/cost/change but I want to learn how (for the end product) we would be able to "seed" the nonogram.**

**Assigned to 2.4 Part 2:** The engine already accepts a `Random`, and tests exercise supplied seeds. The next lesson brings that capability to the caller and records enough information to replay a run. The same seed requires the same size and generation algorithm to reproduce a board; this is not a promise that future algorithms produce identical puzzles.
