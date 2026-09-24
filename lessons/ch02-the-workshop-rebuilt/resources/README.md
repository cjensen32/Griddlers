# Chapter 2 resources

The lesson files own the assignments. These resources explain techniques or support experiments; they do not add another checklist.

## Lesson 2.2 — disposable style probes

| File | Purpose |
|---|---|
| `l02/StyleViolations.java` | Observe Checkstyle violations |
| `l02/ImportOrderTest.java` | Observe import-group checks |
| `l02/testpackage/TestEnum.java` | Supply the symbol used by the import probe |

These files intentionally violate rules. Follow lesson 2.2's targeted checks rather than expecting `mvn verify` to pass with them in the source tree. Remove copied probes after the experiment; they do not belong in a source commit.

## Lesson 2.3 — handoff evidence

[`l03/the-refit-handoff.md`](l03/the-refit-handoff.md) explains why the remaining unit-test work closes 03 and the application boundary starts 04. Open [lesson 03](../03-the-three-packages.md) for the authoritative checklist and learner answers.

## Lesson 2.4 — process evidence

[`l04/the-harness-boundary.md`](l04/the-harness-boundary.md) explains the required harness scenarios and optional deeper investigations. [Lesson 04](../04-the-end-to-end-harness.md) owns the requirements.

`l04/HarnessProbe.java` is retained as optional scratch reference from the earlier lab. Any copied version is disposable. Lesson 04's required regression helpers are instead learner-written test infrastructure: they are retained with their tests and participate in a green build. Do not apply the style-probe cleanup rule to them.

## References across lessons

| Resource | Reach for it when |
|---|---|
| [`test-shapes.md`](test-shapes.md) | Deciding what makes a test meaningful for an enum, record, class, or interface |
| [`changing-code.md`](changing-code.md) | Moving working code or diagnosing a failure |
| [`TESTING_STANDARDS.md`](../../TESTING_STANDARDS.md) | Choosing a test tier and maintaining the suite |

The technique references use unrelated domains for their examples. No resource supplies the learner's implementation or tests.
