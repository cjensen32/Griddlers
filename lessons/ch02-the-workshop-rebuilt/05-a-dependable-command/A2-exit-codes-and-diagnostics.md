# A2 — Exit codes and diagnostics (~40 min)

**Goal:** the command prints the board on every successful parse, saves a file only when given `--out`, puts messages on stderr, and exits 0, 1, or 2 as the [capstone](../CAPSTONE.md) says.

## Where you are

A1 gave you exit 2 for bad arguments. Two capstone rules still fail:

1. **Every run creates a file.** With no `--out`, `freshPath()` makes a new `Griddlers_…` folder in your temp directory. The capstone says that with no flags, no file or folder gets created.
2. **A failed save crashes the command.** `Main --out /nope/x.txt` prints no board, then a `NoSuchFileException` stack trace, and exits 1. The 1 is the right number, but you only get it because the program crashed.

## Learn

**Two output streams.** A command has two places to write text: **stdout** (`out`) for its result and **stderr** (`err`) for messages about the run. They both show up in your terminal, but the shell can send them to different places:

```sh
java -cp target/classes com.connorjensen.griddlers.Main --out board.txt 2>/dev/null   # only stdout: just the board
java -cp target/classes com.connorjensen.griddlers.Main --out board.txt  >/dev/null   # only stderr: just the messages
```

`2>` redirects stderr, and `>` redirects stdout. Sending something to `/dev/null` throws it away. Because of this split, someone can run `Main > board.txt` and get a clean board, with "saved to …" and error messages kept out of the file.

**The three statuses.**

| Status | Meaning                    | When                                                             |
|--------|----------------------------|------------------------------------------------------------------|
| `0`    | It worked                  | The board was printed, and saved if `--out` asked for it         |
| `1`    | It ran, but something failed | The board was printed, but the save failed                     |
| `2`    | You called it wrong        | The arguments didn't parse, so nothing was printed or saved      |

**Order matters.** The capstone says the board still prints when the save fails. So print first and save second. Then a failed save can't stop the board from appearing.

**Catching `IOException`.** You already catch `IllegalArgumentException` around `parse`. A failed save works the same way: wrap the `Files.writeString` call in a `try`, catch `IOException`, print one line to `err`, and return `1`. Once nothing in `run` lets an `IOException` escape, `run` no longer needs `throws IOException`, and neither does `Main.main`.

## Try

Build with `mvn -q -B compile`. For each command, predict what appears on stdout, what appears on stderr, and the `exit=` value. Then run it with `; echo "exit=$?"` on the end.

1. `java -cp target/classes com.connorjensen.griddlers.Main 2>/dev/null`
2. `java -cp target/classes com.connorjensen.griddlers.Main --out /nope/x.txt 2>/dev/null`
3. `java -cp target/classes com.connorjensen.griddlers.Main -s 0 >/dev/null`

## Do

One file: `src/main/java/com/connorjensen/griddlers/tools/GriddlerCommand.java`. Then a small cleanup in `Main.java`.

1. Print the board to `out` right after rendering it, before any saving.
2. Save only when `parsed.outPath()` holds a path. Delete `freshPath()`.
3. When the save works, print `saved to <path>` (or similar) to `err`.
4. When the save throws `IOException`, print one `error:` line to `err` that names the path, and return `1`.
5. Remove `throws IOException` from `run` and from `Main.main`, along with any imports that are now unused.

## Done when

- [ ] No flags: the board on stdout, nothing on stderr, `exit=0`, and no new `Griddlers_*` folder appears (`ls $TMPDIR | grep -c Griddlers_` doesn't change).
- [ ] `--out board.txt`: the board on stdout, the same text in `board.txt`, a `saved to` line on stderr, and `exit=0`.
- [ ] `--out /nope/x.txt`: the board on stdout, one `error:` line on stderr with no stack trace, and `exit=1`.
- [ ] `--bogus`: nothing on stdout, one `error:` line on stderr, and `exit=2`.
- [ ] Neither `run` nor `main` declares `throws IOException`.
- [ ] `mvn -B verify` green and committed

Optional cleanup of the folders older runs left behind: `rm -r "$TMPDIR"/Griddlers_*`.

## If stuck

1. Your `parse` `try`/`catch` already has the shape you need. The save gets the same shape, with a different exception and a different number.
2. `Optional` has `isPresent()` and `get()`, which you already use. You need an `if` here, not the `? :` that picked a fallback path.
3. `NoSuchFileException`'s message is just the path, so `e.getMessage()` alone reads oddly. Write your own words around it, for example `error: could not save to ` followed by the path.

## Answers

All three predict the code as it is now, before A2.

1. stdout: the 4x4 board. stderr: nothing (and nothing was hidden). `exit=0`. But a `Griddlers_*` folder was created, which the capstone forbids.
2. stdout: nothing, because the save runs before the print and crashes first. The stack trace went to stderr, which you hid. `exit=1`.
3. stdout: nothing (hidden, and nothing was printed anyway). stderr: `error: size has to be between 1 and 50`. `exit=2`. A1 already handles this case.
