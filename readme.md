# CLI To-Do List

A full-featured, dependency-free Java command-line to-do list manager. Add,
list, prioritize, schedule, edit, complete, and remove tasks — all from the
terminal, with your tasks saved automatically between runs.

## Features

- **Persistent storage** — tasks are saved to `~/.todo-cli/tasks.csv` and
  reloaded automatically, so your list survives across sessions.
- **Atomic writes** — every save writes a temp file and swaps it into place
  with a single filesystem rename, so a crash or a killed process can never
  leave you with a half-written, corrupted task file.
- **Priorities** — tag tasks `high`, `medium`, `low`, or leave unset.
- **Due dates** — set a due date (`yyyy-MM-dd`); overdue pending tasks are
  flagged in the listing.
- **Filtering & sorting** — view all, pending, or completed tasks, sorted by
  priority, due date, creation time, or id.
- **Full editing** — rename, reprioritize, reschedule, or clear the due date
  of any existing task.
- **TTY-aware output** — a colored table when you're at an interactive
  terminal; clean, plain, tab-separated, line-delimited text (no color, no
  header) automatically when output is piped or redirected, so `todo list`
  composes naturally with `grep`/`awk`/`cut`, git hooks, and other tools.
- **`--json` flag** — machine-readable JSON (one compact object per line,
  a.k.a. JSON Lines) for any command, for scripting or piping into `jq`.
- **stdin support for `add`** — pipe one task name per line in, e.g.
  `echo "Buy milk" | todo add` or `cat tasks.txt | todo add`.
- **Colored output** (with a `--no-color` escape hatch for scripts/CI or
  terminals without ANSI support).
- **Clear operations** — wipe completed tasks only, or the whole list.
- **Fast startup** — plain `java.*` standard library only, no frameworks or
  third-party dependencies; a full command (JVM start + run + exit) takes
  roughly 85–95 ms on a typical machine.
- Friendly error messages and non-zero exit codes on failure, so it plays
  nicely in shell scripts and works well with git (hooks, aliases) and other
  software.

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

Global flags: `--no-color` disables colored output; `--json` switches any
command to machine-readable JSON Lines output (one compact JSON object per
line) instead of human-oriented text.

### Examples

```bash
todo add "Finish final year project" -p high -d 2026-12-05
todo add "Washing laundry"
echo "Buy milk" | todo add -p medium   # task name from stdin
cat tasks.txt | todo add               # one task per line in the file
todo list                          # show everything
todo list --pending --sort due     # pending tasks, soonest due date first
todo list --json | jq '.[]'        # machine-readable, for scripts/other tools
todo done 1                        # mark task #1 complete
todo edit 2 -p low --no-due        # drop priority, clear due date
todo clear --done                  # delete all completed tasks
```

Tasks are stored in `~/.todo-cli/tasks.csv`, written atomically on every
save. Deleting that file resets your list.

### Output modes

`todo list` adapts automatically to how it's being run:

- **Interactive terminal** — a colored table with a header row.
- **Piped or redirected** (`todo list | less`, `todo list > file`,
  `todo list | grep ...`) — plain, tab-separated, line-delimited text with
  no color codes and no header, so other tools can parse it directly.
- **`--json`** — JSON Lines, regardless of terminal or pipe, for anything
  that wants structured data (`todo list --json | jq .`).

This TTY detection applies across the app: colored/human-friendly messages
only appear at a real terminal, keeping the tool a good citizen in scripts,
git hooks, and pipelines.

## Project layout

```
src/
  Main.java          CLI entry point: argument parsing, commands, help text,
                       TTY/JSON output switching, stdin support for `add`
  Task.java           Task model (id, name, done, priority, due date, created)
  TaskBoard.java        In-memory task list: add/remove/edit/filter/sort
  TaskStorage.java       Atomic CSV persistence to ~/.todo-cli/tasks.csv
  Priority.java           Priority enum (HIGH/MEDIUM/LOW/NONE)
  Json.java                Minimal dependency-free JSON writer
bin/todo              Launcher script installed by `make install`
MAKEFILE              build / run / install / uninstall targets
docs/readme.md        Command reference and file format details
```

See [`docs/readme.md`](docs/readme.md) for the full command reference and the
on-disk file format.
