# A1 — Anatomy of a test worth keeping (~40 min)

**Goal:** `CellTest` and `CLIParserTest` keep only tests that would catch a real mistake, each named for what it checks, and the build is green.

## Learn

### The example

Open [`examples/Thermostat.java`](examples/Thermostat.java), then [`examples/ThermostatTest.java`](examples/ThermostatTest.java). The class is tiny: a target temperature from 5 to 30 (default 20), and `heating(room)` is true when the room is below the target. The test file has three tests, and each one carries a comment naming the careless edit that would turn it red. Read the test file top to bottom before the rest of this section; everything below points back at it.

### What a good test looks like

**Where it lives.** The tests for `Thermostat` are in `ThermostatTest`, in the same package, under `src/test/java` instead of `src/main/java`. Same package means package-private is enough: no `public` on the class or the methods.

**What JUnit needs.** JUnit runs every method marked `@Test`. It makes a new instance of the test class for every test method, so an instance field always starts fresh.

**Three steps, in order.** `setTargetChangesTheTarget` labels them:

1. **Arrange:** build the thing under test and its inputs.
2. **Act:** call the one method you're testing.
3. **Assert:** `assertEquals(expected, actual)` with the expected value first, or `assertThrows(SomeException.class, () -> ...)` when the promise is "this is refused".

**One behavior, named for its outcome.** Each test checks one thing the class promises, and the name says the result: `setTargetRejectsAboveThirty`, not `testSetTarget`.

**A table when one behavior has many inputs.** `heatsOnlyBelowTheTarget` is one promise checked at three room temperatures. `@ParameterizedTest` runs the body once per row, and `@CsvSource` holds the rows, each with its input and its expected answer. `name = "..."` makes a failure name the row. `@MethodSource("name")` does the same with rows of real objects, built by a `static` method.

**`@Nested` only for several promises.** An inner class marked `@Nested` groups tests. It helps when a class has several distinct promises, each with several tests.

**The question that decides.** For every test, ask: *what careless edit to the main code would turn this red?* A good test has an answer, and no other test has the same answer.

### What a bad test looks like

- **It can't fail.** It tests code Java generated: a `record`'s constructor, accessors, `equals`, `hashCode`, or `toString`. Or it asserts nothing, like a loop over an empty list.
- **It repeats another test.** If one test checks the exact value, a second that checks "not blank" can't fail on its own.
- **Its name says nothing.** `worksCorrectly`, `test1`, `testParse`: the name doesn't say which outcome broke.
- **Its structure is heavier than its behavior.** A `@Nested` class holding one test, a table with one row, a `@DisplayName` that repeats the method name, or a `static` field that tests write to (tests then see each other's leftovers).

### Choosing a verdict

Ask these in order, and stop at the first yes:

| Question                                                                        | Verdict      |
|---------------------------------------------------------------------------------|--------------|
| Can no careless edit turn it red, or does another test already catch that edit? | **cut**      |
| Is it worth keeping, but wrapped in more structure than it needs?               | **simplify** |
| Is the body right, but the name doesn't say the outcome?                        | **rename**   |
| None of the above                                                               | **keep**     |

A real test can need both simplify and rename, and the audit says so when it does. Each Try snippet below has exactly one.

## Try

`Thermostat` is the example class. `Reading` is this record:

```java
record Reading(int degrees, String room) {}
```

Give each snippet exactly one verdict from the table above and name the rule. For the one you keep, name the careless edit that turns it red.

```java
// A - Verdict is keep, breaks if the setTarget value is changed to a different number (5 -> 6 or 5 -> 4) 
@Test
void setTargetRejectsBelowFive() {
  Thermostat thermostat = new Thermostat();
  assertThrows(IllegalArgumentException.class, () -> thermostat.setTarget(4));
}

// B - Verdict is cut, name is vague, operations are done as group, hard/impossible to fail
@Test
void thermostatWorksCorrectly() {
  Thermostat thermostat = new Thermostat();
  thermostat.setTarget(25);
  assertEquals(25, thermostat.target());
}

// C - Verdict is simplify. Doesn't need a nested class, a lone case
@Nested
class Defaults {
  @Test
  void defaultTargetIsTwenty() {
    assertEquals(20, new Thermostat().target());
  }
}

// D - Verdict is rename/simplify, name is vague in context, also should have a more vague room name like "" instead of "kitchen"
@Test
void readingKeepsItsDegrees() {
  assertEquals(21, new Reading(21, "kitchen").degrees());
}
```

## Do

Open [the audit](audit.md) and apply every row in its **CellTest** and **CLIParserTest** tables, in these two files:

- `src/test/java/com/connorjensen/griddlers/model/CellTest.java`
- `src/test/java/com/connorjensen/griddlers/tools/CLIParserTest.java`

Then remove any imports you no longer use and run `mvn -B verify`. The audit expects no coverage loss here. If the build still fails on coverage, JaCoCo prints a `Rule violated for class ...` line for each class under the floor, with its ratio (for example `lines covered ratio is 0.923`). Set both `<minimum>` values in `pom.xml` to the lowest ratio it reports, rounded down to 2 decimals (0.923 becomes 0.92).

## Done when

- [ ] Every CellTest and CLIParserTest row in the audit is applied.
- [ ] The test output shows `CellTest` running 3 tests and `CLIParserTest` running 14.
- [ ] If coverage dropped below the floor, both `<minimum>` values in `pom.xml` are set to the lowest reported class coverage, rounded down to 2 decimals.
- [ ] `mvn -B verify` green and committed

## If stuck

1. The build fails before any test runs: Spotless or Checkstyle doesn't like the layout. Read the first `[ERROR]` line, and run `mvn spotless:apply` if it's formatting.
2. `CLIParserTest` fails to compile after the unwrap: check that the factory methods `deriveParseErrorFlags` and `deriveParseFlags` are still `static`, and that each `@MethodSource("...")` spells its method's name exactly.
3. A test count is off: count the rows in each `@CsvSource` or factory method. Each row is one test in the output.

## Answers

- **A: keep.** It checks the lower limit, which no example test covers. Changing the check from `< 5` to `< 4` turns it red.
- **B: rename.** The body is a good test; "works correctly" names no outcome. Try `setTargetChangesTheTarget`.
- **C: simplify.** The test is worth keeping, but a `@Nested` class holding one test is extra structure. Move the test up into the class and delete the wrapper.
- **D: cut.** `degrees()` is an accessor Java generated for the record, so no careless edit of yours can turn it red.
