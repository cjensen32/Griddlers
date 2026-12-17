# A4 — One flow test (~60 min, two parts)

**Goal:** a `GriddlerCommandTest` that calls `run` the way a user would, with arguments in, then checks the board, the stderr text, and the exit status that come out.

Like A3, this comes in two parts with a commit after each. Part 1 is the no-flags board. Part 2 is a `--seed` replay.

## Where you are

After A3 the command meets the capstone, but only your hands have checked it. `CLIParserTest` checks the parser, and `GriddlerEngineTest` checks the engine. Nothing checks that they still work **together** inside `run`: parse the arguments, choose the board, print it, report the seed, and return the status. That's what a **flow test** checks: one path through the whole command, from arguments to output.

A1 set this up without saying so. `run` takes `out` and `err` as parameters instead of using `System.out` and `System.err` directly. `Main` passes the real terminal streams, and a test can pass streams of its own and read back what was printed.

## Learn

### Capturing what a method prints

Start with the example: [`examples/CaptureExample.java`](examples/CaptureExample.java). Run it from that folder:

```sh
cd lessons/ch02-the-workshop-rebuilt/05-a-dependable-command/examples
java CaptureExample.java
```

It prints `captured 12 characters` and `matches: true`. (`java File.java` compiles and runs a single file in one step, with no Maven needed.)

Line by line, here's what's new:

- **`ByteArrayOutputStream bytes = new ByteArrayOutputStream();`** An output stream is anything you can write bytes to. The terminal is one, and so is a file. A `ByteArrayOutputStream` is a growing bucket of bytes in memory. Nothing written to it shows up anywhere until you read it back.
- **`new PrintStream(bytes, true, StandardCharsets.UTF_8)`** `PrintStream` is the type of `System.out`. It's what gives you `println`. Wrapping the bucket in one gives you something that looks to `greet` exactly like `System.out`, but writes into the bucket. The `true` means "flush after every `println`," so nothing gets stuck on the way in. `UTF_8` is the same charset your `--out` save uses.
- **`greet(captured);`** `greet` doesn't know or care where its text goes. That's why passing the stream in as a parameter makes code testable.
- **`bytes.toString(StandardCharsets.UTF_8)`** Turns the bucket back into a `String`, using the same charset the text went in with.
- **The text block comparison.** Every line in a text block ends with `\n`, including the last one when the closing `"""` sits on its own line. `println` also ends lines with `\n` on macOS and Linux, so the two match exactly.

Your test does the same thing twice per call: one bucket for `out` and one for `err`.

### What a flow test asserts

One call to `run` gives you three things to check:

| What | How you check it |
|------|------------------|
| The status | the `int` that `run` returns |
| stdout | the `out` bucket, as a `String` |
| stderr | the `err` bucket, as a `String` |

Check all three. A board can be right while stderr has a stray message, or the status can be wrong. The capstone has a rule for each.

### Writing the expected board by hand

"By hand" means working out the expected text from the rules, not running the command and pasting what it printed. If you paste the output, the test can only tell you the code still does what it did, even if that was wrong. Working it out yourself is the check.

Your no-flags board is the 4x4 alternating board. Work out each row's clue and each column's clue, then write the grid the way `render` lays it out. Your `render` tests in `GriddlerEngineTest` show the layout of the gutters and lines.

### Why the seed test can't use a hand-written board

You can't predict the board for seed 42 without running `Random`. A "hand-written" seeded board would really be a copy of the output. So the seed test checks the **replay rule** instead: run the same arguments twice, and the two boards must be equal. It also checks that stderr reports the seed you passed in.

Could two runs match by luck if the seed were ignored? A 5x5 board has 25 cells, each filled or empty, so the chance is 1 in 2²⁵, about 1 in 33 million. Equal boards mean the seed is doing its job.

## Try

1. In `CaptureExample`, change the second `println` to `print`. What do `captured … characters` and `matches:` say now, and why?
2. With no flags, what should the `err` bucket hold after `run`? Write it as a Java value.
3. After `run(new String[] {"--seed", "42"}, …)`, what is the exact `String` in the `err` bucket? Don't forget the end of the line.

## Do — Part 1: the no-flags flow (~30 min)

File: `src/test/java/com/connorjensen/griddlers/tools/GriddlerCommandTest.java` (new). It goes in the `tools` test package, next to `CLIParserTest`.

1. Make the class, and one `@Test` for no flags.
2. Make two `ByteArrayOutputStream` buckets, and call `GriddlerCommand.run(new String[] {}, …)` with a `PrintStream` around each.
3. Assert all three: status `0`, stdout equal to your hand-written text block, and stderr equal to `""`.
4. Above the test, write a `// Red if:` comment (as in the 2.4 examples) naming one change to `run` that would make it fail.
5. `mvn -B verify` green, then commit Part 1.

## Do — Part 2: the seed replay (~30 min)

Same file.

1. Add a second `@Test`. Call `run` **twice** with `--seed 42 -s 5`, each time with fresh buckets.
2. Assert that both statuses are `0`, both boards are equal, and stderr is exactly the seed line from Try 3.
3. **Prove it can fail.** In `GriddlerCommand`, temporarily change `new Random(seed)` to `new Random()`. Run `mvn -B test` and watch this test go red. Then put it back.
4. If the two tests now repeat the same setup lines, you may pull them into a small private helper in the test class. It's optional.
5. `mvn -B verify` green, then commit Part 2.

## Done when

- [x] `GriddlerCommandTest` exists in the `tools` test package.
- [x] The no-flags test checks status `0`, a hand-written board on stdout, and empty stderr.
- [x] The seed test checks two equal boards, both statuses `0`, and the exact seed line on stderr.
- [x] You saw the seed test fail with `new Random()`, then restored the code.
- [x] Each test has a `// Red if:` comment.
- [x] `mvn -B verify` green, and two commits: Part 1 and Part 2.

## If stuck

1. **Nothing in the bucket:** check that `run` got the `PrintStream` that wraps the bucket, not `System.out`. Check that you read the bucket after `run`, not before.
2. **Boards look equal but the assert fails:** the failure message shows both strings. Look at the ends of lines and the last line. A missing final `\n` or a trailing space is the usual cause.
3. **Text block indentation:** Java removes the indentation shared by all lines and the closing `"""`. Line the closing `"""` up with the leftmost board line, or the board's own leading spaces will be removed too.
4. **Two buckets per run:** the shape is `new PrintStream(bucket, true, StandardCharsets.UTF_8)`, once for `out` and once for `err`.

## Answers

1. `captured 11 characters` and `matches: false`. `print` writes `world` without the `\n`, so the captured text is one character shorter than the text block, which ends in `\n`.
2. `""`, the empty string. The capstone says nothing on stderr with no flags. (It's `""` and not `null`, because an empty bucket reads back as an empty `String`.)
3. `"seed: 42\n"`. `err.println` adds the line ending, which is `\n` on macOS and Linux.
