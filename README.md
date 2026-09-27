# Griddlers

Griddlers is the active continuation of a learner-owned Java course. Chapter 1 built the Job Application Tracker; Chapters 2-14 use a Nonogram generator and game to move from Java foundations through algorithms, serialization, browser interaction, persistence, and deployment.

Chapter 2 is underway. The Java 21 codebase has a grid model, board generation, clue derivation, ASCII rendering, a CLI parser, and unit tests. Lesson 2.4, test triage, is next.

## Repository layout

- `src/`, `pom.xml`, and the rule files: the learner's code and build.
- `lessons/`: the course, including the syllabus and each chapter's lessons.
- `.agents/`: the agent rules in [`.agents/CONTEXT.md`](.agents/CONTEXT.md) and the Markdown wrap check.
- `.githooks/`: commit numbering and the Markdown wrap check. Enable with `git config core.hooksPath .githooks`.

## Start here

1. Read `lessons/SYLLABUS.md` for the course map, and keep terms in `lessons/GLOSSARY.md`.
2. Open [the chapter index](lessons/ch02-the-workshop-rebuilt/README.md) and start the lesson marked next.

Lesson-owned decisions are recorded in the chapter that makes them.
