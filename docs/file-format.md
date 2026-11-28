# Data File & Format

Where tasks are stored on disk, and the on-disk CSV format.

Tasks persist to:

```
~/.todo-cli/tasks.csv
```

The directory and file are created automatically on first `add`.

Set the `TODO_CLI_HOME` environment variable to store tasks somewhere else
instead (the file is still named `tasks.csv`, just inside that directory).
This is mainly intended for a native installer or an admin-managed
machine where app data needs to be kept outside the user's home
directory; the default location is sufficient for a typical install.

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
