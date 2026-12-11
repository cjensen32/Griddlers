# L2.4 — Test triage

Cut your test suite to the tests that would catch a real mistake, each named for what it checks, with the build still green.

<!-- Purely subtractive lesson: no "Shape at end of lesson". A2–A5 are titles only; their files are written when you reach them. -->

| # | Assignment                                                 | Goal                                                                                                            | Min | Done |
|---|------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------|-----|------|
| 1 | [Anatomy of a test worth keeping](A1-anatomy-of-a-test.md) | Learn what makes a test worth keeping, and triage `CellTest` and `CLIParserTest`.                               | 40  | X    |
| 2 | One grid, one test per rule                                | Triage `GriddlerTest`: merge duplicates, trim bounds rows, flatten `@Nested`.                                   | 35  | X    |
| 3 | Tests that can't fail                                      | Triage `GutterTest`: stop testing generated record code, and fix the copy test that can't catch a shallow copy. | 40  | X    |
| 4 | Seeds and clues                                            | Triage part 1 of `GriddlerEngineTest` (cells and clues), including its shared static fixture.                   | 35  | X    |
| 5 | One golden, many targeted                                  | Triage part 2 of `GriddlerEngineTest` (rendering): keep one golden per output shape.                            | 40  | X    |

Done 2026-12-11, in about 3–4 hours (planned 3 h 10 min).

Work from the [audit](audit.md) (one row per test). The rules behind it are in the [keep list](keep-list.md).
