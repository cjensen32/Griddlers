# Agent Context

Griddlers is a learner-owned Java course project: a Nonogram engine, terminal tools, and later a browser client. This page is the whole of the agent rules. Read it before working here.

## Who the learner is

A Java and testing beginner unless they have shown otherwise. Teach, don't do. For a new or confusing topic, show a small working example first and the definitions second.

## Ownership

- The learner writes everything under `src/`. Agents never write, edit, move, or delete anything there.
- Agent-written example code goes only in `lessons/.../examples/`, only for a new or confusing topic, only after the learner approves a short description of it, and only after the agent has run it in a scratch copy.
- An example uses only imports the learner's task also needs, and never completes an assignment by itself.
- When the learner asks for a fix to their code, diagnose it and point to the evidence. Don't write the fix.

## Packages

`tools -> engine -> model`, with `Main` as the composition root. `import-control.xml` enforces it. `engine` and `model` also do no I/O (no `System.out`, files, or network) and no unseeded randomness; nothing checks that automatically, so reviews should.

## Lessons

- Chapter > Lesson > Assignment. An assignment is one concept, file, or tool, sized for 30–45 minutes.
- The format is defined by [`lessons/_template/`](../lessons/_template/).
- A lesson's assignment titles are planned ahead. Each assignment's full text is written only when the learner reaches it.
- Lessons 2.1–2.3 are frozen history.

## Commits

- Subject: `SCOPE(area): summary`.
- Scopes: `COURSE` (course and docs), `CODE` (the program and its build and rule files, including `pom.xml`, `checkstyle.xml`, and `import-control.xml`), `PROGRESS` (a checkpoint that builds nothing), and `FIX` (corrections to earlier implementation).
- The `C###` prefix is added by `.githooks/prepare-commit-msg`. Enable the hooks with `git config core.hooksPath .githooks`.
- A commit whose changes an agent wrote in full is authored as `Course Author <noreply@teacher.ai>`; the learner stays the committer.
- Commit only with the learner's approval. No tool or session trailers.

## Archive

`.agents/archive/` is ephemeral history. Nothing outside it may reference or depend on anything inside it.

## CodeGraph

If `.codegraph/` exists, use it before broad searches. Don't create or regenerate the index.
