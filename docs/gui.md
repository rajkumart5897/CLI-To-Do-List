# Desktop GUI

```bash
todo gui
```

opens a desktop window (built with Swing, the Java standard library's GUI
toolkit) in place of running a single command. It's a thin view over the
same `TaskBoard`/`TaskStorage` classes the CLI uses, reading from and
saving to the same `~/.todo-cli/tasks.csv` — so you can freely mix `todo
add ...` from a terminal and the GUI against one task list; each picks up
whatever the other last saved.

## Layout

A toolbar of actions sits above a flat table of tasks (colored by
priority, with overdue rows highlighted), and a status bar runs along the
bottom with task counts and the save location.

- **Toolbar** — `+ Add task`, `Edit`, `Toggle done`, `Delete`, and `Clear
  completed`, plus a `Show` filter (`All` / `Pending` / `Completed`) and a
  live search box that filters by task name as you type.
- **Table** — one row per task: a checkbox to mark done/undone in place,
  id, name, priority (color-coded: red/amber/teal for high/medium/low),
  and due date. Completed tasks are struck through and dimmed; overdue
  tasks get a soft red row highlight and a red `(overdue)` due date, the
  same convention the CLI's colored table uses.
- **Status bar** — pending/completed/total counts and the on-disk save
  location.

## Interacting

- **Double-click** a row (outside the checkbox) to edit it.
- **Click the checkbox** to toggle a task done/undone — saved immediately.
- **Delete** / **Backspace** with a row selected removes it (after a
  confirmation dialog).
- **Ctrl/Cmd+N** opens the add-task dialog from anywhere in the window.
- Every change (add, edit, toggle, delete, clear completed) is saved to
  disk right away, using the same atomic write `TaskStorage` already uses
  for the CLI — there's no separate "save" step, and no unsaved state is
  lost if the window is closed.

## Look and feel

The window uses a small, hand-rolled flat theme (a light background, a
single indigo accent color, flat pill-shaped buttons, subtle row
striping) layered on top of Nimbus — the modern-ish look and feel that
ships with the JDK itself — rather than pulling in a third-party library
such as FlatLaf. That keeps the project's "Java standard library only, no
dependencies" property intact (see the [top-level readme](../readme.md))
while still giving the GUI a current look rather than the dated default
Swing/Metal theme.

## Requirements

Same as the CLI (JDK 11+), plus a display to show a window on — the GUI
won't start in a headless environment (no X server/Wayland session, no
window manager), e.g. over a plain SSH session without X forwarding or
inside most CI runners. Use the CLI commands there instead.
