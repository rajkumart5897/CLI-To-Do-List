# Project Layout & Performance

```
src/
  Main.java          CLI entry point: argument parsing, commands, help text,
                       TTY/JSON output switching, stdin support for `add`,
                       and dispatch to the GUI for `todo gui`
  TodoGui.java         Desktop GUI (Swing): table/toolbar/dialogs over the
                       same TaskBoard/TaskStorage the CLI uses (docs/gui.md)
  Task.java           Task model (id, name, done, priority, due date, created)
  TaskBoard.java        In-memory task list: add/remove/edit/filter/sort
  TaskStorage.java       Atomic CSV persistence to ~/.todo-cli/tasks.csv
  Priority.java           Priority enum (HIGH/MEDIUM/LOW/NONE)
  Json.java                Minimal dependency-free JSON writer
bin/todo              Launcher script installed by `make install`
Makefile              build / run / run-gui / install / uninstall targets
```

## Performance

The app has no third-party dependencies — only the Java standard library —
so startup is just JVM boot plus a tiny bit of class loading. A full
invocation (start the JVM, run a command, exit) measured around 85–95 ms on
a typical Linux machine, e.g. for `todo help`:

```bash
time todo help
```
