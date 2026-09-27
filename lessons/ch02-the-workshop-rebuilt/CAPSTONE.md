# Chapter 2 Capstone

Behavior only: commands in, output out. How the code is shaped is pinned by each lesson's README, never here.

## The command

- [ ] No flags: the deterministic 4x4 board and its clues on stdout, nothing on stderr, exit 0, and no file or directory created.
- [ ] `--out <file>`: the board on stdout, the same text saved to that file as UTF-8, the destination named on stderr, and exit 0.
- [ ] A save that fails (for example, a missing parent directory): the board still on stdout, a short diagnostic on stderr and no stack trace, and exit 1.
- [ ] Invalid arguments: nothing on stdout, no file written, a diagnostic on stderr, and exit 2.
- [ ] `--seed <n>`: the same size and seed print the same board every run, and the seed is reported on stderr.
- [ ] `--random` with no seed: a seed is chosen and reported on stderr, and passing it back with `--seed` and the same size prints the same board.
- [ ] The existing flags and their short forms still work, and so do sizes 1 through 50.

## The build

- [ ] `mvn verify` runs the tests, Checkstyle, Spotless, and JaCoCo, and fails when any of them fails.
- [ ] A deliberately failing test fails the build.
- [ ] A forbidden import in `engine` (for example, from `tools`) fails the build.
