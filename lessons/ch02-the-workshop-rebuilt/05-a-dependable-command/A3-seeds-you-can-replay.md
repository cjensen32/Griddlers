# A3 — Seeds you can replay (~60 min, two parts)

**Goal:** every random board reports its seed on stderr, `--seed <n>` prints that same board again, and `-r` works wherever it sits among the flags.

This assignment is longer than usual, so it comes in two parts with a commit after each. Part 1 is the parser and its tests. Part 2 is the command.

## Where you are

After A2, the command prints, saves, and exits correctly. Three capstone rules still fail:

1. **A random board can't be replayed.** `run` builds `new Random()` with no seed, so a board you liked is gone once it scrolls away.
2. **`--seed` doesn't exist.** `ParsedArgs` already has a `seed` field (you added it early), but `parse` always fills it with `OptionalLong.empty()`.
3. **`-r` swallows the next flag.** `-r -s 5` fails with `error: -r - value has to be true, false, or blank`, because `-r` treats whatever comes next as its value. Only `-s 5 -r` works. The capstone says the existing flags keep working, and flags shouldn't care what order they come in.

## Learn

### What a seed is

Paste this into `jshell` (type `jshell` in a terminal, then `/exit` to leave):

```java
String four(long seed) { var r = new java.util.Random(seed); return r.nextInt(2) + " " + r.nextInt(2) + " " + r.nextInt(2) + " " + r.nextInt(2); }
four(42)
four(42)
four(7)
```

`four(42)` gives the same answer both times. `four(7)` gives a different one.

`Random` isn't truly random. It's a formula that turns one starting number, the **seed**, into a long sequence of numbers that look random. The same seed always gives the same sequence. `new Random()` with no argument picks a seed for you from the clock, and it never tells you what that seed was. That's why you can't replay today's random boards.

Your engine already gets this right: `randomizeCells(size, random)` takes the `Random` as a parameter, and your engine tests pass `new Random(1L)` to get the same cells every time. A3 gives the command the same control the tests already have.

### The plan for a replayable command

1. If the user passed `--seed n`, use `n`.
2. Otherwise, if the board is random, pick a seed yourself: `new Random().nextLong()` gives you one.
3. Build the board with `new Random(seed)`, and print `seed: <n>` to `err`.

Now every random board shows the seed it came from, and passing that seed back with `--seed` (at the same size) rebuilds it. Picking the seed with unseeded `new Random()` is fine here, because it happens in `tools`. Only `engine` and `model` must stay free of unseeded randomness.

### Seeds can be negative

`nextLong()` returns any `long`, and half of those are negative, so step 2 will often print something like `seed: -4962768465676381896`. If `--seed` refused values starting with `-` (the way `--size` does), half the seeds you print couldn't be passed back. So `--seed` must accept negative numbers. `Long.parseLong("-7")` returns `-7` and is happy to do it.

### Reading a flag's value only when it's there

`-r` takes an *optional* value. Today it throws when the next word isn't `true` or `false`. It should leave that word alone instead, so the loop reads it as the next flag on its next pass. A value is optional exactly when "no value" is a normal case, not an error.

## Try

1. In the jshell snippet, would `four(42)` match itself if you ran it again tomorrow? On another computer?
2. After A3, which **existing** test in `CLIParserTest` should fail, and why is that failure good news?
3. `--seed 99999999999999999999` (twenty 9s): what should happen, and which exit code does it get?

## Do — Part 1: the parser (~30 min)

File: `src/main/java/com/connorjensen/griddlers/tools/CLIParser.java`, with tests in `src/test/java/com/connorjensen/griddlers/tools/CLIParserTest.java`.

1. Add a `--seed` case. It needs a value, and the value must parse with `Long.parseLong`. Don't reject a leading `-`. Store it in an `OptionalLong`, and pass that to `ParsedArgs` in place of `OptionalLong.empty()`.
2. Change `--random` / `-r` so it reads the next word only when that word is `true` or `false`, ignoring case. Any other word is left for the loop to handle as the next flag.
3. Tests, as rows in your existing parameterized tests:
   - Valid: `--seed 42`, a negative seed, `-r -s 5` (random at size 5), and `--seed 42` together with `-s 7`.
   - Errors: `--seed` with no value, and `--seed abc`.
   - Fix or replace the old `--random -false` row. Decide what that input should produce now, and pin the new message.
4. `mvn -B verify` green, then commit Part 1.

## Do — Part 2: the command (~30 min)

File: `src/main/java/com/connorjensen/griddlers/tools/GriddlerCommand.java`.

1. Make the board random when `--random` is on **or** a seed was given. `--seed 42` on its own should be enough to replay.
2. Work out the seed: the one the user gave, or a fresh one from `new Random().nextLong()`.
3. Build the cells with `new Random(seed)`, and print `seed: <n>` to `err`.
4. The deterministic board (no `-r`, no `--seed`) prints no seed line. The capstone wants nothing on stderr there.

Keep this small. If `run` is starting to feel long, a private helper such as `chooseSeed(parsed)` is fine, but don't feel you have to add one.

## Done when

- [ ] `-r -s 5` prints a random 5x5 board and a `seed:` line on stderr.
- [ ] Passing that seed back (`--seed <n> -s 5`) prints the identical board. Check it with `diff` (see hint 4).
- [ ] `--seed 42` prints the same board on every run.
- [ ] A negative seed printed by the command replays too.
- [ ] No flags: still the 4x4 alternating board, nothing on stderr, `exit=0`.
- [ ] `--seed`, `--seed abc`, and `--seed 99999999999999999999`: one `error:` line each, `exit=2`.
- [ ] Every short form still works: `-o`, `-s`, `-r`, `-r true`, `-r false`.
- [ ] Parser tests cover the new rows, and `mvn -B verify` is green.
- [ ] Two commits: Part 1 (parser) and Part 2 (command).

## If stuck

1. **`--seed` parsing:** your `--size` case is a near copy. Keep the "needs a value" check and the `try`/`catch` around the parse. Drop the leading `-` check and the 1–50 range.
2. **`-r` order:** look at the `else` branch that throws. What would happen if it simply did nothing?
3. **Seed choice:** `OptionalLong` has `isPresent()` and `getAsLong()`. It also has `orElseGet(...)`, which takes a lambda that runs only when the value is missing.
4. **Checking a replay:** save each run's board, then compare them:
   ```sh
   java -cp target/classes com.connorjensen.griddlers.Main -r -s 5 > a.txt
   # read the seed off the terminal (stderr isn't in a.txt), then:
   java -cp target/classes com.connorjensen.griddlers.Main --seed <n> -s 5 > b.txt
   diff a.txt b.txt && echo same
   ```

## Answers

1. Yes to both. `java.util.Random`'s formula is part of Java's spec and is the same on every machine, so a seed means the same sequence everywhere. (Changing the *engine*, for example how `randomizeCells` uses the numbers, would change which board a seed gives you. The formula itself won't change.)
2. The `--random -false` row in `parseRejectsInvalidArgumentsWithAMessage`. It expects `--random - value has to be true, false, or blank`. After A3, `-r` leaves `-false` alone, so the loop reports it as an unknown argument at index 1. The failure is good news: the test was pinning the old swallowing behavior, so it proves your change took effect. Update the row so it pins the new message.
3. It's too big for a `long`, so `Long.parseLong` throws `NumberFormatException`. Your `catch` turns that into an `IllegalArgumentException`, `run` prints one `error:` line, and the exit code is `2` (invalid arguments).
