<p align="center">
  <img src="assets/splash-screen.png" width="150" alt="Icon">
</p>

<h1 align="center"><b>CLI To-Do List</b></h1>

<p align="center">
  <img alt="Minimum JDK Version" src="https://img.shields.io/badge/Min%20JDK-16%2B-1450A8?style=flat">
  <a href="#languages"><img alt="languages" src="https://img.shields.io/static/v1?label=Languages&message=Click%20Me&color=990000&style=flat"></a>
</p>

## What it is

A full-featured, dependency-free Java to-do list manager, usable either from
the terminal or through a desktop GUI. Add, list, prioritize, schedule, edit,
complete, and remove tasks, with your tasks saved automatically (and
atomically) between runs — and between the CLI and the GUI, which share the
same task file.

<details>
<summary><b>Screenshots</b></summary>

<table>
  <tr>
    <td width="50%"><img src="assets/home-light.png" alt="Home page (Light)"></td>
    <td width="50%"><img src="assets/home-dark.png" alt="Home page (Dark)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Home page (Light)</sub></td>
    <td align="center"><sub>Home page (Dark)</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="assets/add-task.png" alt="Add task"></td>
    <td width="50%"><img src="assets/edit-task.png" alt="Edit task"></td>
  </tr>
  <tr>
    <td align="center"><sub>Add Task</sub></td>
    <td align="center"><sub>Edit Task</sub></td>
  </tr>
  <tr>
    <td colspan="2">
      <img src="assets/task-done.png" alt="Task Done" width="100%">
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center"><sub>Task Done</sub></td>
  </tr>
</table>

</details>

## Features

- Persistent, atomically-written storage (`~/.todo-cli/tasks.csv`, or
  `$TODO_CLI_HOME/tasks.csv` if that's set — see
  [docs/file-format.md](docs/file-format.md))
- Priorities, due dates, filtering, and sorting
- Full editing: rename, reprioritize, reschedule, clear a due date
- TTY-aware output (colored table interactively, clean plain text when
  piped/redirected) plus a `--json` flag for scripting
- stdin support for adding tasks in bulk
- A desktop GUI (`todo gui`) following Material Design 2, built on Swing
  with light, dark and follow-the-system themes and a modular `src/gui/`
  layout — see [docs/gui.md](docs/gui.md)
- Fast, dependency-free startup (Java standard library only)

## Requirements

- JDK 16 or newer.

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

## Installing a release

As an alternative to building from source, a release bundle can be
downloaded from the [Releases page](../../releases). It only needs a
Java 16+ runtime on the `PATH` (no JVM is bundled):

```bash
tar -xzf todo-cli-<version>.tar.gz
cd todo-cli-<version>
./bin/todo help          # or: java -jar todo-cli.jar help
```

For an install that requires no Java setup at all, every release also
attaches a native installer with its own bundled runtime — `.exe`
(Windows), `.pkg` (macOS) or `.deb` (Linux) — each a guided install with
a license step.

See [docs/releasing.md](docs/releasing.md) for the full walkthrough of
both options (including per-OS notes on the native installers) and how
maintainers cut a release.

## Documentation

See [`docs/readme.md`](docs/readme.md) for the full command reference,
flags, output modes (including `--json`), the on-disk file format, exit
codes, and project layout.

<div align="center">

<a id="languages"></a>

🌐 **English** | [简体中文](docs/multi-lang-readme/README_zh.md) | [繁體中文](docs/multi-lang-readme/README_zh-TW.md) | [日本語](docs/multi-lang-readme/README_ja.md) | [한국어](docs/multi-lang-readme/README_ko.md) | [Türkçe](docs/multi-lang-readme/README_tr.md) | [Русский](docs/multi-lang-readme/README_ru.md) | [Tiếng Việt](docs/multi-lang-readme/README_vi.md) | [ไทย](docs/multi-lang-readme/README_th.md) | [Deutsch](docs/multi-lang-readme/README_de.md) | [Español](docs/multi-lang-readme/README_es.md) | [Français](docs/multi-lang-readme/README_fr.md) | [Українська](docs/multi-lang-readme/README_uk.md) | [Polski](docs/multi-lang-readme/README_pl.md) | [Português (Brasil)](docs/multi-lang-readme/README_pt-BR.md) | [العربية](docs/multi-lang-readme/README_ar.md) | [فارسی](docs/multi-lang-readme/README_fa.md) | [Bahasa Indonesia](docs/multi-lang-readme/README_id.md) | [Italiano](docs/multi-lang-readme/README_it.md) | [Ελληνικά](docs/multi-lang-readme/README_el.md) | [മലയാളം](docs/multi-lang-readme/README_ml.md) | [Roman Urdu](docs/multi-lang-readme/README_ur-Latn.md) | [Română](docs/multi-lang-readme/README_ro.md) | [Български](docs/multi-lang-readme/README_bg.md) | [தமிழ்](docs/multi-lang-readme/README_ta.md)

<a href="#top">⬆️ Back to top</a>

Made by Rajkumar A

</div>
