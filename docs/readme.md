# Docs Index

Detailed reference for the CLI To-Do List app. For installation and a quick
start, see the [top-level readme](../readme.md).

## Commands

### `add`

```
todo add "<name>" [-p|--priority high|medium|low] [-d|--due yyyy-MM-dd]
```

Creates a new task. The task is assigned the next available numeric id
(ids are never reused, even after deletion). `<name>` may be given
unquoted across multiple words; it will be joined with single spaces.

- `-p, --priority` — `high`, `medium`, `low` (aliases: `h`/`m`/`l`, or
  `1`/`2`/`3`). Defaults to no priority.
- `-d, --due` — an ISO date, `yyyy-MM-dd`.

### `list` (alias: `ls`)

```
todo list [-a|--all | -p|--pending | -c|--completed] [--sort priority|due|created]
```

Prints a table of tasks: id, done state, priority, due date, and name.
Overdue, not-yet-done tasks are marked `(overdue)`.

- `-a, --all` (default) — show every task.
- `-p, --pending` — only tasks not yet marked done.
- `-c, --completed` — only tasks marked done.
- `--sort` — `priority` (high → low), `due` (soonest first, undated tasks
  last), or `created` (oldest first). Default order is by id.

### `done` / `undone` (aliases: `complete`, `reopen`)

```
todo done <id>
todo undone <id>
```

Marks a task completed or, with `undone`, reopens it.

### `rm` (aliases: `remove`, `delete`)

```
todo rm <id>
```

Permanently deletes a task.

### `edit`

```
todo edit <id> [-n|--name "<name>"] [-p|--priority <p>] [-d|--due <date>] [--no-due]
```

Updates one or more fields of an existing task. Omitted flags leave that
field unchanged. `--no-due` clears the due date (mutually exclusive in
effect with `-d`; if both are given, `--no-due` wins).

### `clear`

```
todo clear [--done]
```

- `todo clear` — deletes **all** tasks.
- `todo clear --done` — deletes only tasks marked completed.

### `help`, `version`

```
todo help
todo version
```

Prints usage help or the app version.

## Global flags

- `--no-color` — disable ANSI color codes in output. Useful when piping
  output to a file or running in a terminal/CI environment that doesn't
  support ANSI escapes.

## Exit codes

- `0` — command succeeded.
- `1` — a usage error (bad/missing argument, unknown task id, unknown
  command) or a failure to read/write the task file. Error messages are
  printed to stderr.

## Data file & format

Tasks persist to:

```
~/.todo-cli/tasks.csv
```

The directory and file are created automatically on first `add`. Each line
is one task:

```
id,done,priority,dueDate,createdAt,"name"
```

- `id` — integer, assigned once and never reused.
- `done` — `true`/`false`.
- `priority` — one of `HIGH`, `MEDIUM`, `LOW`, `NONE`.
- `dueDate` — ISO date (`yyyy-MM-dd`) or empty if unset.
- `createdAt` — ISO local date-time, set when the task is created.
- `name` — CSV-quoted (wrapped in `"`); any literal `"` in the name is
  doubled (standard CSV escaping), so names may safely contain commas or
  quotes.

Malformed lines are skipped on load rather than crashing the app, so a
manually-edited or partially-corrupted file won't take down the CLI
(though the unreadable row will be dropped on the next save).

To fully reset your task list, delete the file (or the whole
`~/.todo-cli/` directory).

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
```
