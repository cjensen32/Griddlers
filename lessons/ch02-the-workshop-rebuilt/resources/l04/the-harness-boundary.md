# The harness boundary

[Lesson 2.4](../../04-the-end-to-end-harness.md) owns the requirements. This guide explains what the required evidence is meant to distinguish. It contains no implementation or test solutions.

## Start with the real program

The CLI already produces a board. Use it for evidence about startup, argument delivery, stdout, stderr, file destinations, and exit status. Give it an owned temporary working directory so relative paths and unintended writes are observable.

Use learner-written helper mains only for process behavior the CLI does not have: reading stdin, producing large output, returning a chosen status, or deliberately hanging. Keep these helpers and their regression tests in the test tree. They are infrastructure evidence, not extra production entry points.

The old `HarnessProbe.java` beside this guide is optional scratch material from the earlier lesson. It is not a complete regression suite, and its comments describe that earlier disposable exercise. If copied for an experiment, remove the copied file afterwards. It does not replace the retained learner-written helpers.

## Evidence to retain

| Scenario | What it distinguishes |
|---|---|
| Empty input and a silent successful child | Empty output versus a child still waiting for EOF |
| A known nonzero exit | A completed command failure versus a harness failure |
| Arguments and working-directory paths containing spaces | Argument boundaries and path handling versus shell-like string splitting |
| Unicode on stdout and stderr | Correct character encoding at both ends, with streams kept separate |
| Output substantially larger than pipe capacity on both streams | Progress while output is produced, rather than reading too late or blocking on one stream |
| Input echoed through EOF | Complete input delivery, closure, and complete capture |
| A child that hangs after writing a diagnostic | Bounded waiting, useful partial output, and cleanup |
| A child that never reads a large input | A bound that covers input delivery, not only `waitFor` |
| A successful run immediately after a timeout | A harness that leaves no live child or blocked helper behind |

Use a generous outer test deadline as protection while learning; it does not replace the harness's own timeout and cleanup contract. A timeout is not an ordinary child exit code. State what happened in the diagnostic rather than inventing a successful-looking result.

## Pipes, EOF, and cleanup

The parent writes through the child's input connection and reads through the child's output/error connections. Read stream names against that direction of flow. An input stream carrying zero bytes but still open is not EOF.

The operating system can buffer only a limited amount in a pipe. Waiting for termination before making progress on output can block both sides; reading one output stream to completion can also neglect the other. A large input can block the parent before it reaches its timed wait. The requirement is progress and a bounded failure across the whole operation, not a particular thread or redirection design.

Java 21 offers `Process.waitFor(long, TimeUnit)`. `destroyForcibly` requests forcible termination, but the process need not already be dead when the call returns. Cleanup and output collection therefore need their own bounded completion, including when a launch or I/O operation fails. See the [Java 21 Process API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Process.html).

## Encoding and classpath observations

Explicit decoding in the parent cannot recover characters the child already replaced before sending bytes. Establish UTF-8 on the input/output contract, including the child's stdout and stderr. [Java 21's documented stream properties](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html#getProperties()) support UTF-8 overrides; non-UTF-8 overrides for `stdout.encoding` and `stderr.encoding` have undefined behavior and are not portable required experiments.

Inspect the runtime properties rather than predict what they must look like. On the reviewed checkout, both `java.class.path` and `surefire.test.class.path` contained eleven entries, beginning with test classes and production classes. [Surefire's class-loading strategy](https://maven.apache.org/surefire/maven-surefire-plugin/examples/class-loading.html) can affect representation. The important evidence is that the chosen classpath launches the intended main and its dependencies, including after a change of working directory.

`java.home` identifies the running JVM's installation. Keep executable discovery separate from classpath discovery, and keep JVM options separate from the application's argument list. Do not assume the parent's JVM launch options belong in the child.

## Coverage and the earlier tracker example

The tracker example remains at `~/repos/JAVA/job-application-tracker/src/test/java/com/connorjensen/jobtracker/MainProcessTest.java`. Read it as a small earlier application of process testing: it merges output streams and waits before reading. Those choices do not satisfy this lesson's two-stream and large-output requirements.

JaCoCo's agent options apply to the JVM receiving them. This lesson deliberately covers application logic with unit and flow tests and does not instrument harness children. Its process tests establish real startup and termination behavior. See [JaCoCo agent setup](https://www.jacoco.org/jacoco/trunk/doc/prepare-agent-mojo.html) before explaining why a passing process test need not move a coverage number.

A main-class launch uses the test runtime's classpath. A `java -jar` launch exercises the packaged entry point. That is why the lesson separately asks for a manual run of the freshly built artifact from outside the checkout.

## Optional investigations

- **Pipe backpressure:** under an outer deadline, compare a deliberately incorrect wait-before-read experiment with the working harness. Record the symptom and elapsed time. Finding the precise pipe-capacity threshold is optional and produces an observation about that environment, not a portable limit.
- **Encoding loss:** using unrelated text and explicit supported charset APIs, compare decoding the wrong bytes with information lost during encoding. Record whether recovery is possible. Unsupported JVM-property values are not evidence of a Java-wide guarantee.

Neither investigation is a completion gate. Remove deliberate defects and disposable copies; keep the learner-written regression evidence. A useful journal entry records the observed failure and the concept that explained it, in your own words.
