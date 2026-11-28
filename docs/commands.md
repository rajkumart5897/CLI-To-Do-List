# Command Reference

Full reference for every subcommand and global flag. For installation and a
quick start, see the [top-level readme](../readme.md). For how output is
formatted (color, plain text, JSON), see [output-modes.md](output-modes.md).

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

**Output format depends on how you're running it** — see
[output-modes.md](output-modes.md) for the colored-table vs. plain-text vs.
`--json` behavior.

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

### `gui`

```
todo gui
```

Opens the desktop GUI (a Swing window) instead of running a one-shot
command. See [gui.md](gui.md) for what it looks like and how it works; it
reads and writes the same `~/.todo-cli/tasks.csv` as the CLI, so the two
are interchangeable on the same task list.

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
- `--json` — emit machine-readable JSON Lines instead of human-oriented
  text, for every command. Works whether or not stdout is a terminal. See
  [output-modes.md](output-modes.md) for the format.

## Exit codes

- `0` — command succeeded.
- `1` — a usage error (bad/missing argument, unknown task id, unknown
  command) or a failure to read/write the task file. Error messages are
  printed to stderr (as JSON when `--json` is set, otherwise as plain
  text).
