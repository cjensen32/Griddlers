# The handoff from 2.3 to 2.4

[Lesson 2.3](../../03-the-three-packages.md) owns the remaining checklist and close-out questions. [Lesson 2.4](../../04-the-end-to-end-harness.md) owns the next assignment. This note explains the evidence behind their boundary; it is not another task list or commit sequence.

## What the current checkout demonstrates

Reviewed on 2026-09-23: `Griddler` owns a rectangular grid, the engine derives clues and renders strings, and `CLIParser` handles command arguments. `Main` composes them and writes the rendered board directly. The `TerminalGriddler` wrapper and its tests have been removed.

A real run with an explicit destination containing spaces saved exactly the bytes printed to stdout. Supplying `--out` no longer creates an unused temporary directory. Both facts retire work from the previous handoff.

The fresh `mvn -B verify` run reached 113 tests: two failures and three errors, all in `CLIParserTest`. The failures compare stale expected diagnostics; the errors pass successful parse-result objects to an error-message parameter. Spotless and Checkstyle passed. The failed test phase prevented a fresh coverage-gate result, so the old 126-test green report is not today's baseline.

## Why the remaining work is split here

The existing unit tests are the end of 03. Their maintenance includes shared writable fixtures, stale names, duplicate cases, evidence for copying at both boundaries, and guards that current fixtures do not reach. Revisit whether record tests exercise a meaningful contract: unequal values do not have to have unequal hash codes, and comparing class objects does not exercise a record instance's equality. The lesson's own Part 3 is the place to track that work.

The first flow test moves to 04 with the application boundary it will exercise. Current full-render tests pass blank gutters; they cannot prove that real clue derivation, rendering, and saving agree. A flow test should call the same application boundary as `Main`, rather than assemble a second version of the workflow inside the test.

The process boundary also belongs to 04. Invalid arguments currently print an error but exit `0`; a failed write emits a stack trace and no board; a default run saves to an unreported temporary destination. Lesson 04's contract describes the replacement behavior. None is claimed to have been implemented by this documentation refit.

## What stays settled

Rendering has one home in `GriddlerEngine` and returns a string. The model accepts rectangles; the current CLI requests squares. Neither fact demands another refactor for the handoff.

The engine already accepts a random generator and its tests exercise seeds. Exposing a seed at the CLI is the next lesson's feature. Do not confuse a repeatable sequence with a guarantee that different seeds produce different boards, or that changing the generation algorithm preserves old boards.

`UNKNOWN` remains reachable from model/test fixtures rather than generators. A finished binary solution, a player's unknown cell, and a cell marked empty represent different things, but introducing a player-board type is deferred. Neither lesson requires gameplay or guarantees uniquely solvable generated puzzles.

## How to read the test evidence

A green unit suite would establish the parts; it would not establish real process status, classpath handling, or packaging. Equally, a subprocess mismatch is an expensive way to discover that correct parts were wired together incorrectly. The order in 04 is therefore application boundary, seeded flow, harness, and process/artifact verification.

Coverage remains evidence about executed code, not a substitute for a behavior assertion. The existing `Main` exclusion is an interim limitation until 04 reduces `Main` to a process adapter and places application behavior under in-process tests.

For techniques, use [test shapes](../test-shapes.md), [changing code](../changing-code.md), and the [testing standards](../../../TESTING_STANDARDS.md). The learner owns every implementation and test, and each completed part ends green and with their commit. There is no prescribed list of commit subjects in this note.
