# A1 — A command you can call (~40 min)

**Goal:** `Main` passes `GriddlerCommand.run`'s status to `System.exit`, and a bad argument ends the run with one line on stderr and no stack trace.

## Where you are

Most of the move is already done. `GriddlerCommand.run` holds the work, `Main` calls it, and the build is green. Two gaps remain:

1. **A bad argument crashes the command.** `--bogus` prints `error: Unknown argument at index: 0` and then a `NullPointerException` stack trace. The `catch` block reports the error, but the method keeps going with `parsed` still `null`.
2. **The status never leaves the program.** `run` returns `0`, and `Main` throws that number away.

You've also added the `seed` field to `ParsedArgs` early and updated the tests to match. Keep it. A3 fills it in.

## Learn

**An exit status** is the number a program hands back to whatever started it. `0` means success, and anything else means some kind of failure. The shell keeps the last one in `$?`:

```sh
java -cp target/classes com.connorjensen.griddlers.Main ; echo "exit=$?"
```

Scripts, CI, and tests read that number. They don't read the error text.

**Three ways a Java program ends, and the status each one gives:**

| How `main` ends                         | Status                  |
|-----------------------------------------|-------------------------|
| It returns normally                     | `0`                     |
| An exception escapes it                 | `1`, plus a stack trace |
| It calls `System.exit(n)`               | `n`                     |

`run` returns an `int`, so it can decide the status itself. `Main` only passes that number on.

**Why `assert` didn't save you.** Java skips `assert` lines unless you start it with `-ea`. Without `-ea`, line 28 does nothing, and line 29 throws the `NullPointerException`. With `-ea`, line 28 throws an `AssertionError` instead. Either way the program crashes, so `assert` can't stand in for real control flow.

**`return` inside a `catch`.** A `catch` block can end the method by returning a value. Code after the `try`/`catch` then runs only when parsing succeeded, so it can count on `parsed` not being `null`.

## Try

Build first with `mvn -q -B compile`. Then predict each line's output and `exit=` value before running it:

1. `java -cp target/classes com.connorjensen.griddlers.Main ; echo "exit=$?"`
2. `java -cp target/classes com.connorjensen.griddlers.Main --bogus ; echo "exit=$?"`
3. `java -ea -cp target/classes com.connorjensen.griddlers.Main --bogus ; echo "exit=$?"`

## Do

Two files: `src/main/java/com/connorjensen/griddlers/tools/GriddlerCommand.java` and `src/main/java/com/connorjensen/griddlers/Main.java`.

1. In `run`, have a parse failure print its one `error:` line to `err` and return `2`. That's the capstone's status for invalid arguments.
2. Delete the `assert` and the `= null`. Once the `catch` returns, the compiler can tell `parsed` is always set by the time it's used.
3. In `Main`, pass `run`'s return value to `System.exit`. You don't need the two local `PrintStream` variables.

**Leave for A2:** catching the `IOException` from a failed save, not writing a temp file when `--out` is missing, and naming the destination on stderr. `run` may still declare `throws IOException` for now.

## Done when

- [ ] `Main --bogus` prints one `error:` line, no stack trace, and `echo $?` shows `2`.
- [ ] `Main` with no flags still prints the 4x4 board, and `echo $?` shows `0`.
- [ ] `Main -s 5 -r` still prints a random 5x5 board.
- [ ] `GriddlerCommand` has no `assert` and no `= null`.
- [ ] `mvn -B verify` green and committed

## If stuck

1. Look at what `catch` does once it has printed the error, and where execution goes next.
2. Compare the old `Main.main`'s `catch` block (`git show HEAD:src/main/java/com/connorjensen/griddlers/Main.java`) with yours. One word went missing in the move.
3. `Main`'s body becomes one statement: `System.exit` wrapped around the `run` call.

## Answers

1. The 4x4 alternating board, then `exit=0`. `main` returned normally, and `run`'s `0` was thrown away, not used.
2. `error: Unknown argument at index: 0`, then a `NullPointerException` stack trace, then `exit=1`. An exception escaped `main`.
3. The same `error:` line, then an `AssertionError` stack trace from line 28, then `exit=1`. With `-ea` the `assert` runs, but it only changes which crash you get.
