# CLI To-Do List

A full-featured, dependency-free Java command-line to-do list manager. Add,
list, prioritize, schedule, edit, complete, and remove tasks — all from the
terminal, with your tasks saved automatically (and atomically) between runs.

## Features

- Persistent, atomically-written storage (`~/.todo-cli/tasks.csv`)
- Priorities, due dates, filtering, and sorting
- Full editing: rename, reprioritize, reschedule, clear a due date
- TTY-aware output (colored table interactively, clean plain text when
  piped/redirected) plus a `--json` flag for scripting
- stdin support for adding tasks in bulk
- Fast, dependency-free startup (Java standard library only)

## Requirements

- JDK 11 or newer.

## Quick start

```bash
make build                                      # compile src/ into build/
make run ARGS='add "Buy milk" -p high'          # run a command
make install                                    # optional: installs `todo` to ~/.local/bin
```

Without `make`:

```bash
javac -d build src/*.java
java -cp build Main add "Buy milk" -p high
```

Once installed (or via `java -cp build Main ...`):

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo list
todo done 1
```

## Documentation

See [`docs/readme.md`](docs/readme.md) for the full command reference,
flags, output modes (including `--json`), the on-disk file format, exit
codes, and project layout.
