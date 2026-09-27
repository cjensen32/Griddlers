Source notes for the triage lesson's Learn sections; delete once they're absorbed.

## What makes a test worth keeping

- One behavior per test. `assertAll` only for several facets of that same behavior.
- The name says the observable outcome (`deleteSucceedsOnceAndThenReportsMissing`), with no `test` prefix. If name and body disagree, one is a bug.
- Ask: what careless edit would turn this red? If none, it's dead weight.
- Test what the class promises, not how its code does it.
- On a record, test only the compact constructor and your own methods; the rest is generated.
- Delete a test that asserts something no longer true, is covered better elsewhere, pins a replaced detail, or only moves coverage.
- One change turning several tests red for the same reason means they should be one test.
- Coverage shows a line ran, not that anything checked it.

## Golden output vs targeted asserts

- Golden output compares the whole result to an exact string. Right for small, stable output, and as a safety net while moving code.
- It tells you that something changed, never what. Keep one per output shape, not near-copies.
- A targeted assert on one small piece names the defect when it fails. Prefer it for logic.
- For long output, assert the fragments that matter, in order.

## `@Nested`

- Use it when a class has several distinct contracts; group by contract, not by method.
- In a short file, or with one test per group, it's noise.
- A `@Nested` class must be a non-static inner class.

## `@ParameterizedTest` vs a plain `@Test`

- Plain `@Test`: one behavior, no table of cases.
- `@ValueSource`: one input varies, same assertion. `@CsvSource`: rows of literal inputs plus the expected result.
- `@MethodSource`: rows need real objects; the factory method must be `static`. `@EnumSource`: a rule every constant must obey.
- Keep the expected value in the row, so a new case is a new row.
- One table, one behavior: accepted and rejected inputs are two tests.
- JUnit silently drops unused arguments, so a body that ignores its parameter runs N times and proves one thing.
- Set `name = "..."` so a failure names the row, not "[2]".

## Fixtures and shared state

- Fresh state per test; order never matters. JUnit makes a new instance per test method, so instance fields start fresh.
- No shared writable static fixtures (a `static` field reassigned in `@BeforeEach`, or mutable state in `@BeforeAll`). Use an instance field.
- The test owns its scenario: the values that matter are visible in it. Helpers hide only mechanical setup.
- Shared helpers (a fake, a builder) live in their own file and never assert.
- Pass in what the test must control (a seeded `Random`, a `Path`); use `@TempDir` for files.

## Test tiers

- Tier 1: one class in isolation, `<ClassName>Test`, same package. Dozens.
- Tier 2: real collaborators wired as `Main` wires them, one full path, named for the behavior. A handful.
- Tier 3: the real program in a new JVM; check exit code and exact output. One or two.
- Pick the tier by the bug it would catch.

## Edge cases worth testing

- Empty, null, whitespace, zero, one, boundary numbers, invalid syntax, unknown IDs, duplicates.
- Grids: zero-size, one-size, non-square, all-empty, all-filled, a clue that fills a line exactly.
- Make sure the fixture can catch the bug: a square grid can't tell rows from columns.
- Found a bug? First write a test that fails because of it.

## Getting unstuck

1. Re-read the whole error: exception type and line number.
2. Print the state before and after the failing line.
3. Shrink the case to the smallest input that fails.
4. Write the failing test, at the tier that would have caught it.
5. Write down what you expected and what happened.
6. After twenty minutes, ask about the concept, not for the code.
