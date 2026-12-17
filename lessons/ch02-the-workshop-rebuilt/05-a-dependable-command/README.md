# L2.5 — A dependable command

Run the generator as a command that reports success or failure through its exit code and can replay any random board from its seed.

<!-- A5–A6 are titles only; their files are written when you reach them. A6 is a seed lesson: no shape contract, and its harness example is written only after you approve a short description of it. -->

| # | Assignment                                             | Goal                                                                                                                  | Min | Done |
|---|--------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|-----|------|
| 1 | [A command you can call](A1-a-command-you-can-call.md) | Move the work into `GriddlerCommand.run`; `Main` only calls `System.exit` with its status.                            | 40  | ☑    |
| 2 | [Exit codes and diagnostics](A2-exit-codes-and-diagnostics.md) | Print by default, save only with `--out`, and exit 0, 1, or 2 as the capstone says.                                   | 40  | ☑    |
| 3 | [Seeds you can replay](A3-seeds-you-can-replay.md) | Parse `--seed <n>` into the record's `seed`, report it on stderr, replay a board, and let `-r` come before other flags. | 60  | ☑    |
| 4 | [One flow test](A4-one-flow-test.md)     | Test `run` from arguments to output: a hand-written no-flags board, and a `--seed` replay.     | 60  | ☐    |
| 5 | Close out 2.3                            | Answer the carried-over [2.3 close-out questions 1–4](../03-the-three-packages.md#close-out). | 30  | ☐    |
| 6 | A look at a subprocess test *(optional)* | Copy in a given harness, change one thing, and answer why/how questions.                      | 45  | ☐    |

Behavior this lesson must deliver: see the [capstone](../CAPSTONE.md).

Later: a `--help` flag, and packaging the command as an executable JAR.

## Shape at end of lesson

```java
// tools.GriddlerCommand
public final class GriddlerCommand {
    public static int run(String[] args, PrintStream out, PrintStream err)
}

// tools.CLIParser (the record gains a seed)
public record ParsedArgs(Optional<Path> outPath, int size, boolean randomize, OptionalLong seed)
```
