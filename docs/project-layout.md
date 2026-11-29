# Project Layout & Performance

```
src/
  Main.java          CLI entry point: argument parsing, commands, help text,
                       TTY/JSON output switching, stdin support for `add`,
                       and dispatch to the GUI for `todo gui`
  Task.java           Task model (id, name, done, priority, due date, created)
  TaskBoard.java        In-memory task list: add/remove/edit/filter/sort
  TaskStorage.java       Atomic CSV persistence to ~/.todo-cli/tasks.csv
  Priority.java           Priority enum (HIGH/MEDIUM/LOW/NONE)
  Json.java                Minimal dependency-free JSON reader/writer, also
                       used to parse OAuth device-code/token/userinfo replies
  Settings.java             `todo config get/set/unset/list` key/value store
  FilePermissions.java        Best-effort owner-only perms for sensitive files
  OAuthProvider.java            Google/GitHub endpoints + RFC 8628 device flow
  AuthSession.java                 `todo auth login/logout/status`, and which
                       per-identity tasks.csv is currently active
  LegalText.java                     `todo privacy` / `todo terms` text (kept
                       in sync with docs/privacy.md / docs/terms.md)
  gui/                 Desktop GUI (Swing, Material Design 2) — one file per
                       concern; see docs/gui.md for the full breakdown and
                       TodoGui.java for the entry point Main dispatches to
bin/todo              Launcher script installed by `make install`
Makefile              build / run / run-gui / install / uninstall targets
```

`src/gui/` is a plain subdirectory, not a Java package — every file in
the project (CLI and GUI alike) stays in the same default package, so
`find src -name '*.java'` is still all `javac` needs; see
[gui.md](gui.md#source-layout) for why.

## Performance

The app has no third-party dependencies — only the Java standard library —
so startup is just JVM boot plus a tiny bit of class loading. A full
invocation (start the JVM, run a command, exit) measured around 85–95 ms on
a typical Linux machine, e.g. for `todo help`:

```bash
time todo help
```
