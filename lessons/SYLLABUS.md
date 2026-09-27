# Griddlers — Course Map

Chapters 2–14 build a Nonogram engine, a terminal game, and an installable browser client in Java, continuing from Chapter 1 (the Job Application Tracker).

| Ch | Title                                               | Goal                                                                                           | Status |
|----|-----------------------------------------------------|------------------------------------------------------------------------------------------------|--------|
| 2  | [The Workshop](ch02-the-workshop-rebuilt/README.md) | Reproduce the Chapter 1 toolchain, establish the grid and clues, then make the CLI dependable. | Open   |
| 3  | Seeing the Board                                    | Grow the terminal presentation from Chapter 2's board printer.                                 | ☐     |
| 4  | Clues                                               | Get solution-derived clues ready for solver work.                                              | ☐     |
| 5  | Brute-force solver                                  | Enumerate every valid placement for one line and intersect them.                               | ☐     |
| 6  | Propagation                                         | Run the line solver over rows and columns until nothing changes.                               | ☐     |
| 7  | Generation                                          | Random fill, derive clues, propagate, keep only what solves; seeded.                           | ☐     |
| 8  | Terminal game                                       | Play a generated puzzle to completion with moves, undo, and hints.                             | ☐     |
| 9  | JSON on disk                                        | Emit puzzles as readable JSON, with a round-trip test.                                         | ☐     |
| 10 | Web grid                                            | Play the board in a browser from one HTML file.                                                | ☐     |
| 11 | Touch input                                         | Pointer events, drag-painting with axis lock, stroke-level undo.                               | ☐     |
| 12 | Persistence                                         | `localStorage` saves, timer, crosshair, auto-cross, and hints.                                 | ☐     |
| 13 | PWA deploy                                          | Manifest and service worker, deployed and installed to a home screen.                          | ☐     |
| 14 | DP solver                                           | Rewrite the line solver as dynamic programming, proven against Chapter 5.                      | ☐     |

Lessons run Chapter > Lesson > Assignment; see [`_template/`](_template/). New terms go in the [glossary](GLOSSARY.md), and the agent rules are in [`.agents/CONTEXT.md`](../.agents/CONTEXT.md).
