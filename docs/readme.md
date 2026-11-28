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

**stdin support.** If no name is given on the command line, `add` reads
task names from stdin instead — one task per non-blank line — so it
composes with other tools:

```bash
echo "Buy milk" | todo add -p medium
cat tasks.txt | todo add          # every line in the file becomes a task
```

`-p`/`-d` apply to every task added this way. (Piping requires stdin to not
be an interactive terminal; run with a real name argument when typing
interactively.)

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

**Output format depends on how you're running it** (see
[Output modes](#output-modes) below): a colored table at an interactive
terminal, plain tab-separated lines when piped/redirected, or JSON Lines
with `--json`.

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
  support ANSI escapes. (Output is already auto-detected and de-colored
  when not attached to a terminal; this flag is for forcing it off even at
  a real terminal, e.g. for accessibility.)
- `--json` — emit machine-readable **JSON Lines** (one compact JSON object
  per line) instead of human-oriented text, for every command. Works
  whether or not stdout is a terminal.

## Output modes

`todo` is designed to be a good citizen in scripts, git hooks, and pipelines
as well as a pleasant interactive tool, so its output adapts to how it's
invoked:

| Situation                              | `list` output                                             | Other commands (`add`/`done`/`rm`/`edit`/`clear`) |
|-----------------------------------------|------------------------------------------------------------|----------------------------------------------------|
| Interactive terminal                    | Colored table, header row                                   | Colored one-line human message                      |
| Piped or redirected (not a terminal)     | Plain, tab-separated, line-delimited, no header, no color    | Plain one-line human message, no color              |
| `--json` (either of the above)          | JSON Lines — one task object per line                        | A single JSON Lines event/error object              |

Terminal detection uses `System.console() != null`, the standard
dependency-free way to do this in plain Java; it's accurate for typical
interactive-vs-piped/redirected use, though (like any such check) it can't
distinguish every possible terminal emulation setup perfectly.

The non-JSON, non-interactive `list` format is:

```
id<TAB>done<TAB>priority<TAB>due<TAB>name
```

(`due` is empty when unset), which is easy to pull apart with `cut -f`,
`awk -F'\t'`, etc.

### JSON event objects

Non-`list` commands emit one JSON object describing what happened:

```jsonc
// add
{"id":1,"name":"Buy milk","done":false,"priority":"NONE","due":null,"createdAt":"...","overdue":false}
// done / undone
{"event":"done","id":1}
{"event":"undone","id":1}
// rm
{"event":"removed","id":1}
// edit
{"event":"updated","id":1}
// clear
{"event":"cleared","scope":"done","count":3}
// an id that doesn't exist (printed to stderr, exit code 1)
{"error":"No task with id 999","id":999}
```

## Exit codes

- `0` — command succeeded.
- `1` — a usage error (bad/missing argument, unknown task id, unknown
  command) or a failure to read/write the task file. Error messages are
  printed to stderr (as JSON when `--json` is set, otherwise as plain
  text).

## Data file & format

Tasks persist to:

```
~/.todo-cli/tasks.csv
```

The directory and file are created automatically on first `add`.

**Writes are atomic.** Every save writes the full task list to a temp file
in the same directory, then swaps it into place with a single filesystem
rename (`ATOMIC_MOVE`, falling back to a plain replace only on filesystems
that don't support it, e.g. some network mounts). A reader — or a `todo`
command that happens to run concurrently — can therefore never observe a
half-written or truncated file, even if the process is killed mid-save.

Each line is one task:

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
  Main.java          CLI entry point: argument parsing, commands, help text,
                       TTY/JSON output switching, stdin support for `add`
  Task.java           Task model (id, name, done, priority, due date, created)
  TaskBoard.java        In-memory task list: add/remove/edit/filter/sort
  TaskStorage.java       Atomic CSV persistence to ~/.todo-cli/tasks.csv
  Priority.java           Priority enum (HIGH/MEDIUM/LOW/NONE)
  Json.java                Minimal dependency-free JSON writer
bin/todo              Launcher script installed by `make install`
Makefile              build / run / install / uninstall targets
```

## Performance

The app has no third-party dependencies — only the Java standard library —
so startup is just JVM boot plus a tiny bit of class loading. A full
invocation (start the JVM, run a command, exit) measured around 85–95 ms on
a typical Linux machine, e.g. for `todo help`:

```bash
time todo help
```
