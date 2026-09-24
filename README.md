# Griddlers

Griddlers is the active continuation of a learner-owned Java course. Chapter 1 built the Job Application Tracker; Chapters 2-14 use a Nonogram generator and game to move from Java foundations through algorithms, serialization, browser interaction, persistence, and deployment.

Chapter 2 is underway. The Java 21 codebase has a grid model, board generation, clue derivation, ASCII rendering, a CLI parser, and unit tests. Lesson 2.3 is current; lesson 2.4 assigns the dependable CLI contract, reproducible runs, process harness, and executable-JAR delivery. Those lesson 2.4 features are planned work, not yet advertised as available.

## Three repository surfaces

- **Code and build:** learner-owned implementation plus portable root tooling and `config/`.
- **Learning:** `lessons/`, including the course specification, references, and learner journal.
- **Agent backbone:** `.agents/`, containing repository authority, course-state policy, and the archived specification-creation session.

These surfaces have separate ownership. Code builds independently; lessons may reference code; `.agents/` may coordinate both.

## Start here

1. Read `lessons/SYLLABUS.md` for the course map, how a chapter runs, and where each rule lives.
2. Read `lessons/TESTING_STANDARDS.md` for the three test tiers.
3. Open [the chapter index](lessons/ch02-the-workshop-rebuilt/README.md), then [lesson 03’s remaining work](lessons/ch02-the-workshop-rebuilt/03-the-three-packages.md#part-3--finish-the-foundation). The lesson ends with the handoff to 04.

Repository scope and architecture are recorded in `.agents/PROJECT.md`. Lesson-owned decisions are recorded in the chapter that makes them.
