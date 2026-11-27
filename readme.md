# CLI To-Do List

A full-featured, dependency-free Java command-line to-do list manager. Add,
list, prioritize, schedule, edit, complete, and remove tasks — all from the
terminal, with your tasks saved automatically between runs.

## Features

- **Persistent storage** — tasks are saved to `~/.todo-cli/tasks.csv` and
  reloaded automatically, so your list survives across sessions.
- **Priorities** — tag tasks `high`, `medium`, `low`, or leave unset.
- **Due dates** — set a due date (`yyyy-MM-dd`); overdue pending tasks are
  flagged in the listing.
- **Filtering & sorting** — view all, pending, or completed tasks, sorted by
  priority, due date, creation time, or id.
- **Full editing** — rename, reprioritize, reschedule, or clear the due date
  of any existing task.
- **Colored output** (with a `--no-color` escape hatch for scripts/CI or
  terminals without ANSI support).
- **Clear operations** — wipe completed tasks only, or the whole list.
- Friendly error messages and non-zero exit codes on failure, so it plays
  nicely in shell scripts.

## Requirements

- JDK 11 or newer (uses `java.time` and `java.nio.file`, no third-party
  dependencies).

## Building

```bash
make build
```

This compiles everything in `src/` into `build/`.

You can also compile directly without `make`:

```bash
javac -d build src/*.java
```

## Running

Run commands directly against the compiled classes:

```bash
java -cp build Main <command> [options]
```

Or, with `make` (quoting the whole argument list in `ARGS`):

```bash
make run ARGS='add "Buy milk" -p high -d 2026-12-05'
```

### Installing a `todo` command

To use the app as a `todo` command from anywhere:

```bash
make install        # installs a launcher to ~/.local/bin/todo
```

Make sure `~/.local/bin` is on your `PATH`, then:

```bash
todo help
```

Uninstall with `make uninstall`.

## Usage

```
todo add "<name>" [-p|--priority high|medium|low] [-d|--due yyyy-MM-dd]
todo list [-a|--all | -p|--pending | -c|--completed] [--sort priority|due|created]
todo done <id>
todo undone <id>
todo rm <id>
todo edit <id> [-n|--name "<name>"] [-p|--priority <p>] [-d|--due <date>] [--no-due]
todo clear [--done]
todo help
todo version
```

Global flag: `--no-color` disables colored output.

### Examples

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo add "Washing laundry"
todo list                          # show everything
todo list --pending --sort due     # pending tasks, soonest due date first
todo done 1                        # mark task #1 complete
todo edit 2 -p low --no-due        # drop priority, clear due date
todo clear --done                  # delete all completed tasks
```

Tasks are stored in `~/.todo-cli/tasks.csv`. Deleting that file resets your
list.

## Project layout

```
src/
  Main.java          CLI entry point: argument parsing, commands, help text
  Task.java           Task model (id, name, done, priority, due date, created)
  TaskBoard.java        In-memory task list: add/remove/edit/filter/sort
  TaskStorage.java       CSV persistence to ~/.todo-cli/tasks.csv
  Priority.java           Priority enum (HIGH/MEDIUM/LOW/NONE)
bin/todo              Launcher script installed by `make install`
Makefile              build / run / install / uninstall targets
docs/readme.md        Command reference and file format details
```

See [`docs/readme.md`](docs/readme.md) for the full command reference and the
on-disk file format.
