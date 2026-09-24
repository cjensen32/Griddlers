# 2.4 — The end-to-end harness

End goal is to make `Main` and `tools` a dependable, reproducible command and add a reusable JVM harness in the test tree, so the program works outside the IDE and its process behavior stays tested.

Start after [lesson 2.3's handoff](03-the-three-packages.md#handoff-to-24). You already have a grid model, generation, clue derivation, rendering, and a parser. This lesson gives that working foundation an application contract, a flow test, process tests, and an executable JAR.

Four checkpoints, each intended for a manageable sitting. Each ends with its relevant tests and `mvn -B verify` green, then one learner-owned commit. All implementation, fixtures, and tests are yours to write; this file specifies outcomes rather than providing solutions.

## Reach for

| Resource | What it's for |
|---|---|
| [`TESTING_STANDARDS.md`](../TESTING_STANDARDS.md) | Choose the narrowest useful test tier |
| [`resources/l04/the-harness-boundary.md`](resources/l04/the-harness-boundary.md) | Process pitfalls, required stress scenarios, and optional investigations |
| [`resources/changing-code.md`](resources/changing-code.md) | Extract a boundary without losing working behavior |
| [JUnit 5.11.3 guide](https://docs.junit.org/5.11.3/user-guide/index.html) | Parameterized cases, `@TempDir`, and exception assertions; test dependency only |
| [`java.util.Random`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Random.html) | Seeded sequences and their reproducibility guarantee |
| [`ProcessBuilder`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ProcessBuilder.html) | Argument lists, working directories, and separate streams |
| [`Process`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Process.html) | Java 21's `waitFor(long, TimeUnit)`, stream lifecycle, and `destroyForcibly` |
| [`System`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html) | Java location, classpath, and supported stream-encoding properties |
| [Surefire class loading](https://maven.apache.org/surefire/maven-surefire-plugin/examples/class-loading.html) | Discover the runtime test classpath without assuming its representation |
| [Surefire test discovery](https://maven.apache.org/surefire/maven-surefire-plugin/examples/inclusion-exclusion.html) | Keep helpers out of test discovery |
| [JaCoCo agent setup](https://www.jacoco.org/jacoco/trunk/doc/prepare-agent-mojo.html) | Which JVM receives instrumentation and what exclusions mean |
| [Maven Archiver](https://maven.apache.org/shared/maven-archiver/examples/classpath.html) | Executable-JAR manifest and the entry point |

## Part 1 — a dependable command

### The work

1. **Expose the application workflow in `tools`.** The same callable boundary used by `Main` accepts arguments and controlled output/error destinations and returns an exit status. `Main` connects the real process; narrower tests do not replace global streams or terminate their JVM.
2. **Make saving an explicit request.** Printing is the default; a file appears only when requested with `--out`.
3. **Give failures a useful contract.** Distinguish argument errors from save failures, and keep diagnostics separate from the board.
4. **Make usage discoverable.** Standalone `--help` and `-h` explain the command without generating a board or writing a file.

### Must be true

| Input or event | stdout | stderr | Exit and side effects |
|---|---|---|---|
| No flags | The existing deterministic 4×4 board and clues | Empty | `0`; no file or directory created |
| Valid `--out` | The complete board | A destination message | `0`; saved UTF-8 content matches the board |
| Save fails | The complete board is still available | A concise save diagnostic, not an uncaught stack trace | `1`; no success message |
| Invalid arguments | Empty | A useful argument diagnostic | `2`; no generation or file creation |
| Standalone `--help` or `-h` | Usage and supported options | Empty | `0`; no generation or file creation |

- [ ] tier 1 tests exercise the application boundary's success and error behavior through supplied destinations and returned statuses
- [ ] existing aliases, ASCII rendering, and sizes `1` through `50` still work; explicit destinations retain overwrite behavior, and a missing parent directory remains a save error
- [ ] file destinations containing spaces work, and tests leave their files inside owned temporary directories
- [ ] application logic is measured by the existing coverage rules; only a thin process adapter remains excluded, with its reason documented

Expected text is a regression contract, not a permanent freeze: change the expectation deliberately when the user-visible behavior changes. Do not recreate the deleted one-method file wrapper just to satisfy an old lesson.

## Part 2 — a board you can reproduce

### The work

1. **Accept a caller-supplied seed.** Extend the parsed-argument contract with an optional signed `long` seed; `--seed` selects random generation.
2. **Report the effective seed.** An unseeded `--random` run chooses a seed and reports it on stderr; a supplied seed is reported there too. The generated board depends on that value, its size, and the generation algorithm.
3. **Control randomness in narrower tests.** The source of an automatically selected seed can be controlled without depending on the clock or replacing global state.
4. **Prove the real application flow.** A tier 2 `*FlowTest` drives the same boundary `Main` calls, through parse → generate → clues → render → optional save.

### Must be true

- [ ] default generation stays alternating; `--seed` selects random generation, and a seed combined with explicit `--random false` is rejected regardless of their order
- [ ] valid signed-long seeds are accepted; missing, malformed, and out-of-range seed values are argument errors
- [ ] the same size and seed reproduce the same board, and the reported seed from an automatically seeded run reproduces that run
- [ ] the flow test includes an independently checked expected board with actual clue gutters, and saved content agrees with stdout
- [ ] the expectation is not computed by calling the production renderer or clue derivation; different seeds are not assumed always to produce different boards

The engine already accepts a `Random`; build on that seam. Reproducibility is scoped to the same generation algorithm. Random filling and clue derivation do not yet guarantee a uniquely solvable puzzle.

## Part 3 — a harness that finishes

### The work

1. **Define a reusable launch boundary.** The harness accepts a main-class name, an argument list, stdin, a working directory, and a timeout; a completed run returns exit code and separate UTF-8 stdout and stderr.
2. **Discover the Java runtime and classpath.** Use the running test environment, not a hardcoded installation or `target/classes`. Keep argument boundaries intact, including paths with spaces.
3. **Bound the entire execution.** Input delivery, output collection, waiting, and cleanup must not leave the calling test blocked indefinitely. EOF follows supplied input, including empty input.
4. **Keep evidence for infrastructure failures.** Write test-only helper mains and harness regression tests for the scenarios in the supporting guide. Retain these learner-written helpers; they are different from disposable style-violation probes.

### Must be true

- [ ] the harness lives in the test tree's `tools` package, contains no assertions, and its helper filename is not discovered as a test
- [ ] a completed nonzero exit is returned normally; launch, I/O, and timeout failures are distinguished with diagnostic exceptions
- [ ] UTF-8 is explicit at both ends of the subprocess contract, and stdout/stderr remain separately observable
- [ ] large output on both streams completes with complete captured output; input reaches EOF; Unicode survives exactly
- [ ] a hanging child and a child that does not consume large supplied input each fail within a bounded interval, including cleanup
- [ ] timeout diagnostics identify the attempted launch and retain available output; no live child or blocked helper remains, and a following launch succeeds
- [ ] the existing package rules still pass, and no parent JVM arguments or JaCoCo agent options are copied wholesale into the child

Use fixtures for behavior this CLI does not have, such as reading stdin or deliberately hanging. Do not add those behaviors to the application for the harness's benefit. The detailed deadlock and encoding investigations are optional; bounded completion, stream separation, and UTF-8 are required.

## Part 4 — prove and ship the command

### The work

1. **Exercise `Main` in a real JVM.** One small `*ProcessTest` file uses the harness for seeded success with saving, an argument failure, and a save failure with the board preserved.
2. **Package an executable JAR.** The standard-library application launches with `java -jar`; no bundled dependency JAR or extra test runner is needed.
3. **Document how someone runs it.** The root README names Java 21 and gives build, help, redirection, explicit-save, and seed-replay examples.
4. **Try the artifact outside the checkout.** After `mvn -B clean verify`, launch the newly built JAR from an owned temporary directory, following the README.

### Must be true

- [ ] process tests assert exact stdout and the real process status for success, argument failure, and save failure, with stderr checked separately
- [ ] process tests verify the requested file and absence of unintended files; parser combinations remain covered at tier 1
- [ ] Surefire reports the process test and the test ladder contains both a flow test and a process test
- [ ] `mvn -B clean verify` passes the existing style, test, and coverage gates and builds the executable JAR
- [ ] the outside-checkout JAR demonstration proves help, print-only default behavior, saving, and replay of a reported seed
- [ ] new journal terms have learner-written definitions, the lesson work is committed, and temporary experiment files and processes are gone

Application coverage comes from unit and flow tests. The harness does not instrument the child: its job is evidence about startup, arguments, streams, files, and process termination. A documented thin-`Main` exclusion remains; the old Surefire exclusion of production `Main.java` has no role in test discovery. The packaged JAR smoke check is manual in this lesson; the automated main-class checks stay under Surefire.

## Close out

Answer from memory, one or two sentences each.

1. What does a flow test exercise that the current renderer tests with blank gutters do not?
2. Why can printing an error and returning from `main` report success to a shell?
3. Why does the same seed need the same size and algorithm to reproduce a board?
4. Why is a timeout around only `waitFor` insufficient when writing stdin or collecting output can block?
5. What information would merging stderr into stdout lose for this application?
6. What is different about launch failure, a completed nonzero exit, and timeout?
7. Why can a process test pass without increasing the parent JVM's coverage report?
8. What did running the packaged JAR outside the checkout prove that launching a class under Surefire did not?

For the next lesson: which real failure from this work belongs in the failure catalogue, and what visible evidence helped you identify it? Bring that observation back when 2.5 is written; no interactive session, solver, player-state redesign, or browser work is required here.
