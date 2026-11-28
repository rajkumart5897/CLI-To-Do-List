# Output Modes

How `todo`'s output adapts to its environment, and the JSON format used by
`--json`. For the commands and flags themselves, see
[commands.md](commands.md).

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

## Plain (non-interactive, non-JSON) `list` format

```
id<TAB>done<TAB>priority<TAB>due<TAB>name
```

(`due` is empty when unset), which is easy to pull apart with `cut -f`,
`awk -F'\t'`, etc.

## JSON event objects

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

`list --json` instead prints one task object (the same shape as `add`'s
output above) per line — JSON Lines, not a single JSON array — so it can be
streamed/processed line-by-line.
