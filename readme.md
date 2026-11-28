# CLI To-Do List

A full-featured, dependency-free Java to-do list manager, usable either from
the terminal or through a desktop GUI. Add, list, prioritize, schedule, edit,
complete, and remove tasks, with your tasks saved automatically (and
atomically) between runs — and between the CLI and the GUI, which share the
same task file.

## Features

- Persistent, atomically-written storage (`~/.todo-cli/tasks.csv`)
- Priorities, due dates, filtering, and sorting
- Full editing: rename, reprioritize, reschedule, clear a due date
- TTY-aware output (colored table interactively, clean plain text when
  piped/redirected) plus a `--json` flag for scripting
- stdin support for adding tasks in bulk
<<<<<<< HEAD
- A desktop GUI (`todo gui`) with a modern flat theme, built on Swing — see
  [docs/gui.md](docs/gui.md)
=======
- A desktop GUI (`todo gui`) following Material Design 2, built on Swing
  with a modular `src/gui/` layout — see [docs/gui.md](docs/gui.md)
>>>>>>> bd3b0e2 (Adding material gui)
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
todo gui                                        # or open the desktop GUI
```

## Documentation

See [`docs/readme.md`](docs/readme.md) for the full command reference,
flags, output modes (including `--json`), the on-disk file format, exit
codes, and project layout.
